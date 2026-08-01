package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AuditorProfile
import com.example.data.model.ReportBranding
import com.example.ui.viewmodel.AuditViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: AuditViewModel
) {
    val context = LocalContext.current
    val currentProfile by viewModel.auditorProfile.collectAsState()
    val currentBranding by viewModel.reportBranding.collectAsState()

    // Read settings into local state and write on an explicit Save (No disk I/O on every keystroke)
    var auditorName by remember(currentProfile) { mutableStateOf(currentProfile.name) }
    var badgeId by remember(currentProfile) { mutableStateOf(currentProfile.badgeId) }
    var company by remember(currentProfile) { mutableStateOf(currentProfile.company) }

    var companyName by remember(currentBranding) { mutableStateOf(currentBranding.companyName) }
    var reportTitle by remember(currentBranding) { mutableStateOf(currentBranding.reportTitle) }
    var documentRef by remember(currentBranding) { mutableStateOf(currentBranding.documentRef) }
    var footerText by remember(currentBranding) { mutableStateOf(currentBranding.footerText) }

    var importStatusMessage by remember { mutableStateOf<String?>(null) }

    val jsonImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            runCatching {
                val tempFile = File(context.cacheDir, "temp_import.json")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    tempFile.outputStream().use { output -> input.copyTo(output) }
                }
                viewModel.importBackupFromFile(tempFile) { success ->
                    importStatusMessage = if (success) "Backup restored successfully!" else "Failed to parse backup JSON."
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Auditor Profile", fontWeight = FontWeight.Bold) },
                actions = {
                    Button(
                        onClick = {
                            viewModel.saveAuditorProfile(
                                AuditorProfile(name = auditorName, badgeId = badgeId, company = company)
                            )
                            viewModel.saveReportBranding(
                                ReportBranding(
                                    companyName = companyName,
                                    reportTitle = reportTitle,
                                    documentRef = documentRef,
                                    footerText = footerText
                                )
                            )
                        },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("save_settings_btn")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Save", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save Settings")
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
            // Auditor Profile Section
            Text("Auditor Profile", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(
                text = "Profile details are snapshotted onto audits when created, preserving historical record integrity.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = auditorName,
                        onValueChange = { auditorName = it },
                        label = { Text("Auditor Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auditor_name_input"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = badgeId,
                        onValueChange = { badgeId = it },
                        label = { Text("Employee / Badge ID") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = company,
                        onValueChange = { company = it },
                        label = { Text("Department / Company") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            Divider()

            // Report Branding Section
            Text("PDF & Report Branding", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { companyName = it },
                        label = { Text("Company / Organization Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = reportTitle,
                        onValueChange = { reportTitle = it },
                        label = { Text("Default PDF Report Header Title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = documentRef,
                        onValueChange = { documentRef = it },
                        label = { Text("Document Control Reference") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = footerText,
                        onValueChange = { footerText = it },
                        label = { Text("Report Footer Confidentiality Text") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            Divider()

            // Full System JSON Backup & Restore
            Text("Full System Backup & Migration", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(
                text = "Export or restore all audits, checklist templates, findings register, and settings in a single atomic JSON file.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { viewModel.exportBackup(context) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("export_backup_btn")
                ) {
                    Icon(Icons.Default.FileUpload, contentDescription = "Export")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export JSON Backup")
                }

                OutlinedButton(
                    onClick = { jsonImportLauncher.launch("application/json") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("import_backup_btn")
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = "Import")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Restore Backup")
                }
            }

            importStatusMessage?.let { msg ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = msg,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
