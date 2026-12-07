package com.simats.nritahub.ui.notifications

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.nritahub.data.repository.NotificationBadgeStore
import com.simats.nritahub.ui.theme.DeepPlum

/**
 * Shared notification bell button with live unread badge observed across Student, Instructor, and Admin dashboards.
 */
@Composable
fun NotificationBellButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unreadCount by NotificationBadgeStore.unreadCount.collectAsState()

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(34.dp)
        ) {
            Canvas(modifier = Modifier.size(19.dp)) {
                val w = size.width
                val h = size.height
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.5f, 0f)
                        cubicTo(w * 0.2f, h * 0.1f, w * 0.1f, h * 0.5f, w * 0.1f, h * 0.75f)
                        lineTo(w * 0.9f, h * 0.75f)
                        cubicTo(w * 0.9f, h * 0.5f, w * 0.8f, h * 0.1f, w * 0.5f, 0f)
                    },
                    color = DeepPlum,
                    style = Stroke(width = 1.6.dp.toPx())
                )
                drawLine(
                    color = DeepPlum,
                    start = Offset(0f, h * 0.75f),
                    end = Offset(w, h * 0.75f),
                    strokeWidth = 1.6.dp.toPx()
                )
                drawArc(
                    color = DeepPlum,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.35f, h * 0.75f),
                    size = Size(w * 0.3f, h * 0.25f),
                    style = Stroke(width = 1.6.dp.toPx())
                )
            }
        }

        if (unreadCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-1).dp, y = 2.dp)
                    .defaultMinSize(minWidth = 16.dp, minHeight = 16.dp)
                    .background(Color(0xFFC62828), CircleShape)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
