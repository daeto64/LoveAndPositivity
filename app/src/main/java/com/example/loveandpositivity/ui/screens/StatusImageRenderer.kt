package com.example.loveandpositivity.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Shader
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

/** Renders a shareable status image entirely on-device. */
internal object StatusImageRenderer {
    fun render(
        message: String,
        width: Int,
        height: Int,
        startColor: Int,
        endColor: Int,
        textColor: Int,
        signature: String,
        backgroundImage: Bitmap? = null,
        output: File
    ) {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        if (backgroundImage != null && !backgroundImage.isRecycled) {
            val imageRatio = backgroundImage.width.toFloat() / backgroundImage.height.toFloat()
            val targetRatio = width.toFloat() / height.toFloat()
            val source = if (imageRatio > targetRatio) {
                val cropWidth = (backgroundImage.height * targetRatio).toInt().coerceAtLeast(1)
                val left = (backgroundImage.width - cropWidth) / 2
                Rect(left, 0, left + cropWidth, backgroundImage.height)
            } else {
                val cropHeight = (backgroundImage.width / targetRatio).toInt().coerceAtLeast(1)
                val top = (backgroundImage.height - cropHeight) / 2
                Rect(0, top, backgroundImage.width, top + cropHeight)
            }
            canvas.drawBitmap(backgroundImage, source, Rect(0, 0, width, height), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            val shade = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.BLACK; alpha = 100 }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), shade)
        } else {
            val background = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), startColor, endColor, Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), background)
            val decoration = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textColor; alpha = 24 }
            canvas.drawCircle(width * .08f, height * .12f, width * .22f, decoration)
            canvas.drawCircle(width * .94f, height * .88f, width * .28f, decoration)
        }

        val margin = width * .12f
        val maxTextWidth = (width - margin * 2).toInt()
        val messagePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            // StaticLayout performs its own line alignment. Paint must use LEFT
            // so ALIGN_CENTER centers each line inside the layout instead of
            // shifting the whole text block off the left edge.
            textAlign = Paint.Align.LEFT
            typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD)
        }
        val maxTextSize = width * .075f
        val minTextSize = width * .042f
        var textSize = maxTextSize
        var layout: StaticLayout
        do {
            messagePaint.textSize = textSize
            layout = StaticLayout.Builder.obtain(message, 0, message.length, messagePaint, maxTextWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(width * .012f, 1.08f)
                .setIncludePad(false)
                .build()
            if (layout.height < height * .43f || textSize <= minTextSize) break
            textSize -= width * .003f
        } while (textSize >= minTextSize)

        val contentTop = height * .27f
        val contentBottom = height * .73f
        val desiredTop = max(contentTop, (height - layout.height) / 2f)
        canvas.save()
        canvas.translate(margin, desiredTop.coerceAtMost(contentBottom - layout.height))
        layout.draw(canvas)
        canvas.restore()

        val ornamentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textAlign = Paint.Align.CENTER
            textSize = width * .055f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        canvas.drawText("✦", width / 2f, height * .19f, ornamentPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textAlign = Paint.Align.CENTER
            textSize = width * .031f
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        }
        canvas.drawText("LOVE & POSITIVITY", width / 2f, height * .84f, brandPaint)
        brandPaint.textSize = width * .025f
        brandPaint.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
        val userSignature = signature.trim().take(20)
        if (userSignature.isNotEmpty()) {
            canvas.drawText(userSignature, width / 2f, height * .875f, brandPaint)
        }

        output.parentFile?.mkdirs()
        FileOutputStream(output).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }
}
