package com.hectorzaga.personaltrove.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Utilidades de contraste WCAG 2.1 portadas desde nfc-bridge-android.
 */
object AccentContrastUtils {

    fun relativeLuminance(color: Color): Float {
        fun linearize(c: Float): Float =
            if (c <= 0.03928f) c / 12.92f else ((c + 0.055f) / 1.055f).pow(2.4f)
        return 0.2126f * linearize(color.red) +
            0.7152f * linearize(color.green) +
            0.0722f * linearize(color.blue)
    }

    fun contrastRatio(first: Color, second: Color): Float {
        val l1 = relativeLuminance(first)
        val l2 = relativeLuminance(second)
        return (max(l1, l2) + 0.05f) / (min(l1, l2) + 0.05f)
    }

    fun pickContrastingOnColor(background: Color): Color {
        val luma = 0.299f * background.red + 0.587f * background.green + 0.114f * background.blue
        return if (luma > 0.55f) Color(0xFF101211) else Color.White
    }

    fun resolveReadableAccentContent(
        accent: Color,
        darkTheme: Boolean,
        surfaceColor: Color
    ): Color {
        if (contrastRatio(accent, surfaceColor) >= 3.2f) return accent
        val (h, s, origL) = rgbToHsl(accent.red, accent.green, accent.blue)
        var best = accent
        var bestContrast = contrastRatio(accent, surfaceColor)
        for (step in 1..40) {
            val delta = step * 0.02f
            val candidateL = if (darkTheme) (origL + delta).coerceAtMost(0.92f) else (origL - delta).coerceAtLeast(0.18f)
            val candidate = hslToColor(h, s, candidateL)
            val ratio = contrastRatio(candidate, surfaceColor)
            if (ratio > bestContrast) {
                bestContrast = ratio
                best = candidate
            }
            if (ratio >= 3.65f) return candidate
        }
        return best
    }

    private fun rgbToHsl(r: Float, g: Float, b: Float): Triple<Float, Float, Float> {
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val l = (maxC + minC) / 2f
        if (maxC == minC) return Triple(0f, 0f, l)
        val d = maxC - minC
        val s = if (l > 0.5f) d / (2f - maxC - minC) else d / (maxC + minC)
        val h = when (maxC) {
            r -> ((g - b) / d + (if (g < b) 6f else 0f)) * 60f
            g -> ((b - r) / d + 2f) * 60f
            else -> ((r - g) / d + 4f) * 60f
        }
        return Triple(h, s, l)
    }

    private fun hslToColor(h: Float, s: Float, l: Float): Color {
        val c = (1f - abs(2f * l - 1f)) * s
        val x = c * (1f - abs((h / 60f) % 2f - 1f))
        val m = l - c / 2f
        val (r1, g1, b1) = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        return Color(
            red = (r1 + m).coerceIn(0f, 1f),
            green = (g1 + m).coerceIn(0f, 1f),
            blue = (b1 + m).coerceIn(0f, 1f)
        )
    }
}
