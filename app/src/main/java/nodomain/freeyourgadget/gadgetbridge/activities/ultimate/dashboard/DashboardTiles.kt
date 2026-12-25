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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import nodomain.freeyourgadget.gadgetbridge.R
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.LocalMetricColors
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.MetricTone
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.MetricValueStyle

internal val TileShape = RoundedCornerShape(28.dp)

/** Above this font scale two tiles no longer fit side by side, so pairs are stacked. */
private const val STACK_FONT_SCALE = 1.3f

/** Tone for tiles that do not belong to a health category. */
@Composable
internal fun neutralTone() = MetricTone(
    container = MaterialTheme.colorScheme.surfaceContainerHigh,
    onContainer = MaterialTheme.colorScheme.onSurface,
    accent = MaterialTheme.colorScheme.primary,
)

/** The one tile of the home mosaic: icon and title on top, [content] below; the whole tile is tappable. */
@Composable
internal fun MetricTile(
    title: String,
    icon: ImageVector,
    tone: MetricTone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: String? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = TileShape,
        color = tone.container,
        contentColor = tone.onContainer,
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, contentDescription = null, tint = tone.accent, modifier = Modifier.size(20.dp))
                Text(title, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                if (trailing != null) Text(trailing, style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

/** Two tiles of equal width and height, or stacked when the user's font is large. */
@Composable
internal fun TilePair(
    first: @Composable (Modifier) -> Unit,
    second: @Composable (Modifier) -> Unit,
    minHeight: Dp = 124.dp,
) {
    if (LocalDensity.current.fontScale > STACK_FONT_SCALE) {
        Column(verticalArrangement = Arrangement.spacedBy(TileGap)) {
            first(Modifier)
            second(Modifier)
        }
    } else {
        Row(Modifier.heightIn(min = minHeight).height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(TileGap)) {
            first(Modifier.weight(1f).fillMaxHeight())
            second(Modifier.weight(1f).fillMaxHeight())
        }
    }
}

/** Big number with a small unit on the same baseline. */
@Composable
internal fun MetricValue(value: String, unit: String? = null) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(value, style = MetricValueStyle, modifier = Modifier.alignByBaseline())
        if (unit != null) {
            Text(unit, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium, modifier = Modifier.alignByBaseline())
        }
    }
}

@Composable
internal fun TileNote(text: String) = Text(text, style = MaterialTheme.typography.bodyMedium)

@Composable
internal fun TileNoData(text: String = stringResource(R.string.ult_no_data_yet)) =
    Text(text, style = MaterialTheme.typography.titleMedium)

internal val TileGap = 10.dp

internal object Tones {
    val activity: MetricTone @Composable get() = LocalMetricColors.current.activity
    val heart: MetricTone @Composable get() = LocalMetricColors.current.heart
    val sleep: MetricTone @Composable get() = LocalMetricColors.current.sleep
}
