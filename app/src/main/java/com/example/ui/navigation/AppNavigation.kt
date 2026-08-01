package com.example.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.ui.screens.*
import com.example.ui.viewmodel.AuditViewModel

@Composable
fun AppNavigation(
    viewModel: AuditViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        NavRoutes.Audits.route,
        NavRoutes.FindingsRegister.route,
        NavRoutes.Templates.route,
        NavRoutes.Settings.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == NavRoutes.Audits.route,
                        onClick = {
                            navController.navigate(NavRoutes.Audits.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Assignment, contentDescription = "Audits") },
                        label = { Text("Audits") },
                        modifier = Modifier.testTag("nav_tab_audits")
                    )

                    NavigationBarItem(
                        selected = currentRoute == NavRoutes.FindingsRegister.route,
                        onClick = {
                            navController.navigate(NavRoutes.FindingsRegister.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.ReportProblem, contentDescription = "Findings") },
                        label = { Text("Findings") },
                        modifier = Modifier.testTag("nav_tab_findings")
                    )

                    NavigationBarItem(
                        selected = currentRoute == NavRoutes.Templates.route,
                        onClick = {
                            navController.navigate(NavRoutes.Templates.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Checklist, contentDescription = "Templates") },
                        label = { Text("Templates") },
                        modifier = Modifier.testTag("nav_tab_templates")
                    )

                    NavigationBarItem(
                        selected = currentRoute == NavRoutes.Settings.route,
                        onClick = {
                            navController.navigate(NavRoutes.Settings.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") },
                        modifier = Modifier.testTag("nav_tab_settings")
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.Audits.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavRoutes.Audits.route) {
                AuditListScreen(
                    viewModel = viewModel,
                    onNavigateToCreate = { navController.navigate(NavRoutes.CreateAudit.route) },
                    onNavigateToDetail = { auditId -> navController.navigate(NavRoutes.AuditDetail.createRoute(auditId)) },
                    onNavigateToPerform = { auditId -> navController.navigate(NavRoutes.PerformAudit.createRoute(auditId)) }
                )
            }

            composable(NavRoutes.CreateAudit.route) {
                CreateAuditScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onAuditCreated = { auditId ->
                        navController.popBackStack()
                        navController.navigate(NavRoutes.PerformAudit.createRoute(auditId))
                    }
                )
            }

            composable(NavRoutes.AuditDetail.route) { backStack ->
                val auditId = backStack.arguments?.getString("auditId") ?: ""
                AuditDetailScreen(
                    auditId = auditId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onPerformAudit = { id -> navController.navigate(NavRoutes.PerformAudit.createRoute(id)) }
                )
            }

            composable(NavRoutes.PerformAudit.route) { backStack ->
                val auditId = backStack.arguments?.getString("auditId") ?: ""
                PerformAuditScreen(
                    auditId = auditId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onFinishAudit = { navController.navigate(NavRoutes.AuditDetail.createRoute(auditId)) {
                        popUpTo(NavRoutes.Audits.route)
                    } }
                )
            }

            composable(NavRoutes.FindingsRegister.route) {
                FindingsRegisterScreen(
                    viewModel = viewModel,
                    onNavigateToDetail = { findingId -> navController.navigate(NavRoutes.FindingDetail.createRoute(findingId)) }
                )
            }

            composable(NavRoutes.FindingDetail.route) { backStack ->
                val findingId = backStack.arguments?.getString("findingId") ?: ""
                FindingDetailScreen(
                    findingId = findingId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(NavRoutes.Templates.route) {
                TemplatesScreen(
                    viewModel = viewModel,
                    onNavigateToCreateTemplate = { navController.navigate("edit_template/new") },
                    onNavigateToEditTemplate = { tplId -> navController.navigate(NavRoutes.EditTemplate.createRoute(tplId)) }
                )
            }

            composable(NavRoutes.EditTemplate.route) { backStack ->
                val tplIdArg = backStack.arguments?.getString("templateId")
                val tplId = if (tplIdArg == "new") null else tplIdArg
                TemplateEditScreen(
                    templateId = tplId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(NavRoutes.Settings.route) {
                SettingsScreen(viewModel = viewModel)
            }
        }
    }
}
