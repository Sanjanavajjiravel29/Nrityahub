package com.simats.nritahub.data.remote

import android.content.ContentResolver
import android.net.Uri
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okio.BufferedSink
import okio.source
import java.io.IOException

/**
 * Streaming OkHttp RequestBody that streams content from an Android content Uri
 * directly from ContentResolver to the network socket in small 8 KB buffers.
 *
 * Solves OutOfMemoryError:
 * - Does not read the file into RAM.
 * - Does not allocate ByteArrays or ByteArrayOutputStream.
 * - Supports real-time upload progress updates.
 */
class UriRequestBody(
    private val contentResolver: ContentResolver,
    private val uri: Uri,
    private val contentTypeString: String? = "video/mp4",
    private val declaredLength: Long = -1L,
    private val onProgressUpdate: ((bytesWritten: Long, totalBytes: Long) -> Unit)? = null
) : RequestBody() {

    override fun contentType(): MediaType? {
        return (contentTypeString ?: "video/mp4").toMediaTypeOrNull()
    }

    override fun contentLength(): Long {
        if (declaredLength > 0L) return declaredLength

        // 1. Check statSize from file descriptor
        try {
            contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                if (pfd.statSize > 0L) return pfd.statSize
            }
        } catch (_: Exception) {}

        // 2. Query OpenableColumns.SIZE
        try {
            contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                val sizeIndex = cursor.getColumnIndex(android.provider.OpenableColumns.SIZE)
                if (sizeIndex != -1 && cursor.moveToFirst() && !cursor.isNull(sizeIndex)) {
                    val size = cursor.getLong(sizeIndex)
                    if (size > 0L) return size
                }
            }
        } catch (_: Exception) {}

        // 3. Fallback to stream available bytes
        try {
            contentResolver.openInputStream(uri)?.use { stream ->
                val avail = stream.available().toLong()
                if (avail > 0L) return avail
            }
        } catch (_: Exception) {}

        return -1L
    }

    @Throws(IOException::class)
    override fun writeTo(sink: BufferedSink) {
        val inputStream = contentResolver.openInputStream(uri)
            ?: throw IOException("Could not open input stream from content URI: $uri")

        val totalLength = contentLength()
        var uploadedBytes = 0L
        val chunkSize = 8192L // 8 KB chunks

        // Initial progress kick-off
        onProgressUpdate?.invoke(0L, totalLength)

        inputStream.use { stream ->
            stream.source().use { source ->
                val buffer = okio.Buffer()
                var read: Long
                while (source.read(buffer, chunkSize).also { read = it } != -1L) {
                    sink.write(buffer, read)
                    sink.flush()
                    uploadedBytes += read
                    onProgressUpdate?.invoke(uploadedBytes, totalLength)
                }
            }
        }

        // Final 100% emission upon stream completion
        if (uploadedBytes > 0L) {
            onProgressUpdate?.invoke(uploadedBytes, uploadedBytes)
        }
    }
}

