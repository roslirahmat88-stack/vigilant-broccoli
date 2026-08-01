package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.*

@Composable
fun ConformityBadge(
    result: ConformityResult?,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, label) = when (result) {
        ConformityResult.CONFORMING -> Triple(ConformingGreen.copy(alpha = 0.15f), ConformingGreen, "CONFORMING")
        ConformityResult.MAJOR_NC -> Triple(MajorNCRed.copy(alpha = 0.15f), MajorNCRed, "MAJOR NC")
        ConformityResult.MINOR_NC -> Triple(MinorNCOrange.copy(alpha = 0.15f), MinorNCOrange, "MINOR NC")
        ConformityResult.OBSERVATION -> Triple(ObservationYellow.copy(alpha = 0.15f), AmberOnContainer, "OBSERVATION")
        ConformityResult.OFI -> Triple(OfiBlue.copy(alpha = 0.15f), OfiBlue, "OFI")
        ConformityResult.NOT_APPLICABLE -> Triple(NotApplicableGray.copy(alpha = 0.15f), NotApplicableGray, "N/A")
        null -> Triple(Color.LightGray.copy(alpha = 0.3f), Color.DarkGray, "UNASSESSED")
    }

    Box(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun FindingStatusBadge(
    status: FindingStatus,
    isOverdue: Boolean = false,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = if (isOverdue && status != FindingStatus.CLOSED) {
        Pair(MajorNCRed.copy(alpha = 0.2f), MajorNCRed)
    } else {
        when (status) {
            FindingStatus.OPEN -> Pair(StatusOpen.copy(alpha = 0.15f), StatusOpen)
            FindingStatus.IN_PROGRESS -> Pair(StatusInProgress.copy(alpha = 0.15f), StatusInProgress)
            FindingStatus.AWAITING_VERIFICATION -> Pair(StatusAwaitingVerification.copy(alpha = 0.15f), StatusAwaitingVerification)
            FindingStatus.CLOSED -> Pair(StatusClosed.copy(alpha = 0.15f), StatusClosed)
        }
    }

    val labelText = if (isOverdue && status != FindingStatus.CLOSED) "OVERDUE (${status.label})" else status.label.uppercase()

    Box(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = labelText,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SeverityBadge(
    severity: Severity,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (severity) {
        Severity.MAJOR_NC -> Pair(MajorNCRed.copy(alpha = 0.15f), MajorNCRed)
        Severity.MINOR_NC -> Pair(MinorNCOrange.copy(alpha = 0.15f), MinorNCOrange)
        Severity.OBSERVATION -> Pair(ObservationYellow.copy(alpha = 0.15f), AmberOnContainer)
    }

    Box(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = severity.label.uppercase(),
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun AuditStatusBadge(
    status: AuditStatus,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (status) {
        AuditStatus.PLANNED -> Pair(Color(0xFFE2E8F0), Color(0xFF475569))
        AuditStatus.IN_PROGRESS -> Pair(NavyContainer, NavyPrimary)
        AuditStatus.COMPLETED -> Pair(ConformingGreen.copy(alpha = 0.15f), ConformingGreen)
    }

    Box(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.label.uppercase(),
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
