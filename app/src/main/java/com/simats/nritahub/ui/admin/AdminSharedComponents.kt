package com.simats.nritahub.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.simats.nritahub.ui.theme.CardBackground
import com.simats.nritahub.ui.theme.CardBorder
import com.simats.nritahub.ui.theme.DeepPlum
import com.simats.nritahub.ui.theme.MutedBodyText
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

const val RUPEE_SYMBOL = "\u20B9"

/**
 * Shared compact TextStyle builder to prevent extra Android font-padding gaps
 * and inconsistent vertical metrics in Admin headers and financial cards.
 */
fun adminTextStyle(
    fontSize: TextUnit,
    lineHeight: TextUnit,
    color: Color,
    fontWeight: FontWeight = FontWeight.Normal,
    fontFamily: FontFamily = FontFamily.SansSerif,
    letterSpacing: TextUnit = TextUnit.Unspecified
): TextStyle = TextStyle(
    fontSize = fontSize,
    lineHeight = lineHeight,
    color = color,
    fontWeight = fontWeight,
    fontFamily = fontFamily,
    letterSpacing = letterSpacing,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both
    )
)

/**
 * Normalizes any currency display string so corrupted '?' prefixes or plain numbers
 * always render cleanly with the UTF-8 Indian Rupee symbol (₹).
 */
fun formatRupeeDisplay(raw: String?, fallbackInt: Int? = null): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isEmpty()) {
        return fallbackInt?.let { formatRupeeInt(it) } ?: "${RUPEE_SYMBOL}0"
    }
    var cleaned = trimmed
    if (cleaned.startsWith("?")) {
        cleaned = RUPEE_SYMBOL + cleaned.drop(1).trimStart()
    } else if (!cleaned.contains(RUPEE_SYMBOL) && Regex("^[0-9][0-9,]*(\\s*/\\s*mo)?$", RegexOption.IGNORE_CASE).matches(cleaned)) {
        cleaned = RUPEE_SYMBOL + cleaned
    }
    // Replace any remaining "?<digit>" fragments such as "Pending ?2,400"
    cleaned = cleaned.replace(Regex("\\?(?=\\s*[0-9])"), RUPEE_SYMBOL)
    return cleaned
}

fun formatRupeeInt(amount: Int): String {
    val formatted = NumberFormat.getNumberInstance(Locale.US).format(amount.coerceAtLeast(0))
    return "$RUPEE_SYMBOL$formatted"
}

fun parseMoneyDigits(raw: String?): Int {
    val digits = raw?.filter { it.isDigit() }.orEmpty()
    return digits.toIntOrNull() ?: 0
}

/**
 * Computes human-readable class duration from start and end time strings (e.g. "6:00 PM", "7:30 PM" -> "1 hr 30 min").
 * Returns "Not specified" when start or end time is missing.
 */
fun computeClassDurationText(startTime: String?, endTime: String?): String {
    val start = startTime?.trim().orEmpty()
    val end = endTime?.trim().orEmpty()
    if (start.isEmpty() || end.isEmpty()) return "Not specified"

    val formats = listOf("h:mm a", "hh:mm a", "H:mm", "HH:mm")
    for (pattern in formats) {
        try {
            val sdf = SimpleDateFormat(pattern, Locale.ENGLISH).apply { isLenient = false }
            val startDate = sdf.parse(start)
            val endDate = sdf.parse(end)
            if (startDate != null && endDate != null) {
                val diffMin = ((endDate.time - startDate.time) / 60_000L).toInt()
                if (diffMin > 0) {
                    val hrs = diffMin / 60
                    val mins = diffMin % 60
                    return when {
                        hrs > 0 && mins > 0 -> "$hrs hr $mins min"
                        hrs > 0 -> "$hrs hr"
                        else -> "$mins min"
                    }
                }
            }
        } catch (_: Exception) {
            // Try next pattern
        }
    }
    return "Scheduled ($start – $end)"
}

/**
 * Shared 4-tab Admin bottom navigation bar used consistently across
 * Overview, Batches, Fees, and Profile.
 */
@Composable
fun AdminBottomNavigationBar(
    selectedTab: AdminTab,
    onTabSelect: (AdminTab) -> Unit
) {
    Card(
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AdminTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                val contentColor = if (isSelected) DeepPlum else MutedBodyText

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onTabSelect(tab) }
                        .padding(vertical = 2.dp)
                ) {
                    AdminTabIcon(tab = tab, color = contentColor)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tab.name.lowercase().replaceFirstChar { it.uppercase() },
                        fontSize = 11.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = contentColor
                    )
                }
            }
        }
    }
}

@Composable
fun AdminBackButton(onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(34.dp)
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val w = size.width
            val h = size.height
            val stroke = 2.dp.toPx()
            drawLine(
                color = DeepPlum,
                start = Offset(w, h / 2),
                end = Offset(0f, h / 2),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = DeepPlum,
                start = Offset(w * 0.4f, h * 0.2f),
                end = Offset(0f, h / 2),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = DeepPlum,
                start = Offset(w * 0.4f, h * 0.8f),
                end = Offset(0f, h / 2),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}
