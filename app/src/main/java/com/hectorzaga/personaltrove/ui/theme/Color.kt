package com.hectorzaga.personaltrove.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Superficies Oscuras (base Stitch / NFC Bridge)
val CanvasDark = Color(0xFF121212)
val SurfaceCard = Color(0xFF1E1E1E)
val SurfaceElevated = Color(0xFF262626)
val OutlineGhost = Color(0xFF313030)
val OutlineVariant = Color(0xFF474646)

// Tipografía Oscura
val TextPrimary = Color(0xFFF3F0EF)
val TextMuted = Color(0xFFADABAA)

// Superficies Claras
val CanvasLight = Color(0xFFF8F9FA)
val SurfaceCardLight = Color(0xFFFFFFFF)
val SurfaceElevatedLight = Color(0xFFECEEF2)
val OutlineGhostLight = Color(0xFFD8DCE3)
val OutlineVariantLight = Color(0xFFC5CAD4)

// Tipografía Clara
val TextPrimaryLight = Color(0xFF121316)
val TextMutedLight = Color(0xFF5C606B)

// Acentos
val SkyAccent = Color(0xFF38BDF8)
val ElectricBlue = Color(0xFF3B82F6)
val TealAccent = Color(0xFF2DD4BF)
val VioletAccent = Color(0xFF8B5CF6)
val EmeraldAccent = Color(0xFF22C55E)
val AmberAccent = Color(0xFFF59E0B)
val RoseAccent = Color(0xFFF43F5E)

val StatusGreen = Color(0xFF22C55E)
val StatusGreenSoft = Color(0xFF102A1A)
val StatusAmber = Color(0xFFF59E0B)
val StatusAmberLight = Color(0xFFD97706)
val StatusAmberSoft = Color(0xFF2A1F0A)
val StatusAmberSoftLight = Color(0xFFFEF3C7)
val StatusRed = Color(0xFFEF4444)
val StatusRedLight = Color(0xFFDC2626)
val StatusRedSoft = Color(0xFF2D1212)
val StatusRedSoftLight = Color(0xFFFEE2E2)

val AccentPresets: List<Pair<String, Long>> = listOf(
    "Sky" to 0xFF38BDF8L,
    "Electric" to 0xFF3B82F6L,
    "Teal" to 0xFF2DD4BFL,
    "Violet" to 0xFF8B5CF6L,
    "Emerald" to 0xFF22C55EL,
    "Amber" to 0xFFF59E0BL,
    "Rose" to 0xFFF43F5EL
)

@Immutable
data class TroveCustomColors(
    val canvas: Color = CanvasDark,
    val surfaceCard: Color = SurfaceCard,
    val surfaceElevated: Color = SurfaceElevated,
    val outlineGhost: Color = OutlineGhost,
    val textPrimary: Color = TextPrimary,
    val textMuted: Color = TextMuted,
    val accent: Color = SkyAccent,
    val onAccent: Color = Color(0xFF001E2C),
    val accentSoft: Color = SkyAccent.copy(alpha = 0.20f),
    val accentContent: Color = SkyAccent,
    val accentOutline: Color = SkyAccent,
    val isDarkTheme: Boolean = true,
    val isDynamic: Boolean = false,
    val statusGreen: Color = StatusGreen,
    val statusGreenSoft: Color = StatusGreenSoft,
    val statusAmber: Color = StatusAmber,
    val statusAmberSoft: Color = StatusAmberSoft,
    val statusRed: Color = StatusRed,
    val statusRedSoft: Color = StatusRedSoft
)

val LocalTroveColors = staticCompositionLocalOf { TroveCustomColors() }
