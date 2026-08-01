package com.example.ui.navigation

sealed class NavRoutes(val route: String) {
    data object Audits : NavRoutes("audits")
    data object CreateAudit : NavRoutes("create_audit")
    data object AuditDetail : NavRoutes("audit_detail/{auditId}") {
        fun createRoute(auditId: String) = "audit_detail/$auditId"
    }
    data object PerformAudit : NavRoutes("perform_audit/{auditId}") {
        fun createRoute(auditId: String) = "perform_audit/$auditId"
    }
    data object FindingsRegister : NavRoutes("findings_register")
    data object FindingDetail : NavRoutes("finding_detail/{findingId}") {
        fun createRoute(findingId: String) = "finding_detail/$findingId"
    }
    data object Templates : NavRoutes("templates")
    data object EditTemplate : NavRoutes("edit_template/{templateId}") {
        fun createRoute(templateId: String) = "edit_template/$templateId"
    }
    data object Settings : NavRoutes("settings")
}
