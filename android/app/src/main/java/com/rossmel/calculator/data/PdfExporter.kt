package com.rossmel.calculator.data

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import com.rossmel.calculator.i18n.AppStrings
import com.rossmel.calculator.model.HistoryItem
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {

    fun exportAndShareHistory(context: Context, history: List<HistoryItem>, strings: AppStrings) {
        if (history.isEmpty()) {
            Toast.makeText(context, strings.pdfEmpty, Toast.LENGTH_SHORT).show()
            return
        }

        runCatching {
            val pdf = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val margin = 42f

            val headerBgPaint = Paint().apply { color = Color.parseColor("#0A0A0A") }
            val accentBarPaint = Paint().apply { color = Color.parseColor("#AFFF00") }
            val titlePaint = Paint().apply {
                color = Color.parseColor("#EBEBEB")
                textSize = 20f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                isAntiAlias = true
            }
            val subPaint = Paint().apply {
                color = Color.parseColor("#AFFF00")
                textSize = 11f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                isAntiAlias = true
            }
            val exprPaint = Paint().apply {
                color = Color.parseColor("#444444")
                textSize = 11f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                isAntiAlias = true
            }
            val resultPaint = Paint().apply {
                color = Color.parseColor("#121212")
                textSize = 14f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                isAntiAlias = true
            }
            val dividerPaint = Paint().apply {
                color = Color.parseColor("#DDDDDD")
                strokeWidth = 1f
            }
            val footerPaint = Paint().apply {
                color = Color.parseColor("#777777")
                textSize = 9.5f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                isAntiAlias = true
            }

            val dateFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val exportTimestamp = dateFormatter.format(Date())

            var pageNumber = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            var canvas = page.canvas

            fun drawHeader(pNum: Int) {
                canvas.drawRect(0f, 0f, pageWidth.toFloat(), 84f, headerBgPaint)
                canvas.drawRect(0f, 80f, pageWidth.toFloat(), 84f, accentBarPaint)
                canvas.drawText(strings.pdfTitle, margin, 40f, titlePaint)
                canvas.drawText("${strings.pdfSubtitle} · $exportTimestamp", margin, 62f, subPaint)
                canvas.drawText("rossmel.com  |  #$pNum", margin, pageHeight - 22f, footerPaint)
            }

            drawHeader(pageNumber)
            var y = 116f

            history.forEachIndexed { index, item ->
                if (y > pageHeight - 72f) {
                    pdf.finishPage(page)
                    pageNumber++
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                    canvas = page.canvas
                    drawHeader(pageNumber)
                    y = 116f
                }

                val exprText = "${index + 1}. ${item.expression}"
                canvas.drawText(exprText.take(68), margin, y, exprPaint)
                y += 18f
                canvas.drawText("= ${item.result}".take(56), margin + 12f, y, resultPaint)
                y += 12f
                canvas.drawLine(margin, y, pageWidth - margin, y, dividerPaint)
                y += 18f
            }

            pdf.finishPage(page)

            val file = File(context.cacheDir, "Rossmel_Calculator_History.pdf")
            FileOutputStream(file).use { pdf.writeTo(it) }
            pdf.close()

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, strings.pdfTitle)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, strings.pdfShareChooser))
        }.onFailure {
            Toast.makeText(context, "${strings.error}: ${it.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}
