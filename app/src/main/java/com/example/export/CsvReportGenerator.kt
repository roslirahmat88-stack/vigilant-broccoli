package com.example.export

import com.example.data.model.Finding
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvReportGenerator {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun generateFindingsCsv(findings: List<Finding>, outputFile: File): File {
        val sb = StringBuilder()
        // UTF-8 BOM for Microsoft Excel compatibility
        sb.append("\uFEFF")

        // Header row
        val headers = listOf(
            "Finding Ref",
            "Source Audit Ref",
            "Clause Ref",
            "Requirement Breached",
            "Description",
            "Objective Evidence",
            "Severity",
            "Status",
            "Overdue",
            "Corrective Action",
            "Action Owner",
            "Target Date",
            "Actual Completion Date",
            "Verified By",
            "Verified Date",
            "Effectiveness Confirmed",
            "Effectiveness Comment",
            "Effectiveness Date"
        )
        sb.append(headers.joinToString(",") { escapeCsv(it) }).append("\r\n")

        val now = System.currentTimeMillis()

        findings.forEach { f ->
            val targetStr = f.targetCompletionDate?.let { dateFormat.format(Date(it)) } ?: ""
            val actualStr = f.actualCompletionDate?.let { dateFormat.format(Date(it)) } ?: ""
            val verifiedStr = f.verifiedDate?.let { dateFormat.format(Date(it)) } ?: ""
            val effectStr = f.effectivenessDate?.let { dateFormat.format(Date(it)) } ?: ""
            val overdueStr = if (f.isOverdue(now)) "YES" else "NO"
            val effectivenessConfirmedStr = when (f.effectivenessConfirmed) {
                true -> "Effective"
                false -> "Not Effective"
                null -> "Pending Check"
            }

            val row = listOf(
                f.reference,
                f.sourceAuditRef,
                f.clauseRef,
                f.requirementBreached,
                f.description,
                f.objectiveEvidence,
                f.severity.label,
                f.status.label,
                overdueStr,
                f.correctiveAction,
                f.actionOwner,
                targetStr,
                actualStr,
                f.verifiedBy,
                verifiedStr,
                effectivenessConfirmedStr,
                f.effectivenessComment,
                effectStr
            )
            sb.append(row.joinToString(",") { escapeCsv(it) }).append("\r\n")
        }

        outputFile.writeText(sb.toString(), Charsets.UTF_8)
        return outputFile
    }

    private fun escapeCsv(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}
