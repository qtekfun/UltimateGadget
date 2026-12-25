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
package nodomain.freeyourgadget.gadgetbridge.activities.ultimate.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import nodomain.freeyourgadget.gadgetbridge.R
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.UltimateTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h960dp")
class DevicesTabUiTest {
    @get:Rule
    val rule = createComposeRule()

    private val opened = mutableListOf<String>()

    private fun device(name: String, state: String, connected: Boolean = false) =
        DeviceCardUi(name, name, "Brand", state, connected, false, 80, null, R.drawable.ic_device_default)

    private fun show(vararg devices: DeviceCardUi) = rule.setContent {
        UltimateTheme { UltimateHomeScreen(devices.toList(), onOpenDevice = { opened += it.name }, onAddDevice = {}) }
    }

    @Test fun connectedWatchIsShownOnceWithItsRealState() {
        show(device("Alpha", "Connecting", connected = true), device("Beta", "Disconnected"))
        rule.onAllNodesWithText("Alpha").assertCountEquals(1)
        rule.onNodeWithText("Connecting").assertExists()
        rule.onNodeWithText("Other devices").assertExists()
        rule.onNodeWithText("Alpha").performClick()
        rule.onNodeWithText("Beta").performClick()
        assertEquals(listOf("Alpha", "Beta"), opened)
    }

    @Test fun withoutAConnectedWatchAllAreListed() {
        show(device("Alpha", "Disconnected"), device("Beta", "Disconnected"))
        rule.onNodeWithText("Your devices").assertExists()
        rule.onNodeWithText("Alpha").assertExists()
        rule.onNodeWithText("Beta").assertExists()
    }

    @Test fun searchAlsoFindsTheConnectedWatch() {
        show(device("Alpha", "Connected", connected = true), device("Beta", "Disconnected"))
        rule.onNodeWithContentDescription("Search").performClick()
        rule.onNode(hasSetTextAction()).performTextInput("alp")
        rule.onAllNodesWithText("Alpha").assertCountEquals(1)
        rule.onNodeWithText("Beta").assertDoesNotExist()
    }
}
