package com.example.aurasync.data.repository

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.aurasync.data.model.Phq9Submission
import com.example.aurasync.data.model.Pmq9Submission
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import javax.inject.Singleton

@Singleton
class ReportRepository @Inject constructor(
    private val context: Context,
    private val phq9Repository: Phq9Repository,
    private val pmq9Repository: Pmq9Repository
) {
    suspend fun generatePdfReport(): Result<File> {
        return try {
            val phq9History = phq9Repository.getLatestSubmission() // Simplify for now
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas
            val paint = Paint()

            // Header
            paint.textSize = 24f
            paint.isFakeBoldText = true
            canvas.drawText("AuraSync - Laporan Pemantauan Emosi", 50f, 50f, paint)

            paint.textSize = 14f
            paint.isFakeBoldText = false
            val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
            canvas.drawText("Tanggal Laporan: ${dateFormat.format(Date())}", 50f, 80f, paint)

            // Content
            paint.textSize = 18f
            paint.isFakeBoldText = true
            canvas.drawText("Ringkasan Terakhir", 50f, 130f, paint)

            paint.textSize = 14f
            paint.isFakeBoldText = false
            
            var yPos = 160f
            if (phq9History != null) {
                canvas.drawText("Terakhir PHQ-9: ${dateFormat.format(phq9History.submittedAt)}", 50f, yPos, paint)
                yPos += 25f
                canvas.drawText("Skor Total: ${phq9History.totalScore}", 50f, yPos, paint)
                yPos += 25f
                canvas.drawText("Tingkat Keparahan: ${phq9History.severityLevel.labelId}", 50f, yPos, paint)
                yPos += 40f
            } else {
                canvas.drawText("Belum ada data PHQ-9", 50f, yPos, paint)
                yPos += 40f
            }

            pdfDocument.finishPage(page)

            val file = File(context.cacheDir, "AuraSync_Report_${System.currentTimeMillis()}.pdf")
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()

            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun generateCsvData(): Result<File> {
        return try {
            val file = File(context.cacheDir, "AuraSync_Data_${System.currentTimeMillis()}.csv")
            val writer = file.printWriter()
            writer.println("Type,Date,Score,Severity,Q1,Q2,Q3,Q4,Q5,Q6,Q7,Q8,Q9")
            
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            
            val phq9List = phq9Repository.getPhq9History().first()
            phq9List.forEach { sub ->
                val dateStr = dateFormat.format(sub.submittedAt)
                val scoresStr = sub.scores.joinToString(",")
                writer.println("PHQ-9,$dateStr,${sub.totalScore},${sub.severityLevel.labelEn},$scoresStr")
            }

            val pmq9List = pmq9Repository.getPmq9History().first()
            pmq9List.forEach { sub ->
                val dateStr = dateFormat.format(sub.submittedAt)
                val scoresStr = sub.scores.joinToString(",")
                writer.println("PMQ-9,$dateStr,${sub.totalScore},${sub.severityLevel.labelEn},$scoresStr")
            }
            
            writer.close()
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
