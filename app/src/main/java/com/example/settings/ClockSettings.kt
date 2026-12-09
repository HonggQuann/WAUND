package com.example.settings

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

enum class ClockThemePreset(val id: String) {
    DARK_CLOCK("dark"),
    CLASSIC_CLOCK("classic"),
    MINIMAL_CLOCK("minimal");

    fun next(): ClockThemePreset = when (this) {
        DARK_CLOCK -> CLASSIC_CLOCK
        CLASSIC_CLOCK -> MINIMAL_CLOCK
        MINIMAL_CLOCK -> DARK_CLOCK
    }

    companion object {
        fun fromId(id: String?): ClockThemePreset =
            entries.firstOrNull { it.id == id } ?: DARK_CLOCK
    }
}

enum class CalendarLanguage(val id: String) {
    VIETNAMESE("vi"),
    ENGLISH("en");

    companion object {
        fun fromId(id: String?): CalendarLanguage =
            entries.firstOrNull { it.id == id } ?: VIETNAMESE
    }
}

data class ResolvedClockPalette(
    val background: Color,
    val clockDigits: Color,
    val gregorian: Color,
    val lunar: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val onSurface: Color,
    val onSurfaceMuted: Color,
    val accent: Color,
)

data class ClockSettings(
    val themePreset: ClockThemePreset = ClockThemePreset.DARK_CLOCK,
    val showGregorianDate: Boolean = true,
    val showLunarDate: Boolean = true,
    val calendarLanguage: CalendarLanguage = CalendarLanguage.VIETNAMESE,
    val clockFontScale: Float = 1.0f,
    val keepScreenOn: Boolean = true,
    val useSystemBrightness: Boolean = true,
    val screenBrightness: Float = 0.75f,
    val oledBurnInShift: Boolean = false,
    val lockLandscape: Boolean = true,
    val launchOnBoot: Boolean = false,
    val customClockColorArgb: Long? = null,
    val customGregorianColorArgb: Long? = null,
    val customLunarColorArgb: Long? = null,
) {
    fun hasCustomColors(): Boolean =
        customClockColorArgb != null ||
            customGregorianColorArgb != null ||
            customLunarColorArgb != null

    fun defaultPalette(): ResolvedClockPalette = when (themePreset) {
        ClockThemePreset.DARK_CLOCK -> ResolvedClockPalette(
            background = Color(0xFF000000),
            clockDigits = Color(0xFFFFFFFF),
            gregorian = Color(0xFFF3F4F6),
            lunar = Color(0xFFF5C451),
            surface = Color(0xFF121215),
            surfaceVariant = Color(0xFF1D1D22),
            onSurface = Color(0xFFF9FAFB),
            onSurfaceMuted = Color(0xFF9CA3AF),
            accent = Color(0xFFF5C451),
        )

        ClockThemePreset.CLASSIC_CLOCK -> ResolvedClockPalette(
            background = Color(0xFF081224),
            clockDigits = Color(0xFF7DD3FC),
            gregorian = Color(0xFFF8FAFC),
            lunar = Color(0xFFFBBF24),
            surface = Color(0xFF0F1E38),
            surfaceVariant = Color(0xFF162A4D),
            onSurface = Color(0xFFF8FAFC),
            onSurfaceMuted = Color(0xFF94A3B8),
            accent = Color(0xFF7DD3FC),
        )

        ClockThemePreset.MINIMAL_CLOCK -> ResolvedClockPalette(
            background = Color(0xFF000000),
            clockDigits = Color(0xFFFFFFFF),
            gregorian = Color(0xFFE4E4E7),
            lunar = Color(0xFFA1A1AA),
            surface = Color(0xFF111113),
            surfaceVariant = Color(0xFF1C1C1F),
            onSurface = Color(0xFFFAFAFA),
            onSurfaceMuted = Color(0xFFA1A1AA),
            accent = Color(0xFFFFFFFF),
        )
    }

    fun resolvedPalette(): ResolvedClockPalette {
        val base = defaultPalette()
        return base.copy(
            clockDigits = customClockColorArgb?.let { Color(it.toInt()) } ?: base.clockDigits,
            gregorian = customGregorianColorArgb?.let { Color(it.toInt()) } ?: base.gregorian,
            lunar = customLunarColorArgb?.let { Color(it.toInt()) } ?: base.lunar,
        )
    }

    companion object {
        val ColorSwatches: List<Color> = listOf(
            Color(0xFFFFFFFF), // Pure White
            Color(0xFFF5C451), // Warm Gold
            Color(0xFFFBBF24), // Amber Gold
            Color(0xFF7DD3FC), // Sky Blue
            Color(0xFF38BDF8), // Electric Cyan
            Color(0xFF6EE7B7), // Mint Jade
            Color(0xFFFCA5A5), // Soft Coral
            Color(0xFFE4E4E7), // Silver Mist
            Color(0xFFFDE68A), // Pale Champagne
            Color(0xFFD8B4FE), // Soft Lavender
        )

        fun colorToLong(color: Color): Long = color.toArgb().toLong() and 0xFFFFFFFFL
    }
}
