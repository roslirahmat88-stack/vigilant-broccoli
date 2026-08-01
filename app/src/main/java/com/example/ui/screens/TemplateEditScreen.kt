package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChecklistItem
import com.example.data.model.ChecklistSection
import com.example.data.model.ChecklistTemplate
import com.example.ui.viewmodel.AuditViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateEditScreen(
    templateId: String?,
    viewModel: AuditViewModel,
    onBack: () -> Unit
) {
    val templates by viewModel.templates.collectAsState()
    val existingTemplate = remember(templateId, templates) {
        templates.firstOrNull { it.id == templateId }
    }

    var name by remember(existingTemplate) { mutableStateOf(existingTemplate?.name ?: "") }
    var description by remember(existingTemplate) { mutableStateOf(existingTemplate?.description ?: "") }
    var standardOrCategory by remember(existingTemplate) { mutableStateOf(existingTemplate?.standardOrCategory ?: "") }
    var sections by remember(existingTemplate) { mutableStateOf(existingTemplate?.sections ?: emptyList()) }

    var showAddItemDialog by remember { mutableStateOf(false) }
    var targetSectionId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (existingTemplate == null) "New Checklist Template" else "Edit Template") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            val savedTemplate = ChecklistTemplate(
                                id = existingTemplate?.id ?: UUID.randomUUID().toString(),
                                name = name.ifEmpty { "Custom Checklist" },
                                description = description,
                                standardOrCategory = standardOrCategory,
                                sections = sections,
                                createdAt = existingTemplate?.createdAt ?: System.currentTimeMillis()
                            )
                            viewModel.saveTemplate(savedTemplate)
                            onBack()
                        },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("save_template_btn")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Save", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Template Overview Metadata
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Template Name") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("template_name_input"),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = standardOrCategory,
                    onValueChange = { standardOrCategory = it },
                    label = { Text("Standard / Category (e.g. ISO 45001)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Checklist Sections (${sections.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Button(onClick = {
                    val newSec = ChecklistSection(
                        id = UUID.randomUUID().toString(),
                        sectionTitle = "Section ${sections.size + 1}: New Area",
                        items = emptyList()
                    )
                    sections = sections + newSec
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Section", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Section")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(sections, key = { _, sec -> sec.id }) { sIndex, sec ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = sec.sectionTitle,
                                    onValueChange = { newTitle ->
                                        val updated = sections.toMutableList()
                                        updated[sIndex] = sec.copy(sectionTitle = newTitle)
                                        sections = updated
                                    },
                                    label = { Text("Section Title") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                IconButton(onClick = {
                                    sections = sections.filterIndexed { i, _ -> i != sIndex }
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Section", tint = MaterialTheme.colorScheme.error)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            sec.items.forEachIndexed { iIndex, item ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Clause ${item.clauseRef}: ${item.requirementText}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                            if (item.guidanceNotes.isNotEmpty()) {
                                                Text("Guidance: ${item.guidanceNotes}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        IconButton(onClick = {
                                            val updatedItems = sec.items.filterIndexed { i, _ -> i != iIndex }
                                            val updatedSecs = sections.toMutableList()
                                            updatedSecs[sIndex] = sec.copy(items = updatedItems)
                                            sections = updatedSecs
                                        }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete Item", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }

                            TextButton(onClick = {
                                targetSectionId = sec.id
                                showAddItemDialog = true
                            }) {
                                Icon(Icons.Default.Add, contentDescription = "Add Item", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Requirement Clause Item")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddItemDialog && targetSectionId != null) {
        AddChecklistItemDialog(
            onDismiss = { showAddItemDialog = false },
            onAdd = { newItem ->
                val sIndex = sections.indexOfFirst { it.id == targetSectionId }
                if (sIndex >= 0) {
                    val sec = sections[sIndex]
                    val updatedItems = sec.items + newItem
                    val updatedSecs = sections.toMutableList()
                    updatedSecs[sIndex] = sec.copy(items = updatedItems)
                    sections = updatedSecs
                }
                showAddItemDialog = false
            }
        )
    }
}

@Composable
private fun AddChecklistItemDialog(
    onDismiss: () -> Unit,
    onAdd: (ChecklistItem) -> Unit
) {
    var clauseRef by remember { mutableStateOf("") }
    var requirementText by remember { mutableStateOf("") }
    var guidanceNotes by remember { mutableStateOf("") }
    var isMandatory by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Checklist Requirement Item") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = clauseRef,
                    onValueChange = { clauseRef = it },
                    label = { Text("Clause / Ref (e.g. 4.1 or SEC-01)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = requirementText,
                    onValueChange = { requirementText = it },
                    label = { Text("Requirement Text") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                OutlinedTextField(
                    value = guidanceNotes,
                    onValueChange = { guidanceNotes = it },
                    label = { Text("Auditor Guidance Notes") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isMandatory, onCheckedChange = { isMandatory = it })
                    Text("Mandatory Requirement")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAdd(
                        ChecklistItem(
                            id = UUID.randomUUID().toString(),
                            clauseRef = clauseRef,
                            requirementText = requirementText,
                            guidanceNotes = guidanceNotes,
                            isMandatory = isMandatory
                        )
                    )
                },
                enabled = clauseRef.isNotBlank() && requirementText.isNotBlank()
            ) {
                Text("Add Item")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
