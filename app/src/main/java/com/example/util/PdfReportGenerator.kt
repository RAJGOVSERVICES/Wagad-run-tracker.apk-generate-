package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.example.data.RunEntity
import com.example.data.RunnerBioEntity
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {
    fun generateMonthlyReport(context: Context, runs: List<RunEntity>, bio: RunnerBioEntity?, monthName: String): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint().apply {
            color = Color.BLACK
            textSize = 14f
        }
        val titlePaint = Paint().apply {
            color = Color.parseColor("#1B5E20") // Dark green theme
            textSize = 20f
            isFakeBoldText = true
        }
        val headerPaint = Paint().apply {
            color = Color.parseColor("#388E3C")
            textSize = 13f
            isFakeBoldText = true
        }

        var yPos = 40f
        canvas.drawText("Wagad Run Tracker - Monthly Report", 50f, yPos, titlePaint)
        yPos += 25f
        paint.textSize = 11f
        canvas.drawText("Month: $monthName | Generated: ${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}", 50f, yPos, paint)
        yPos += 25f

        // Runner Bio Section
        canvas.drawText("Runner Bio & Profile:", 50f, yPos, headerPaint)
        yPos += 20f
        val runnerName = bio?.name?.ifBlank { "Wagad Runner" } ?: "Wagad Runner"
        val runnerAge = bio?.age ?: 25
        val runnerWeight = bio?.weightKg ?: 70f
        val runnerHeight = bio?.heightCm ?: 175f
        val runnerGender = bio?.gender ?: "Not Specified"
        val runnerLevel = bio?.runnerLevel ?: "Intermediate"
        val emergencyContact = bio?.emergencyContact ?: "N/A"

        canvas.drawText("• Name: $runnerName | Age: $runnerAge | Gender: $runnerGender", 70f, yPos, paint)
        yPos += 18f
        canvas.drawText("• Weight: %.1f kg | Height: %.1f cm | Level: $runnerLevel".format(runnerWeight, runnerHeight), 70f, yPos, paint)
        yPos += 18f
        canvas.drawText("• Emergency Contact: $emergencyContact", 70f, yPos, paint)
        yPos += 30f

        // Monthly Summary
        val totalDistance = runs.sumOf { it.distanceKm }
        val totalMeters = runs.sumOf { it.exactMeters }
        val totalSeconds = runs.sumOf { it.durationSeconds }
        val totalCalories = runs.sumOf { it.calories }
        val totalRunsCount = runs.size

        canvas.drawText("Monthly Summary Stats:", 50f, yPos, headerPaint)
        yPos += 20f
        canvas.drawText("• Total Runs: $totalRunsCount", 70f, yPos, paint)
        yPos += 18f
        canvas.drawText("• Total Distance: %.2f km (%d meters)".format(totalDistance, totalMeters), 70f, yPos, paint)
        yPos += 18f
        canvas.drawText("• Total Duration: ${totalSeconds / 60} minutes", 70f, yPos, paint)
        yPos += 18f
        canvas.drawText("• Total Calories Burned: $totalCalories kcal", 70f, yPos, paint)
        yPos += 30f

        canvas.drawText("Running History Log:", 50f, yPos, headerPaint)
        yPos += 22f

        canvas.drawText("Date", 50f, yPos, headerPaint)
        canvas.drawText("Distance", 180f, yPos, headerPaint)
        canvas.drawText("Time", 290f, yPos, headerPaint)
        canvas.drawText("Pace", 380f, yPos, headerPaint)
        canvas.drawText("Calories", 460f, yPos, headerPaint)
        yPos += 18f

        val linePaint = Paint().apply { color = Color.GRAY; strokeWidth = 1f }
        canvas.drawLine(50f, yPos, 545f, yPos, linePaint)
        yPos += 15f

        paint.textSize = 10f
        for (run in runs.take(15)) {
            if (yPos > 780f) break
            canvas.drawText(run.date, 50f, yPos, paint)
            canvas.drawText("%.2f km (%dm)".format(run.distanceKm, run.exactMeters), 180f, yPos, paint)
            canvas.drawText("${run.durationSeconds / 60}m ${run.durationSeconds % 60}s", 290f, yPos, paint)
            canvas.drawText(run.avgPace, 380f, yPos, paint)
            canvas.drawText("${run.calories} kcal", 460f, yPos, paint)
            yPos += 20f
        }

        pdfDocument.finishPage(page)

        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "WagadRun_Report_${System.currentTimeMillis()}.pdf")
        try {
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()
            return file
        } catch (e: IOException) {
            e.printStackTrace()
            pdfDocument.close()
            return null
        }
    }
}
