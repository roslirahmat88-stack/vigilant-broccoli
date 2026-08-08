package com.oshe.observations.ui.theme

import androidx.compose.ui.graphics.Color
import java.util.Locale

val OshePrimary = Color(0xFF0F6E4F)
val OshePrimaryDark = Color(0xFF0A4D37)
val OsheAmber = Color(0xFFB45309)
val OsheRed = Color(0xFFB3261E)
val OsheGreen = Color(0xFF2E7D32)
val OsheSurfaceLight = Color(0xFFF7FAF8)
val OsheSurfaceDark = Color(0xFF10201A)

fun severityColor(label: String): Color = when (label.lowercase(Locale.ROOT)) {
    "medium" -> OsheAmber
    "low" -> OsheGreen
    "high" -> OsheRed
    else -> OsheAmber
}
