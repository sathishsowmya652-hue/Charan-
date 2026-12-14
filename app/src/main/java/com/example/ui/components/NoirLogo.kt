package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalNoirVisualConfig
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirCrimson
import com.example.ui.theme.NoirPaperCream
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SpecialEliteFontFamily

private val SherlockBlack = Color(0xFF070709)
private val SherlockCream = NoirPaperCream // #E8DCC0
private val SherlockGold = NoirAmber       // #D4A64A
private val SherlockRed = NoirCrimson      // #B3202A

/**
 * Pure vector, flat high-contrast Sherlock-style detective emblem facing right.
 * Strictly uses solid black, cream (#E8DCC0), gold (#D4A64A), and blood red (#B3202A)
 * with zero gradients and zero heavy shadows.
 */
@Composable
fun SherlockDetectiveEmblem(
    modifier: Modifier = Modifier,
    sizeDp: Dp = 128.dp,
    simplified: Boolean = false,
    contentDescription: String? = "Case Cracker Sherlock Detective Logo"
) {
    Canvas(
        modifier = modifier
            .size(sizeDp)
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                }
            )
    ) {
        drawSherlockEmblemVector(simplified = simplified)
    }
}

private fun DrawScope.drawSherlockEmblemVector(simplified: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.50f
    val cy = h * 0.50f
    val badgeR = minOf(w, h) * 0.46f

    // 1. Large pale cream moon/lamp circle behind detective
    drawCircle(
        color = SherlockCream,
        radius = badgeR * 0.94f,
        center = Offset(cx, cy)
    )

    val moonClip = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                left = cx - badgeR * 0.94f,
                top = cy - badgeR * 0.94f,
                right = cx + badgeR * 0.94f,
                bottom = cy + badgeR * 0.94f
            )
        )
    }

    clipPath(moonClip) {
        // 2. Faint fingerprint pattern inside the upper-left cream moon
        if (!simplified) {
            val fpStroke = Stroke(width = w * 0.011f, cap = StrokeCap.Round)
            val fpColor = SherlockBlack.copy(alpha = 0.14f)
            val fpCx = w * 0.36f
            val fpCy = h * 0.30f
            listOf(0.36f, 0.27f, 0.19f, 0.11f).forEachIndexed { idx, frac ->
                val rw = w * frac
                val rh = h * frac * 1.12f
                drawArc(
                    color = fpColor,
                    startAngle = 155f + idx * 12f,
                    sweepAngle = 215f,
                    useCenter = false,
                    topLeft = Offset(fpCx - rw / 2f, fpCy - rh / 2f),
                    size = Size(rw, rh),
                    style = fpStroke
                )
            }
        }

        // 3. Solid black silhouette facing RIGHT: long coat with high collar + face profile + deerstalker hat
        val silhouette = Path().apply {
            // Bottom coat base
            moveTo(w * 0.08f, h * 0.98f)
            lineTo(w * 0.12f, h * 0.72f)
            // Back of upturned high trench coat collar
            lineTo(w * 0.21f, h * 0.51f)
            lineTo(w * 0.25f, h * 0.48f)
            // Back of head / neck
            lineTo(w * 0.25f, h * 0.43f)
            // Back visor of deerstalker hat
            lineTo(w * 0.14f, h * 0.41f)
            lineTo(w * 0.22f, h * 0.35f)
            // Crown of deerstalker hat with earflap peak
            cubicTo(
                w * 0.22f, h * 0.18f,
                w * 0.46f, h * 0.15f,
                w * 0.56f, h * 0.29f
            )
            // Front visor of deerstalker hat pointing right
            lineTo(w * 0.67f, h * 0.34f)
            lineTo(w * 0.55f, h * 0.38f)
            // Forehead & brow facing right
            lineTo(w * 0.56f, h * 0.42f)
            // Distinct Sherlock nose bridge & sharp nose tip
            lineTo(w * 0.62f, h * 0.47f)
            lineTo(w * 0.56f, h * 0.49f)
            // Upper lip -> philtrum -> mouth -> chin
            lineTo(w * 0.57f, h * 0.51f)
            lineTo(w * 0.55f, h * 0.54f)
            lineTo(w * 0.56f, h * 0.57f)
            // Jaw & front throat down into high coat collar
            lineTo(w * 0.48f, h * 0.59f)
            lineTo(w * 0.51f, h * 0.53f) // upturned front collar peak
            lineTo(w * 0.53f, h * 0.64f)
            // Extended coat sleeve/arm reaching toward magnifying glass
            lineTo(w * 0.67f, h * 0.66f)
            lineTo(w * 0.72f, h * 0.72f)
            lineTo(w * 0.63f, h * 0.77f)
            lineTo(w * 0.52f, h * 0.76f)
            // Lower coat front
            lineTo(w * 0.57f, h * 0.98f)
            close()
        }
        drawPath(path = silhouette, color = SherlockBlack)

        // Subtle earflap bow / seam on deerstalker in cream
        drawLine(
            color = SherlockCream.copy(alpha = 0.55f),
            start = Offset(w * 0.34f, h * 0.24f),
            end = Offset(w * 0.40f, h * 0.36f),
            strokeWidth = w * 0.012f,
            cap = StrokeCap.Round
        )

        if (!simplified) {
            // 4. Curved Sherlock pipe held in mouth (solid black)
            val pipePath = Path().apply {
                moveTo(w * 0.55f, h * 0.535f)
                cubicTo(
                    w * 0.62f, h * 0.55f,
                    w * 0.64f, h * 0.61f,
                    w * 0.68f, h * 0.60f
                )
                lineTo(w * 0.715f, h * 0.535f)
                lineTo(w * 0.675f, h * 0.530f)
                lineTo(w * 0.655f, h * 0.575f)
                cubicTo(
                    w * 0.63f, h * 0.585f,
                    w * 0.60f, h * 0.54f,
                    w * 0.55f, h * 0.525f
                )
                close()
            }
            drawPath(path = pipePath, color = SherlockBlack)

            // 5. Thin curl of blood-red pipe smoke rising from the bowl
            val smoke = Path().apply {
                moveTo(w * 0.695f, h * 0.515f)
                cubicTo(
                    w * 0.67f, h * 0.45f,
                    w * 0.74f, h * 0.41f,
                    w * 0.71f, h * 0.34f
                )
                cubicTo(
                    w * 0.69f, h * 0.29f,
                    w * 0.75f, h * 0.25f,
                    w * 0.73f, h * 0.20f
                )
            }
            drawPath(
                path = smoke,
                color = SherlockRed,
                style = Stroke(width = w * 0.018f, cap = StrokeCap.Round)
            )
        }

        // 6. Large Magnifying Glass held in hand on the right
        val lensCenter = Offset(w * 0.74f, h * 0.54f)
        val lensRadius = w * 0.135f
        // Handle from hand down-left/down-right
        drawLine(
            color = SherlockBlack,
            start = Offset(lensCenter.x - lensRadius * 0.52f, lensCenter.y + lensRadius * 0.78f),
            end = Offset(w * 0.62f, h * 0.80f),
            strokeWidth = w * 0.044f,
            cap = StrokeCap.Round
        )
        // Cream/clean inner lens fill
        drawCircle(
            color = SherlockCream,
            radius = lensRadius,
            center = lensCenter
        )
        // Gold ring
        drawCircle(
            color = SherlockGold,
            radius = lensRadius,
            center = lensCenter,
            style = Stroke(width = w * 0.036f)
        )
        // Thin black outer rim accent for crisp edge against moon
        drawCircle(
            color = SherlockBlack,
            radius = lensRadius + w * 0.018f,
            center = lensCenter,
            style = Stroke(width = w * 0.010f)
        )
        // Crisp light reflection arc inside glass lens
        drawArc(
            color = Color(0xFFFFFDF7),
            startAngle = 205f,
            sweepAngle = 72f,
            useCenter = false,
            topLeft = Offset(lensCenter.x - lensRadius * 0.64f, lensCenter.y - lensRadius * 0.64f),
            size = Size(lensRadius * 1.28f, lensRadius * 1.28f),
            style = Stroke(width = w * 0.022f, cap = StrokeCap.Round)
        )
    }

    // 7. Thin gold circle badge frame around the whole emblem
    drawCircle(
        color = SherlockGold,
        radius = badgeR,
        center = Offset(cx, cy),
        style = Stroke(width = w * 0.028f)
    )
    drawCircle(
        color = SherlockBlack,
        radius = badgeR - w * 0.020f,
        center = Offset(cx, cy),
        style = Stroke(width = w * 0.008f)
    )
}

/**
 * Vertical Logo: Sherlock Emblem + "CASE CRACKER" (cream with thin gold outline, blood red "C") + "Solve. Accuse. Win."
 */
@Composable
fun SherlockCaseCrackerLogo(
    modifier: Modifier = Modifier,
    emblemSize: Dp = 132.dp,
    titleFontSize: TextUnit = 30.sp,
    fadeInSlowly: Boolean = false
) {
    val visual = LocalNoirVisualConfig.current
    val alphaAnim = remember { Animatable(if (fadeInSlowly && visual.allowAnimations) 0f else 1f) }
    LaunchedEffect(fadeInSlowly, visual.allowAnimations) {
        if (fadeInSlowly && visual.allowAnimations) {
            alphaAnim.snapTo(0f)
            alphaAnim.animateTo(1f, animationSpec = tween(durationMillis = 1200))
        } else {
            alphaAnim.snapTo(1f)
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.graphicsLayer { alpha = alphaAnim.value }
    ) {
        SherlockDetectiveEmblem(sizeDp = emblemSize)
        Spacer(Modifier.height(10.dp))
        OutlinedCaseCrackerTitle(fontSize = titleFontSize)
        Spacer(Modifier.height(3.dp))
        Text(
            text = "Solve. Accuse. Win.",
            fontFamily = SpecialEliteFontFamily,
            fontSize = (titleFontSize.value * 0.44f).sp,
            letterSpacing = 1.6.sp,
            color = SherlockGold,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Horizontal Logo (Emblem + Text side by side) for top bars and compact headers.
 */
@Composable
fun SherlockHorizontalLogo(
    modifier: Modifier = Modifier,
    emblemSize: Dp = 36.dp,
    titleFontSize: TextUnit = 16.sp,
    showTagline: Boolean = true
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
        modifier = modifier
    ) {
        SherlockDetectiveEmblem(
            sizeDp = emblemSize,
            simplified = emblemSize < 42.dp,
            contentDescription = "Case Cracker"
        )
        Spacer(Modifier.width(8.dp))
        Column {
            OutlinedCaseCrackerTitle(
                fontSize = titleFontSize,
                outlineStrokeWidth = 2.2f
            )
            if (showTagline) {
                Text(
                    text = "Solve. Accuse. Win.",
                    fontFamily = SpecialEliteFontFamily,
                    fontSize = 9.sp,
                    letterSpacing = 0.9.sp,
                    color = SherlockGold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun OutlinedCaseCrackerTitle(
    fontSize: TextUnit,
    outlineStrokeWidth: Float = 3.2f
) {
    val fillText = buildAnnotatedString {
        withStyle(SpanStyle(color = SherlockRed, fontWeight = FontWeight.Black)) {
            append("C")
        }
        withStyle(SpanStyle(color = SherlockCream, fontWeight = FontWeight.Black)) {
            append("ASE CRACKER")
        }
    }
    Box(contentAlignment = Alignment.Center) {
        // Thin gold outline pass
        Text(
            text = "CASE CRACKER",
            style = TextStyle(
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = fontSize,
                letterSpacing = 1.8.sp,
                color = SherlockGold,
                drawStyle = Stroke(
                    width = outlineStrokeWidth,
                    join = StrokeJoin.Round
                )
            ),
            maxLines = 1
        )
        // High-contrast cream & crimson-C fill pass
        Text(
            text = fillText,
            style = TextStyle(
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = fontSize,
                letterSpacing = 1.8.sp
            ),
            maxLines = 1
        )
    }
}
