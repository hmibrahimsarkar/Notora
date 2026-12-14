package com.example.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.TextPaint
import com.example.data.model.Note
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {

    private fun toBengaliDigits(number: String): String {
        val enDigits = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')
        val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        var result = number
        for (i in 0..9) {
            result = result.replace(enDigits[i], bnDigits[i])
        }
        return result
    }

    fun exportNoteToPdf(context: Context, note: Note, outputStream: OutputStream): Boolean {
        return try {
            val document = PdfDocument()
            val pageWidth = 595 // A4 width in points
            val pageHeight = 842 // A4 height in points
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()

            val leftMargin = 40f
            val rightMargin = 555f
            val maxLineWidth = rightMargin - leftMargin // 515f
            val contentMaxY = 780f
            val contentStartY = 75f

            val headerPaint = Paint().apply {
                color = Color.parseColor("#D4A017") // Gold/Amber Accent
                textSize = 11f
                isFakeBoldText = true
                isAntiAlias = true
            }

            val datePaint = Paint().apply {
                color = Color.parseColor("#666666")
                textSize = 10f
                isAntiAlias = true
            }

            val linePaint = Paint().apply {
                color = Color.parseColor("#E0D0A0")
                strokeWidth = 1f
                isAntiAlias = true
            }

            val titlePaint = TextPaint().apply {
                val baseTf = FontManager.getTypeface(context, note.fontName)
                typeface = Typeface.create(baseTf, Typeface.BOLD)
                color = ColorUtils.parseColorSafely(note.titleColor, "#121824")
                textSize = 22f
                isAntiAlias = true
            }

            val metaPaint = Paint().apply {
                color = Color.parseColor("#718096")
                textSize = 10f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                isAntiAlias = true
            }

            val contentPaint = TextPaint().apply {
                val baseTf = FontManager.getTypeface(context, note.fontName)
                var style = Typeface.NORMAL
                if (note.isBold && note.isItalic) {
                    style = Typeface.BOLD_ITALIC
                } else if (note.isBold) {
                    style = Typeface.BOLD
                } else if (note.isItalic) {
                    style = Typeface.ITALIC
                }
                typeface = Typeface.create(baseTf, style)
                color = Color.parseColor("#2D3748")
                textSize = note.fontSize.coerceIn(12, 32).toFloat()
                isUnderlineText = note.isUnderline
                isStrikeThruText = note.isStrikethrough
                isAntiAlias = true
            }

            val footerPaint = Paint().apply {
                color = Color.parseColor("#888888")
                textSize = 9f
                isAntiAlias = true
            }

            val sdfHeader = SimpleDateFormat("dd MMMM, yyyy", Locale("bn", "BD"))
            val exportDateStr = "তারিখ: " + toBengaliDigits(sdfHeader.format(Date()))

            var currentPageNum = 1
            var page = document.startPage(pageInfo)
            var canvas = page.canvas

            fun drawHeader(canvas: Canvas) {
                // Header App Name Left
                canvas.drawText("Notora", leftMargin, 40f, headerPaint)

                // Header Export Date Right
                val dateWidth = datePaint.measureText(exportDateStr)
                canvas.drawText(exportDateStr, rightMargin - dateWidth, 40f, datePaint)

                // Separator Line
                canvas.drawLine(leftMargin, 50f, rightMargin, 50f, linePaint)
            }

            fun drawFooter(canvas: Canvas, pageIndex: Int) {
                val footerStr = "পাতা " + toBengaliDigits(pageIndex.toString())
                val footerWidth = footerPaint.measureText(footerStr)
                canvas.drawText(footerStr, (pageWidth - footerWidth) / 2f, 815f, footerPaint)
            }

            // Draw Header on First Page
            drawHeader(canvas)
            var y = contentStartY

            // Title (Page 1)
            val titleText = note.title.ifBlank { "শিরোনামহীন নোট" }
            val titleWords = titleText.split(" ")
            var currentTitleLine = ""
            val titleLineHeight = titlePaint.textSize * 1.3f

            for (word in titleWords) {
                val testLine = if (currentTitleLine.isEmpty()) word else "$currentTitleLine $word"
                if (titlePaint.measureText(testLine) > maxLineWidth) {
                    val titleX = when (note.textAlign.uppercase()) {
                        "CENTER" -> leftMargin + (maxLineWidth - titlePaint.measureText(currentTitleLine)) / 2f
                        "RIGHT" -> rightMargin - titlePaint.measureText(currentTitleLine)
                        else -> leftMargin
                    }
                    canvas.drawText(currentTitleLine, titleX, y, titlePaint)
                    y += titleLineHeight
                    currentTitleLine = word
                } else {
                    currentTitleLine = testLine
                }
            }
            if (currentTitleLine.isNotEmpty()) {
                val titleX = when (note.textAlign.uppercase()) {
                    "CENTER" -> leftMargin + (maxLineWidth - titlePaint.measureText(currentTitleLine)) / 2f
                    "RIGHT" -> rightMargin - titlePaint.measureText(currentTitleLine)
                    else -> leftMargin
                }
                canvas.drawText(currentTitleLine, titleX, y, titlePaint)
                y += titleLineHeight
            }

            y += 4f
            // Date Metadata below Title
            val sdfMeta = SimpleDateFormat("dd MMMM, yyyy - hh:mm a", Locale("bn", "BD"))
            val metaStr = "রচিত: " + toBengaliDigits(sdfMeta.format(Date(note.createdAt)))
            canvas.drawText(metaStr, leftMargin, y, metaPaint)
            y += 20f

            // Thin Divider under metadata
            canvas.drawLine(leftMargin, y, rightMargin, y, linePaint)
            y += 24f

            // Core Content Lines
            val lineSpacingFactor = note.lineSpacing.coerceIn(1.2f, 2.5f)
            val contentLineHeight = contentPaint.textSize * lineSpacingFactor
            val paragraphs = note.content.split("\n")

            for (paragraph in paragraphs) {
                if (paragraph.isBlank()) {
                    y += contentLineHeight * 0.6f
                    if (y > contentMaxY) {
                        drawFooter(canvas, currentPageNum)
                        document.finishPage(page)
                        currentPageNum++
                        page = document.startPage(pageInfo)
                        canvas = page.canvas
                        drawHeader(canvas)
                        y = contentStartY
                    }
                    continue
                }

                val words = paragraph.split(" ")
                var currentLine = ""

                for (word in words) {
                    val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
                    if (contentPaint.measureText(testLine) > maxLineWidth) {
                        val lineX = when (note.textAlign.uppercase()) {
                            "CENTER" -> leftMargin + (maxLineWidth - contentPaint.measureText(currentLine)) / 2f
                            "RIGHT" -> rightMargin - contentPaint.measureText(currentLine)
                            else -> leftMargin
                        }
                        canvas.drawText(currentLine, lineX, y, contentPaint)
                        y += contentLineHeight

                        if (y > contentMaxY) {
                            drawFooter(canvas, currentPageNum)
                            document.finishPage(page)
                            currentPageNum++
                            page = document.startPage(pageInfo)
                            canvas = page.canvas
                            drawHeader(canvas)
                            y = contentStartY
                        }
                        currentLine = word
                    } else {
                        currentLine = testLine
                    }
                }

                if (currentLine.isNotEmpty()) {
                    val lineX = when (note.textAlign.uppercase()) {
                        "CENTER" -> leftMargin + (maxLineWidth - contentPaint.measureText(currentLine)) / 2f
                        "RIGHT" -> rightMargin - contentPaint.measureText(currentLine)
                        else -> leftMargin
                    }
                    canvas.drawText(currentLine, lineX, y, contentPaint)
                    y += contentLineHeight

                    if (y > contentMaxY) {
                        drawFooter(canvas, currentPageNum)
                        document.finishPage(page)
                        currentPageNum++
                        page = document.startPage(pageInfo)
                        canvas = page.canvas
                        drawHeader(canvas)
                        y = contentStartY
                    }
                }
            }

            // Draw Footer on Last Page
            drawFooter(canvas, currentPageNum)
            document.finishPage(page)
            document.writeTo(outputStream)
            document.close()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
