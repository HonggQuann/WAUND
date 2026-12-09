package com.example

import android.view.WindowManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w840dp-h410dp-land")
class ClockUiRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `clock screen hides seconds swaps time and date sizes and updates from settings`() {
        composeTestRule.waitForIdle()

        val flags = composeTestRule.activity.window.attributes.flags
        assertTrue(
            "FLAG_KEEP_SCREEN_ON should be enabled by default",
            (flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0,
        )

        composeTestRule.onNodeWithTag("clock_ss").assertDoesNotExist()
        composeTestRule.onNodeWithTag("clock_hh_mm").assertIsDisplayed()
        composeTestRule.onNodeWithTag("gregorian_day_of_week").assertIsDisplayed()
        composeTestRule.onNodeWithTag("gregorian_date").assertIsDisplayed()
        composeTestRule.onNodeWithTag("lunar_primary_date").assertIsDisplayed()
        composeTestRule.onNodeWithTag("lunar_canchi_date").assertIsDisplayed()

        // Verify swapped sizing: Gregorian date and Lunar date fontSize exceed HH:mm time fontSize
        val timeResults = mutableListOf<TextLayoutResult>()
        val gregorianResults = mutableListOf<TextLayoutResult>()
        val lunarResults = mutableListOf<TextLayoutResult>()
        composeTestRule.onNodeWithTag("clock_hh_mm").fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult].action?.invoke(timeResults)
        composeTestRule.onNodeWithTag("gregorian_date").fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult].action?.invoke(gregorianResults)
        composeTestRule.onNodeWithTag("lunar_primary_date").fetchSemanticsNode()
            .config[SemanticsActions.GetTextLayoutResult].action?.invoke(lunarResults)

        val timeFontSize = timeResults.first().layoutInput.style.fontSize.value
        val gregorianFontSize = gregorianResults.first().layoutInput.style.fontSize.value
        val lunarFontSize = lunarResults.first().layoutInput.style.fontSize.value
        assertTrue(
            "Expected Gregorian date ($gregorianFontSize sp) > HH:mm time ($timeFontSize sp)",
            gregorianFontSize > timeFontSize * 2f,
        )
        assertTrue(
            "Expected Lunar date ($lunarFontSize sp) > HH:mm time ($timeFontSize sp)",
            lunarFontSize > timeFontSize,
        )

        // Navigate to Settings, switch theme & toggle lunar display off, then return
        composeTestRule.onNodeWithTag("settings_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("theme_card_classic").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("switch_show_lunar").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("back_to_clock_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("clock_hh_mm").assertIsDisplayed()
        composeTestRule.onNodeWithTag("gregorian_date").assertIsDisplayed()
        composeTestRule.onNodeWithTag("lunar_primary_date").assertDoesNotExist()
        composeTestRule.onNodeWithTag("clock_ss").assertDoesNotExist()
    }
}
