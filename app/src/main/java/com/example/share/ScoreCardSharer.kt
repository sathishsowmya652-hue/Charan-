package com.example.share

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.RegionMapper
import com.example.model.DetectiveAvatar
import com.example.model.DetectiveRank
import com.example.model.PlayerProfileState
import com.example.viewmodel.ShareCardKind
import com.example.viewmodel.ShareCardRequest
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

enum class ShareAspectRatio(val label: String, val width: Int, val height: Int) {
    PORTRAIT_9_16("9:16 Story", 1080, 1920),
    SQUARE_1_1("1:1 Post", 1080, 1080)
}

enum class ShareTargetPlatform(val label: String, val packageName: String?) {
    WHATSAPP("WhatsApp", "com.whatsapp"),
    INSTAGRAM("Instagram", "com.instagram.android"),
    TIKTOK("TikTok", "com.zhiliaoapp.musically"),
    FACEBOOK("Facebook", "com.facebook.katana"),
    MORE("More", null)
}

object ScoreCardSharer {

    fun formatTimeMmSs(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        return String.format(Locale.US, "%d:%02d", safe / 60, safe % 60)
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun shareCardToPlatform(
        context: Context,
        request: ShareCardRequest,
        player: PlayerProfileState,
        ratio: ShareAspectRatio,
        platform: ShareTargetPlatform
    ) {
        val bitmap = renderShareCardBitmap(context, request, player, ratio)
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, "case_cracker_${request.kind.name.lowercase()}_${ratio.name.lowercase()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val shareMessage = buildShareText(request, player)
        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, shareMessage)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val targetPkg = platform.packageName
        if (targetPkg != null) {
            val targeted = Intent(baseIntent).apply { setPackage(targetPkg) }
            val canHandle = targeted.resolveActivity(context.packageManager) != null
            if (canHandle) {
                context.startActivity(targeted)
                return
            }
        }
        context.startActivity(Intent.createChooser(baseIntent, "Share ${platform.label} Card"))
    }

    fun buildShareText(request: ShareCardRequest, player: PlayerProfileState): String {
        return when (request.kind) {
            ShareCardKind.CASE_RESULT -> {
                val timeStr = formatTimeMmSs(request.solveTimeSec)
                val verdict = if (request.solved) "CASE SOLVED in $timeStr" else "CASE FAILED"
                "${player.codename} (${player.fullRankTitle}) — ${request.title}: $verdict (${request.score} pts). Can you beat me? ${request.shareUrl}"
            }
            ShareCardKind.RANK_UP ->
                "${player.codename} just reached ${request.title} in Case Cracker! Can you solve cases faster? ${request.shareUrl}"
            ShareCardKind.ACHIEVEMENT ->
                "${player.codename} unlocked ${request.title} (${request.subtitle}) in Case Cracker! Can you beat me? ${request.shareUrl}"
        }
    }

    fun renderShareCardBitmap(
        context: Context,
        request: ShareCardRequest,
        player: PlayerProfileState,
        ratio: ShareAspectRatio
    ): Bitmap {
        val width = ratio.width
        val height = ratio.height
        val isStory = ratio == ShareAspectRatio.PORTRAIT_9_16

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val displayFace = ResourcesCompat.getFont(context, R.font.playfair_display) ?: Typeface.SERIF
        val bodyFace = ResourcesCompat.getFont(context, R.font.space_grotesk) ?: Typeface.SANS_SERIF
        val monoFace = ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE

        // Noir background gradient
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#06080D"),
                    Color.parseColor("#131A29"),
                    Color.parseColor("#080B11")
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle noir rain lines
        val rainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(26, 200, 215, 240)
            strokeWidth = 2f
        }
        for (i in 0..28) {
            val rx = (i * 47f) % width
            val ry = ((i * 173f) % height)
            canvas.drawLine(rx, ry, rx - 18f, ry + 72f, rainPaint)
        }

        // Accent color by card outcome
        val isSuccessTone = request.kind != ShareCardKind.CASE_RESULT || request.solved
        val accentHex = if (isSuccessTone) Color.parseColor("#F5B700") else Color.parseColor("#E63946")

        // Spotlight halo
        val glowCenterY = if (isStory) 560f else 330f
        val glowPaint = Paint().apply {
            color = if (isSuccessTone) Color.argb(46, 245, 183, 0) else Color.argb(42, 230, 57, 70)
        }
        canvas.drawCircle(width / 2f, glowCenterY, if (isStory) 420f else 310f, glowPaint)

        // Outer Noir Frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = accentHex
        }
        canvas.drawRoundRect(RectF(48f, 48f, width - 48f, height - 48f), 36f, 36f, framePaint)
        val innerFramePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.argb(110, 245, 183, 0)
        }
        canvas.drawRoundRect(RectF(66f, 66f, width - 66f, height - 66f), 26f, 26f, innerFramePaint)

        // Small Sherlock emblem in top-left corner of share card
        drawSherlockCornerEmblem(
            canvas = canvas,
            cx = 136f,
            cy = if (isStory) 144f else 124f,
            radius = 44f
        )

        // Top Header
        val headerY = if (isStory) 155f else 128f
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = monoFace
            color = Color.parseColor("#F5B700")
            textSize = 32f
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.22f
        }
        canvas.drawText("CASE CRACKER // BUREAU DOSSIER", width / 2f + 22f, headerY, labelPaint)

        // Title
        val titleY = if (isStory) 275f else 210f
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = displayFace
            color = Color.parseColor("#F5F1E6")
            textSize = if (isStory) 66f else 54f
            textAlign = Paint.Align.CENTER
        }
        val cleanTitle = if (request.title.length > 26) request.title.take(24) + "..." else request.title
        canvas.drawText(cleanTitle, width / 2f, titleY, titlePaint)

        // Slanted Stamp
        val stampY = if (isStory) 470f else 325f
        val stampLabel = when (request.kind) {
            ShareCardKind.CASE_RESULT -> if (request.solved) "CASE SOLVED" else "CASE FAILED"
            ShareCardKind.RANK_UP -> "RANK PROMOTION"
            ShareCardKind.ACHIEVEMENT -> "ACHIEVEMENT"
        }
        canvas.save()
        canvas.rotate(if (isSuccessTone) -6f else 5f, width / 2f, stampY)
        val stampBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 10f
            color = accentHex
        }
        val stampHalfW = if (stampLabel.length > 11) 365f else 320f
        val stampHalfH = if (isStory) 70f else 56f
        canvas.drawRoundRect(
            RectF(width / 2f - stampHalfW, stampY - stampHalfH, width / 2f + stampHalfW, stampY + stampHalfH),
            20f,
            20f,
            stampBoxPaint
        )
        val stampTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = monoFace
            color = accentHex
            textSize = if (isStory) 66f else 54f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(stampLabel, width / 2f, stampY + 22f, stampTextPaint)
        canvas.restore()

        // Detective Profile Strip (Avatar + Name + Flag + Rank Shield)
        val profileTop = if (isStory) 630f else 420f
        val profileH = if (isStory) 195f else 150f
        val cardFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#182030")
        }
        canvas.drawRoundRect(RectF(96f, profileTop, width - 96f, profileTop + profileH), 26f, 26f, cardFillPaint)

        // Draw Avatar Circle + Emblem
        val avatarCenterX = 195f
        val avatarCenterY = profileTop + profileH / 2f
        val avatarRadius = if (isStory) 60f else 48f
        val avatarRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = Color.parseColor("#F5B700")
        }
        val avatarBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#232C40")
        }
        canvas.drawCircle(avatarCenterX, avatarCenterY, avatarRadius, avatarBgPaint)
        canvas.drawCircle(avatarCenterX, avatarCenterY, avatarRadius, avatarRingPaint)

        val avatarTag = when (DetectiveAvatar.fromId(player.avatarId)) {
            DetectiveAvatar.FEDORA -> "🕵"
            DetectiveAvatar.MAGNIFIER -> "🔍"
            DetectiveAvatar.TRENCH -> "🧥"
            DetectiveAvatar.NOIR_CAT -> "🐾"
            DetectiveAvatar.BADGE -> "🛡"
            DetectiveAvatar.LANTERN -> "🔦"
        }
        val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = if (isStory) 50f else 40f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(avatarTag, avatarCenterX, avatarCenterY + 17f, emojiPaint)

        // Player Name + Region Flag + Rank
        val flag = RegionMapper.flagEmoji(player.countryCode)
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bodyFace
            color = Color.parseColor("#F5F1E6")
            textSize = if (isStory) 44f else 36f
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText("${player.codename} $flag", 285f, avatarCenterY - 8f, namePaint)

        val rankLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = monoFace
            color = Color.parseColor("#F5B700")
            textSize = if (isStory) 28f else 24f
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText(
            "${player.fullRankTitle.uppercase()} • ${player.rankPoints} RP",
            285f,
            avatarCenterY + 34f,
            rankLabelPaint
        )

        // Rank Shield on right side of Profile Strip
        drawRankShield(
            canvas = canvas,
            cx = width - 175f,
            cy = avatarCenterY,
            radius = if (isStory) 52f else 42f,
            rank = player.rank,
            division = player.rankDivision,
            monoFace = monoFace
        )

        // Stats Panel
        val statsTop = if (isStory) 880f else 600f
        val statsBottom = if (isStory) 1440f else 880f
        val panelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#141A27")
        }
        canvas.drawRoundRect(RectF(96f, statsTop, width - 96f, statsBottom), 28f, 28f, panelPaint)
        canvas.drawRoundRect(RectF(96f, statsTop, width - 96f, statsBottom), 28f, 28f, innerFramePaint)

        val rows: List<Pair<String, String>> = when (request.kind) {
            ShareCardKind.CASE_RESULT -> listOf(
                "SOLVE TIME" to formatTimeMmSs(request.solveTimeSec),
                "ROUND SCORE" to "${request.score} PTS",
                "BADGES LEFT" to "${request.badgesLeft} / 3",
                "DAILY STREAK" to "${player.streakCount} DAYS"
            )
            ShareCardKind.RANK_UP -> listOf(
                "NEW RANK" to request.title.uppercase(),
                "RANK POINTS" to "${player.rankPoints} RP",
                "CASES SOLVED" to "${player.totalSolved}",
                "WIN RATE" to "${player.winRatePercent}%"
            )
            ShareCardKind.ACHIEVEMENT -> listOf(
                "TIER EARNED" to request.subtitle.uppercase(),
                "CASES SOLVED" to "${player.totalSolved}",
                "BEST STREAK" to "${player.bestStreak} DAYS",
                "RANK" to player.fullRankTitle.uppercase()
            )
        }

        val statKeyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = monoFace
            color = Color.parseColor("#9AA3B5")
            textSize = if (isStory) 30f else 24f
            textAlign = Paint.Align.LEFT
        }
        val statValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bodyFace
            color = Color.parseColor("#F5F1E6")
            textSize = if (isStory) 44f else 34f
            textAlign = Paint.Align.RIGHT
        }

        val stepY = (statsBottom - statsTop) / (rows.size + 0.5f)
        rows.forEachIndexed { idx, (k, v) ->
            val y = statsTop + stepY * (idx + 0.85f)
            canvas.drawText(k, 146f, y, statKeyPaint)
            canvas.drawText(v, width - 146f, y, statValPaint)
        }

        // Bottom CTA + Share Link
        val ctaY = if (isStory) 1630f else 955f
        val ctaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = displayFace
            color = Color.parseColor("#F5B700")
            textSize = if (isStory) 62f else 48f
            textAlign = Paint.Align.CENTER
        }
        val ctaText = when (request.kind) {
            ShareCardKind.CASE_RESULT -> "Can you beat me?"
            ShareCardKind.RANK_UP -> "Can you beat my rank?"
            ShareCardKind.ACHIEVEMENT -> "Can you unlock this?"
        }
        canvas.drawText(ctaText, width / 2f, ctaY, ctaPaint)

        val linkY = if (isStory) 1720f else 1005f
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = monoFace
            color = Color.parseColor("#9AA3B5")
            textSize = if (isStory) 24f else 20f
            textAlign = Paint.Align.CENTER
        }
        val displayUrl = request.shareUrl.removePrefix("https://").take(46)
        canvas.drawText(displayUrl, width / 2f, linkY, subPaint)

        if (isStory) {
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = monoFace
                color = Color.parseColor("#6D778B")
                textSize = 22f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("CASE CRACKER • DAILY NOIR MYSTERIES", width / 2f, 1810f, footerPaint)
        }

        return bitmap
    }

    private fun drawRankShield(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        rank: DetectiveRank,
        division: String,
        monoFace: Typeface
    ) {
        val tierColor = when (rank) {
            DetectiveRank.ROOKIE -> Color.parseColor("#8D99AE")
            DetectiveRank.CONSTABLE -> Color.parseColor("#4CC9F0")
            DetectiveRank.DETECTIVE -> Color.parseColor("#2EC4B6")
            DetectiveRank.INSPECTOR -> Color.parseColor("#F5B700")
            DetectiveRank.CHIEF_INSPECTOR -> Color.parseColor("#FF7B00")
            DetectiveRank.MASTER_SLEUTH -> Color.parseColor("#B5179E")
            DetectiveRank.LEGEND -> Color.parseColor("#FFD166")
        }
        val path = Path().apply {
            moveTo(cx, cy - radius)
            lineTo(cx + radius * 0.85f, cy - radius * 0.55f)
            lineTo(cx + radius * 0.72f, cy + radius * 0.45f)
            lineTo(cx, cy + radius)
            lineTo(cx - radius * 0.72f, cy + radius * 0.45f)
            lineTo(cx - radius * 0.85f, cy - radius * 0.55f)
            close()
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(50, Color.red(tierColor), Color.green(tierColor), Color.blue(tierColor))
        }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = tierColor
        }
        canvas.drawPath(path, fill)
        canvas.drawPath(path, stroke)

        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = monoFace
            color = tierColor
            textSize = radius * 0.65f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(division, cx, cy + radius * 0.22f, divPaint)
    }

    private fun drawSherlockCornerEmblem(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float
    ) {
        val creamColor = Color.parseColor("#E8DCC0")
        val goldColor = Color.parseColor("#D4A64A")
        val blackColor = Color.parseColor("#070709")
        val redColor = Color.parseColor("#B3202A")

        // Cream pale moon
        val moonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = creamColor }
        canvas.drawCircle(cx, cy, radius * 0.94f, moonPaint)

        // Clip inside moon for silhouette
        canvas.save()
        val clipPath = Path().apply {
            addCircle(cx, cy, radius * 0.94f, Path.Direction.CW)
        }
        canvas.clipPath(clipPath)

        // Solid black Sherlock profile facing right inside moon
        fun px(u: Float) = cx + (u - 0.5f) * (radius * 2f)
        fun py(v: Float) = cy + (v - 0.5f) * (radius * 2f)
        val sil = Path().apply {
            moveTo(px(0.10f), py(0.96f))
            lineTo(px(0.14f), py(0.70f))
            lineTo(px(0.22f), py(0.50f))
            lineTo(px(0.25f), py(0.42f))
            lineTo(px(0.15f), py(0.40f))
            lineTo(px(0.23f), py(0.34f))
            cubicTo(px(0.24f), py(0.18f), px(0.46f), py(0.16f), px(0.56f), py(0.29f))
            lineTo(px(0.67f), py(0.34f))
            lineTo(px(0.55f), py(0.38f))
            lineTo(px(0.56f), py(0.42f))
            lineTo(px(0.62f), py(0.47f))
            lineTo(px(0.56f), py(0.49f))
            lineTo(px(0.57f), py(0.54f))
            lineTo(px(0.49f), py(0.59f))
            lineTo(px(0.53f), py(0.64f))
            lineTo(px(0.58f), py(0.96f))
            close()
        }
        val blackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blackColor }
        canvas.drawPath(sil, blackPaint)

        // Blood-red curl of pipe smoke
        val smoke = Path().apply {
            moveTo(px(0.66f), py(0.52f))
            cubicTo(px(0.64f), py(0.44f), px(0.72f), py(0.39f), px(0.69f), py(0.31f))
        }
        val redStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = radius * 0.045f
            strokeCap = Paint.Cap.ROUND
            color = redColor
        }
        canvas.drawPath(smoke, redStroke)

        // Magnifying glass handle + cream lens + gold ring + reflection
        val handlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = radius * 0.09f
            strokeCap = Paint.Cap.ROUND
            color = blackColor
        }
        canvas.drawLine(px(0.71f), py(0.60f), px(0.62f), py(0.78f), handlePaint)
        canvas.drawCircle(px(0.74f), py(0.53f), radius * 0.25f, moonPaint)
        val goldRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = radius * 0.075f
            color = goldColor
        }
        canvas.drawCircle(px(0.74f), py(0.53f), radius * 0.25f, goldRing)
        val reflPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = radius * 0.04f
            strokeCap = Paint.Cap.ROUND
            color = Color.WHITE
        }
        canvas.drawArc(
            RectF(px(0.65f), py(0.44f), px(0.83f), py(0.62f)),
            205f, 70f, false, reflPaint
        )
        canvas.restore()

        // Outer gold ring
        val badgeGold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = radius * 0.06f
            color = goldColor
        }
        canvas.drawCircle(cx, cy, radius, badgeGold)
    }
}
