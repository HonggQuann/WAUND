package com.example.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.clockSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lunar_clock_settings"
)

class ClockSettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val SHOW_GREGORIAN = booleanPreferencesKey("show_gregorian")
        val SHOW_LUNAR = booleanPreferencesKey("show_lunar")
        val CALENDAR_LANGUAGE = stringPreferencesKey("calendar_language")
        val CLOCK_FONT_SCALE = floatPreferencesKey("clock_font_scale")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val USE_SYSTEM_BRIGHTNESS = booleanPreferencesKey("use_system_brightness")
        val SCREEN_BRIGHTNESS = floatPreferencesKey("screen_brightness")
        val OLED_BURN_IN_SHIFT = booleanPreferencesKey("oled_burn_in_shift")
        val LOCK_LANDSCAPE = booleanPreferencesKey("lock_landscape")
        val LAUNCH_ON_BOOT = booleanPreferencesKey("launch_on_boot")
        val CUSTOM_CLOCK_COLOR = longPreferencesKey("custom_clock_color")
        val CUSTOM_GREGORIAN_COLOR = longPreferencesKey("custom_gregorian_color")
        val CUSTOM_LUNAR_COLOR = longPreferencesKey("custom_lunar_color")
    }

    val settingsFlow: Flow<ClockSettings> = context.clockSettingsDataStore.data.map { prefs ->
        ClockSettings(
            themePreset = ClockThemePreset.fromId(prefs[Keys.THEME_PRESET]),
            showGregorianDate = prefs[Keys.SHOW_GREGORIAN] ?: true,
            showLunarDate = prefs[Keys.SHOW_LUNAR] ?: true,
            calendarLanguage = CalendarLanguage.fromId(prefs[Keys.CALENDAR_LANGUAGE]),
            clockFontScale = (prefs[Keys.CLOCK_FONT_SCALE] ?: 1.0f).coerceIn(0.75f, 1.25f),
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            useSystemBrightness = prefs[Keys.USE_SYSTEM_BRIGHTNESS] ?: true,
            screenBrightness = (prefs[Keys.SCREEN_BRIGHTNESS] ?: 0.75f).coerceIn(0.02f, 1.0f),
            oledBurnInShift = prefs[Keys.OLED_BURN_IN_SHIFT] ?: false,
            lockLandscape = prefs[Keys.LOCK_LANDSCAPE] ?: true,
            launchOnBoot = prefs[Keys.LAUNCH_ON_BOOT] ?: false,
            customClockColorArgb = prefs[Keys.CUSTOM_CLOCK_COLOR],
            customGregorianColorArgb = prefs[Keys.CUSTOM_GREGORIAN_COLOR],
            customLunarColorArgb = prefs[Keys.CUSTOM_LUNAR_COLOR],
        )
    }

    suspend fun isLaunchOnBootEnabled(): Boolean {
        return context.clockSettingsDataStore.data.first()[Keys.LAUNCH_ON_BOOT] ?: false
    }

    suspend fun setThemePreset(preset: ClockThemePreset) {
        context.clockSettingsDataStore.edit { it[Keys.THEME_PRESET] = preset.id }
    }

    suspend fun setShowGregorianDate(enabled: Boolean) {
        context.clockSettingsDataStore.edit { it[Keys.SHOW_GREGORIAN] = enabled }
    }

    suspend fun setShowLunarDate(enabled: Boolean) {
        context.clockSettingsDataStore.edit { it[Keys.SHOW_LUNAR] = enabled }
    }

    suspend fun setCalendarLanguage(language: CalendarLanguage) {
        context.clockSettingsDataStore.edit { it[Keys.CALENDAR_LANGUAGE] = language.id }
    }

    suspend fun setClockFontScale(scale: Float) {
        context.clockSettingsDataStore.edit { it[Keys.CLOCK_FONT_SCALE] = scale.coerceIn(0.75f, 1.25f) }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.clockSettingsDataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun setUseSystemBrightness(enabled: Boolean) {
        context.clockSettingsDataStore.edit { it[Keys.USE_SYSTEM_BRIGHTNESS] = enabled }
    }

    suspend fun setScreenBrightness(brightness: Float) {
        context.clockSettingsDataStore.edit {
            it[Keys.SCREEN_BRIGHTNESS] = brightness.coerceIn(0.02f, 1.0f)
        }
    }

    suspend fun setOledBurnInShift(enabled: Boolean) {
        context.clockSettingsDataStore.edit { it[Keys.OLED_BURN_IN_SHIFT] = enabled }
    }

    suspend fun setLockLandscape(locked: Boolean) {
        context.clockSettingsDataStore.edit { it[Keys.LOCK_LANDSCAPE] = locked }
    }

    suspend fun setLaunchOnBoot(enabled: Boolean) {
        context.clockSettingsDataStore.edit { it[Keys.LAUNCH_ON_BOOT] = enabled }
    }

    suspend fun setCustomClockColor(argb: Long?) {
        context.clockSettingsDataStore.edit {
            if (argb == null) it.remove(Keys.CUSTOM_CLOCK_COLOR)
            else it[Keys.CUSTOM_CLOCK_COLOR] = argb
        }
    }

    suspend fun setCustomGregorianColor(argb: Long?) {
        context.clockSettingsDataStore.edit {
            if (argb == null) it.remove(Keys.CUSTOM_GREGORIAN_COLOR)
            else it[Keys.CUSTOM_GREGORIAN_COLOR] = argb
        }
    }

    suspend fun setCustomLunarColor(argb: Long?) {
        context.clockSettingsDataStore.edit {
            if (argb == null) it.remove(Keys.CUSTOM_LUNAR_COLOR)
            else it[Keys.CUSTOM_LUNAR_COLOR] = argb
        }
    }

    suspend fun resetCustomColors() {
        context.clockSettingsDataStore.edit {
            it.remove(Keys.CUSTOM_CLOCK_COLOR)
            it.remove(Keys.CUSTOM_GREGORIAN_COLOR)
            it.remove(Keys.CUSTOM_LUNAR_COLOR)
        }
    }
}
