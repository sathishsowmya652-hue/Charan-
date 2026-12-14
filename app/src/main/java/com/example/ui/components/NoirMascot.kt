package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalNoirVisualConfig
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAmberBright
import com.example.ui.theme.NoirCrimson
import com.example.ui.theme.NoirEmerald
import com.example.ui.theme.NoirInk
import com.example.ui.theme.NoirNight
import com.example.ui.theme.NoirPaperBorder
import com.example.ui.theme.NoirPaperCream
import com.example.ui.theme.SpecialEliteFontFamily
import kotlin.math.cos
import kotlin.math.sin

enum class MascotMood {
    GREETING,
    THINKING,
    HAPPY,
    WORRIED,
    SEARCHING
}

/**
 * Friendly flat-vector detective assistant ("Inspector Pip") wearing a deerstalker/trench coat
 * with reactive expressions and an optional noir case-note speech bubble.
 */
@Composable
fun NoirDetectiveMascot(
    mood: MascotMood,
    modifier: Modifier = Modifier,
    size: Dp = 74.dp,
    speechTitle: String? = null,
    speechBody: String? = null
) {
    val visual = LocalNoirVisualConfig.current
    val bobOffset = if (visual.allowAnimations) {
        val inf = rememberInfiniteTransition(label = "mascot_bob")
        val y by inf.animateFloat(
            initialValue = -2.5f,
            targetValue = 2.5f,
            animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
            label = "bob_y"
        )
        y
    } else 0f

    val searchOrbit = if (mood == MascotMood.SEARCHING && visual.allowAnimations) {
        val inf = rememberInfiniteTransition(label = "mascot_search")
        val ang by inf.animateFloat(
            initialValue = 0f,
            targetValue = 6.283f,
            animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing)),
            label = "orbit"
        )
        ang
    } else 0f

    val moodAccent = when (mood) {
        MascotMood.HAPPY -> NoirEmerald
        MascotMood.WORRIED -> NoirCrimson
        MascotMood.SEARCHING -> NoirAmberBright
        MascotMood.THINKING, MascotMood.GREETING -> NoirAmber
    }

    val mascotCanvas: @Composable () -> Unit = {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .graphicsLayer { translationY = bobOffset }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height

                // Warm lamp backdrop halo
                drawCircle(
                    color = NoirPaperCream.copy(alpha = 0.92f),
                    radius = w * 0.43f,
                    center = Offset(w * 0.50f, h * 0.52f)
                )
                drawCircle(
                    color = moodAccent,
                    radius = w * 0.43f,
                    center = Offset(w * 0.50f, h * 0.52f),
                    style = Stroke(width = w * 0.035f)
                )

                // Trench coat shoulders & high collar
                val coatPath = Path().apply {
                    moveTo(w * 0.16f, h * 0.92f)
                    quadraticBezierTo(w * 0.22f, h * 0.64f, w * 0.50f, h * 0.64f)
                    quadraticBezierTo(w * 0.78f, h * 0.64f, w * 0.84f, h * 0.92f)
                    close()
                }
                drawPath(coatPath, color = Color(0xFF202430))
                // Coat lapels
                drawLine(
                    color = NoirAmber,
                    start = Offset(w * 0.36f, h * 0.67f),
                    end = Offset(w * 0.50f, h * 0.84f),
                    strokeWidth = w * 0.028f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = NoirAmber,
                    start = Offset(w * 0.64f, h * 0.67f),
                    end = Offset(w * 0.50f, h * 0.84f),
                    strokeWidth = w * 0.028f,
                    cap = StrokeCap.Round
                )

                // Face circle
                drawCircle(
                    color = Color(0xFFF3DEC0),
                    radius = w * 0.19f,
                    center = Offset(w * 0.50f, h * 0.47f)
                )
                drawCircle(
                    color = NoirNight,
                    radius = w * 0.19f,
                    center = Offset(w * 0.50f, h * 0.47f),
                    style = Stroke(width = w * 0.022f)
                )

                // Deerstalker / Detective hat
                val hatPath = Path().apply {
                    moveTo(w * 0.28f, h * 0.36f)
                    quadraticBezierTo(w * 0.50f, h * 0.14f, w * 0.72f, h * 0.36f)
                    close()
                }
                drawPath(hatPath, color = Color(0xFF14171F))
                // Hat brim
                drawRoundRect(
                    color = Color(0xFF14171F),
                    topLeft = Offset(w * 0.22f, h * 0.33f),
                    size = Size(w * 0.56f, h * 0.065f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                )
                // Gold hat band
                drawLine(
                    color = NoirAmber,
                    start = Offset(w * 0.29f, h * 0.33f),
                    end = Offset(w * 0.71f, h * 0.33f),
                    strokeWidth = w * 0.026f
                )

                // Expressive eyes & mouth
                val leftEye = Offset(w * 0.43f, h * 0.46f)
                val rightEye = Offset(w * 0.57f, h * 0.46f)
                when (mood) {
                    MascotMood.HAPPY -> {
                        // Joyful curved eyes
                        drawArc(
                            color = NoirInk,
                            startAngle = 190f,
                            sweepAngle = 160f,
                            useCenter = false,
                            topLeft = Offset(leftEye.x - w * 0.04f, leftEye.y - w * 0.03f),
                            size = Size(w * 0.08f, w * 0.06f),
                            style = Stroke(width = w * 0.024f, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = NoirInk,
                            startAngle = 190f,
                            sweepAngle = 160f,
                            useCenter = false,
                            topLeft = Offset(rightEye.x - w * 0.04f, rightEye.y - w * 0.03f),
                            size = Size(w * 0.08f, w * 0.06f),
                            style = Stroke(width = w * 0.024f, cap = StrokeCap.Round)
                        )
                        // Big smile
                        drawArc(
                            color = NoirInk,
                            startAngle = 15f,
                            sweepAngle = 150f,
                            useCenter = false,
                            topLeft = Offset(w * 0.42f, h * 0.50f),
                            size = Size(w * 0.16f, w * 0.09f),
                            style = Stroke(width = w * 0.026f, cap = StrokeCap.Round)
                        )
                    }
                    MascotMood.WORRIED -> {
                        drawCircle(color = NoirInk, radius = w * 0.026f, center = leftEye)
                        drawCircle(color = NoirInk, radius = w * 0.026f, center = rightEye)
                        // Worried angled brows
                        drawLine(
                            color = NoirInk,
                            start = Offset(w * 0.38f, h * 0.42f),
                            end = Offset(w * 0.46f, h * 0.40f),
                            strokeWidth = w * 0.02f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = NoirInk,
                            start = Offset(w * 0.54f, h * 0.40f),
                            end = Offset(w * 0.62f, h * 0.42f),
                            strokeWidth = w * 0.02f,
                            cap = StrokeCap.Round
                        )
                        // Frown
                        drawArc(
                            color = NoirCrimson,
                            startAngle = 200f,
                            sweepAngle = 140f,
                            useCenter = false,
                            topLeft = Offset(w * 0.43f, h * 0.53f),
                            size = Size(w * 0.14f, w * 0.08f),
                            style = Stroke(width = w * 0.024f, cap = StrokeCap.Round)
                        )
                    }
                    MascotMood.THINKING, MascotMood.SEARCHING -> {
                        drawCircle(color = NoirInk, radius = w * 0.025f, center = leftEye)
                        drawCircle(color = NoirInk, radius = w * 0.025f, center = rightEye)
                        // Thoughtful crooked line mouth
                        drawLine(
                            color = NoirInk,
                            start = Offset(w * 0.45f, h * 0.55f),
                            end = Offset(w * 0.56f, h * 0.54f),
                            strokeWidth = w * 0.024f,
                            cap = StrokeCap.Round
                        )
                    }
                    MascotMood.GREETING -> {
                        drawCircle(color = NoirInk, radius = w * 0.025f, center = leftEye)
                        drawCircle(color = NoirInk, radius = w * 0.025f, center = rightEye)
                        drawArc(
                            color = NoirInk,
                            startAngle = 20f,
                            sweepAngle = 140f,
                            useCenter = false,
                            topLeft = Offset(w * 0.43f, h * 0.51f),
                            size = Size(w * 0.14f, w * 0.07f),
                            style = Stroke(width = w * 0.024f, cap = StrokeCap.Round)
                        )
                    }
                }

                // Orbiting gold magnifying glass for SEARCHING / THINKING
                if (mood == MascotMood.SEARCHING || mood == MascotMood.THINKING) {
                    val mx = if (mood == MascotMood.SEARCHING) {
                        w * 0.72f + cos(searchOrbit) * (w * 0.07f)
                    } else w * 0.74f
                    val my = if (mood == MascotMood.SEARCHING) {
                        h * 0.58f + sin(searchOrbit) * (h * 0.06f)
                    } else h * 0.62f
                    drawCircle(
                        color = NoirAmberBright.copy(alpha = 0.25f),
                        radius = w * 0.10f,
                        center = Offset(mx, my)
                    )
                    drawCircle(
                        color = NoirAmber,
                        radius = w * 0.10f,
                        center = Offset(mx, my),
                        style = Stroke(width = w * 0.03f)
                    )
                    drawLine(
                        color = NoirAmberDark(NoirAmber),
                        start = Offset(mx + w * 0.07f, my + w * 0.07f),
                        end = Offset(mx + w * 0.15f, my + w * 0.15f),
                        strokeWidth = w * 0.036f,
                        cap = StrokeCap.Round
                    )
                }
            }

            if (mood == MascotMood.SEARCHING) {
                Text(
                    text = "?",
                    fontFamily = SpecialEliteFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = NoirCrimson,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 2.dp, end = 2.dp)
                )
            }
        }
    }

    if (speechBody == null && speechTitle == null) {
        Box(modifier = modifier) { mascotCanvas() }
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = modifier.fillMaxWidth()
        ) {
            mascotCanvas()
            Surface(
                color = NoirPaperCream,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.2.dp, NoirPaperBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                    if (!speechTitle.isNullOrBlank()) {
                        Text(
                            text = speechTitle,
                            fontFamily = SpecialEliteFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NoirCrimson
                        )
                    }
                    if (!speechBody.isNullOrBlank()) {
                        Text(
                            text = speechBody,
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 13.sp,
                            lineHeight = 17.sp,
                            color = NoirInk
                        )
                    }
                }
            }
        }
    }
}

private fun NoirAmberDark(amber: Color): Color = Color(
    red = (amber.red * 0.72f).coerceIn(0f, 1f),
    green = (amber.green * 0.65f).coerceIn(0f, 1f),
    blue = (amber.blue * 0.55f).coerceIn(0f, 1f),
    alpha = 1f
)
