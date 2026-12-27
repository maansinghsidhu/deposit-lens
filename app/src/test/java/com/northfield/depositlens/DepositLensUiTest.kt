package com.northfield.depositlens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class DepositLensUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun createUnitInspectRoomAndOpenProSettings() {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("btn_empty_create_unit").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_empty_create_unit").performClick()

        composeRule.onNodeWithTag("input_unit_name").performTextInput("Unit 3A - Maple Lofts")
        composeRule.onNodeWithTag("input_unit_tenant").performTextInput("Sam Rivera")
        composeRule.onNodeWithTag("input_unit_deposit").performTextReplacement("2000")
        composeRule.onNodeWithTag("btn_confirm_create_unit").performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("metric_deposit_held").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("metric_deposit_held").assertIsDisplayed()

        composeRule.onNodeWithTag("timeline_room_list")
            .performScrollToNode(hasTestTag("room_card_living_room"))
        composeRule.onNodeWithTag("room_card_living_room").performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("canvas_split_curtain").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("chip_condition_tenant_damage").performScrollTo().performClick()
        composeRule.onNodeWithTag("input_asset_age_months").performScrollTo().performTextReplacement("18")
        composeRule.onNodeWithTag("input_repair_cost").performScrollTo().performTextReplacement("400")
        composeRule.onNodeWithTag("btn_save_room_audit").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("metric_deductions").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("btn_open_settings").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("switch_pro_preview").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("switch_pro_preview").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_close_settings").performScrollTo().performClick()
    }
}
