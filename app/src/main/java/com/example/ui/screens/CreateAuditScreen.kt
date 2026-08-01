package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AuditType
import com.example.data.model.ChecklistTemplate
import com.example.ui.components.LocationPicker
import com.example.ui.viewmodel.AuditViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateAuditScreen(
    viewModel: AuditViewModel,
    onBack: () -> Unit,
    onAuditCreated: (String) -> Unit
) {
    val templates by viewModel.templates.collectAsState()
    val profile by viewModel.auditorProfile.collectAsState()

    var selectedTemplate by remember { mutableStateOf<ChecklistTemplate?>(null) }
    var selectedAuditType by remember { mutableStateOf(AuditType.SITE_FIELD) }
    var criteriaStandard by remember { mutableStateOf("") }
    var scopeStatement by remember { mutableStateOf("") }
    var auditee by remember { mutableStateOf("") }
    var leadAuditor by remember { mutableStateOf(profile.name) }
    var locationLabel by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }

    var templateExpanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(templates) {
        if (selectedTemplate == null && templates.isNotEmpty()) {
            selectedTemplate = templates.first()
            criteriaStandard = templates.first().standardOrCategory
        }
    }

    LaunchedEffect(profile) {
        if (leadAuditor.isBlank()) {
            leadAuditor = profile.name
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Start New Audit") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Audit Setup & Configuration",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Select Checklist Template (Plain OutlinedButton + DropdownMenu per constraint)
            Text("Select Checklist Template:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Box {
                OutlinedButton(
                    onClick = { templateExpanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = selectedTemplate?.name ?: "Choose Template...",
                        modifier = Modifier.weight(1f)
                    )
                }
                DropdownMenu(
                    expanded = templateExpanded,
                    onDismissRequest = { templateExpanded = false }
                ) {
                    templates.forEach { tpl ->
                        DropdownMenuItem(
                            text = { Text("${tpl.name} (${tpl.standardOrCategory})") },
                            onClick = {
                                selectedTemplate = tpl
                                if (criteriaStandard.isBlank()) criteriaStandard = tpl.standardOrCategory
                                templateExpanded = false
                            }
                        )
                    }
                }
            }

            // Audit Type Dropdown
            Text("Audit Type:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Box {
                OutlinedButton(
                    onClick = { typeExpanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = selectedAuditType.label, modifier = Modifier.weight(1f))
                }
                DropdownMenu(
                    expanded = typeExpanded,
                    onDismissRequest = { typeExpanded = false }
                ) {
                    AuditType.entries.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type.label) },
                            onClick = {
                                selectedAuditType = type
                                typeExpanded = false
                            }
                        )
                    }
                }
            }

            // Criteria / Standard
            OutlinedTextField(
                value = criteriaStandard,
                onValueChange = { criteriaStandard = it },
                label = { Text("Criteria / Standard (e.g. ISO 45001:2018, OSHAD)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Auditee (Department / Contractor / Area)
            OutlinedTextField(
                value = auditee,
                onValueChange = { auditee = it },
                label = { Text("Auditee (Department / Contractor / Area)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auditee_input"),
                singleLine = true
            )

            // Scope Statement
            OutlinedTextField(
                value = scopeStatement,
                onValueChange = { scopeStatement = it },
                label = { Text("Scope Statement") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            // Lead Auditor
            OutlinedTextField(
                value = leadAuditor,
                onValueChange = { leadAuditor = it },
                label = { Text("Lead Auditor Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Location & GPS Picker
            LocationPicker(
                locationLabel = locationLabel,
                latitude = latitude,
                longitude = longitude,
                onLocationCaptured = { label, lat, lon ->
                    locationLabel = label
                    latitude = lat
                    longitude = lon
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val template = selectedTemplate ?: return@Button
                    viewModel.createAuditFromTemplate(
                        template = template,
                        auditType = selectedAuditType,
                        criteriaStandard = criteriaStandard,
                        scopeStatement = scopeStatement,
                        auditee = auditee,
                        locationLabel = locationLabel,
                        leadAuditorOverride = leadAuditor
                    ) { createdAudit ->
                        onAuditCreated(createdAudit.id)
                    }
                },
                enabled = selectedTemplate != null && auditee.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("create_audit_submit_btn"),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = "Create")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Launch Audit Evaluation", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
