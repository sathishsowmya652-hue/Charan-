package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.model.CasePack
import com.example.model.NoirBackdropTheme
import com.example.ui.theme.LocalNoirVisualConfig
import com.example.ui.theme.NoirAmber
import com.example.ui.theme.NoirAmberBright
import com.example.ui.theme.NoirCork
import com.example.ui.theme.NoirCrimson
import com.example.ui.theme.NoirEmerald
import com.example.ui.theme.NoirNight
import com.example.ui.theme.NoirPaperCream
import com.example.ui.theme.NoirSurface
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class RainDrop(val xFrac: Float, val yOffset: Float, val length: Float, val speed: Float)
private data class ConfettiPiece(
    val xFrac: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val wobblePhase: Float
)

/**
 * Static (non-animated) subtle film-grain & vignette overlay over screens.
 * Automatically disabled on Medium and Low Graphics Quality (flat colors only).
 */
@Composable
fun StaticFilmGrainVignetteOverlay(
    modifier: Modifier = Modifier
) {
    val visual = LocalNoirVisualConfig.current
    if (!visual.isDarkNoir || !visual.useTextures) return

    val grainPoints = remember {
        val rng = Random(1337)
        List(140) {
            Triple(rng.nextFloat(), rng.nextFloat(), if (it % 3 == 0) 0.045f else 0.025f)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        // Soft edge vignette
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, Color(0x6806070B)),
                center = Offset(w * 0.5f, h * 0.45f),
                radius = maxOf(w, h) * 0.78f
            )
        )
        // Static film grain specks (non-animated, ultra-lightweight)
        grainPoints.forEach { (xf, yf, alpha) ->
            drawCircle(
                color = NoirPaperCream.copy(alpha = alpha),
                radius = 1.4f,
                center = Offset(xf * w, yf * h)
            )
        }
    }
}

@Composable
fun HomeNoirBackdrop(
    backdropTheme: NoirBackdropTheme,
    modifier: Modifier = Modifier
) {
    val visual = LocalNoirVisualConfig.current
    if (!visual.isDarkNoir) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    if (visual.useTextures) {
                        Brush.verticalGradient(listOf(Color(0xFFEFE6CE), Color(0xFFE8DCC0), Color(0xFFDCCCAE)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFFE8DCC0), Color(0xFFE8DCC0)))
                    }
                )
        )
        return
    }

    // Medium/Low: clean flat colors without textures/particles
    if (!visual.useTextures) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(NoirNight)
        )
        return
    }

    val accent = when (backdropTheme) {
        NoirBackdropTheme.CITY_RAIN -> NoirAmber
        NoirBackdropTheme.NEON_FOG -> Color(0xFFE09A3E)
        NoirBackdropTheme.CRIMSON_PRECINCT -> NoirCrimson
    }
    val skyTop = when (backdropTheme) {
        NoirBackdropTheme.CITY_RAIN -> NoirNight
        NoirBackdropTheme.NEON_FOG -> Color(0xFF10131C)
        NoirBackdropTheme.CRIMSON_PRECINCT -> Color(0xFF150C10)
    }

    val rainCount = visual.homeRainCount.coerceAtMost(30)
    val rainDrops = remember {
        val rng = Random(42)
        List(30) {
            RainDrop(
                xFrac = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                length = 16f + rng.nextFloat() * 20f,
                speed = 0.75f + rng.nextFloat() * 0.7f
            )
        }
    }

    val animProgress = if (visual.allowParticles) {
        val infinite = rememberInfiniteTransition(label = "home_noir_bg")
        val rain by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)),
            label = "rain"
        )
        val fog by infinite.animateFloat(
            initialValue = -0.18f,
            targetValue = 1.18f,
            animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing), RepeatMode.Reverse),
            label = "fog"
        )
        val flicker by infinite.animateFloat(
            initialValue = 0.78f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
            label = "flicker"
        )
        Triple(rain, fog, flicker)
    } else {
        Triple(0.25f, 0.45f, 0.92f)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                listOf(skyTop, NoirSurface, NoirNight)
            )
        )

        // Soft moonlit desk-lamp style light pool in sky
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.13f), Color.Transparent),
                center = Offset(w * 0.78f, h * 0.17f),
                radius = w * 0.46f
            ),
            radius = w * 0.46f,
            center = Offset(w * 0.78f, h * 0.17f)
        )

        // City Skyline Silhouettes at night
        val baseY = h * 0.64f
        val towers = listOf(
            0.00f to 0.15f, 0.11f to 0.25f, 0.23f to 0.18f, 0.34f to 0.30f,
            0.47f to 0.21f, 0.59f to 0.33f, 0.72f to 0.22f, 0.85f to 0.27f
        )
        val buildingColor = Color(0xFF0A0B10)
        towers.forEachIndexed { idx, (xFrac, hFrac) ->
            val bx = xFrac * w
            val bw = w * 0.16f
            val bh = h * hFrac
            val topY = baseY - bh
            drawRect(
                color = buildingColor,
                topLeft = Offset(bx, topY),
                size = Size(bw, h - topY)
            )
            var wy = topY + 20f
            var row = 0
            while (wy < baseY - 24f) {
                if ((idx + row) % 3 == 0) {
                    drawRect(
                        color = accent.copy(alpha = 0.26f),
                        topLeft = Offset(bx + bw * 0.26f, wy),
                        size = Size(8f, 11f)
                    )
                }
                if ((idx * 2 + row) % 4 == 1) {
                    drawRect(
                        color = NoirPaperCream.copy(alpha = 0.14f),
                        topLeft = Offset(bx + bw * 0.62f, wy),
                        size = Size(8f, 11f)
                    )
                }
                wy += 34f
                row++
            }
        }

        // Slow-moving fog layer (Normal & High only)
        if (visual.allowHomeFog) {
            val fogX = animProgress.second * w
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF7B8FA8).copy(alpha = 0.11f), Color.Transparent),
                    center = Offset(fogX, h * 0.56f),
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = Offset(fogX, h * 0.56f)
            )
        }

        // Streetlamp post + warm light pool
        val lampX = w * 0.13f
        val lampTopY = h * 0.43f
        val flickerAlpha = animProgress.third
        drawLine(
            color = Color(0xFF171C28),
            start = Offset(lampX, h * 0.88f),
            end = Offset(lampX, lampTopY),
            strokeWidth = 7f
        )
        val conePath = Path().apply {
            moveTo(lampX + 12f, lampTopY + 8f)
            lineTo(lampX - w * 0.17f, h * 0.78f)
            lineTo(lampX + w * 0.28f, h * 0.78f)
            close()
        }
        drawPath(
            path = conePath,
            brush = Brush.verticalGradient(
                colors = listOf(accent.copy(alpha = 0.20f * flickerAlpha), accent.copy(alpha = 0.01f)),
                startY = lampTopY,
                endY = h * 0.78f
            )
        )
        drawCircle(
            color = NoirAmberBright.copy(alpha = 0.85f * flickerAlpha),
            radius = 8f,
            center = Offset(lampX + 12f, lampTopY + 6f)
        )

        // Foreground rain streaks (capped at 30 on High, 15 on Normal)
        if (rainCount > 0) {
            val rainT = animProgress.first
            for (i in 0 until rainCount) {
                val drop = rainDrops[i]
                val yNorm = (drop.yOffset + rainT * drop.speed) % 1f
                val x = drop.xFrac * w - yNorm * 28f
                val y = yNorm * h
                drawLine(
                    color = NoirPaperCream.copy(alpha = 0.17f),
                    start = Offset(x, y),
                    end = Offset(x - 5f, y + drop.length),
                    strokeWidth = 1.4f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun CaseIntroDeskBackdrop(
    pack: CasePack,
    modifier: Modifier = Modifier
) {
    val visual = LocalNoirVisualConfig.current
    if (!visual.useTextures) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(if (visual.isDarkNoir) NoirNight else NoirPaperCream)
        )
        return
    }

    val zoom = remember { Animatable(1f) }
    LaunchedEffect(pack, visual.allowAnimations, visual.vfxPaused) {
        zoom.snapTo(1f)
        if (visual.allowAnimations && !visual.vfxPaused) {
            zoom.animateTo(1.08f, animationSpec = tween(10000, easing = LinearEasing))
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = pack.backgroundRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoom.value
                    scaleY = zoom.value
                }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xCC0E0F14),
                            Color(0xB3151A26),
                            Color(0xF00E0F14)
                        )
                    )
                )
        )
        // Warm desk-lamp light pool over the case file
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NoirAmber.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.50f, size.height * 0.22f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.50f, size.height * 0.22f)
            )
            // Desk edge grain line near bottom
            drawRect(
                color = NoirCork.copy(alpha = 0.45f),
                topLeft = Offset(0f, size.height * 0.88f),
                size = Size(size.width, size.height * 0.12f)
            )
        }
    }
}

@Composable
fun ClueBoardBackdrop(
    modifier: Modifier = Modifier
) {
    val visual = LocalNoirVisualConfig.current
    if (!visual.isDarkNoir) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(NoirPaperCream)
        )
        return
    }
    if (!visual.useTextures) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(NoirSurface)
        )
        return
    }

    val spotlightPhase = if (visual.allowHighVfx) {
        val infinite = rememberInfiniteTransition(label = "clue_board_spotlight")
        val p by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(9500, easing = LinearEasing)),
            label = "phase"
        )
        p
    } else 0.7f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        // Corkboard / dark evidence wall gradient
        drawRect(
            brush = Brush.verticalGradient(
                listOf(NoirNight, Color(0xFF17161B), NoirSurface)
            )
        )

        // Subtle evidence board cork grid
        val step = 64f
        var x = 0f
        while (x < w) {
            drawLine(NoirPaperCream.copy(alpha = 0.03f), Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
            x += step
        }
        var y = 0f
        while (y < h) {
            drawLine(NoirPaperCream.copy(alpha = 0.03f), Offset(0f, y), Offset(w, y), strokeWidth = 1f)
            y += step
        }

        // Red detective string connecting board evidence pins
        val p1 = Offset(w * 0.16f, h * 0.14f)
        val p2 = Offset(w * 0.84f, h * 0.21f)
        val p3 = Offset(w * 0.25f, h * 0.44f)
        val p4 = Offset(w * 0.78f, h * 0.54f)
        listOf(p1 to p2, p2 to p3, p3 to p4, p1 to p3).forEach { (a, b) ->
            drawLine(NoirCrimson.copy(alpha = 0.28f), a, b, strokeWidth = 2.2f)
        }
        listOf(p1, p2, p3, p4).forEach { pin ->
            drawCircle(NoirCrimson.copy(alpha = 0.72f), radius = 5.5f, center = pin)
        }

        // Desk-lamp light pool
        val sx = w * (0.5f + 0.22f * cos(spotlightPhase))
        val sy = h * (0.32f + 0.10f * sin(spotlightPhase))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NoirAmber.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(sx, sy),
                radius = w * 0.54f
            ),
            radius = w * 0.54f,
            center = Offset(sx, sy)
        )
    }
}

@Composable
fun PawnShopCounterBackdrop(
    modifier: Modifier = Modifier
) {
    val visual = LocalNoirVisualConfig.current
    if (!visual.useTextures) {
        Box(modifier = modifier.fillMaxSize().background(if (visual.isDarkNoir) NoirNight else NoirPaperCream))
        return
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF14100E), NoirNight, NoirSurface)
            )
        )
        // Warm overhead pawn-shop lamp pool
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NoirAmber.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.14f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.5f, h * 0.14f)
        )
    }
}

@Composable
fun ResultCelebrationOverlay(
    solved: Boolean,
    modifier: Modifier = Modifier
) {
    val visual = LocalNoirVisualConfig.current
    val confettiCount = visual.confettiCount.coerceAtMost(40)
    if (!visual.allowImportantEffects) return

    if (solved && confettiCount > 0) {
        val pieces = remember {
            val rng = Random(99)
            val palette = listOf(NoirAmber, NoirAmberBright, NoirPaperCream, NoirEmerald)
            List(40) {
                ConfettiPiece(
                    xFrac = rng.nextFloat(),
                    speed = 0.55f + rng.nextFloat() * 0.85f,
                    size = 8f + rng.nextFloat() * 9f,
                    color = palette[it % palette.size],
                    wobblePhase = rng.nextFloat() * 6.28f
                )
            }
        }
        val infinite = rememberInfiniteTransition(label = "confetti")
        val progress by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
            label = "fall"
        )
        Canvas(modifier = modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Spotlight beam from top center
            if (visual.allowHighVfx) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NoirAmber.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.18f),
                        radius = w * 0.62f
                    ),
                    radius = w * 0.62f,
                    center = Offset(w * 0.5f, h * 0.18f)
                )
            }
            for (i in 0 until confettiCount) {
                val piece = pieces[i]
                val yNorm = (progress * piece.speed + piece.wobblePhase * 0.15f) % 1f
                val x = piece.xFrac * w + sin(yNorm * 10f + piece.wobblePhase) * 20f
                val y = yNorm * h
                rotate(degrees = yNorm * 360f, pivot = Offset(x, y)) {
                    drawRect(
                        color = piece.color.copy(alpha = 0.86f),
                        topLeft = Offset(x, y),
                        size = Size(piece.size, piece.size * 0.55f)
                    )
                }
            }
        }
    } else if (!solved) {
        val flash = remember { Animatable(0.36f) }
        LaunchedEffect(Unit) {
            flash.animateTo(0.06f, animationSpec = tween(850))
        }
        Canvas(modifier = modifier.fillMaxSize()) {
            drawRect(color = NoirCrimson.copy(alpha = flash.value))
        }
    }
}
