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

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/*
 * Stand-ins for Material 3 Expressive's cookie shape and wavy progress bar: the stable material3
 * keeps those internal, and they are not worth depending on an alpha release.
 */

private const val COOKIE_LOBES = 12
private const val COOKIE_DEPTH = 0.045f

/** A circle with twelve soft lobes. */
internal val CookieShape: Shape = GenericShape { size, _ ->
    val steps = 180
    for (i in 0 until steps) {
        val t = 2 * PI * i / steps
        val r = 1 - COOKIE_DEPTH + COOKIE_DEPTH * cos(COOKIE_LOBES * t)
        val x = (size.width / 2 * (1 + r * sin(t))).toFloat()
        val y = (size.height / 2 * (1 - r * cos(t))).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** Progress as a still wave over a straight track. [progress] is 0..1. */
@Composable
internal fun WavyProgress(progress: Float, color: Color, trackColor: Color, modifier: Modifier = Modifier) {
    val value = progress.coerceIn(0f, 1f)
    Canvas(
        modifier.fillMaxWidth().height(12.dp)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..1f) },
    ) {
        val stroke = 4.dp.toPx()
        val cap = stroke / 2
        val mid = size.height / 2
        val end = cap + (size.width - stroke) * value
        val trackStart = if (value > 0f) end + stroke * 2 else cap
        if (trackStart < size.width - cap) {
            drawLine(trackColor, Offset(trackStart, mid), Offset(size.width - cap, mid), stroke, StrokeCap.Round)
        }
        if (value <= 0f) return@Canvas
        val amplitude = mid - cap
        val wavelength = 24.dp.toPx()
        val wave = Path().apply {
            moveTo(cap, mid)
            var x = cap
            while (x < end) {
                x = (x + 2f).coerceAtMost(end)
                lineTo(x, mid + amplitude * sin(2 * PI * (x - cap) / wavelength).toFloat())
            }
        }
        drawPath(wave, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
