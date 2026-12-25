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
package nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** One health category's colours: [accent] and [onContainer] are both meant to sit on [container]. */
@Immutable
data class MetricTone(val container: Color, val onContainer: Color, val accent: Color)

/**
 * Fixed colour per health category, so a metric is recognisable by its colour on every screen.
 * Deliberately independent of Material You: the wallpaper must not turn heart rate blue.
 */
@Immutable
data class MetricColors(val activity: MetricTone, val heart: MetricTone, val sleep: MetricTone) {
    companion object {
        val Light = MetricColors(
            activity = MetricTone(Color(0xFFD8E3FF), Color(0xFF0B2A5E), Color(0xFF2E5EAC)),
            heart = MetricTone(Color(0xFFFFDADC), Color(0xFF5A0F1E), Color(0xFFB3263C)),
            sleep = MetricTone(Color(0xFFE6DEFF), Color(0xFF2A1B66), Color(0xFF5B49A8)),
        )
        val Dark = MetricColors(
            activity = MetricTone(Color(0xFF1C3766), Color(0xFFDCE7FF), Color(0xFF8AB4FF)),
            heart = MetricTone(Color(0xFF57202A), Color(0xFFFFDADC), Color(0xFFFF9AA6)),
            sleep = MetricTone(Color(0xFF352C63), Color(0xFFE8E0FF), Color(0xFFC3B5FF)),
        )
    }
}

val LocalMetricColors = staticCompositionLocalOf { MetricColors.Dark }
