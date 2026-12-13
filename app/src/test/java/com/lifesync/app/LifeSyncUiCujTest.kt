package com.lifesync.app

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LifeSyncUiCujTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val isVerticalLazyList = hasScrollToNodeAction() and
        SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)

    @Test
    fun `today hub quick save, hydration, and settings reminders dialog work`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_settings_button").assertIsDisplayed()

        composeRule.onNode(isVerticalLazyList).performScrollToIndex(1)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_quick_save_5").performClick()
        composeRule.waitForIdle()

        composeRule.onNode(isVerticalLazyList).performScrollToIndex(2)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("water_plus_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNode(isVerticalLazyList).performScrollToIndex(0)
        composeRule.onNodeWithTag("today_settings_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_daily_reminder_switch").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_fasting_reminder_switch").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_save_button").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `calendar tab creates and displays an event`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_calendar").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("calendar_add_event_fab").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("event_title_input").performTextInput("Morning Run")
        composeRule.onNodeWithTag("event_save_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNode(isVerticalLazyList).performScrollToNode(hasText("Morning Run"))
        composeRule.onNodeWithText("Morning Run").assertIsDisplayed()
    }

    @Test
    fun `savings tab logs custom entry cleanly`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_savings").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("savings_add_fab").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("savings_amount_input").performTextInput("12")
        composeRule.onNodeWithTag("savings_note_input").performTextInput("Home espresso")
        composeRule.onNodeWithTag("savings_save_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNode(isVerticalLazyList).performScrollToNode(hasText("Home espresso"))
        composeRule.onNodeWithText("Home espresso").assertIsDisplayed()
    }

    @Test
    fun `wellness tab logs weight and starts and ends a fast cleanly`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_wellness").performClick()
        composeRule.waitForIdle()

        // Weight sub-tab
        composeRule.onNodeWithTag("wellness_tab_weight").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("weight_log_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("weight_value_input").performTextInput("71.5")
        composeRule.onNodeWithTag("weight_note_input").performTextInput("Morning check")
        composeRule.onNodeWithTag("weight_save_button").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 3000L) {
            composeRule.onAllNodesWithText("71.5 kg", substring = true).fetchSemanticsNodes().isNotEmpty()
        }

        // Fasting sub-tab: swipe up moderately so fast action button is centered above bottom dock
        composeRule.onNodeWithTag("wellness_tab_fasting").performClick()
        composeRule.waitForIdle()
        composeRule.onNode(isVerticalLazyList).performTouchInput {
            swipeUp(startY = bottom * 0.7f, endY = top + 40f)
        }
        composeRule.waitForIdle()

        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithTag("wellness_fast_action_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5000L) {
            Thread.sleep(40L)
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.onAllNodesWithText("End Fasting Window").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("wellness_fast_action_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5000L) {
            Thread.sleep(40L)
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.onAllNodesWithText("End Fasting Window").fetchSemanticsNodes().isEmpty()
        }
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
    }

    @Test
    fun `notes tab creates note and filters with live search`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_notes").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("notes_add_fab").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("note_title_input").performTextInput("Gratitude Log")
        composeRule.onNodeWithTag("note_content_input").performTextInput("Calm and focused day")
        composeRule.onNodeWithTag("note_save_button").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 3000L) {
            composeRule.onAllNodesWithText("Gratitude Log").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("notes_search_input").performTextInput("Gratitude")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Gratitude Log").assertIsDisplayed()
    }

    @Test
    fun `today hub weekly and monthly review card toggles periods cleanly`() {
        composeRule.waitForIdle()
        composeRule.onNode(isVerticalLazyList).performScrollToNode(hasTestTag("review_card"))
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Last 7 days snapshot").assertIsDisplayed()
        composeRule.onNodeWithTag("review_tab_month").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Last 30 days snapshot").assertIsDisplayed()

        composeRule.onNodeWithTag("review_tab_week").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Last 7 days snapshot").assertIsDisplayed()
    }

    @Test
    fun `savings tab creates a named pot and logs a quick contribution`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_savings").performClick()
        composeRule.waitForIdle()

        composeRule.onNode(isVerticalLazyList).performScrollToIndex(3)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("add_pot_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("pot_name_input").performTextInput("Summer Trip")
        composeRule.onNodeWithTag("pot_target_input").performTextInput("500")
        composeRule.onNodeWithTag("pot_initial_input").performTextInput("50")
        composeRule.onNodeWithTag("pot_save_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNode(isVerticalLazyList).performScrollToIndex(3)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Summer Trip").assertIsDisplayed()
        composeRule.onNodeWithText("+$10").performClick()
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 3000L) {
            composeRule.onAllNodesWithText("$60.00 of $500.00", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
    }
}
