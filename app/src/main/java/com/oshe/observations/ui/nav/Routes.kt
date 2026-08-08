package com.oshe.observations.ui.nav

object Routes {
    const val RECORDS = "records"
    const val CAPTURE = "capture"
    const val ANNOTATE = "annotate"
    const val SETTINGS = "settings"
    const val REGISTER = "register"
    const val CUSTOMIZATION = "customization"
    const val INVESTIGATIONS = "investigations"
    const val CHAT = "chat"

    private const val INVESTIGATION_BASE = "investigation"
    const val INVESTIGATION_DETAIL = "investigation/{investigationId}"
    fun investigationDetail(id: String): String = "$INVESTIGATION_BASE/$id"

    private const val SCENE_CAPTURE_BASE = "scene_capture"
    const val SCENE_CAPTURE = "scene_capture/{investigationId}"
    fun sceneCapture(id: String): String = "$SCENE_CAPTURE_BASE/$id"

    private const val EVIDENCE_BASE = "evidence"
    const val EVIDENCE_ANNOTATE = "evidence/{investigationId}/{photoId}"
    fun evidenceAnnotate(investigationId: String, photoId: String): String =
        "$EVIDENCE_BASE/$investigationId/$photoId"

    private const val DETAIL_BASE = "detail"
    const val DETAIL = "detail/{recordId}"
    fun detail(recordId: String): String = "$DETAIL_BASE/$recordId"
}
