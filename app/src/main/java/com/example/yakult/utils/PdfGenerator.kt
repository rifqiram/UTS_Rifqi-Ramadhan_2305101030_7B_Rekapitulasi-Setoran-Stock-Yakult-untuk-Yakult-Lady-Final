package com.example.yakult.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.yakult.data.ReceiptItem
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfGenerator {

    fun generateReceiptPdf(context: Context, receipts: List<ReceiptItem>) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size in points (72 DPI)
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint().apply {
            textSize = 12f
            color = Color.BLACK
        }

        val titlePaint = Paint().apply {
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            color = Color.parseColor("#DC2626")
        }

        val headerBgPaint = Paint().apply {
            color = Color.parseColor("#DC2626")
        }

        val linePaint = Paint().apply {
            color = Color.parseColor("#E6E6E6")
            strokeWidth = 1f
        }

        val startX = 40f
        var startY = 50f

        // Title
        canvas.drawText("YAKULT STOCK", startX, startY, titlePaint)
        startY += 25f
        paint.textSize = 14f
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText("Laporan Rekapitulasi Penerimaan Stok", startX, startY, paint)

        startY += 20f
        paint.textSize = 10f
        paint.typeface = Typeface.DEFAULT
        paint.color = Color.parseColor("#6B6B6B")
        val currentDate = SimpleDateFormat("dd MMMM yyyy HH:mm", Locale.forLanguageTag("id-ID")).format(Date())
        canvas.drawText("Dicetak pada: $currentDate", startX, startY, paint)

        startY += 30f

        // Summary Box
        val totalBottles = receipts.sumOf { it.totalBottles }
        canvas.drawRect(startX, startY, 555f, startY + 50f, Paint().apply { color = Color.parseColor("#F8F9FB") })
        paint.color = Color.parseColor("#1F1F1F")
        paint.textSize = 12f
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText("Total Penerimaan: ${receipts.size} Kali", startX + 15f, startY + 20f, paint)
        canvas.drawText("Total Keseluruhan: $totalBottles Botol", startX + 15f, startY + 38f, paint)

        startY += 70f

        // Table Header
        canvas.drawRect(startX, startY, 555f, startY + 25f, headerBgPaint)
        paint.color = Color.WHITE
        paint.textSize = 11f
        paint.typeface = Typeface.DEFAULT_BOLD

        canvas.drawText("Tanggal", startX + 10f, startY + 17f, paint)
        canvas.drawText("Orig", startX + 130f, startY + 17f, paint)
        canvas.drawText("Mangga", startX + 210f, startY + 17f, paint)
        canvas.drawText("Less S.", startX + 290f, startY + 17f, paint)
        canvas.drawText("Strawb.", startX + 370f, startY + 17f, paint)
        canvas.drawText("Total", startX + 460f, startY + 17f, paint)

        startY += 25f

        // Table Rows
        paint.textSize = 11f
        paint.typeface = Typeface.DEFAULT
        paint.color = Color.parseColor("#1F1F1F")

        receipts.forEach { receipt ->
            if (startY > 780f) {
                return@forEach
            }
            canvas.drawText(receipt.date, startX + 10f, startY + 18f, paint)
            canvas.drawText(receipt.original.toString(), startX + 130f, startY + 18f, paint)
            canvas.drawText(receipt.mangga.toString(), startX + 210f, startY + 18f, paint)
            canvas.drawText(receipt.lessSugar.toString(), startX + 290f, startY + 18f, paint)
            canvas.drawText(receipt.strawberry.toString(), startX + 370f, startY + 18f, paint)
            canvas.drawText(receipt.totalBottles.toString(), startX + 460f, startY + 18f, paint)

            startY += 25f
            canvas.drawLine(startX, startY, 555f, startY, linePaint)
            startY += 5f
        }

        pdfDocument.finishPage(page)

        val fileName = "Laporan_Yakult_Stock_${System.currentTimeMillis()}.pdf"
        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)

        try {
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()

            // Open PDF viewer intent immediately
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            
            try {
                context.startActivity(intent)
                Toast.makeText(context, "Membuka laporan PDF...", Toast.LENGTH_SHORT).show()
            } catch (ex: Exception) {
                ex.printStackTrace()
                Toast.makeText(context, "PDF tersimpan di Dokumen, tetapi tidak ada aplikasi pembaca PDF.", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Gagal mencetak PDF: ${e.message}", Toast.LENGTH_SHORT).show()
            pdfDocument.close()
        }
    }
}
