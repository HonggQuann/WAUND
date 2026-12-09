package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrightnessHigh
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
import kotlinx.coroutines.delay
import kotlin.math.min

@Composable
fun ClockScreen(
    clockState: ClockDisplayState,
    settings: ClockSettings,
    onCycleTheme: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = settings.resolvedPalette()
    var controlsRevealed by remember { mutableStateOf(false) }

    LaunchedEffect(controlsRevealed) {
        if (controlsRevealed) {
            delay(4_000L)
            controlsRevealed = false
        }
    }

    val controlBarAlpha by animateFloatAsState(
        targetValue = if (controlsRevealed) 1f else 0.24f,
        animationSpec = tween(durationMillis = 280),
        label = "controlBarAlpha",
    )

    val shiftX = if (settings.oledBurnInShift) clockState.burnInOffsetX.dp else 0.dp
    val shiftY = if (settings.oledBurnInShift) clockState.burnInOffsetY.dp else 0.dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .drawBehind {
                if (settings.themePreset == ClockThemePreset.CLASSIC_CLOCK) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF10254A),
                                palette.background,
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.48f),
                            radius = size.maxDimension * 0.65f,
                        )
                    )
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { controlsRevealed = !controlsRevealed },
                )
            }
            .testTag("clock_root"),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            val availableWidth = maxWidth.value
            val availableHeight = maxHeight.value
            val isLandscape = availableWidth >= availableHeight

            // Swapped hierarchy: Date (day/month/year) is the prominent hero display;
            // Time (HH:mm) is rendered in the compact secondary readout size.
            val scaleFactor = (availableHeight / 380f).coerceIn(0.8f, 1.45f)

            val dateHeightTargetSp = if (isLandscape) {
                availableHeight * 0.21f
            } else {
                availableHeight * 0.11f
            }
            val dateWidthGuardSp = availableWidth / 11.2f
            val baseHeroDateSp = min(dateHeightTargetSp, dateWidthGuardSp).coerceIn(26f, 128f)
            val gregorianSp = (baseHeroDateSp * settings.clockFontScale)
                .coerceAtMost(dateWidthGuardSp * 1.04f)
                .coerceAtLeast(24f)
            val dayOfWeekSp = (gregorianSp * 0.42f).coerceIn(14f, 44f)

            val lunarPrimaryWidthGuardSp = availableWidth / 20.5f
            val lunarPrimarySp = min(gregorianSp * 0.50f, lunarPrimaryWidthGuardSp).coerceIn(16f, 54f)
            val lunarSecondarySp = (gregorianSp * 0.27f).coerceIn(12f, 28f)

            val timeSp = (22f * scaleFactor * settings.clockFontScale).coerceIn(16f, 36f)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(x = shiftX, y = shiftY),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                // 1. Compact 24-hour HH:mm digital time (seconds removed)
                Text(
                    text = "${clockState.hours}:${clockState.minutes}",
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = timeSp.sp,
                        lineHeight = (timeSp * 1.15f).sp,
                        letterSpacing = 2.sp,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.clockDigits,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.testTag("clock_hh_mm"),
                )

                // 2. Extra-large Hero Gregorian Calendar display (day/month/year)
                if (settings.showGregorianDate) {
                    Spacer(modifier = Modifier.height((12f * scaleFactor).dp))
                    val dayOfWeekText = when (settings.calendarLanguage) {
                        CalendarLanguage.VIETNAMESE -> clockState.gregorian.dayOfWeekVietnamese()
                        CalendarLanguage.ENGLISH -> clockState.gregorian.dayOfWeekEnglish()
                    }
                    val gregorianDateText = when (settings.calendarLanguage) {
                        CalendarLanguage.VIETNAMESE -> clockState.gregorian.formatDateVietnamese()
                        CalendarLanguage.ENGLISH -> clockState.gregorian.formatDateEnglish()
                    }

                    Text(
                        text = dayOfWeekText,
                        style = TextStyle(
                            fontFamily = BeVietnamProFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = dayOfWeekSp.sp,
                            letterSpacing = 3.sp,
                        ),
                        color = palette.gregorian.copy(alpha = 0.80f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("gregorian_day_of_week"),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = gregorianDateText,
                        style = TextStyle(
                            fontFamily = BeVietnamProFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = gregorianSp.sp,
                            lineHeight = (gregorianSp * 1.08f).sp,
                            letterSpacing = 1.5.sp,
                        ),
                        color = palette.gregorian,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("gregorian_date"),
                    )
                }

                // 3. Prominent Vietnamese Lunar Calendar display underneath Gregorian date
                if (settings.showLunarDate) {
                    Spacer(modifier = Modifier.height((12f * scaleFactor).dp))
                    val lunarPrimaryText = when (settings.calendarLanguage) {
                        CalendarLanguage.VIETNAMESE -> clockState.lunar.formatVietnamesePrimary()
                        CalendarLanguage.ENGLISH -> clockState.lunar.formatEnglishPrimary()
                    }
                    val lunarCanChiText = when (settings.calendarLanguage) {
                        CalendarLanguage.VIETNAMESE -> clockState.lunar.formatVietnameseCanChiLine()
                        CalendarLanguage.ENGLISH -> clockState.lunar.formatEnglishCanChiLine()
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NightsStay,
                            contentDescription = null,
                            tint = palette.lunar,
                            modifier = Modifier.size((lunarPrimarySp * 0.95f).dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = lunarPrimaryText,
                            style = TextStyle(
                                fontFamily = BeVietnamProFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = lunarPrimarySp.sp,
                                lineHeight = (lunarPrimarySp * 1.12f).sp,
                                letterSpacing = 1.2.sp,
                            ),
                            color = palette.lunar,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("lunar_primary_date"),
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = lunarCanChiText,
                        style = TextStyle(
                            fontFamily = BeVietnamProFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = lunarSecondarySp.sp,
                            letterSpacing = 0.8.sp,
                        ),
                        color = palette.lunar.copy(alpha = 0.84f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("lunar_canchi_date"),
                    )
                }
            }
        }

        // Top-right subtle minimalist floating controls (safe-drawing inset aware)
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(12.dp)
                .alpha(controlBarAlpha),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedVisibility(
                visible = controlsRevealed && settings.keepScreenOn,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.surface.copy(alpha = 0.82f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BrightnessHigh,
                            contentDescription = stringResource(R.string.cd_always_on_active),
                            tint = palette.accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "24/7",
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                            ),
                            color = palette.onSurface,
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = controlsRevealed,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Surface(
                    shape = CircleShape,
                    color = palette.surface.copy(alpha = 0.82f),
                ) {
                    IconButton(
                        onClick = {
                            controlsRevealed = true
                            onCycleTheme()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("cycle_theme_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = stringResource(R.string.cd_cycle_theme),
                            tint = palette.onSurface,
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = palette.surface.copy(alpha = if (controlsRevealed) 0.88f else 0.45f),
            ) {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.cd_open_settings),
                        tint = palette.onSurface,
                    )
                }
            }
        }
    }
}
