package com.hectorzaga.personaltrove.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

object TroveTheme {
    val colors: TroveCustomColors
        @Composable
        get() = LocalTroveColors.current
}

@Composable
fun PersonalTroveTheme(
    darkTheme: Boolean = true,
    pureBlackOled: Boolean = false,
    dynamicColor: Boolean = false,
    customAccent: Color = SkyAccent,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val isDynamicAvailable = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val dynamicScheme = if (isDynamicAvailable) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else null

    val refSurface = when {
        darkTheme && pureBlackOled -> Color(0xFF0E0E0E)
        darkTheme -> SurfaceCard
        else -> SurfaceCardLight
    }

    val (activeAccent, activeOnAccent) = if (dynamicScheme != null) {
        dynamicScheme.primary to dynamicScheme.onPrimary
    } else {
        customAccent to AccentContrastUtils.pickContrastingOnColor(customAccent)
    }

    val activeAccentContent = AccentContrastUtils.resolveReadableAccentContent(
        accent = activeAccent,
        darkTheme = darkTheme,
        surfaceColor = refSurface
    )

    val customColors = when {
        dynamicScheme != null -> {
            TroveCustomColors(
                canvas = if (darkTheme && pureBlackOled) Color.Black else dynamicScheme.background,
                surfaceCard = if (darkTheme && pureBlackOled) Color(0xFF0E0E0E) else dynamicScheme.surfaceContainer,
                surfaceElevated = dynamicScheme.surfaceContainerHigh,
                outlineGhost = dynamicScheme.outlineVariant,
                textPrimary = dynamicScheme.onBackground,
                textMuted = dynamicScheme.onSurfaceVariant,
                accent = activeAccent,
                onAccent = activeOnAccent,
                accentSoft = activeAccent.copy(alpha = if (darkTheme) 0.22f else 0.14f),
                accentContent = activeAccentContent,
                accentOutline = activeAccentContent,
                isDarkTheme = darkTheme,
                isDynamic = true,
                statusGreen = StatusGreen,
                statusGreenSoft = if (darkTheme) StatusGreenSoft else Color(0xFFDCFCE7),
                statusAmber = if (darkTheme) StatusAmber else StatusAmberLight,
                statusAmberSoft = if (darkTheme) StatusAmberSoft else StatusAmberSoftLight,
                statusRed = if (darkTheme) StatusRed else StatusRedLight,
                statusRedSoft = if (darkTheme) StatusRedSoft else StatusRedSoftLight
            )
        }
        darkTheme -> {
            TroveCustomColors(
                canvas = if (pureBlackOled) Color.Black else CanvasDark,
                surfaceCard = if (pureBlackOled) Color(0xFF0E0E0E) else SurfaceCard,
                surfaceElevated = if (pureBlackOled) Color(0xFF1A1A1A) else SurfaceElevated,
                outlineGhost = OutlineGhost,
                textPrimary = TextPrimary,
                textMuted = TextMuted,
                accent = activeAccent,
                onAccent = activeOnAccent,
                accentSoft = activeAccent.copy(alpha = 0.20f),
                accentContent = activeAccentContent,
                accentOutline = activeAccentContent,
                isDarkTheme = true,
                isDynamic = false,
                statusGreen = StatusGreen,
                statusGreenSoft = StatusGreenSoft,
                statusAmber = StatusAmber,
                statusAmberSoft = StatusAmberSoft,
                statusRed = StatusRed,
                statusRedSoft = StatusRedSoft
            )
        }
        else -> {
            TroveCustomColors(
                canvas = CanvasLight,
                surfaceCard = SurfaceCardLight,
                surfaceElevated = SurfaceElevatedLight,
                outlineGhost = OutlineGhostLight,
                textPrimary = TextPrimaryLight,
                textMuted = TextMutedLight,
                accent = activeAccent,
                onAccent = activeOnAccent,
                accentSoft = activeAccent.copy(alpha = 0.14f),
                accentContent = activeAccentContent,
                accentOutline = activeAccentContent,
                isDarkTheme = false,
                isDynamic = false,
                statusGreen = Color(0xFF16A34A),
                statusGreenSoft = Color(0xFFDCFCE7),
                statusAmber = StatusAmberLight,
                statusAmberSoft = StatusAmberSoftLight,
                statusRed = StatusRedLight,
                statusRedSoft = StatusRedSoftLight
            )
        }
    }

    val colorScheme = if (dynamicScheme != null) {
        if (darkTheme && pureBlackOled) {
            dynamicScheme.copy(background = Color.Black, surface = Color.Black)
        } else {
            dynamicScheme
        }
    } else if (darkTheme) {
        darkColorScheme(
            primary = customColors.accent,
            onPrimary = customColors.onAccent,
            primaryContainer = customColors.accentSoft,
            onPrimaryContainer = customColors.accentContent,
            background = customColors.canvas,
            onBackground = customColors.textPrimary,
            surface = customColors.surfaceCard,
            onSurface = customColors.textPrimary,
            surfaceVariant = customColors.surfaceElevated,
            onSurfaceVariant = customColors.textMuted,
            outline = customColors.outlineGhost
        )
    } else {
        lightColorScheme(
            primary = customColors.accent,
            onPrimary = customColors.onAccent,
            primaryContainer = customColors.accentSoft,
            onPrimaryContainer = customColors.accentContent,
            background = customColors.canvas,
            onBackground = customColors.textPrimary,
            surface = customColors.surfaceCard,
            onSurface = customColors.textPrimary,
            surfaceVariant = customColors.surfaceElevated,
            onSurfaceVariant = customColors.textMuted,
            outline = customColors.outlineGhost
        )
    }

    CompositionLocalProvider(LocalTroveColors provides customColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TroveTypography,
            content = content
        )
    }
}
