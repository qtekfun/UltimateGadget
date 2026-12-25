/*  Copyright (C) 2026 UltimateGadget contributors

    This file is part of Gadgetbridge.

    Gadgetbridge is free software: you can redistribute it and/or modify
    it under the terms of the GNU Affero General Public License as published
    by the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    Gadgetbridge is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU Affero General Public License for more details.

    You should have received a copy of the GNU Affero General Public License
    along with this program.  If not, see <https://www.gnu.org/licenses/>. */
package nodomain.freeyourgadget.gadgetbridge.activities.ultimate.detail

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.DashboardCardId
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.DashboardData
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.HeartData
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.SampleHealthRepository
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.StepsData
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.performance.PerformanceData
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.performance.PerformanceScreen
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.performance.PerformanceUiState
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.performance.TrainingLoadData
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.readiness.ReadinessData
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.readiness.ReadinessDetailScreen
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.UltimateTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The health screens must say how the user is doing, and never invent a value that is missing. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h960dp")
class HealthScreensUiTest {
    @get:Rule
    val rule = createComposeRule()

    private val sample = SampleHealthRepository().load()

    private fun show(card: DashboardCardId, data: DashboardData?) = rule.setContent {
        UltimateTheme { HealthDetailScreen(card, data, emptyList(), loading = false, onBack = {}) }
    }

    private fun steps(today: Int, goal: Int, weekly: List<Int> = listOf(12000, 4000, 10000, today)) =
        sample.copy(steps = StepsData(today, goal, 5.0, 300, weekly))

    @Test fun stepsSayWhatIsLeftAndHowTheWeekWent() {
        show(DashboardCardId.STEPS, steps(8000, 10000))
        rule.onNodeWithText("80% of goal").assertExists()
        rule.onNodeWithText("2,000 steps to go").assertExists()
        rule.onNodeWithText("2 of the last 4 days on goal").assertExists()
    }

    @Test fun reachedGoalIsSaid() {
        show(DashboardCardId.STEPS, steps(11000, 10000))
        rule.onNodeWithText("Goal reached").assertExists()
    }

    @Test fun stepsWithoutGoalOrHistoryDoNotCrash() {
        show(DashboardCardId.STEPS, steps(500, 0, emptyList()))
        rule.onNodeWithText("500").assertExists()
        rule.onAllNodes(hasText("goal", substring = true)).assertCountEquals(0)
    }

    @Test fun missingHeartValuesAreNotZeros() {
        show(DashboardCardId.HEART, sample.copy(heart = HeartData(0, 0, 97, emptyList())))
        rule.onNodeWithText("97").assertExists()
        rule.onAllNodesWithText("No data yet").assertCountEquals(2)
        rule.onAllNodesWithText("0").assertCountEquals(0)
    }

    @Test fun readinessWithoutDataHasNoScoreButCanBeFilledIn() {
        var edits = 0
        rule.setContent {
            UltimateTheme { ReadinessDetailScreen(ReadinessData(null, emptyList(), 0), onBack = {}, onEditManual = { edits++ }) }
        }
        rule.onNodeWithText("Not enough data").assertExists()
        rule.onNodeWithText("What it is based on").assertDoesNotExist()
        rule.onNodeWithText("Log sleep/workout by hand").performClick()
        assertEquals(1, edits)
    }

    @Test fun trainingLoadIsExplainedInWords() {
        val load = TrainingLoadData(400, 250, 1.6, List(28) { it.toDouble() }, 8, true)
        rule.setContent {
            UltimateTheme { PerformanceScreen(PerformanceUiState(false, PerformanceData(null, load, null, null, 185, 35, 55)), onBack = {}) }
        }
        rule.onNodeWithText("Much heavier than you are used to: take it easy").assertExists()
    }
}
