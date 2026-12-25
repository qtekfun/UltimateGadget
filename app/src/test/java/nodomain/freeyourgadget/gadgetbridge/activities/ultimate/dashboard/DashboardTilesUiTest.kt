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
package nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.UltimateTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The home tiles must show real values and never pass a missing one off as a zero. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DashboardTilesUiTest {
    @get:Rule
    val rule = createComposeRule()

    private val sample = SampleHealthRepository().load()

    @Test fun heartAndSpo2AreSeparateTiles() {
        rule.setContent { UltimateTheme { HeartCard(sample.heart) {} } }
        rule.onNodeWithText("72").assertExists()
        rule.onNodeWithText("Resting 58 bpm").assertExists()
        rule.onNodeWithText("97").assertExists()
        rule.onAllNodesWithText("No data yet").assertCountEquals(0)
    }

    @Test fun missingSpo2IsNotShownAsZero() {
        rule.setContent { UltimateTheme { HeartCard(sample.heart!!.copy(spo2 = 0)) {} } }
        rule.onNodeWithText("72").assertExists()
        rule.onAllNodesWithText("No data yet").assertCountEquals(1)
        rule.onAllNodesWithText("0").assertCountEquals(0)
    }

    @Test fun missingStressIsNotShownAsZero() {
        rule.setContent { UltimateTheme { SleepStressCard(sample.sleepStress!!.copy(stressLevel = 0)) {} } }
        rule.onNodeWithText("7h 12m").assertExists()
        rule.onAllNodesWithText("No data yet").assertCountEquals(1)
        rule.onAllNodesWithText("Relaxed").assertCountEquals(0)
    }

    @Test fun everyTileCopesWithNoData() {
        rule.setContent {
            UltimateTheme {
                androidx.compose.foundation.layout.Column {
                    ReadinessCard(null) {}
                    StepsCard(null) {}
                    HeartCard(null) {}
                    SleepStressCard(null) {}
                }
            }
        }
        rule.onAllNodesWithText("No data yet").assertCountEquals(6)
    }

    @Test fun tappingATileOpensItsDetail() {
        var opened = 0
        rule.setContent { UltimateTheme { StepsCard(sample.steps) { opened++ } } }
        rule.onNodeWithText("84% of goal").performClick()
        assertEquals(1, opened)
    }
}
