package com.example.goldfish.ui.history

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object HistoryExporter {

    private fun formatDate(timestamp: Long): String {
        val date = Date(timestamp)
        val format = SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault())
        return format.format(date)
    }

    fun createPdf(context: Context, historyList: List<HistoryItem>) {
        if (historyList.isEmpty()) {
            Toast.makeText(context, "Tidak ada data untuk diekspor", Toast.LENGTH_SHORT).show()
            return
        }

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        var page = document.startPage(pageInfo) // <-- UBAH DARI 'val' MENJADI 'var'
        var canvas = page.canvas
        val paint = Paint()

        var yPosition = 40f

        // Judul
        paint.textSize = 16f
        paint.isFakeBoldText = true
        canvas.drawText("Laporan Riwayat Data Sensor", 40f, yPosition, paint)
        yPosition += 30f
        paint.isFakeBoldText = false
        paint.textSize = 10f

        // Header Tabel
        canvas.drawText("Waktu", 40f, yPosition, paint)
        canvas.drawText("Suhu (°C)", 160f, yPosition, paint)
        canvas.drawText("pH", 220f, yPosition, paint)
        //canvas.drawText("Keruh (NTU)", 270f, yPosition, paint)
        canvas.drawText("Tinggi Air (cm)", 350f, yPosition, paint)
        canvas.drawText("Pakan (%)", 450f, yPosition, paint)
        yPosition += 15f

        // Data
        paint.textSize = 9f
        for (item in historyList) {
            canvas.drawText(formatDate(item.timestamp), 40f, yPosition, paint)
            canvas.drawText(item.temperature.toString(), 160f, yPosition, paint)
            canvas.drawText(item.ph.toString(), 220f, yPosition, paint)
            //canvas.drawText(item.turbidity.toString(), 270f, yPosition, paint)
            canvas.drawText(item.waterLevel.toString(), 350f, yPosition, paint)
            canvas.drawText(item.feedRemaining.toString(), 450f, yPosition, paint)
            yPosition += 15f

            // Jika halaman penuh, buat halaman baru
            if (yPosition > 800) {
                document.finishPage(page)
                page = document.startPage(pageInfo)  // <-- GANTI DENGAN BARIS INI
                canvas = page.canvas                 // <-- DAN TAMBAHKAN BARIS INI
                yPosition = 40f
            }
        }

        document.finishPage(page)

        // Simpan file
        val fileName = "Riwayat_Goldfish_${System.currentTimeMillis()}.pdf"
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val file = File(downloadsDir, fileName)

        try {
            FileOutputStream(file).use { out ->
                document.writeTo(out)
            }
            document.close()
            Toast.makeText(context, "PDF berhasil disimpan di folder Downloads", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Gagal menyimpan PDF", Toast.LENGTH_SHORT).show()
        }
    }

    fun createCsv(context: Context, historyList: List<HistoryItem>) {
        if (historyList.isEmpty()) {
            Toast.makeText(context, "Tidak ada data untuk diekspor", Toast.LENGTH_SHORT).show()
            return
        }

        val csvHeader = "Waktu,Suhu (°C),pH,Tinggi Air (cm), Ketersediaan Pakan (%)\n" //Kekeruhan (NTU)
        val stringBuilder = StringBuilder()
        stringBuilder.append(csvHeader)

        for (item in historyList) {
            stringBuilder.append(
                "${formatDate(item.timestamp)},${item.temperature},${item.ph},${item.waterLevel},${item.feedRemaining}\n" //${item.turbidity}
            )
        }

        // Simpan file
        val fileName = "Riwayat_Goldfish_${System.currentTimeMillis()}.csv"
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val file = File(downloadsDir, fileName)

        try {
            FileOutputStream(file).use { out ->
                out.write(stringBuilder.toString().toByteArray())
            }
            Toast.makeText(context, "CSV berhasil disimpan di folder Downloads", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Gagal menyimpan CSV", Toast.LENGTH_SHORT).show()
        }
    }
}
