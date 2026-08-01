package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ConformityResult
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConformitySelector(
    selectedResult: ConformityResult?,
    onSelect: (ConformityResult) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ConformityResult.entries.forEach { option ->
            val isSelected = selectedResult == option
            val optionColor = when (option) {
                ConformityResult.CONFORMING -> ConformingGreen
                ConformityResult.MAJOR_NC -> MajorNCRed
                ConformityResult.MINOR_NC -> MinorNCOrange
                ConformityResult.OBSERVATION -> ObservationYellow
                ConformityResult.OFI -> OfiBlue
                ConformityResult.NOT_APPLICABLE -> NotApplicableGray
            }

            Surface(
                onClick = { onSelect(option) },
                shape = RoundedCornerShape(8.dp),
                color = if (isSelected) optionColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) optionColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                ),
                modifier = Modifier.testTag("conformity_btn_${option.name}")
            ) {
                Text(
                    text = option.label,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) optionColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
    }
}
