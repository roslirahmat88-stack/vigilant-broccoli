package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DocReview

@Composable
fun DocReviewItemCard(
    doc: DocReview,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = "Document",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = doc.documentTitle.ifEmpty { "Untitled Document" },
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Ref: ${doc.reference.ifEmpty { "N/A" }} | Rev: ${doc.revision.ifEmpty { "1.0" }} | Issued: ${doc.issueDate.ifEmpty { "N/A" }}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatusTag(label = "Current", isChecked = doc.isCurrent)
                StatusTag(label = "Approved", isChecked = doc.isApproved)
                StatusTag(label = "Available", isChecked = doc.isAvailable)
                StatusTag(label = "Controlled", isChecked = doc.isControlled)
            }

            if (doc.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Notes: ${doc.notes}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun StatusTag(label: String, isChecked: Boolean) {
    val color = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = "$label: ${if (isChecked) "Yes" else "No"}",
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun EditDocReviewDialog(
    initialDoc: DocReview?,
    onDismiss: () -> Unit,
    onSave: (DocReview) -> Unit
) {
    var title by remember { mutableStateOf(initialDoc?.documentTitle ?: "") }
    var ref by remember { mutableStateOf(initialDoc?.reference ?: "") }
    var revision by remember { mutableStateOf(initialDoc?.revision ?: "") }
    var issueDate by remember { mutableStateOf(initialDoc?.issueDate ?: "") }
    var isCurrent by remember { mutableStateOf(initialDoc?.isCurrent ?: true) }
    var isApproved by remember { mutableStateOf(initialDoc?.isApproved ?: true) }
    var isAvailable by remember { mutableStateOf(initialDoc?.isAvailable ?: true) }
    var isControlled by remember { mutableStateOf(initialDoc?.isControlled ?: true) }
    var notes by remember { mutableStateOf(initialDoc?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialDoc == null) "Add Document Examined" else "Edit Document Examined") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Document Title") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ref,
                        onValueChange = { ref = it },
                        label = { Text("Doc Ref") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = revision,
                        onValueChange = { revision = it },
                        label = { Text("Revision") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                OutlinedTextField(
                    value = issueDate,
                    onValueChange = { issueDate = it },
                    label = { Text("Issue Date (e.g. 2026-01-15)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text("Verification Criteria:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isCurrent, onCheckedChange = { isCurrent = it })
                    Text("Current Version", fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Checkbox(checked = isApproved, onCheckedChange = { isApproved = it })
                    Text("Approved", fontSize = 12.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isAvailable, onCheckedChange = { isAvailable = it })
                    Text("Available at Point of Use", fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Checkbox(checked = isControlled, onCheckedChange = { isControlled = it })
                    Text("Controlled", fontSize = 12.sp)
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Examination Notes / Discrepancies") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val savedDoc = (initialDoc ?: DocReview()).copy(
                        documentTitle = title,
                        reference = ref,
                        revision = revision,
                        issueDate = issueDate,
                        isCurrent = isCurrent,
                        isApproved = isApproved,
                        isAvailable = isAvailable,
                        isControlled = isControlled,
                        notes = notes
                    )
                    onSave(savedDoc)
                },
                enabled = title.isNotBlank()
            ) {
                Text("Save Document")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
