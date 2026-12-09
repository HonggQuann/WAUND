package com.example.ui

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calendar.GregorianDateInfo
import com.example.calendar.VietnameseLunarCalendar
import com.example.calendar.VietnameseLunarDate
import com.example.settings.CalendarLanguage
import com.example.settings.ClockSettings
import com.example.settings.ClockSettingsRepository
import com.example.settings.ClockThemePreset
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar

data class ClockDisplayState(
    val hours: String = "00",
    val minutes: String = "00",
    val gregorian: GregorianDateInfo = GregorianDateInfo(Calendar.WEDNESDAY, 9, 12, 2026),
    val lunar: VietnameseLunarDate = VietnameseLunarCalendar.convertSolarToLunar(9, 12, 2026),
    val burnInOffsetX: Int = 0,
    val burnInOffsetY: Int = 0,
)

class ClockViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ClockSettingsRepository(application)

    val settings: StateFlow<ClockSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ClockSettings(),
    )

    private val _clockState = MutableStateFlow(computeClockState())
    val clockState: StateFlow<ClockDisplayState> = _clockState.asStateFlow()

    private val _isTickerActive = MutableStateFlow(true)

    private var cachedDayKey: Triple<Int, Int, Int>? = null
    private var cachedLunarDate: VietnameseLunarDate? = null

    private val systemTimeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshNow()
        }
    }

    init {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
        }
        ContextCompat.registerReceiver(
            application,
            systemTimeReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )

        // Update strictly on minute boundaries for minimal CPU and battery overhead
        viewModelScope.launch {
            while (isActive) {
                if (_isTickerActive.value) {
                    refreshNow()
                    val now = System.currentTimeMillis()
                    val intervalMs = 60_000L
                    val delayMs = (intervalMs - (now % intervalMs)).coerceAtLeast(16L) + 12L
                    delay(delayMs)
                } else {
                    delay(500L)
                }
            }
        }
    }

    fun setTickerActive(active: Boolean) {
        _isTickerActive.value = active
        if (active) {
            refreshNow()
        }
    }

    fun refreshNow() {
        _clockState.value = computeClockState()
    }

    private fun computeClockState(): ClockDisplayState {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)

        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH) + 1
        val year = cal.get(Calendar.YEAR)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)

        val dayKey = Triple(day, month, year)
        val lunar = if (cachedDayKey == dayKey && cachedLunarDate != null) {
            cachedLunarDate!!
        } else {
            VietnameseLunarCalendar.convertSolarToLunar(day, month, year).also {
                cachedDayKey = dayKey
                cachedLunarDate = it
            }
        }

        // Subtle deterministic 2dp-radius drift changing once per minute when OLED shift is enabled
        val minuteSlot = hour * 60 + minute
        val shiftPattern = arrayOf(-2, -1, 0, 1, 2, 1, 0, -1)
        val offsetX = shiftPattern[minuteSlot % shiftPattern.size]
        val offsetY = shiftPattern[(minuteSlot / 2) % shiftPattern.size]

        return ClockDisplayState(
            hours = hour.toString().padStart(2, '0'),
            minutes = minute.toString().padStart(2, '0'),
            gregorian = GregorianDateInfo(
                dayOfWeekIndex = dayOfWeek,
                day = day,
                month = month,
                year = year,
            ),
            lunar = lunar,
            burnInOffsetX = offsetX,
            burnInOffsetY = offsetY,
        )
    }

    fun cycleTheme() {
        viewModelScope.launch {
            repository.setThemePreset(settings.value.themePreset.next())
        }
    }

    fun setThemePreset(preset: ClockThemePreset) {
        viewModelScope.launch { repository.setThemePreset(preset) }
    }

    fun setShowGregorianDate(enabled: Boolean) {
        viewModelScope.launch { repository.setShowGregorianDate(enabled) }
    }

    fun setShowLunarDate(enabled: Boolean) {
        viewModelScope.launch { repository.setShowLunarDate(enabled) }
    }

    fun setCalendarLanguage(language: CalendarLanguage) {
        viewModelScope.launch { repository.setCalendarLanguage(language) }
    }

    fun setClockFontScale(scale: Float) {
        viewModelScope.launch { repository.setClockFontScale(scale) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { repository.setKeepScreenOn(enabled) }
    }

    fun setUseSystemBrightness(enabled: Boolean) {
        viewModelScope.launch { repository.setUseSystemBrightness(enabled) }
    }

    fun setScreenBrightness(brightness: Float) {
        viewModelScope.launch { repository.setScreenBrightness(brightness) }
    }

    fun setOledBurnInShift(enabled: Boolean) {
        viewModelScope.launch { repository.setOledBurnInShift(enabled) }
    }

    fun setLockLandscape(locked: Boolean) {
        viewModelScope.launch { repository.setLockLandscape(locked) }
    }

    fun setLaunchOnBoot(enabled: Boolean) {
        viewModelScope.launch { repository.setLaunchOnBoot(enabled) }
    }

    fun setCustomClockColor(argb: Long?) {
        viewModelScope.launch { repository.setCustomClockColor(argb) }
    }

    fun setCustomGregorianColor(argb: Long?) {
        viewModelScope.launch { repository.setCustomGregorianColor(argb) }
    }

    fun setCustomLunarColor(argb: Long?) {
        viewModelScope.launch { repository.setCustomLunarColor(argb) }
    }

    fun resetCustomColors() {
        viewModelScope.launch { repository.resetCustomColors() }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            getApplication<Application>().unregisterReceiver(systemTimeReceiver)
        } catch (_: IllegalArgumentException) {
        }
    }
}
