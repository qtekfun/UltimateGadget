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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** Every stand-alone card outside the home mosaic. */
val CardShape = RoundedCornerShape(24.dp)

/** Rows of a section read as one block: big outer corners, small ones between rows. */
internal fun groupShape(first: Boolean, last: Boolean): Shape {
    val top = if (first) 24.dp else 6.dp
    val bottom = if (last) 24.dp else 6.dp
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

/** The gap between rows of a group. */
internal val GroupGap = 3.dp

/** A group whose rows are all composed at once: clipping it gives the outer corners. Use [groupRow] in each row. */
@Composable
internal fun RowGroup(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().clip(CardShape), verticalArrangement = Arrangement.spacedBy(GroupGap), content = content)
}

/** Background of one row inside a [RowGroup]. Goes before any clickable, so the ripple keeps the shape. */
@Composable
internal fun Modifier.groupRow(): Modifier =
    fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(LocalUltimatePalette.current.surfaceContainer)
