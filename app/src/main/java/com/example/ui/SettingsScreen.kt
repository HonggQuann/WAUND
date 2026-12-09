package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.BrightnessMedium
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.settings.CalendarLanguage
import com.example.settings.ClockSettings
import com.example.settings.ClockThemePreset
import com.example.ui.theme.BeVietnamProFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    clockState: ClockDisplayState,
    settings: ClockSettings,
    onBack: () -> Unit,
    onSelectTheme: (ClockThemePreset) -> Unit,
    onShowGregorianChange: (Boolean) -> Unit,
    onShowLunarChange: (Boolean) -> Unit,
    onLanguageChange: (CalendarLanguage) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onUseSystemBrightnessChange: (Boolean) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onOledShiftChange: (Boolean) -> Unit,
    onLockLandscapeChange: (Boolean) -> Unit,
    onLaunchOnBootChange: (Boolean) -> Unit,
    onCustomClockColorChange: (Long?) -> Unit,
    onCustomGregorianColorChange: (Long?) -> Unit,
    onCustomLunarColorChange: (Long?) -> Unit,
    onResetCustomColors: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = settings.resolvedPalette()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.surface,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                        color = palette.onSurface,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("back_to_clock_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back_to_clock),
                            tint = palette.onSurface,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = palette.surface,
                    titleContentColor = palette.onSurface,
                ),
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val useTwoPane = maxWidth >= 680.dp

            if (useTwoPane) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.38f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.Top,
                    ) {
                        LivePreviewCard(clockState = clockState, settings = settings)
                    }

                    SettingsOptionsList(
                        modifier = Modifier
                            .weight(0.62f)
                            .fillMaxHeight(),
                        settings = settings,
                        onSelectTheme = onSelectTheme,
                        onShowGregorianChange = onShowGregorianChange,
                        onShowLunarChange = onShowLunarChange,
                        onLanguageChange = onLanguageChange,
                        onFontScaleChange = onFontScaleChange,
                        onKeepScreenOnChange = onKeepScreenOnChange,
                        onUseSystemBrightnessChange = onUseSystemBrightnessChange,
                        onBrightnessChange = onBrightnessChange,
                        onOledShiftChange = onOledShiftChange,
                        onLockLandscapeChange = onLockLandscapeChange,
                        onLaunchOnBootChange = onLaunchOnBootChange,
                        onCustomClockColorChange = onCustomClockColorChange,
                        onCustomGregorianColorChange = onCustomGregorianColorChange,
                        onCustomLunarColorChange = onCustomLunarColorChange,
                        onResetCustomColors = onResetCustomColors,
                        includeHeaderPreview = false,
                        clockState = clockState,
                    )
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    SettingsOptionsList(
                        modifier = Modifier
                            .widthIn(max = 620.dp)
                            .fillMaxSize(),
                        settings = settings,
                        onSelectTheme = onSelectTheme,
                        onShowGregorianChange = onShowGregorianChange,
                        onShowLunarChange = onShowLunarChange,
                        onLanguageChange = onLanguageChange,
                        onFontScaleChange = onFontScaleChange,
                        onKeepScreenOnChange = onKeepScreenOnChange,
                        onUseSystemBrightnessChange = onUseSystemBrightnessChange,
                        onBrightnessChange = onBrightnessChange,
                        onOledShiftChange = onOledShiftChange,
                        onLockLandscapeChange = onLockLandscapeChange,
                        onLaunchOnBootChange = onLaunchOnBootChange,
                        onCustomClockColorChange = onCustomClockColorChange,
                        onCustomGregorianColorChange = onCustomGregorianColorChange,
                        onCustomLunarColorChange = onCustomLunarColorChange,
                        onResetCustomColors = onResetCustomColors,
                        includeHeaderPreview = true,
                        clockState = clockState,
                    )
                }
            }
        }
    }
}

@Composable
private fun LivePreviewCard(
    clockState: ClockDisplayState,
    settings: ClockSettings,
) {
    val palette = settings.resolvedPalette()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.preview_header).uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 11.sp,
                letterSpacing = 1.6.sp,
            ),
            color = palette.onSurfaceMuted,
        )
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = palette.background),
            border = BorderStroke(1.dp, palette.onSurfaceMuted.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "${clockState.hours}:${clockState.minutes}",
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (13f * settings.clockFontScale).coerceIn(11f, 17f).sp,
                        letterSpacing = 1.2.sp,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.clockDigits,
                    maxLines = 1,
                )
                if (settings.showGregorianDate) {
                    Spacer(modifier = Modifier.height(6.dp))
                    val dayOfWeekLine = when (settings.calendarLanguage) {
                        CalendarLanguage.VIETNAMESE -> clockState.gregorian.dayOfWeekVietnamese()
                        CalendarLanguage.ENGLISH -> clockState.gregorian.dayOfWeekEnglish()
                    }
                    val dateLine = when (settings.calendarLanguage) {
                        CalendarLanguage.VIETNAMESE -> clockState.gregorian.formatDateVietnamese()
                        CalendarLanguage.ENGLISH -> clockState.gregorian.formatDateEnglish()
                    }
                    Text(
                        text = dayOfWeekLine,
                        style = TextStyle(
                            fontFamily = BeVietnamProFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            letterSpacing = 1.5.sp,
                        ),
                        color = palette.gregorian.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                    Text(
                        text = dateLine,
                        style = TextStyle(
                            fontFamily = BeVietnamProFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (22f * settings.clockFontScale).coerceIn(18f, 28f).sp,
                            letterSpacing = 0.8.sp,
                        ),
                        color = palette.gregorian,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (settings.showLunarDate) {
                    Spacer(modifier = Modifier.height(6.dp))
                    val lunarLine = when (settings.calendarLanguage) {
                        CalendarLanguage.VIETNAMESE -> clockState.lunar.formatVietnamesePrimary()
                        CalendarLanguage.ENGLISH -> clockState.lunar.formatEnglishPrimary()
                    }
                    Text(
                        text = lunarLine,
                        style = TextStyle(
                            fontFamily = BeVietnamProFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                        ),
                        color = palette.lunar,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsOptionsList(
    modifier: Modifier,
    settings: ClockSettings,
    clockState: ClockDisplayState,
    includeHeaderPreview: Boolean,
    onSelectTheme: (ClockThemePreset) -> Unit,
    onShowGregorianChange: (Boolean) -> Unit,
    onShowLunarChange: (Boolean) -> Unit,
    onLanguageChange: (CalendarLanguage) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onUseSystemBrightnessChange: (Boolean) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onOledShiftChange: (Boolean) -> Unit,
    onLockLandscapeChange: (Boolean) -> Unit,
    onLaunchOnBootChange: (Boolean) -> Unit,
    onCustomClockColorChange: (Long?) -> Unit,
    onCustomGregorianColorChange: (Long?) -> Unit,
    onCustomLunarColorChange: (Long?) -> Unit,
    onResetCustomColors: () -> Unit,
) {
    val palette = settings.resolvedPalette()

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (includeHeaderPreview) {
            LivePreviewCard(clockState = clockState, settings = settings)
        }

        // Section 1: Visual Themes
        SettingsSectionCard(
                title = stringResource(R.string.section_themes),
                icon = Icons.Outlined.Palette,
                surfaceColor = palette.surfaceVariant,
                titleColor = palette.accent,
                onSurfaceColor = palette.onSurface,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemePresetRow(
                        preset = ClockThemePreset.DARK_CLOCK,
                        title = stringResource(R.string.theme_dark_title),
                        description = stringResource(R.string.theme_dark_desc),
                        selected = settings.themePreset == ClockThemePreset.DARK_CLOCK,
                        accentColor = palette.accent,
                        onSurfaceColor = palette.onSurface,
                        mutedColor = palette.onSurfaceMuted,
                        onClick = { onSelectTheme(ClockThemePreset.DARK_CLOCK) },
                        testTag = "theme_card_dark",
                    )
                    ThemePresetRow(
                        preset = ClockThemePreset.CLASSIC_CLOCK,
                        title = stringResource(R.string.theme_classic_title),
                        description = stringResource(R.string.theme_classic_desc),
                        selected = settings.themePreset == ClockThemePreset.CLASSIC_CLOCK,
                        accentColor = palette.accent,
                        onSurfaceColor = palette.onSurface,
                        mutedColor = palette.onSurfaceMuted,
                        onClick = { onSelectTheme(ClockThemePreset.CLASSIC_CLOCK) },
                        testTag = "theme_card_classic",
                    )
                    ThemePresetRow(
                        preset = ClockThemePreset.MINIMAL_CLOCK,
                        title = stringResource(R.string.theme_minimal_title),
                        description = stringResource(R.string.theme_minimal_desc),
                        selected = settings.themePreset == ClockThemePreset.MINIMAL_CLOCK,
                        accentColor = palette.accent,
                        onSurfaceColor = palette.onSurface,
                        mutedColor = palette.onSurfaceMuted,
                        onClick = { onSelectTheme(ClockThemePreset.MINIMAL_CLOCK) },
                        testTag = "theme_card_minimal",
                    )
                }
        }

        // Section 2: Display & Calendar
        SettingsSectionCard(
                title = stringResource(R.string.section_display),
                icon = Icons.Outlined.CalendarMonth,
                surfaceColor = palette.surfaceVariant,
                titleColor = palette.accent,
                onSurfaceColor = palette.onSurface,
            ) {
                ToggleRow(
                    title = stringResource(R.string.label_show_gregorian),
                    checked = settings.showGregorianDate,
                    onCheckedChange = onShowGregorianChange,
                    onSurfaceColor = palette.onSurface,
                    mutedColor = palette.onSurfaceMuted,
                    testTag = "switch_show_gregorian",
                )
                HorizontalDivider(color = palette.onSurfaceMuted.copy(alpha = 0.14f))
                ToggleRow(
                    title = stringResource(R.string.label_show_lunar),
                    checked = settings.showLunarDate,
                    onCheckedChange = onShowLunarChange,
                    onSurfaceColor = palette.onSurface,
                    mutedColor = palette.onSurfaceMuted,
                    testTag = "switch_show_lunar",
                )
                HorizontalDivider(color = palette.onSurfaceMuted.copy(alpha = 0.14f))

                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = stringResource(R.string.label_date_language),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.onSurface,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = settings.calendarLanguage == CalendarLanguage.VIETNAMESE,
                            onClick = { onLanguageChange(CalendarLanguage.VIETNAMESE) },
                            label = { Text(stringResource(R.string.lang_vietnamese)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent.copy(alpha = 0.22f),
                                selectedLabelColor = palette.accent,
                            ),
                            modifier = Modifier.testTag("chip_lang_vi"),
                        )
                        FilterChip(
                            selected = settings.calendarLanguage == CalendarLanguage.ENGLISH,
                            onClick = { onLanguageChange(CalendarLanguage.ENGLISH) },
                            label = { Text(stringResource(R.string.lang_english)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent.copy(alpha = 0.22f),
                                selectedLabelColor = palette.accent,
                            ),
                            modifier = Modifier.testTag("chip_lang_en"),
                        )
                    }
                }

                HorizontalDivider(color = palette.onSurfaceMuted.copy(alpha = 0.14f))
                SliderRow(
                    title = stringResource(R.string.label_clock_size),
                    valueLabel = "${(settings.clockFontScale * 100).roundToInt()}%",
                    value = settings.clockFontScale,
                    valueRange = 0.75f..1.25f,
                    onValueChange = onFontScaleChange,
                    accentColor = palette.accent,
                    onSurfaceColor = palette.onSurface,
                    testTag = "slider_font_scale",
                )
        }

        // Section 3: Custom Text Colors
        SettingsSectionCard(
                title = stringResource(R.string.section_colors),
                icon = Icons.Outlined.ColorLens,
                surfaceColor = palette.surfaceVariant,
                titleColor = palette.accent,
                onSurfaceColor = palette.onSurface,
                trailingAction = {
                    if (settings.hasCustomColors()) {
                        TextButton(
                            onClick = onResetCustomColors,
                            modifier = Modifier.testTag("button_reset_colors"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = stringResource(R.string.cd_reset_colors),
                                tint = palette.accent,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.label_reset_colors),
                                color = palette.accent,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            )
                        }
                    }
                },
            ) {
                ColorSwatchPickerRow(
                    label = stringResource(R.string.color_clock_digits),
                    activeColor = palette.clockDigits,
                    onColorSelected = onCustomClockColorChange,
                    onSurfaceColor = palette.onSurface,
                )
                HorizontalDivider(color = palette.onSurfaceMuted.copy(alpha = 0.14f))
                ColorSwatchPickerRow(
                    label = stringResource(R.string.color_gregorian),
                    activeColor = palette.gregorian,
                    onColorSelected = onCustomGregorianColorChange,
                    onSurfaceColor = palette.onSurface,
                )
                HorizontalDivider(color = palette.onSurfaceMuted.copy(alpha = 0.14f))
                ColorSwatchPickerRow(
                    label = stringResource(R.string.color_lunar),
                    activeColor = palette.lunar,
                    onColorSelected = onCustomLunarColorChange,
                    onSurfaceColor = palette.onSurface,
                )
        }

        // Section 4: Always-On & Brightness
        SettingsSectionCard(
                title = stringResource(R.string.section_always_on),
                icon = Icons.Outlined.BrightnessMedium,
                surfaceColor = palette.surfaceVariant,
                titleColor = palette.accent,
                onSurfaceColor = palette.onSurface,
            ) {
                ToggleRow(
                    title = stringResource(R.string.label_keep_screen_on),
                    description = stringResource(R.string.desc_keep_screen_on),
                    checked = settings.keepScreenOn,
                    onCheckedChange = onKeepScreenOnChange,
                    onSurfaceColor = palette.onSurface,
                    mutedColor = palette.onSurfaceMuted,
                    testTag = "switch_keep_screen_on",
                )
                HorizontalDivider(color = palette.onSurfaceMuted.copy(alpha = 0.14f))
                ToggleRow(
                    title = stringResource(R.string.label_use_system_brightness),
                    checked = settings.useSystemBrightness,
                    onCheckedChange = onUseSystemBrightnessChange,
                    onSurfaceColor = palette.onSurface,
                    mutedColor = palette.onSurfaceMuted,
                    testTag = "switch_system_brightness",
                )
                if (!settings.useSystemBrightness) {
                    SliderRow(
                        title = stringResource(R.string.label_screen_brightness),
                        valueLabel = "${(settings.screenBrightness * 100).roundToInt()}%",
                        value = settings.screenBrightness,
                        valueRange = 0.02f..1.0f,
                        onValueChange = onBrightnessChange,
                        accentColor = palette.accent,
                        onSurfaceColor = palette.onSurface,
                        testTag = "slider_brightness",
                    )
                }
                HorizontalDivider(color = palette.onSurfaceMuted.copy(alpha = 0.14f))
                ToggleRow(
                    title = stringResource(R.string.label_oled_shift),
                    description = stringResource(R.string.desc_oled_shift),
                    checked = settings.oledBurnInShift,
                    onCheckedChange = onOledShiftChange,
                    onSurfaceColor = palette.onSurface,
                    mutedColor = palette.onSurfaceMuted,
                    testTag = "switch_oled_shift",
                )
        }

        // Section 5: Orientation & Startup
        SettingsSectionCard(
                title = stringResource(R.string.section_orientation_startup),
                icon = Icons.Outlined.ScreenRotation,
                surfaceColor = palette.surfaceVariant,
                titleColor = palette.accent,
                onSurfaceColor = palette.onSurface,
            ) {
                ToggleRow(
                    title = stringResource(R.string.label_landscape_lock),
                    description = stringResource(R.string.desc_landscape_lock),
                    checked = settings.lockLandscape,
                    onCheckedChange = onLockLandscapeChange,
                    onSurfaceColor = palette.onSurface,
                    mutedColor = palette.onSurfaceMuted,
                    testTag = "switch_lock_landscape",
                )
                HorizontalDivider(color = palette.onSurfaceMuted.copy(alpha = 0.14f))
                ToggleRow(
                    title = stringResource(R.string.label_launch_on_boot),
                    description = stringResource(R.string.desc_launch_on_boot),
                    checked = settings.launchOnBoot,
                    onCheckedChange = onLaunchOnBootChange,
                    onSurfaceColor = palette.onSurface,
                    mutedColor = palette.onSurfaceMuted,
                    leadingIcon = Icons.Outlined.PowerSettingsNew,
                    testTag = "switch_launch_on_boot",
                )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    surfaceColor: Color,
    titleColor: Color,
    onSurfaceColor: Color,
    trailingAction: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = surfaceColor,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = titleColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = onSurfaceColor,
                    )
                }
                if (trailingAction != null) {
                    trailingAction()
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ThemePresetRow(
    preset: ClockThemePreset,
    title: String,
    description: String,
    selected: Boolean,
    accentColor: Color,
    onSurfaceColor: Color,
    mutedColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    val previewPalette = ClockSettings(themePreset = preset).defaultPalette()
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = previewPalette.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accentColor else mutedColor.copy(alpha = 0.22f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Miniature palette swatch badge
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(previewPalette.background)
                    .border(
                        1.dp,
                        mutedColor.copy(alpha = 0.3f),
                        RoundedCornerShape(10.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "12",
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        ),
                        color = previewPalette.clockDigits,
                    )
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(previewPalette.lunar),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                    color = onSurfaceColor,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = mutedColor,
                )
            }

            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = accentColor,
                )
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onSurfaceColor: Color,
    mutedColor: Color,
    description: String? = null,
    leadingIcon: ImageVector? = null,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = mutedColor,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = onSurfaceColor,
            )
            if (description != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = mutedColor,
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun SliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    accentColor: Color,
    onSurfaceColor: Color,
    testTag: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = onSurfaceColor,
            )
            Text(
                text = valueLabel,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                ),
                color = accentColor,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun ColorSwatchPickerRow(
    label: String,
    activeColor: Color,
    onColorSelected: (Long?) -> Unit,
    onSurfaceColor: Color,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = onSurfaceColor,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ClockSettings.ColorSwatches.forEach { swatch ->
                val isSelected =
                    ClockSettings.colorToLong(swatch) == ClockSettings.colorToLong(activeColor)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(swatch)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.25f),
                            shape = CircleShape,
                        )
                        .clickable { onColorSelected(ClockSettings.colorToLong(swatch)) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}
