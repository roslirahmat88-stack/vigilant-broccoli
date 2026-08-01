package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Audit
import com.example.data.model.AuditStatus
import com.example.data.model.ConformityResult
import com.example.ui.components.AuditStatusBadge
import com.example.ui.viewmodel.AuditViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditListScreen(
    viewModel: AuditViewModel,
    onNavigateToCreate: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToPerform: (String) -> Unit
) {
    val filteredAudits by viewModel.filteredAudits.collectAsState()
    val searchQuery by viewModel.auditSearchQuery.collectAsState()
    val statusFilter by viewModel.auditStatusFilter.collectAsState()

    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Audit Register & Inspections", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToCreate,
                icon = { Icon(Icons.Default.Add, contentDescription = "New Audit") },
                text = { Text("Start Audit") },
                modifier = Modifier.testTag("start_audit_fab")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Search field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.auditSearchQuery.value = it },
                label = { Text("Search audits, auditees, standards...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.auditSearchQuery.value = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("audit_search_input"),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Tabs
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = statusFilter == null,
                    onClick = { viewModel.auditStatusFilter.value = null },
                    label = { Text("All") }
                )
                AuditStatus.entries.forEach { status ->
                    FilterChip(
                        selected = statusFilter == status,
                        onClick = { viewModel.auditStatusFilter.value = status },
                        label = { Text(status.label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredAudits.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Assignment,
                            contentDescription = "Empty",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isNotBlank()) "No audits match search" else "No audits created yet",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tap 'Start Audit' below to launch a new checklist evaluation",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredAudits, key = { it.id }) { audit ->
                        AuditCardItem(
                            audit = audit,
                            dateFormat = dateFormat,
                            onCardClick = { onNavigateToDetail(audit.id) },
                            onPerformClick = { onNavigateToPerform(audit.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditCardItem(
    audit: Audit,
    dateFormat: SimpleDateFormat,
    onCardClick: () -> Unit,
    onPerformClick: () -> Unit
) {
    val evaluatedCount = audit.checklistResults.count { it.conformityResult != null }
    val totalCount = audit.checklistResults.size
    val ncCount = audit.checklistResults.count {
        it.conformityResult == ConformityResult.MAJOR_NC ||
        it.conformityResult == ConformityResult.MINOR_NC ||
        it.conformityResult == ConformityResult.OBSERVATION
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = audit.reference,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                AuditStatusBadge(status = audit.status)
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${audit.auditType.label} • ${audit.criteriaStandard}",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Auditee: ${audit.auditee.ifEmpty { "Unspecified" }} | Auditor: ${audit.leadAuditor}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (audit.locationLabel.isNotEmpty()) {
                Text(
                    text = "Location: ${audit.locationLabel}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Progress: $evaluatedCount/$totalCount items evaluated ($ncCount findings)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (ncCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )

                Button(
                    onClick = onPerformClick,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = if (audit.status == AuditStatus.COMPLETED) Icons.Default.Visibility else Icons.Default.PlayArrow,
                        contentDescription = "Action",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (audit.status == AuditStatus.COMPLETED) "Review" else "Conduct Audit",
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
