package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import androidx.core.content.FileProvider
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.data.model.MarvelCharacter
import com.example.data.model.MarvelCostume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object CollectorCardSharer {

    suspend fun shareCollectorCard(
        context: Context,
        character: MarvelCharacter,
        costume: MarvelCostume
    ) {
        val imageFile = withContext(Dispatchers.IO) {
            runCatching {
                val portrait = loadPortraitBitmap(context, costume.imageUrl.ifBlank { character.imageUrl })
                val cardBitmap = renderCollectorCardBitmap(character, costume, portrait)
                val cacheDir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
                val outFile = File(cacheDir, "marvel_codex_${character.id.take(24)}.png")
                FileOutputStream(outFile).use { stream ->
                    cardBitmap.compress(Bitmap.CompressFormat.PNG, 95, stream)
                }
                cardBitmap.recycle()
                outFile
            }.getOrNull()
        }

        val stats = character.baseStats.withModifiers(costume.statModifiers)
        val shareCaption = buildString {
            append("${character.name.uppercase()} — ${costume.name}\n")
            append("Power Rating: ${stats.overallRating}/100 | INT ${stats.intelligence} • STR ${stats.strength} • SPD ${stats.speed} • DUR ${stats.durability} • PWR ${stats.power} • CMB ${stats.combat}\n")
            append("\"${character.quote}\" — Marvel Codex")
        }

        val shareIntent = if (imageFile != null && imageFile.exists()) {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )
            Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, shareCaption)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareCaption)
            }
        }

        val chooser = Intent.createChooser(shareIntent, "Share ${character.name} Collector Card").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private suspend fun loadPortraitBitmap(context: Context, url: String): Bitmap? {
        if (url.isBlank()) return null
        return runCatching {
            val loader = ImageLoader(context)
            val request = ImageRequest.Builder(context)
                .data(url)
                .allowHardware(false)
                .size(900, 900)
                .build()
            val result = loader.execute(request)
            (result as? SuccessResult)?.drawable?.let { drawable ->
                (drawable as? BitmapDrawable)?.bitmap
            }
        }.getOrNull()
    }

    private fun renderCollectorCardBitmap(
        character: MarvelCharacter,
        costume: MarvelCostume,
        portrait: Bitmap?
    ): Bitmap {
        val width = 1080
        val height = 1440
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val suitPrimary = (costume.primaryColorHex or 0xFF000000L).toInt()
        val suitGold = Color.parseColor("#F5B82E")
        val crimson = Color.parseColor("#E62429")
        val obsidian = Color.parseColor("#0A0C12")
        val cardSurface = Color.parseColor("#131722")

        // Background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(obsidian, cardSurface, obsidian),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Outer Collector Border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 10f
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(crimson, suitGold, suitPrimary),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(RectF(24f, 24f, width - 24f, height - 24f), 42f, 42f, borderPaint)

        // Portrait Frame
        val portraitRect = RectF(56f, 56f, width - 56f, 820f)
        val clipPath = android.graphics.Path().apply {
            addRoundRect(portraitRect, 32f, 32f, android.graphics.Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)

        if (portrait != null) {
            val scale = maxOf(
                portraitRect.width() / portrait.width.toFloat(),
                portraitRect.height() / portrait.height.toFloat()
            )
            val scaledW = portrait.width * scale
            val scaledH = portrait.height * scale
            val left = portraitRect.left + (portraitRect.width() - scaledW) / 2f
            val top = portraitRect.top
            val dst = RectF(left, top, left + scaledW, top + scaledH)
            canvas.drawBitmap(portrait, Rect(0, 0, portrait.width, portrait.height), dst, Paint(Paint.FILTER_BITMAP_FLAG))
        } else {
            val fallbackPaint = Paint().apply {
                shader = LinearGradient(
                    portraitRect.left, portraitRect.top, portraitRect.right, portraitRect.bottom,
                    suitPrimary, obsidian, Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(portraitRect, fallbackPaint)
        }

        // Bottom Portrait Scrim
        val scrimPaint = Paint().apply {
            shader = LinearGradient(
                0f, 520f, 0f, 820f,
                Color.TRANSPARENT, Color.parseColor("#EE0A0C12"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(portraitRect, scrimPaint)
        canvas.restore()

        val effectiveStats = character.baseStats.withModifiers(costume.statModifiers)

        // Top-Left MARVEL CODEX Badge
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = crimson }
        canvas.drawRoundRect(RectF(84f, 84f, 380f, 144f), 16f, 16f, badgePaint)
        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        canvas.drawText("MARVEL CODEX", 108f, 125f, badgeTextPaint)

        // Top-Right Power Score Pill
        val scoreBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D90A0C12") }
        canvas.drawRoundRect(RectF(width - 270f, 84f, width - 84f, 152f), 20f, 20f, scoreBg)
        val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = suitGold
            textSize = 40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("⚡ ${effectiveStats.overallRating}", width - 242f, 132f, scorePaint)

        // Character Name & Suit
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 78f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(character.name.uppercase().take(20), 82f, 756f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = suitGold
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("${costume.name} • ${character.universe}".take(46), 82f, 800f, subPaint)

        // 6 Stat Bars Grid (2 columns x 3 rows)
        val statEntries = listOf(
            Triple("INTELLIGENCE", effectiveStats.intelligence, Color.parseColor("#38BDF8")),
            Triple("STRENGTH", effectiveStats.strength, Color.parseColor("#E62429")),
            Triple("SPEED", effectiveStats.speed, Color.parseColor("#F5B82E")),
            Triple("DURABILITY", effectiveStats.durability, Color.parseColor("#34D399")),
            Triple("ENERGY / POWER", effectiveStats.power, Color.parseColor("#A855F7")),
            Triple("COMBAT", effectiveStats.combat, Color.parseColor("#FB923C"))
        )

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#262E42") }

        val colWidth = 440f
        statEntries.forEachIndexed { idx, (label, value, colorInt) ->
            val col = idx % 2
            val row = idx / 2
            val x = 72f + col * (colWidth + 56f)
            val y = 900f + row * 108f

            canvas.drawText(label, x, y, labelPaint)
            canvas.drawText(value.toString(), x + colWidth, y, valPaint)

            val barRect = RectF(x, y + 18f, x + colWidth, y + 40f)
            canvas.drawRoundRect(barRect, 12f, 12f, trackPaint)

            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorInt }
            val fillWidth = (colWidth * (value / 100f)).coerceAtLeast(18f)
            canvas.drawRoundRect(RectF(x, y + 18f, x + fillWidth, y + 40f), 12f, 12f, fillPaint)
        }

        // Quote Footer
        val quotePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        val safeQuote = "\"${character.quote}\"".take(68)
        canvas.drawText(safeQuote, 72f, 1292f, quotePaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = suitGold
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.1f
        }
        canvas.drawText("COLLECTOR DOSSIER • ${character.realName.uppercase().take(34)}", 72f, 1364f, footerPaint)

        return bitmap
    }
}
