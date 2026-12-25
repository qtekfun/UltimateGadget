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
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import nodomain.freeyourgadget.gadgetbridge.R
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.UltimateTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Every option must stay reachable, either as a button or as a row. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h2000dp")
class DeviceScreenUiTest {
    @get:Rule
    val rule = createComposeRule()

    private val tapped = mutableListOf<String>()

    private fun show(options: List<DeviceOptionUi>, battery: Int = 82) = rule.setContent {
        val device = DeviceCardUi("A", "My watch", "Huawei", "Connected", true, false, battery, null, R.drawable.ic_device_default, 0)
        UltimateTheme { UltimateDeviceScreen(device, options, onBack = {}, onOption = { tapped += it.id }) }
    }

    @Test fun everyOptionIsShownOnceAndWorks() {
        val options = listOf("disconnect", "sync", "settings", "golf", "find", "remove", "something_new")
            .map { DeviceOptionUi(it, "title $it", null, section = "S") }
        show(options)
        options.forEach { rule.onNodeWithText(it.title).performClick() }
        assertEquals(options.map { it.id }, tapped)
    }

    @Test fun connectingOffersOnlyToCancel() {
        show(listOf(DeviceOptionUi("disconnect", "Cancel", null), DeviceOptionUi("find", "Find", null, enabled = false)))
        rule.onNodeWithText("Find").assertIsNotEnabled()
        rule.onNodeWithText("Cancel").performClick()
        assertEquals(listOf("disconnect"), tapped)
    }

    @Test fun unknownBatteryIsHidden() {
        show(emptyList(), battery = -1)
        rule.onNodeWithText("My watch").assertExists()
        rule.onAllNodesWithText("% battery").assertCountEquals(0)
    }
}
