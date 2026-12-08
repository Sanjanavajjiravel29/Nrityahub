package com.simats.nritahub.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.simats.nritahub.ui.theme.NritahubTheme
import com.simats.nritahub.ui.theme.NrityaSpacing
import com.simats.nritahub.ui.theme.NrityaTheme
import kotlin.math.cos
import kotlin.math.sin

/**
 * Computes a warm antique-bronze tone harmonizing with the active light/dark palette
 * without introducing hardcoded literal colors.
 */
@Composable
private fun heritageBronzeTone(): Color {
    val extended = NrityaTheme.colors
    val scheme = MaterialTheme.colorScheme
    return lerp(extended.goldAccent, scheme.onPrimaryContainer, 0.22f)
}

/**
 * Reference-accurate antique-bronze Nataraja emblem featuring the Chola-style flaming
 * Prabhavali (Thiruvasi) arch, lotus Padma Pitha pedestal, fanned Jata locks, left-hand Damaru,
 * right-hand Agni flame, Abhaya & Karihasta arms, billowing sash, and lifted left leg.
 */
@Composable
fun NrityaBronzeNatarajaEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 76.dp
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val isLight = scheme.background.luminance() > 0.5f
    val bronzeDark = if (isLight) {
        lerp(extended.goldAccent, scheme.onBackground, 0.48f)
    } else {
        lerp(extended.goldAccent, scheme.onSurface, 0.22f)
    }
    val bronzeWarm = heritageBronzeTone()
    val bronzeHighlight = extended.goldAccent

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Subtle circular warm-gold halo backdrop behind the Prabhavali arch
        Box(
            modifier = Modifier
                .size(size * 0.90f)
                .clip(CircleShape)
                .background(extended.goldContainer.copy(alpha = if (isLight) 0.92f else 0.72f))
                .border(1.dp, bronzeHighlight.copy(alpha = 0.55f), CircleShape)
        )

        Canvas(modifier = Modifier.size(size * 0.96f)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.50f
            val cy = h * 0.46f
            val ringRadius = w * 0.37f

            // Outer & inner concentric Prabhavali (Thiruvasi) halo rings
            drawArc(
                color = bronzeDark,
                startAngle = 128f,
                sweepAngle = 284f,
                useCenter = false,
                topLeft = Offset(cx - ringRadius, cy - ringRadius),
                size = Size(ringRadius * 2f, ringRadius * 2f),
                style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round)
            )
            val innerR = ringRadius - 2.3.dp.toPx()
            drawArc(
                color = bronzeHighlight.copy(alpha = 0.85f),
                startAngle = 130f,
                sweepAngle = 280f,
                useCenter = false,
                topLeft = Offset(cx - innerR, cy - innerR),
                size = Size(innerR * 2f, innerR * 2f),
                style = Stroke(width = 0.9.dp.toPx(), cap = StrokeCap.Round)
            )

            // Prominent crown flame at top center (-90 deg) + radiating Jwala flames around the ring
            val flameAngles = listOf(
                -215, -195, -175, -155, -135, -115, -90,
                -65, -45, -25, -5, 15, 35
            )
            for (deg in flameAngles) {
                val isCenterPeak = deg == -90
                val rad = Math.toRadians(deg.toDouble())
                val cosA = cos(rad).toFloat()
                val sinA = sin(rad).toFloat()
                val flameReach = if (isCenterPeak) 5.6.dp.toPx() else 3.6.dp.toPx()
                val baseHalf = if (isCenterPeak) 2.2.dp.toPx() else 1.4.dp.toPx()
                val base = Offset(cx + ringRadius * cosA, cy + ringRadius * sinA)
                val tip = Offset(cx + (ringRadius + flameReach) * cosA, cy + (ringRadius + flameReach) * sinA)
                val perpX = -sinA * baseHalf
                val perpY = cosA * baseHalf
                drawPath(
                    path = Path().apply {
                        moveTo(tip.x, tip.y)
                        lineTo(base.x + perpX, base.y + perpY)
                        lineTo(base.x - perpX, base.y - perpY)
                        close()
                    },
                    color = if (isCenterPeak) bronzeHighlight else bronzeWarm
                )
            }

            // Two-tiered stepped Lotus Pedestal (Padma Pitha) + Muyalaka cushion
            drawPath(
                path = Path().apply {
                    moveTo(cx - w * 0.25f, h * 0.84f)
                    lineTo(cx + w * 0.25f, h * 0.84f)
                    lineTo(cx + w * 0.30f, h * 0.94f)
                    lineTo(cx - w * 0.30f, h * 0.94f)
                    close()
                },
                color = bronzeDark
            )
            drawPath(
                path = Path().apply {
                    moveTo(cx - w * 0.22f, h * 0.78f)
                    quadraticTo(cx, h * 0.74f, cx + w * 0.22f, h * 0.78f)
                    lineTo(cx + w * 0.20f, h * 0.84f)
                    lineTo(cx - w * 0.20f, h * 0.84f)
                    close()
                },
                color = bronzeWarm
            )

            // Five pairs of symmetrical flowing Jata hair locks fanning toward the inner ring
            for (row in 0..3) {
                val yBase = h * (0.215f + row * 0.028f)
                val span = w * (0.24f - row * 0.025f)
                val curlY = yBase + (row - 1) * 0.8.dp.toPx()
                drawPath(
                    path = Path().apply {
                        moveTo(cx - 2.2.dp.toPx(), yBase)
                        quadraticTo(cx - span * 0.55f, yBase - 1.4.dp.toPx(), cx - span, curlY)
                        moveTo(cx + 2.2.dp.toPx(), yBase)
                        quadraticTo(cx + span * 0.55f, yBase - 1.4.dp.toPx(), cx + span, curlY)
                    },
                    color = bronzeWarm,
                    style = Stroke(width = 1.05.dp.toPx(), cap = StrokeCap.Round)
                )
                drawCircle(color = bronzeHighlight, radius = 0.85.dp.toPx(), center = Offset(cx - span, curlY))
                drawCircle(color = bronzeHighlight, radius = 0.85.dp.toPx(), center = Offset(cx + span, curlY))
            }

            // Crowned Jatamakuta head & celestial halo rim
            drawCircle(color = bronzeDark, radius = 2.8.dp.toPx(), center = Offset(cx, h * 0.255f))
            drawPath(
                path = Path().apply {
                    moveTo(cx, h * 0.145f)
                    lineTo(cx + 2.4.dp.toPx(), h * 0.225f)
                    lineTo(cx - 2.4.dp.toPx(), h * 0.225f)
                    close()
                },
                color = bronzeHighlight
            )

            // Sculpted Torso, broad shoulders, slim waist & draped dhoti lower torso
            drawPath(
                path = Path().apply {
                    moveTo(cx - w * 0.055f, h * 0.305f)
                    lineTo(cx + w * 0.055f, h * 0.305f)
                    lineTo(cx + w * 0.030f, h * 0.455f)
                    lineTo(cx - w * 0.030f, h * 0.455f)
                    close()
                },
                color = bronzeDark
            )

            // Billowing waist sash ribbons streaming right inside the halo (matching reference)
            drawPath(
                path = Path().apply {
                    moveTo(cx + w * 0.03f, h * 0.43f)
                    quadraticTo(cx + w * 0.22f, h * 0.45f, cx + w * 0.29f, h * 0.53f)
                    quadraticTo(cx + w * 0.20f, h * 0.58f, cx + w * 0.14f, h * 0.70f)
                },
                color = bronzeWarm,
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
            )

            val limbStroke = 1.85.dp.toPx()
            // Upper-left (viewer left) arm holding Damaru hourglass drum
            drawPath(
                path = Path().apply {
                    moveTo(cx - w * 0.05f, h * 0.32f)
                    lineTo(cx - w * 0.17f, h * 0.38f)
                    lineTo(cx - w * 0.23f, h * 0.33f)
                },
                color = bronzeDark,
                style = Stroke(width = limbStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Hourglass Damaru drum
            drawPath(
                path = Path().apply {
                    moveTo(cx - w * 0.265f, h * 0.295f)
                    lineTo(cx - w * 0.215f, h * 0.325f)
                    lineTo(cx - w * 0.265f, h * 0.355f)
                    lineTo(cx - w * 0.235f, h * 0.325f)
                    close()
                },
                color = bronzeHighlight
            )

            // Upper-right (viewer right) arm holding sacred Agni flame bowl
            drawPath(
                path = Path().apply {
                    moveTo(cx + w * 0.05f, h * 0.32f)
                    lineTo(cx + w * 0.19f, h * 0.38f)
                    lineTo(cx + w * 0.25f, h * 0.33f)
                },
                color = bronzeDark,
                style = Stroke(width = limbStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = Path().apply {
                    moveTo(cx + w * 0.255f, h * 0.265f)
                    lineTo(cx + w * 0.285f, h * 0.335f)
                    lineTo(cx + w * 0.225f, h * 0.335f)
                    close()
                },
                color = bronzeHighlight
            )

            // Lower-left forearm raised in Abhaya Mudra (matching viewer left mid-inner arm)
            drawPath(
                path = Path().apply {
                    moveTo(cx - w * 0.045f, h * 0.35f)
                    lineTo(cx - w * 0.13f, h * 0.43f)
                    lineTo(cx - w * 0.13f, h * 0.37f)
                },
                color = bronzeWarm,
                style = Stroke(width = limbStroke * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Lower-right Karihasta arm sweeping diagonally across torso toward raised left leg
            drawPath(
                path = Path().apply {
                    moveTo(cx + w * 0.045f, h * 0.35f)
                    quadraticTo(cx - w * 0.03f, h * 0.43f, cx - w * 0.15f, h * 0.485f)
                },
                color = bronzeDark,
                style = Stroke(width = limbStroke * 0.9f, cap = StrokeCap.Round)
            )

            // Standing bent leg (center-right) firmly balanced on Padma Pitha pedestal
            drawPath(
                path = Path().apply {
                    moveTo(cx + w * 0.01f, h * 0.46f)
                    lineTo(cx - w * 0.04f, h * 0.61f)
                    lineTo(cx + w * 0.01f, h * 0.77f)
                },
                color = bronzeDark,
                style = Stroke(width = 2.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Lifted left leg (Bhujangatrasita) sweeping across to viewer's lower-left
            drawPath(
                path = Path().apply {
                    moveTo(cx - w * 0.015f, h * 0.46f)
                    lineTo(cx - w * 0.14f, h * 0.50f)
                    lineTo(cx - w * 0.23f, h * 0.61f)
                },
                color = bronzeWarm,
                style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

/**
 * Subtle South Indian stepped temple gopuram silhouette with kalasam spires and recessed
 * doorway arch, rendered cleanly behind welcome content.
 */
@Composable
fun NrityaTempleGopuramSilhouette(
    modifier: Modifier = Modifier,
    tint: Color = NrityaTheme.colors.goldAccent.copy(alpha = 0.20f)
) {
    val backgroundColor = MaterialTheme.colorScheme.surface
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            // Triple kalasam spire peaks
            for (xOff in listOf(-0.07f, 0f, 0.07f)) {
                val peakY = if (xOff == 0f) 0f else h * 0.03f
                moveTo(w * (0.50f + xOff), peakY)
                lineTo(w * (0.525f + xOff), h * 0.10f)
                lineTo(w * (0.475f + xOff), h * 0.10f)
                close()
            }
            // Stepped gopuram tiers expanding downward
            val tiers = 5
            for (i in 0 until tiers) {
                val topY = h * (0.12f + i * 0.16f)
                val botY = h * (0.26f + i * 0.16f)
                val halfSpan = w * (0.13f + i * 0.085f)
                moveTo(w * 0.50f - halfSpan, botY)
                lineTo(w * 0.50f - halfSpan * 0.78f, topY)
                lineTo(w * 0.50f + halfSpan * 0.78f, topY)
                lineTo(w * 0.50f + halfSpan, botY)
                close()
            }
            // Ground temple plinth
            moveTo(w * 0.04f, h * 0.98f)
            lineTo(w * 0.04f, h * 0.90f)
            lineTo(w * 0.96f, h * 0.90f)
            lineTo(w * 0.96f, h * 0.98f)
            close()
        }
        drawPath(path = path, color = tint)

        // Subtle arched sanctum doorway silhouette at lower center
        drawPath(
            path = Path().apply {
                moveTo(w * 0.41f, h * 0.90f)
                lineTo(w * 0.41f, h * 0.69f)
                quadraticTo(w * 0.50f, h * 0.58f, w * 0.59f, h * 0.69f)
                lineTo(w * 0.59f, h * 0.90f)
                close()
            },
            color = backgroundColor.copy(alpha = 0.35f)
        )
    }
}

/**
 * Elegant Bharatanatyam ardhamandi dancer pose silhouette in hairline/fill vector form
 * for class schedule & practice accents.
 */
@Composable
fun NrityaDancerSilhouette(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
) {
    Canvas(modifier = modifier.size(40.dp)) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val stroke = 1.9.dp.toPx()

        // Head silhouette
        drawCircle(color = color, radius = 3.2.dp.toPx(), center = Offset(cx, h * 0.18f))

        // Upper torso & tapered saree pleats triangle
        drawPath(
            path = Path().apply {
                moveTo(cx, h * 0.25f)
                lineTo(cx + w * 0.18f, h * 0.66f)
                lineTo(cx - w * 0.18f, h * 0.66f)
                close()
            },
            color = color.copy(alpha = 0.85f)
        )
        // Extended graceful natyarambham arms
        drawPath(
            path = Path().apply {
                moveTo(cx - w * 0.36f, h * 0.34f)
                quadraticTo(cx - w * 0.18f, h * 0.28f, cx, h * 0.33f)
                quadraticTo(cx + w * 0.18f, h * 0.28f, cx + w * 0.36f, h * 0.34f)
            },
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )

        // Classical Ardhamandi diamond knees & feet
        drawPath(
            path = Path().apply {
                moveTo(cx - w * 0.10f, h * 0.66f)
                lineTo(cx - w * 0.23f, h * 0.78f)
                lineTo(cx - w * 0.10f, h * 0.90f)
                moveTo(cx + w * 0.10f, h * 0.66f)
                lineTo(cx + w * 0.23f, h * 0.78f)
                lineTo(cx + w * 0.10f, h * 0.90f)
            },
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Classical Bharatanatyam Hasta Mudra archetypes used across Practice & Events cards.
 */
enum class NrityaMudraKind(val displayName: String, val roleLabel: String) {
    PATAKA("Pataka", "Flag · Posture"),
    TRIPATAKA("Tripataka", "Crown · Lamp"),
    ALAPADMA("Alapadma", "Blooming Lotus"),
    ANJALI("Anjali", "Namaskaram")
}

/**
 * Classical Bharatanatyam Hasta Mudra vector emblem rendered inside a soft plum/gold circular
 * badge, adapting cleanly to Light and Dark themes.
 */
@Composable
fun NrityaMudraBadge(
    modifier: Modifier = Modifier,
    kind: NrityaMudraKind = NrityaMudraKind.ALAPADMA,
    size: Dp = 38.dp
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val isLight = scheme.background.luminance() > 0.5f

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(scheme.primaryContainer)
            .border(1.1.dp, extended.goldAccent.copy(alpha = if (isLight) 0.70f else 0.55f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.58f)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (size.value / 26f).coerceIn(1.3f, 2.0f).dp.toPx()
            val handColor = scheme.onPrimaryContainer

            when (kind) {
                NrityaMudraKind.PATAKA -> {
                    // Rounded palm base
                    drawArc(
                        color = handColor,
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(w * 0.28f, h * 0.44f),
                        size = Size(w * 0.44f, h * 0.36f),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    // Four straight closely held fingers
                    for ((xFrac, topY) in listOf(0.32f to 0.16f, 0.43f to 0.10f, 0.55f to 0.12f, 0.66f to 0.22f)) {
                        drawLine(
                            color = handColor,
                            start = Offset(w * xFrac, h * 0.58f),
                            end = Offset(w * xFrac, h * topY),
                            strokeWidth = stroke * 0.9f,
                            cap = StrokeCap.Round
                        )
                    }
                    // Bent thumb tucked along side of palm
                    drawPath(
                        path = Path().apply {
                            moveTo(w * 0.28f, h * 0.64f)
                            lineTo(w * 0.22f, h * 0.50f)
                            lineTo(w * 0.32f, h * 0.43f)
                        },
                        color = handColor,
                        style = Stroke(width = stroke * 0.9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
                NrityaMudraKind.TRIPATAKA -> {
                    drawArc(
                        color = handColor,
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(w * 0.28f, h * 0.44f),
                        size = Size(w * 0.44f, h * 0.36f),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    // Index, middle, little fingers upright
                    for ((xFrac, topY) in listOf(0.32f to 0.16f, 0.44f to 0.10f, 0.68f to 0.22f)) {
                        drawLine(
                            color = handColor,
                            start = Offset(w * xFrac, h * 0.58f),
                            end = Offset(w * xFrac, h * topY),
                            strokeWidth = stroke * 0.9f,
                            cap = StrokeCap.Round
                        )
                    }
                    // Folded ring finger characteristic of Tripataka
                    drawPath(
                        path = Path().apply {
                            moveTo(w * 0.56f, h * 0.56f)
                            lineTo(w * 0.58f, h * 0.34f)
                            lineTo(w * 0.53f, h * 0.46f)
                        },
                        color = extended.goldAccent,
                        style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    // Tucked thumb
                    drawPath(
                        path = Path().apply {
                            moveTo(w * 0.28f, h * 0.64f)
                            lineTo(w * 0.23f, h * 0.50f)
                            lineTo(w * 0.34f, h * 0.44f)
                        },
                        color = handColor,
                        style = Stroke(width = stroke * 0.9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
                NrityaMudraKind.ALAPADMA -> {
                    drawArc(
                        color = handColor,
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(w * 0.28f, h * 0.45f),
                        size = Size(w * 0.44f, h * 0.36f),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    // Five lotus-petal fingers fanned gracefully
                    val fingerTargets = listOf(
                        Offset(w * 0.14f, h * 0.40f),
                        Offset(w * 0.28f, h * 0.18f),
                        Offset(w * 0.48f, h * 0.10f),
                        Offset(w * 0.69f, h * 0.18f),
                        Offset(w * 0.85f, h * 0.38f)
                    )
                    fingerTargets.forEach { tip ->
                        drawPath(
                            path = Path().apply {
                                moveTo(w * 0.50f, h * 0.62f)
                                quadraticTo(
                                    (w * 0.50f + tip.x) * 0.5f,
                                    (h * 0.42f + tip.y) * 0.5f,
                                    tip.x,
                                    tip.y
                                )
                            },
                            color = handColor,
                            style = Stroke(width = stroke * 0.9f, cap = StrokeCap.Round)
                        )
                    }
                }
                NrityaMudraKind.ANJALI -> {
                    // Joined Namaskaram palms silhouette
                    val palmShape = Path().apply {
                        moveTo(w * 0.50f, h * 0.12f)
                        quadraticTo(w * 0.74f, h * 0.34f, w * 0.66f, h * 0.74f)
                        lineTo(w * 0.34f, h * 0.74f)
                        quadraticTo(w * 0.26f, h * 0.34f, w * 0.50f, h * 0.12f)
                        close()
                    }
                    drawPath(
                        path = palmShape,
                        color = scheme.surface
                    )
                    drawPath(
                        path = palmShape,
                        color = handColor,
                        style = Stroke(width = stroke, join = StrokeJoin.Round)
                    )
                    drawLine(
                        color = handColor.copy(alpha = 0.75f),
                        start = Offset(w * 0.50f, h * 0.16f),
                        end = Offset(w * 0.50f, h * 0.74f),
                        strokeWidth = stroke * 0.75f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Antique gold wrist bangle accent common to all mudras
            drawLine(
                color = extended.goldAccent,
                start = Offset(w * 0.32f, h * 0.88f),
                end = Offset(w * 0.68f, h * 0.88f),
                strokeWidth = 1.7.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Reference-accurate Bharatanatyam dancer foot on relevé adorned with Alta/Marudhani red rim,
 * stacked bronze/gold Salangai ankle bells, tied tassel cords, and delicate chime droplets.
 */
@Composable
fun NrityaSalangaiBadge(
    modifier: Modifier = Modifier,
    size: Dp = 50.dp
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val isLight = scheme.background.luminance() > 0.5f
    val altaCrimson = lerp(extended.error, scheme.primary, 0.35f)
    val bronze = heritageBronzeTone()

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(extended.goldContainer.copy(alpha = if (isLight) 0.90f else 0.75f))
            .border(1.1.dp, extended.goldAccent.copy(alpha = 0.75f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.84f)) {
            val w = this.size.width
            val h = this.size.height

            // Delicate trailing ribbon bow loops behind ankle
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.62f, h * 0.24f)
                    quadraticTo(w * 0.78f, h * 0.14f, w * 0.72f, h * 0.28f)
                    moveTo(w * 0.64f, h * 0.26f)
                    quadraticTo(w * 0.82f, h * 0.27f, w * 0.74f, h * 0.38f)
                },
                color = scheme.onSurface.copy(alpha = 0.72f),
                style = Stroke(width = 1.0.dp.toPx(), cap = StrokeCap.Round)
            )

            // Poised arched Bharatanatyam dancer foot silhouette on toe/relevé
            val footPath = Path().apply {
                moveTo(w * 0.42f, h * 0.14f)
                lineTo(w * 0.36f, h * 0.40f)
                quadraticTo(w * 0.36f, h * 0.58f, w * 0.26f, h * 0.78f)
                quadraticTo(w * 0.24f, h * 0.86f, w * 0.34f, h * 0.86f)
                quadraticTo(w * 0.42f, h * 0.84f, w * 0.48f, h * 0.68f)
                quadraticTo(w * 0.54f, h * 0.54f, w * 0.64f, h * 0.45f)
                quadraticTo(w * 0.70f, h * 0.38f, w * 0.60f, h * 0.24f)
                lineTo(w * 0.60f, h * 0.12f)
                close()
            }
            drawPath(path = footPath, color = scheme.surface)

            // Traditional Alta / Marudhani crimson rim along heel, arch sole & toes
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.26f, h * 0.80f)
                    quadraticTo(w * 0.24f, h * 0.88f, w * 0.35f, h * 0.87f)
                    quadraticTo(w * 0.43f, h * 0.84f, w * 0.48f, h * 0.69f)
                    quadraticTo(w * 0.54f, h * 0.54f, w * 0.65f, h * 0.45f)
                    quadraticTo(w * 0.69f, h * 0.39f, w * 0.64f, h * 0.33f)
                },
                color = altaCrimson,
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Crisp ink outline matching the reference illustration
            drawPath(
                path = footPath,
                color = scheme.onSurface.copy(alpha = 0.85f),
                style = Stroke(width = 1.15.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Traditional Alta dotted mandala/sun circle on instep
            drawCircle(
                color = altaCrimson,
                radius = 2.2.dp.toPx(),
                center = Offset(w * 0.37f, h * 0.59f)
            )
            for (dotPos in listOf(
                Offset(0.32f, 0.70f),
                Offset(0.36f, 0.67f),
                Offset(0.41f, 0.63f),
                Offset(0.44f, 0.57f)
            )) {
                drawCircle(
                    color = altaCrimson,
                    radius = 0.85.dp.toPx(),
                    center = Offset(w * dotPos.x, h * dotPos.y)
                )
            }

            // Ornate Payal anklet border beneath the Salangai bell cluster
            drawLine(
                color = altaCrimson,
                start = Offset(w * 0.34f, h * 0.43f),
                end = Offset(w * 0.64f, h * 0.37f),
                strokeWidth = 2.0.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Two staggered rows of warm antique-bronze/gold Salangai ankle bells wrapped around ankle
            val bellClusters = listOf(
                Offset(0.37f, 0.25f),
                Offset(0.45f, 0.24f),
                Offset(0.53f, 0.23f),
                Offset(0.60f, 0.23f),
                Offset(0.35f, 0.33f),
                Offset(0.43f, 0.32f),
                Offset(0.51f, 0.31f),
                Offset(0.59f, 0.30f)
            )
            bellClusters.forEach { pos ->
                val center = Offset(w * pos.x, h * pos.y)
                drawCircle(color = bronze, radius = 2.15.dp.toPx(), center = center)
                drawCircle(
                    color = extended.goldAccent,
                    radius = 1.05.dp.toPx(),
                    center = Offset(center.x - 0.3.dp.toPx(), center.y - 0.4.dp.toPx())
                )
            }

            // Delicate floating chime dots echoing movement
            for (drop in listOf(
                Offset(0.16f, 0.32f),
                Offset(0.20f, 0.56f),
                Offset(0.76f, 0.54f),
                Offset(0.66f, 0.68f)
            )) {
                drawCircle(
                    color = bronze,
                    radius = 1.05.dp.toPx(),
                    center = Offset(w * drop.x, h * drop.y)
                )
            }
        }
    }
}

/**
 * Nattuvangam and tala-inspired rhythmic cadence divider (`· — · · — ·`) evoking
 * classical carnatic tala beats between major sections.
 */
@Composable
fun NrityaTalaRhythmLine(
    modifier: Modifier = Modifier,
    lineColor: Color = NrityaTheme.colors.cardBorder,
    accentColor: Color = NrityaTheme.colors.goldAccent
) {
    val scheme = MaterialTheme.colorScheme
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
    ) {
        val w = size.width
        val cy = size.height / 2f
        val cx = w / 2f
        val rhythmSpan = 34.dp.toPx()

        drawLine(
            color = lineColor,
            start = Offset(0f, cy),
            end = Offset((cx - rhythmSpan).coerceAtLeast(0f), cy),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = lineColor,
            start = Offset((cx + rhythmSpan).coerceAtMost(w), cy),
            end = Offset(w, cy),
            strokeWidth = 1.dp.toPx()
        )

        // Central Nattuvangam cymbal ring pair + rhythmic tala beat dots
        drawCircle(
            color = accentColor,
            radius = 3.8.dp.toPx(),
            center = Offset(cx, cy),
            style = Stroke(width = 1.3.dp.toPx())
        )
        drawCircle(
            color = scheme.primary,
            radius = 1.4.dp.toPx(),
            center = Offset(cx, cy)
        )
        for (offset in listOf(-24f, -15f, -9f, 9f, 15f, 24f)) {
            val dpOff = offset.dp.toPx()
            val dotRadius = if (kotlin.math.abs(offset) == 15f) 1.7.dp.toPx() else 1.1.dp.toPx()
            drawCircle(
                color = accentColor.copy(alpha = 0.85f),
                radius = dotRadius,
                center = Offset(cx + dpOff, cy)
            )
        }
    }
}

/**
 * Subtle carved-pillar inspired vertical rule used to anchor featured heritage cards.
 */
@Composable
fun NrityaCarvedPillarRule(
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    Canvas(
        modifier = modifier
            .width(6.dp)
            .height(40.dp)
    ) {
        val cx = size.width / 2f
        val h = size.height
        // Top & bottom temple capital caps
        drawLine(
            color = extended.goldAccent,
            start = Offset(0f, 1.dp.toPx()),
            end = Offset(size.width, 1.dp.toPx()),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = scheme.primary,
            start = Offset(cx, 3.dp.toPx()),
            end = Offset(cx, h - 3.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = extended.goldAccent,
            radius = 1.8.dp.toPx(),
            center = Offset(cx, h / 2f)
        )
        drawLine(
            color = extended.goldAccent,
            start = Offset(0f, h - 1.dp.toPx()),
            end = Offset(size.width, h - 1.dp.toPx()),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

/**
 * Compact Nattuvangam cymbal & Carnatic tala rhythmic-cadence accent for progress cards.
 */
@Composable
fun NrityaMiniTalaAccent(
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    Canvas(
        modifier = modifier
            .width(44.dp)
            .height(10.dp)
    ) {
        val cy = size.height / 2f
        val cymbalCx = 5.dp.toPx()
        // Mini bronze Nattuvangam cymbal ring
        drawCircle(
            color = extended.goldAccent,
            radius = 3.8.dp.toPx(),
            center = Offset(cymbalCx, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )
        drawCircle(
            color = scheme.primary,
            radius = 1.4.dp.toPx(),
            center = Offset(cymbalCx, cy)
        )
        // Rhythmic tala beat progression (laghu-druta dots & hairline)
        drawLine(
            color = extended.goldAccent.copy(alpha = 0.65f),
            start = Offset(11.dp.toPx(), cy),
            end = Offset(42.dp.toPx(), cy),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round
        )
        for ((xDp, rDp) in listOf(16f to 1.6f, 23f to 1.1f, 30f to 1.6f, 37f to 1.1f)) {
            drawCircle(
                color = if (rDp > 1.4f) scheme.primary else extended.goldAccent,
                radius = rDp.dp.toPx(),
                center = Offset(xDp.dp.toPx(), cy)
            )
        }
    }
}

/**
 * Small Bharatanatyam-styled calendar badge highlighting weekly class schedule days
 * without leaving the Phase 1 palette.
 */
@Composable
fun NrityaScheduleCalendarBadge(
    modifier: Modifier = Modifier,
    size: Dp = 50.dp
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val isLight = scheme.background.luminance() > 0.5f
    val bronze = heritageBronzeTone()

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(scheme.primaryContainer)
            .border(1.1.dp, extended.goldAccent.copy(alpha = if (isLight) 0.75f else 0.55f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.56f)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = 1.5.dp.toPx()

            // Twin binding rings
            drawLine(
                color = bronze,
                start = Offset(w * 0.30f, h * 0.04f),
                end = Offset(w * 0.30f, h * 0.22f),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = bronze,
                start = Offset(w * 0.70f, h * 0.04f),
                end = Offset(w * 0.70f, h * 0.22f),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Calendar card body
            val bodyTop = h * 0.14f
            drawPath(
                path = Path().apply {
                    addRoundRect(
                        RoundRect(
                            rect = Rect(w * 0.06f, bodyTop, w * 0.94f, h * 0.94f),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    )
                },
                color = scheme.surface
            )

            // Header band in Deep Plum
            drawPath(
                path = Path().apply {
                    addRoundRect(
                        RoundRect(
                            rect = Rect(w * 0.06f, bodyTop, w * 0.94f, h * 0.38f),
                            topLeft = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                            topRight = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    )
                },
                color = scheme.primary
            )

            // Outline around calendar frame
            drawPath(
                path = Path().apply {
                    addRoundRect(
                        RoundRect(
                            rect = Rect(w * 0.06f, bodyTop, w * 0.94f, h * 0.94f),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    )
                },
                color = scheme.primary,
                style = Stroke(width = stroke)
            )

            // Session grid dots inside calendar body (gold marks class days)
            val cols = listOf(0.28f, 0.50f, 0.72f)
            val rows = listOf(0.54f, 0.74f)
            rows.forEachIndexed { rIdx, yFrac ->
                cols.forEachIndexed { cIdx, xFrac ->
                    val isHighlighted = (rIdx == 0 && cIdx != 1) || (rIdx == 1 && cIdx == 1)
                    drawCircle(
                        color = if (isHighlighted) extended.goldAccent else scheme.onSurfaceVariant.copy(alpha = 0.45f),
                        radius = if (isHighlighted) 1.8.dp.toPx() else 1.25.dp.toPx(),
                        center = Offset(w * xFrac, h * yFrac)
                    )
                }
            }
        }
    }
}

/**
 * Classical South Indian Arangam (dance stage / theatre) motif depicting a scalloped
 * proscenium arch, draped curtains, polished stage floor, and twin brass kuthuvilakku lamps.
 */
@Composable
fun NrityaStageTheatreBadge(
    modifier: Modifier = Modifier,
    size: Dp = 54.dp
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val isLight = scheme.background.luminance() > 0.5f
    val bronze = heritageBronzeTone()

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(extended.goldContainer.copy(alpha = if (isLight) 0.92f else 0.78f))
            .border(1.1.dp, extended.goldAccent.copy(alpha = 0.75f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.76f)) {
            val w = this.size.width
            val h = this.size.height

            // Soft stage backdrop glow
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.14f, h * 0.80f)
                    lineTo(w * 0.14f, h * 0.30f)
                    quadraticTo(w * 0.50f, h * 0.08f, w * 0.86f, h * 0.30f)
                    lineTo(w * 0.86f, h * 0.80f)
                    close()
                },
                color = scheme.surface
            )

            // Warm center spotlight glow on stage backdrop
            drawCircle(
                color = extended.goldAccent.copy(alpha = 0.22f),
                radius = w * 0.24f,
                center = Offset(w * 0.50f, h * 0.54f)
            )

            // Draped side theatre curtains in Deep Plum
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.12f, h * 0.28f)
                    lineTo(w * 0.34f, h * 0.20f)
                    quadraticTo(w * 0.26f, h * 0.52f, w * 0.16f, h * 0.78f)
                    lineTo(w * 0.12f, h * 0.78f)
                    close()
                },
                color = scheme.primary
            )
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.88f, h * 0.28f)
                    lineTo(w * 0.66f, h * 0.20f)
                    quadraticTo(w * 0.74f, h * 0.52f, w * 0.84f, h * 0.78f)
                    lineTo(w * 0.88f, h * 0.78f)
                    close()
                },
                color = scheme.primary
            )

            // Top proscenium arch pelmet & gold border
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.10f, h * 0.32f)
                    quadraticTo(w * 0.50f, h * 0.06f, w * 0.90f, h * 0.32f)
                    lineTo(w * 0.84f, h * 0.22f)
                    quadraticTo(w * 0.50f, h * 0.02f, w * 0.16f, h * 0.22f)
                    close()
                },
                color = scheme.primary
            )
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.10f, h * 0.32f)
                    quadraticTo(w * 0.50f, h * 0.06f, w * 0.90f, h * 0.32f)
                },
                color = extended.goldAccent,
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
            )

            // Wooden stage platform plank at bottom
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.06f, h * 0.88f)
                    lineTo(w * 0.14f, h * 0.78f)
                    lineTo(w * 0.86f, h * 0.78f)
                    lineTo(w * 0.94f, h * 0.88f)
                    close()
                },
                color = bronze
            )
            drawLine(
                color = extended.goldAccent,
                start = Offset(w * 0.14f, h * 0.78f),
                end = Offset(w * 0.86f, h * 0.78f),
                strokeWidth = 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Twin miniature brass kuthuvilakku lamps at stage wings
            for (lampX in listOf(0.28f, 0.72f)) {
                drawLine(
                    color = bronze,
                    start = Offset(w * lampX, h * 0.64f),
                    end = Offset(w * lampX, h * 0.77f),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = extended.goldAccent,
                    radius = 1.4.dp.toPx(),
                    center = Offset(w * lampX, h * 0.61f)
                )
            }
        }
    }
}

/**
 * Classical Nattuvangam (twin antique-bronze Bharatanatyam tala cymbals joined by a braided
 * plum-and-gold silk cord) celebrating rhythm, sadhana cadence, and progress mastery.
 */
@Composable
fun NrityaNattuvangamBadge(
    modifier: Modifier = Modifier,
    size: Dp = 54.dp
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val isLight = scheme.background.luminance() > 0.5f
    val bronze = heritageBronzeTone()
    val bronzeDark = if (isLight) {
        lerp(extended.goldAccent, scheme.onBackground, 0.42f)
    } else {
        lerp(extended.goldAccent, scheme.onSurface, 0.25f)
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(extended.goldContainer.copy(alpha = if (isLight) 0.92f else 0.78f))
            .border(1.1.dp, extended.goldAccent.copy(alpha = 0.75f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.78f)) {
            val w = this.size.width
            val h = this.size.height

            // Graceful braided plum silk cord & gold tassel connecting both cymbals
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.34f, h * 0.30f)
                    quadraticTo(w * 0.50f, h * 0.12f, w * 0.66f, h * 0.30f)
                },
                color = scheme.primary,
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
            )
            drawLine(
                color = scheme.primary,
                start = Offset(w * 0.50f, h * 0.22f),
                end = Offset(w * 0.50f, h * 0.80f),
                strokeWidth = 1.4.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = extended.goldAccent,
                radius = 2.0.dp.toPx(),
                center = Offset(w * 0.50f, h * 0.83f)
            )

            // Left antique-bronze Nattuvangam cymbal (tilted)
            rotate(degrees = -20f, pivot = Offset(w * 0.33f, h * 0.52f)) {
                drawOval(
                    color = bronze,
                    topLeft = Offset(w * 0.12f, h * 0.34f),
                    size = Size(w * 0.42f, h * 0.36f)
                )
                drawOval(
                    color = bronzeDark,
                    topLeft = Offset(w * 0.12f, h * 0.34f),
                    size = Size(w * 0.42f, h * 0.36f),
                    style = Stroke(width = 1.3.dp.toPx())
                )
                drawCircle(
                    color = extended.goldAccent,
                    radius = 3.2.dp.toPx(),
                    center = Offset(w * 0.33f, h * 0.52f)
                )
                drawCircle(
                    color = bronzeDark,
                    radius = 1.4.dp.toPx(),
                    center = Offset(w * 0.33f, h * 0.52f)
                )
            }

            // Right antique-bronze Nattuvangam cymbal (angled opposite)
            rotate(degrees = 20f, pivot = Offset(w * 0.67f, h * 0.52f)) {
                drawOval(
                    color = bronze,
                    topLeft = Offset(w * 0.46f, h * 0.34f),
                    size = Size(w * 0.42f, h * 0.36f)
                )
                drawOval(
                    color = bronzeDark,
                    topLeft = Offset(w * 0.46f, h * 0.34f),
                    size = Size(w * 0.42f, h * 0.36f),
                    style = Stroke(width = 1.3.dp.toPx())
                )
                drawCircle(
                    color = extended.goldAccent,
                    radius = 3.2.dp.toPx(),
                    center = Offset(w * 0.67f, h * 0.52f)
                )
                drawCircle(
                    color = bronzeDark,
                    radius = 1.4.dp.toPx(),
                    center = Offset(w * 0.67f, h * 0.52f)
                )
            }
        }
    }
}

/**
 * Stylized Bharatanatyam-themed ascending progress graph emblem with rounded plum/bronze bars,
 * curved antique-gold trend arc, milestone dots, and spark tip matching the dashboard badge style.
 */
@Composable
fun NrityaProgressGraphBadge(
    modifier: Modifier = Modifier,
    size: Dp = 54.dp
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NrityaTheme.colors
    val isLight = scheme.background.luminance() > 0.5f
    val bronze = heritageBronzeTone()

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(extended.goldContainer.copy(alpha = if (isLight) 0.92f else 0.78f))
            .border(1.1.dp, extended.goldAccent.copy(alpha = 0.75f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.62f)) {
            val w = this.size.width
            val h = this.size.height

            // Subtle horizontal guide lines
            for (yFrac in listOf(0.42f, 0.62f)) {
                drawLine(
                    color = extended.cardBorder.copy(alpha = 0.75f),
                    start = Offset(w * 0.14f, h * yFrac),
                    end = Offset(w * 0.90f, h * yFrac),
                    strokeWidth = 0.9.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Rounded ascending bars in plum and bronze-gold
            val bars = listOf(
                Triple(0.20f, 0.64f, scheme.primary.copy(alpha = 0.70f)),
                Triple(0.39f, 0.52f, scheme.primary.copy(alpha = 0.85f)),
                Triple(0.58f, 0.40f, bronze),
                Triple(0.77f, 0.28f, scheme.primary)
            )
            val barWidth = w * 0.11f
            val bottomY = h * 0.84f
            bars.forEach { (xFrac, topFrac, barColor) ->
                val left = w * xFrac - barWidth / 2f
                val top = h * topFrac
                drawPath(
                    path = Path().apply {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(left, top, left + barWidth, bottomY),
                                topLeft = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                                topRight = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                            )
                        )
                    },
                    color = barColor
                )
            }

            // Clean L-shaped graph axes
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.10f, h * 0.16f)
                    lineTo(w * 0.10f, h * 0.86f)
                    lineTo(w * 0.92f, h * 0.86f)
                },
                color = scheme.onPrimaryContainer.copy(alpha = 0.85f),
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Smooth rising antique-gold growth curve above bars
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.18f, h * 0.56f)
                    quadraticTo(w * 0.48f, h * 0.42f, w * 0.78f, h * 0.16f)
                },
                color = extended.goldAccent,
                style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round)
            )

            // Arrow / spark tip & milestone nodes
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.68f, h * 0.15f)
                    lineTo(w * 0.80f, h * 0.15f)
                    lineTo(w * 0.79f, h * 0.27f)
                },
                color = extended.goldAccent,
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            for (pt in listOf(Offset(w * 0.20f, h * 0.55f), Offset(w * 0.49f, h * 0.40f))) {
                drawCircle(color = scheme.surface, radius = 2.0.dp.toPx(), center = pt)
                drawCircle(color = extended.goldAccent, radius = 1.3.dp.toPx(), center = pt)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NrityaHeritageArtLightPreview() {
    NritahubTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(NrityaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(NrityaSpacing.md)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(NrityaSpacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NrityaBronzeNatarajaEmblem()
                NrityaDancerSilhouette()
                NrityaMudraBadge()
                NrityaSalangaiBadge()
                NrityaCarvedPillarRule()
                NrityaScheduleCalendarBadge()
                NrityaStageTheatreBadge()
                NrityaNattuvangamBadge()
                NrityaProgressGraphBadge()
                NrityaTempleGopuramSilhouette(modifier = Modifier.size(48.dp))
            }
            NrityaTalaRhythmLine()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NrityaHeritageArtDarkPreview() {
    NritahubTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(NrityaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(NrityaSpacing.md)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(NrityaSpacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NrityaBronzeNatarajaEmblem()
                NrityaDancerSilhouette()
                NrityaMudraBadge()
                NrityaSalangaiBadge()
                NrityaCarvedPillarRule()
            }
            NrityaTalaRhythmLine()
        }
    }
}
