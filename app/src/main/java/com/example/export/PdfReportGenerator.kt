package com.example.export

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.model.Audit
import com.example.data.model.ConformityResult
import com.example.data.model.Finding
import com.example.data.model.ReportBranding
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun generateAuditReportPdf(
        audit: Audit,
        branding: ReportBranding,
        findings: List<Finding>,
        outputFile: File
    ): File {
        val pdfDocument = PdfDocument()
        val pageWidth = 595 // A4 width in points
        val pageHeight = 842 // A4 height in points
        val margin = 36f
        val contentWidth = pageWidth - (margin * 2)

        var pageNum = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
        var currentPage = pdfDocument.startPage(pageInfo)
        var canvas = currentPage.canvas

        val titlePaint = TextPaint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 18f
            isFakeBoldText = true
        }

        val subtitlePaint = TextPaint().apply {
            color = Color.parseColor("#1E3A8A")
            textSize = 13f
            isFakeBoldText = true
        }

        val bodyPaint = TextPaint().apply {
            color = Color.parseColor("#334155")
            textSize = 10f
        }

        val boldBodyPaint = TextPaint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 10f
            isFakeBoldText = true
        }

        val linePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }

        var currentY = margin

        fun drawHeaderAndFooter(c: Canvas, pNum: Int) {
            val hPaint = TextPaint().apply {
                color = Color.parseColor("#64748B")
                textSize = 8f
            }
            c.drawText(branding.companyName, margin, 20f, hPaint)
            c.drawText("Doc Ref: ${branding.documentRef}", pageWidth - margin - 100f, 20f, hPaint)
            c.drawLine(margin, 25f, pageWidth - margin, 25f, linePaint)

            c.drawLine(margin, pageHeight - 25f, pageWidth - margin, pageHeight - 25f, linePaint)
            c.drawText(branding.footerText, margin, pageHeight - 12f, hPaint)
            c.drawText("Page $pNum", pageWidth - margin - 30f, pageHeight - 12f, hPaint)
        }

        fun checkPageBreak(requiredHeight: Float) {
            if (currentY + requiredHeight > pageHeight - 40f) {
                drawHeaderAndFooter(canvas, pageNum)
                pdfDocument.finishPage(currentPage)
                pageNum++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
                currentPage = pdfDocument.startPage(pageInfo)
                canvas = currentPage.canvas
                currentY = margin + 10f
                drawHeaderAndFooter(canvas, pageNum)
            }
        }

        drawHeaderAndFooter(canvas, pageNum)
        currentY += 10f

        // Title Block
        canvas.drawText(branding.reportTitle, margin, currentY + 15f, titlePaint)
        currentY += 30f

        val headerDetails = """
            Audit Reference: ${audit.reference}
            Audit Type: ${audit.auditType.label}
            Criteria / Standard: ${audit.criteriaStandard}
            Auditee Area: ${audit.auditee}
            Lead Auditor: ${audit.leadAuditor}
            Planned Date: ${dateFormat.format(Date(audit.plannedDate))}
            Status: ${audit.status.label}
            Location: ${audit.locationLabel.ifEmpty { "Not specified" }}
        """.trimIndent()

        val headerLayout = StaticLayout.Builder.obtain(headerDetails, 0, headerDetails.length, bodyPaint, contentWidth.toInt())
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .build()

        val bgBox = RectF(margin, currentY, pageWidth - margin, currentY + headerLayout.height + 16f)
        canvas.drawRoundRect(bgBox, 8f, 8f, Paint().apply { color = Color.parseColor("#F1F5F9") })

        headerLayout.draw(canvas, margin + 8f, currentY + 8f)
        currentY += headerLayout.height + 28f

        // Scope Statement
        if (audit.scopeStatement.isNotEmpty()) {
            checkPageBreak(40f)
            canvas.drawText("Audit Scope", margin, currentY, subtitlePaint)
            currentY += 16f

            val scopeLayout = StaticLayout.Builder.obtain(audit.scopeStatement, 0, audit.scopeStatement.length, bodyPaint, contentWidth.toInt())
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .build()
            scopeLayout.draw(canvas, margin, currentY)
            currentY += scopeLayout.height + 20f
        }

        // Executive Summary Statistics
        checkPageBreak(80f)
        canvas.drawText("Executive Summary & Pass Rate", margin, currentY, subtitlePaint)
        currentY += 16f

        val total = audit.checklistResults.size
        val evaluated = audit.checklistResults.count { it.conformityResult != null }
        val conforming = audit.checklistResults.count { it.conformityResult == ConformityResult.CONFORMING }
        val majorNc = audit.checklistResults.count { it.conformityResult == ConformityResult.MAJOR_NC }
        val minorNc = audit.checklistResults.count { it.conformityResult == ConformityResult.MINOR_NC }
        val obs = audit.checklistResults.count { it.conformityResult == ConformityResult.OBSERVATION }
        val na = audit.checklistResults.count { it.conformityResult == ConformityResult.NOT_APPLICABLE }

        val evalWithoutNa = total - na
        val passRate = if (evalWithoutNa > 0) (conforming.toFloat() / evalWithoutNa * 100).toInt() else 100

        val statsSummary = "Pass Rate: $passRate%  |  Items Evaluated: $evaluated/$total\n" +
                "Conforming: $conforming  |  Major NC: $majorNc  |  Minor NC: $minorNc  |  Observation: $obs  |  N/A: $na"

        val statsLayout = StaticLayout.Builder.obtain(statsSummary, 0, statsSummary.length, boldBodyPaint, contentWidth.toInt())
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .build()
        statsLayout.draw(canvas, margin, currentY)
        currentY += statsLayout.height + 20f

        // Overall Audit Conclusion
        if (audit.overallConclusion.isNotEmpty()) {
            checkPageBreak(50f)
            canvas.drawText("Overall Conclusion", margin, currentY, subtitlePaint)
            currentY += 16f

            val concLayout = StaticLayout.Builder.obtain(audit.overallConclusion, 0, audit.overallConclusion.length, bodyPaint, contentWidth.toInt())
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .build()
            concLayout.draw(canvas, margin, currentY)
            currentY += concLayout.height + 16f
        }

        // Section by section checklist results
        checkPageBreak(30f)
        canvas.drawText("Detailed Checklist Evaluation", margin, currentY, subtitlePaint)
        currentY += 20f

        audit.checklistResults.forEachIndexed { idx, res ->
            val resultText = res.conformityResult?.label ?: "Unassessed"
            val itemText = "${res.clauseRef} - ${res.requirementText}"
            val evidenceText = "Evidence: ${res.objectiveEvidence.ifEmpty { "None recorded" }}"
            val notesText = if (res.notes.isNotEmpty()) "Notes: ${res.notes}" else ""

            val combined = "$itemText\nResult: $resultText\n$evidenceText${if (notesText.isNotEmpty()) "\n$notesText" else ""}"
            val layout = StaticLayout.Builder.obtain(combined, 0, combined.length, bodyPaint, contentWidth.toInt() - 10)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .build()

            checkPageBreak(layout.height + 16f)

            val resultColor = when (res.conformityResult) {
                ConformityResult.CONFORMING -> "#DCFCE7"
                ConformityResult.MAJOR_NC -> "#FEE2E2"
                ConformityResult.MINOR_NC -> "#FFEDD5"
                ConformityResult.OBSERVATION -> "#FEF9C3"
                ConformityResult.OFI -> "#E0F2FE"
                else -> "#F1F5F9"
            }
            val cardBox = RectF(margin, currentY, pageWidth - margin, currentY + layout.height + 10f)
            canvas.drawRoundRect(cardBox, 4f, 4f, Paint().apply { color = Color.parseColor(resultColor) })

            layout.draw(canvas, margin + 6f, currentY + 5f)
            currentY += layout.height + 16f

            // Photos associated with item
            res.photos.take(2).forEach { photoPath ->
                downscaleBitmap(photoPath, 150, 150)?.let { bmp ->
                    checkPageBreak(160f)
                    canvas.drawBitmap(bmp, margin + 10f, currentY, null)
                    currentY += 160f
                }
            }
        }

        // Sign-off Block
        checkPageBreak(120f)
        canvas.drawText("Audit Sign-off & Authorization", margin, currentY, subtitlePaint)
        currentY += 20f

        canvas.drawLine(margin, currentY + 30f, margin + 200f, currentY + 30f, linePaint)
        canvas.drawText("Lead Auditor Signature", margin, currentY + 44f, bodyPaint)
        canvas.drawText(audit.leadAuditor, margin, currentY + 56f, boldBodyPaint)

        canvas.drawLine(pageWidth - margin - 200f, currentY + 30f, pageWidth - margin, currentY + 30f, linePaint)
        canvas.drawText("Auditee Representative Signature", pageWidth - margin - 200f, currentY + 44f, bodyPaint)
        canvas.drawText(audit.auditee, pageWidth - margin - 200f, currentY + 56f, boldBodyPaint)

        drawHeaderAndFooter(canvas, pageNum)
        pdfDocument.finishPage(currentPage)

        FileOutputStream(outputFile).use { pdfDocument.writeTo(it) }
        pdfDocument.close()
        return outputFile
    }

    fun generateFindingsRegisterPdf(
        findings: List<Finding>,
        branding: ReportBranding,
        outputFile: File
    ): File {
        val pdfDocument = PdfDocument()
        val pageWidth = 842 // A4 Landscape width
        val pageHeight = 595 // A4 Landscape height
        val margin = 36f

        var pageNum = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
        var currentPage = pdfDocument.startPage(pageInfo)
        var canvas = currentPage.canvas

        val titlePaint = TextPaint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 16f
            isFakeBoldText = true
        }

        val headerPaint = TextPaint().apply {
            color = Color.WHITE
            textSize = 9f
            isFakeBoldText = true
        }

        val cellPaint = TextPaint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 8f
        }

        val colWidths = floatArrayOf(80f, 80f, 60f, 180f, 70f, 70f, 80f, 70f, 50f)
        val colHeaders = arrayOf("Finding Ref", "Audit Ref", "Clause", "Requirement / Breached", "Severity", "Status", "Owner", "Target Date", "Overdue")

        var currentY = margin

        fun drawHeaderAndFooter(c: Canvas, pNum: Int) {
            val hPaint = TextPaint().apply {
                color = Color.parseColor("#64748B")
                textSize = 8f
            }
            c.drawText("${branding.companyName} - Cumulative Findings Register", margin, 20f, hPaint)
            c.drawText("Page $pNum", pageWidth - margin - 40f, pageHeight - 15f, hPaint)
        }

        fun drawTableHeader(c: Canvas, y: Float) {
            val hBg = RectF(margin, y, pageWidth - margin, y + 22f)
            c.drawRect(hBg, Paint().apply { color = Color.parseColor("#1E3A8A") })

            var currX = margin + 4f
            for (i in colHeaders.indices) {
                c.drawText(colHeaders[i], currX, y + 15f, headerPaint)
                currX += colWidths[i]
            }
        }

        drawHeaderAndFooter(canvas, pageNum)
        canvas.drawText("Cumulative Findings Register & Track to Closure", margin, currentY + 10f, titlePaint)
        currentY += 28f

        drawTableHeader(canvas, currentY)
        currentY += 22f

        val now = System.currentTimeMillis()

        findings.forEach { f ->
            val targetStr = f.targetCompletionDate?.let { dateFormat.format(Date(it)) } ?: "Unset"
            val isOverdue = f.isOverdue(now)

            val rowData = arrayOf(
                f.reference,
                f.sourceAuditRef,
                f.clauseRef,
                f.requirementBreached,
                f.severity.label,
                f.status.label,
                f.actionOwner.ifEmpty { "Unassigned" },
                targetStr,
                if (isOverdue) "YES" else "NO"
            )

            var maxRowHeight = 20f
            val layouts = mutableListOf<StaticLayout>()
            for (i in rowData.indices) {
                val l = StaticLayout.Builder.obtain(rowData[i], 0, rowData[i].length, cellPaint, (colWidths[i] - 6f).toInt())
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .build()
                layouts.add(l)
                if (l.height + 8f > maxRowHeight) maxRowHeight = (l.height + 8f).toFloat()
            }

            if (currentY + maxRowHeight > pageHeight - 30f) {
                drawHeaderAndFooter(canvas, pageNum)
                pdfDocument.finishPage(currentPage)
                pageNum++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
                currentPage = pdfDocument.startPage(pageInfo)
                canvas = currentPage.canvas
                currentY = 30f
                drawHeaderAndFooter(canvas, pageNum)
                drawTableHeader(canvas, currentY)
                currentY += 22f
            }

            val rowBgColor = if (isOverdue) "#FEE2E2" else "#FFFFFF"
            val rowRect = RectF(margin, currentY, pageWidth - margin, currentY + maxRowHeight)
            canvas.drawRect(rowRect, Paint().apply { color = Color.parseColor(rowBgColor) })
            canvas.drawRect(rowRect, Paint().apply {
                color = Color.parseColor("#E2E8F0")
                style = Paint.Style.STROKE
                strokeWidth = 0.5f
            })

            var currX = margin + 3f
            for (i in layouts.indices) {
                layouts[i].draw(canvas, currX, currentY + 4f)
                currX += colWidths[i]
            }

            currentY += maxRowHeight
        }

        drawHeaderAndFooter(canvas, pageNum)
        pdfDocument.finishPage(currentPage)

        FileOutputStream(outputFile).use { pdfDocument.writeTo(it) }
        pdfDocument.close()
        return outputFile
    }

    private fun StaticLayout.draw(canvas: Canvas, x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        draw(canvas)
        canvas.restore()
    }

    private fun downscaleBitmap(path: String, maxW: Int, maxH: Int): Bitmap? {
        return runCatching {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, options)
            var scale = 1
            while (options.outWidth / scale / 2 >= maxW && options.outHeight / scale / 2 >= maxH) {
                scale *= 2
            }
            val realOptions = BitmapFactory.Options().apply { inSampleSize = scale }
            BitmapFactory.decodeFile(path, realOptions)
        }.getOrNull()
    }
}
