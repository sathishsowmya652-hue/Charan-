package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.DetectiveAvatar
import com.example.ui.theme.LocalNoirVisualConfig
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAmberBright
import com.example.ui.theme.NoirAmberDark
import com.example.ui.theme.NoirCrimson
import com.example.ui.theme.NoirEmerald
import com.example.ui.theme.NoirInk
import com.example.ui.theme.NoirPaperCream

@Composable
fun NoirMagnifierIcon(
    modifier: Modifier = Modifier,
    tint: Color = NoirAmber,
    contentDescription: String? = null
) {
    Canvas(
        modifier = modifier
            .size(24.dp)
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
    ) {
        val w = size.width
        val h = size.height
        val lensCenter = Offset(w * 0.42f, h * 0.42f)
        val radius = w * 0.27f

        // Glass tint
        drawCircle(
            color = tint.copy(alpha = 0.16f),
            radius = radius,
            center = lensCenter
        )
        // Brass rim
        drawCircle(
            color = tint,
            radius = radius,
            center = lensCenter,
            style = Stroke(width = w * 0.11f)
        )
        // Lens reflection arc
        drawArc(
            color = Color.White.copy(alpha = 0.65f),
            startAngle = 205f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(lensCenter.x - radius * 0.65f, lensCenter.y - radius * 0.65f),
            size = Size(radius * 1.3f, radius * 1.3f),
            style = Stroke(width = w * 0.06f, cap = StrokeCap.Round)
        )
        // Handle
        drawLine(
            color = tint,
            start = Offset(lensCenter.x + radius * 0.72f, lensCenter.y + radius * 0.72f),
            end = Offset(w * 0.88f, h * 0.88f),
            strokeWidth = w * 0.14f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun NoirFingerprintIcon(
    modifier: Modifier = Modifier,
    tint: Color = NoirAmber,
    contentDescription: String? = null
) {
    Canvas(
        modifier = modifier
            .size(24.dp)
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
    ) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.075f, cap = StrokeCap.Round)
        val rings = listOf(0.84f, 0.64f, 0.44f, 0.24f)
        rings.forEachIndexed { idx, frac ->
            val rW = w * frac
            val rH = h * frac * 1.08f
            val startAngle = if (idx % 2 == 0) 150f else 195f
            val sweep = if (idx == 3) 260f else 225f
            drawArc(
                color = tint,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset((w - rW) / 2f, (h - rH) / 2f + h * 0.04f),
                size = Size(rW, rH),
                style = stroke
            )
        }
        drawLine(
            color = tint,
            start = Offset(w * 0.50f, h * 0.46f),
            end = Offset(w * 0.50f, h * 0.78f),
            strokeWidth = w * 0.075f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun NoirHandcuffsIcon(
    modifier: Modifier = Modifier,
    tint: Color = NoirAmber,
    contentDescription: String? = null
) {
    Canvas(
        modifier = modifier
            .size(24.dp)
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
    ) {
        val w = size.width
        val h = size.height
        val cuffStroke = Stroke(width = w * 0.11f, cap = StrokeCap.Round)
        // Left cuff
        drawCircle(
            color = tint,
            radius = w * 0.20f,
            center = Offset(w * 0.28f, h * 0.64f),
            style = cuffStroke
        )
        // Right cuff
        drawCircle(
            color = tint,
            radius = w * 0.20f,
            center = Offset(w * 0.72f, h * 0.64f),
            style = cuffStroke
        )
        // Chain bridge
        drawLine(
            color = tint,
            start = Offset(w * 0.34f, h * 0.43f),
            end = Offset(w * 0.50f, h * 0.26f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.66f, h * 0.43f),
            end = Offset(w * 0.50f, h * 0.26f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
        drawCircle(color = tint, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.25f))
    }
}

@Composable
fun NoirDetectiveBadgeIcon(
    modifier: Modifier = Modifier,
    tint: Color = NoirAmber,
    filled: Boolean = true,
    contentDescription: String? = null
) {
    Canvas(
        modifier = modifier
            .size(24.dp)
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
    ) {
        val w = size.width
        val h = size.height
        val shield = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            lineTo(w * 0.86f, h * 0.22f)
            lineTo(w * 0.80f, h * 0.66f)
            lineTo(w * 0.50f, h * 0.93f)
            lineTo(w * 0.20f, h * 0.66f)
            lineTo(w * 0.14f, h * 0.22f)
            close()
        }
        if (filled) {
            drawPath(shield, color = tint.copy(alpha = 0.28f))
        }
        drawPath(
            path = shield,
            color = tint,
            style = Stroke(width = w * 0.09f, join = StrokeJoin.Round)
        )
        // Inner badge star dot
        drawCircle(
            color = tint,
            radius = w * 0.12f,
            center = Offset(w * 0.50f, h * 0.48f)
        )
    }
}

@Composable
fun NoirKeyIcon(
    modifier: Modifier = Modifier,
    tint: Color = NoirAmber,
    contentDescription: String? = null
) {
    Canvas(
        modifier = modifier
            .size(24.dp)
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
    ) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.10f, cap = StrokeCap.Round)
        drawCircle(
            color = tint,
            radius = w * 0.18f,
            center = Offset(w * 0.30f, h * 0.50f),
            style = stroke
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.48f, h * 0.50f),
            end = Offset(w * 0.88f, h * 0.50f),
            strokeWidth = w * 0.10f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.72f, h * 0.50f),
            end = Offset(w * 0.72f, h * 0.68f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.86f, h * 0.50f),
            end = Offset(w * 0.86f, h * 0.72f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun NoirFootprintsIcon(
    modifier: Modifier = Modifier,
    tint: Color = NoirAmber,
    contentDescription: String? = null
) {
    Canvas(
        modifier = modifier
            .size(24.dp)
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
    ) {
        val w = size.width
        val h = size.height
        // Left print
        drawOval(
            color = tint,
            topLeft = Offset(w * 0.16f, h * 0.14f),
            size = Size(w * 0.24f, h * 0.36f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.19f, h * 0.54f),
            size = Size(w * 0.18f, h * 0.16f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Right print (offset down)
        drawOval(
            color = tint,
            topLeft = Offset(w * 0.58f, h * 0.34f),
            size = Size(w * 0.24f, h * 0.36f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.61f, h * 0.74f),
            size = Size(w * 0.18f, h * 0.16f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}

@Composable
fun NoirCoinIcon(
    modifier: Modifier = Modifier,
    sizeDp: Dp = 20.dp,
    contentDescription: String? = "Gold Coin"
) {
    Canvas(
        modifier = modifier
            .size(sizeDp)
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
    ) {
        val w = size.width
        val h = size.height
        val c = Offset(w / 2f, h / 2f)
        val r = w * 0.46f

        // Gold coin face with subtle bevel
        drawCircle(
            brush = Brush.linearGradient(listOf(NoirAmberBright, NoirAmber, NoirAmberDark)),
            radius = r,
            center = c
        )
        drawCircle(
            color = NoirAmberDark,
            radius = r,
            center = c,
            style = Stroke(width = w * 0.08f)
        )
        drawCircle(
            color = NoirAmberBright.copy(alpha = 0.7f),
            radius = r * 0.76f,
            center = c,
            style = Stroke(width = w * 0.05f)
        )
        // Embossed magnifier inside coin
        val mCenter = Offset(w * 0.44f, h * 0.44f)
        drawCircle(
            color = NoirAmberDark,
            radius = w * 0.15f,
            center = mCenter,
            style = Stroke(width = w * 0.07f)
        )
        drawLine(
            color = NoirAmberDark,
            start = Offset(mCenter.x + w * 0.10f, mCenter.y + w * 0.10f),
            end = Offset(w * 0.69f, h * 0.69f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun NoirDiamondIcon(
    modifier: Modifier = Modifier,
    sizeDp: Dp = 20.dp,
    contentDescription: String? = "Faceted Diamond"
) {
    Canvas(
        modifier = modifier
            .size(sizeDp)
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
    ) {
        val w = size.width
        val h = size.height
        val gem = Path().apply {
            moveTo(w * 0.25f, h * 0.16f)
            lineTo(w * 0.75f, h * 0.16f)
            lineTo(w * 0.94f, h * 0.42f)
            lineTo(w * 0.50f, h * 0.90f)
            lineTo(w * 0.06f, h * 0.42f)
            close()
        }
        drawPath(
            path = gem,
            brush = Brush.linearGradient(
                listOf(Color(0xFFB8F2FF), Color(0xFF4CC9F0), Color(0xFF208AAE))
            )
        )
        drawPath(
            path = gem,
            color = Color(0xFFCCF7FF),
            style = Stroke(width = w * 0.06f, join = StrokeJoin.Round)
        )
        // Internal facet lines
        drawLine(Color.White.copy(alpha = 0.65f), Offset(w * 0.06f, h * 0.42f), Offset(w * 0.94f, h * 0.42f), strokeWidth = w * 0.045f)
        drawLine(Color.White.copy(alpha = 0.55f), Offset(w * 0.36f, h * 0.16f), Offset(w * 0.50f, h * 0.90f), strokeWidth = w * 0.04f)
        drawLine(Color.White.copy(alpha = 0.55f), Offset(w * 0.64f, h * 0.16f), Offset(w * 0.50f, h * 0.90f), strokeWidth = w * 0.04f)
    }
}

@Composable
fun NoirPaperClipIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFFB5BAC6)
) {
    Canvas(modifier = modifier.size(22.dp, 36.dp)) {
        val w = size.width
        val h = size.height
        val clipPath = Path().apply {
            moveTo(w * 0.28f, h * 0.22f)
            lineTo(w * 0.28f, h * 0.80f)
            cubicTo(w * 0.28f, h * 0.95f, w * 0.74f, h * 0.95f, w * 0.74f, h * 0.80f)
            lineTo(w * 0.74f, h * 0.16f)
            cubicTo(w * 0.74f, h * 0.04f, w * 0.42f, h * 0.04f, w * 0.42f, h * 0.16f)
            lineTo(w * 0.42f, h * 0.72f)
        }
        drawPath(
            path = clipPath,
            color = tint,
            style = Stroke(width = w * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun DetectiveSilhouettePortrait(
    avatar: DetectiveAvatar,
    modifier: Modifier = Modifier,
    accentColor: Color = NoirAmber
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Dark trench coat shoulders
        val coat = Path().apply {
            moveTo(w * 0.12f, h * 0.98f)
            lineTo(w * 0.22f, h * 0.66f)
            lineTo(w * 0.39f, h * 0.58f)
            lineTo(w * 0.50f, h * 0.70f)
            lineTo(w * 0.61f, h * 0.58f)
            lineTo(w * 0.78f, h * 0.66f)
            lineTo(w * 0.88f, h * 0.98f)
            close()
        }
        drawPath(coat, color = Color(0xFF0A0C12))
        // Upturned trench collar highlights
        drawLine(accentColor.copy(alpha = 0.75f), Offset(w * 0.34f, h * 0.61f), Offset(w * 0.48f, h * 0.74f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
        drawLine(accentColor.copy(alpha = 0.75f), Offset(w * 0.66f, h * 0.61f), Offset(w * 0.52f, h * 0.74f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)

        // Head silhouette
        drawCircle(
            color = Color(0xFF0E1119),
            radius = w * 0.17f,
            center = Offset(w * 0.50f, h * 0.43f)
        )
        drawCircle(
            color = accentColor.copy(alpha = 0.35f),
            radius = w * 0.17f,
            center = Offset(w * 0.50f, h * 0.43f),
            style = Stroke(width = w * 0.025f)
        )

        // Glasses / Monocle / Cat ears / Fedora depending on avatar
        when (avatar) {
            DetectiveAvatar.FEDORA -> {
                // Classic fedora crown + brim
                val crown = Path().apply {
                    moveTo(w * 0.30f, h * 0.33f)
                    lineTo(w * 0.36f, h * 0.16f)
                    lineTo(w * 0.50f, h * 0.19f)
                    lineTo(w * 0.64f, h * 0.16f)
                    lineTo(w * 0.70f, h * 0.33f)
                    close()
                }
                drawPath(crown, color = Color(0xFF07080C))
                drawLine(accentColor, Offset(w * 0.31f, h * 0.30f), Offset(w * 0.69f, h * 0.30f), strokeWidth = w * 0.04f)
                drawLine(Color(0xFF07080C), Offset(w * 0.18f, h * 0.34f), Offset(w * 0.82f, h * 0.32f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                // Tint glasses
                drawRect(accentColor, Offset(w * 0.38f, h * 0.41f), Size(w * 0.10f, h * 0.055f))
                drawRect(accentColor, Offset(w * 0.52f, h * 0.41f), Size(w * 0.10f, h * 0.055f))
            }
            DetectiveAvatar.MAGNIFIER -> {
                // Detective cap + monocle
                drawArc(
                    color = Color(0xFF07080C),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.30f, h * 0.18f),
                    size = Size(w * 0.40f, h * 0.30f)
                )
                drawLine(accentColor, Offset(w * 0.24f, h * 0.33f), Offset(w * 0.78f, h * 0.33f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
                drawCircle(NoirAmberBright, radius = w * 0.075f, center = Offset(w * 0.58f, h * 0.43f), style = Stroke(width = w * 0.035f))
            }
            DetectiveAvatar.TRENCH -> {
                // Wide brim hat + dark glasses
                drawLine(Color(0xFF07080C), Offset(w * 0.20f, h * 0.32f), Offset(w * 0.80f, h * 0.32f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                drawRoundRect(Color(0xFF07080C), Offset(w * 0.33f, h * 0.17f), Size(w * 0.34f, h * 0.16f), CornerRadius(6f, 6f))
                drawCircle(accentColor, radius = w * 0.055f, center = Offset(w * 0.42f, h * 0.43f), style = Stroke(width = w * 0.03f))
                drawCircle(accentColor, radius = w * 0.055f, center = Offset(w * 0.58f, h * 0.43f), style = Stroke(width = w * 0.03f))
                drawLine(accentColor, Offset(w * 0.475f, h * 0.43f), Offset(w * 0.525f, h * 0.43f), strokeWidth = w * 0.025f)
            }
            DetectiveAvatar.NOIR_CAT -> {
                // Sleek feline detective ears + sharp amber eyes
                val leftEar = Path().apply {
                    moveTo(w * 0.32f, h * 0.36f)
                    lineTo(w * 0.30f, h * 0.16f)
                    lineTo(w * 0.46f, h * 0.28f)
                    close()
                }
                val rightEar = Path().apply {
                    moveTo(w * 0.68f, h * 0.36f)
                    lineTo(w * 0.70f, h * 0.16f)
                    lineTo(w * 0.54f, h * 0.28f)
                    close()
                }
                drawPath(leftEar, color = Color(0xFF07080C))
                drawPath(rightEar, color = Color(0xFF07080C))
                drawCircle(NoirAmberBright, radius = w * 0.04f, center = Offset(w * 0.42f, h * 0.43f))
                drawCircle(NoirAmberBright, radius = w * 0.04f, center = Offset(w * 0.58f, h * 0.43f))
            }
            DetectiveAvatar.BADGE -> {
                // Precinct peaked cap + shield emblem
                drawRoundRect(Color(0xFF07080C), Offset(w * 0.28f, h * 0.18f), Size(w * 0.44f, h * 0.16f), CornerRadius(8f, 8f))
                drawCircle(NoirAmberBright, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.25f))
                drawCircle(NoirAmberBright, radius = w * 0.045f, center = Offset(w * 0.70f, h * 0.74f))
            }
            DetectiveAvatar.LANTERN -> {
                // Hooded fedora + glowing lantern beacon
                drawLine(Color(0xFF07080C), Offset(w * 0.22f, h * 0.33f), Offset(w * 0.78f, h * 0.33f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
                drawRoundRect(Color(0xFF07080C), Offset(w * 0.34f, h * 0.16f), Size(w * 0.32f, h * 0.17f), CornerRadius(6f, 6f))
                drawCircle(
                    brush = Brush.radialGradient(listOf(NoirAmberBright, Color.Transparent)),
                    radius = w * 0.16f,
                    center = Offset(w * 0.76f, h * 0.72f)
                )
                drawCircle(NoirAmberBright, radius = w * 0.05f, center = Offset(w * 0.76f, h * 0.72f))
            }
        }
    }
}

@Composable
fun FingerprintLoadingSpinner(
    modifier: Modifier = Modifier,
    sizeDp: Dp = 88.dp
) {
    val visual = LocalNoirVisualConfig.current
    val scanY = if (visual.allowAnimations) {
        val inf = rememberInfiniteTransition(label = "fp_scan")
        val p by inf.animateFloat(
            initialValue = 0.15f,
            targetValue = 0.85f,
            animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
            label = "scan_line"
        )
        p
    } else 0.5f

    Box(contentAlignment = Alignment.Center, modifier = modifier.size(sizeDp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                color = NoirAmber.copy(alpha = 0.10f),
                radius = w * 0.48f,
                center = Offset(w / 2f, h / 2f)
            )
            drawCircle(
                color = NoirAmber.copy(alpha = 0.55f),
                radius = w * 0.48f,
                center = Offset(w / 2f, h / 2f),
                style = Stroke(width = 3f)
            )

            // Concentric biometric fingerprint ridges
            val stroke = Stroke(width = 3.5f, cap = StrokeCap.Round)
            listOf(0.72f, 0.56f, 0.40f, 0.25f).forEachIndexed { i, frac ->
                val rw = w * frac
                val rh = h * frac * 1.06f
                drawArc(
                    color = NoirAmber.copy(alpha = 0.75f - i * 0.08f),
                    startAngle = 140f + i * 18f,
                    sweepAngle = 250f,
                    useCenter = false,
                    topLeft = Offset((w - rw) / 2f, (h - rh) / 2f),
                    size = Size(rw, rh),
                    style = stroke
                )
            }
            // Active scan beam
            if (visual.allowAnimations) {
                val y = h * scanY
                drawLine(
                    color = NoirAmberBright,
                    start = Offset(w * 0.16f, y),
                    end = Offset(w * 0.84f, y),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
