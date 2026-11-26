package com.simats.nritahub.data.remote

/**
 * Central networking configuration for NrityaHub.
 *
 * Supports reliable multi-mode development connectivity:
 * 1. [EnvironmentMode.LOCAL_LAN] - Direct communication over local Wi-Fi between phone and computer (Default).
 * 2. [EnvironmentMode.EMULATOR]  - For local Android Studio emulators (maps to host via 10.0.2.2).
 * 3. [EnvironmentMode.NGROK]     - For remote connectivity via secure HTTPS ngrok tunnel.
 * 4. [EnvironmentMode.CUSTOM]    - Custom IP / URL override.
 *
 * To switch connection modes, simply update [ACTIVE_MODE] below.
 */
object ApiConfig {

    enum class EnvironmentMode {
        LOCAL_LAN,
        EMULATOR,
        NGROK,
        CUSTOM
    }

    /**
     * Active connection mode for the application.
     * Default for phone testing on academy Wi-Fi: [EnvironmentMode.LOCAL_LAN]
     * For remote testing when away from academy network: [EnvironmentMode.NGROK]
     */
    var ACTIVE_MODE: EnvironmentMode = EnvironmentMode.LOCAL_LAN

    /**
     * Local LAN IP of the workstation running XAMPP Apache.
     * Updated based on current machine network configuration (`ipconfig`).
     */
    var LAN_HOST_IP: String = "172.23.51.40"

    /**
     * Android Studio Emulator loopback address to host machine.
     */
    const val EMULATOR_HOST_IP: String = "10.0.2.2"

    /**
     * Current ngrok tunnel forwarding hostname (without protocol or path).
     */
    var NGROK_FORWARDING_HOST: String = "headcount-briskly-mockup.ngrok-free.dev"

    /**
     * Backend web application directory name under Apache htdocs.
     */
    const val BACKEND_SUBDIRECTORY: String = "nrityahub_backend/"

    /**
     * Custom base URL override (if set, takes precedence over [ACTIVE_MODE]).
     */
    @Volatile
    private var customBaseUrl: String? = null

    /**
     * Current base URL for backend API requests.
     * Retrofit strictly requires the base URL string to end with a trailing slash '/'.
     */
    val BASE_URL: String
        get() {
            customBaseUrl?.let { return sanitizeUrl(it) }

            val rawUrl = when (ACTIVE_MODE) {
                EnvironmentMode.LOCAL_LAN -> "http://$LAN_HOST_IP/$BACKEND_SUBDIRECTORY"
                EnvironmentMode.EMULATOR -> "http://$EMULATOR_HOST_IP/$BACKEND_SUBDIRECTORY"
                EnvironmentMode.NGROK -> "https://$NGROK_FORWARDING_HOST/$BACKEND_SUBDIRECTORY"
                EnvironmentMode.CUSTOM -> "http://$LAN_HOST_IP/$BACKEND_SUBDIRECTORY"
            }
            return sanitizeUrl(rawUrl)
        }

    /**
     * Switches the active environment mode and resets Retrofit instances.
     */
    fun setEnvironment(mode: EnvironmentMode) {
        ACTIVE_MODE = mode
        customBaseUrl = null
        RetrofitClient.resetClient()
    }

    /**
     * Sets a custom base URL and switches mode to CUSTOM.
     */
    fun setCustomUrl(url: String) {
        customBaseUrl = sanitizeUrl(url)
        ACTIVE_MODE = EnvironmentMode.CUSTOM
        RetrofitClient.resetClient()
    }

    private fun sanitizeUrl(url: String): String {
        val trimmed = url.trim()
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }

    /**
     * Network timeout durations in seconds.
     * Configured with comfortable timeouts to handle large video uploads.
     */
    const val CONNECT_TIMEOUT_SECONDS: Long = 60L
    const val READ_TIMEOUT_SECONDS: Long = 120L
    const val WRITE_TIMEOUT_SECONDS: Long = 180L
}
