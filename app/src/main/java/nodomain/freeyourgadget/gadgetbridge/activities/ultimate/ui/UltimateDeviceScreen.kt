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

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GolfCourse
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.SatelliteAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import nodomain.freeyourgadget.gadgetbridge.R
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.MetricValue
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.TilePair
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.UltimateTheme

/** Shown as buttons under the header instead of rows in the list. */
private val BUTTON_IDS = setOf("connect", "sync", "disconnect", "find")

private const val LOW_BATTERY = 15

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UltimateDeviceScreen(
    device: DeviceCardUi,
    options: List<DeviceOptionUi>,
    onBack: () -> Unit,
    onOption: (DeviceOptionUi) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Scaffold(
        containerColor = scheme.background,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.ult_back)) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = scheme.background),
            )
        },
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = inner.calculateTopPadding(), bottom = inner.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            item(key = "header") { DeviceHeader(device) }
            item(key = "actions") { DeviceActions(options.filter { it.id in BUTTON_IDS }, onOption) }
            // Group rows by section, keeping the order in which each section first appears.
            options.filter { it.id !in BUTTON_IDS }.groupBy { it.section }.forEach { (section, rows) ->
                if (section.isNotBlank()) item(key = "hdr_$section") {
                    Box(Modifier.padding(top = 6.dp, bottom = 2.dp)) { SectionHeader(section) }
                }
                itemsIndexed(rows, key = { _, opt -> opt.id }) { i, opt ->
                    OptionRow(opt, groupShape(first = i == 0, last = i == rows.lastIndex)) { onOption(opt) }
                }
            }
        }
    }
}

/** Icon, name, state and battery of a watch. Tappable when [onClick] is given. */
@Composable
internal fun DeviceHeader(d: DeviceCardUi, onClick: (() -> Unit)? = null) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(28.dp)
    Surface(
        Modifier.fillMaxWidth().clip(shape).let { if (onClick != null) it.clickable(onClick = onClick) else it },
        shape = shape,
        color = scheme.primaryContainer,
        contentColor = scheme.onPrimaryContainer,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(
                    Modifier.size(72.dp).clip(CircleShape).background(scheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(d.category.iconRes), contentDescription = null, tint = scheme.onPrimary, modifier = Modifier.size(44.dp))
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        d.name,
                        // Balanced lines, so a long name does not leave its last word alone.
                        style = MaterialTheme.typography.headlineSmall.copy(lineBreak = LineBreak.Heading),
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                    Text(if (d.busy) stringResource(R.string.ult_state_syncing) else d.stateLabel, style = MaterialTheme.typography.titleMedium)
                }
            }
            if (d.batteryLevel in 0..100) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MetricValue("${d.batteryLevel}", "% " + stringResource(R.string.ult_battery).lowercase())
                    BatteryBar(d.batteryLevel, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun BatteryBar(level: Int, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Box(modifier.heightIn(min = 14.dp).clip(CircleShape).background(scheme.onPrimaryContainer.copy(alpha = 0.18f))) {
        Box(
            Modifier.fillMaxWidth(level / 100f).heightIn(min = 14.dp).clip(CircleShape)
                .background(if (level <= LOW_BATTERY) scheme.error else scheme.primary),
        )
    }
}

/** What is done most often: one main button, then the rest side by side. */
@Composable
private fun DeviceActions(options: List<DeviceOptionUi>, onOption: (DeviceOptionUi) -> Unit) {
    // While connecting there is neither "connect" nor "sync", so cancelling becomes the main action.
    val main = options.firstOrNull { it.id == "connect" || it.id == "sync" }
        ?: options.firstOrNull { it.id == "disconnect" } ?: return
    val others = options.filter { it !== main }.sortedBy { it.id != "find" }
    Column(Modifier.padding(top = 9.dp, bottom = 5.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { onOption(main) }, enabled = main.enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            ButtonContent(main)
        }
        val secondary: @Composable (DeviceOptionUi, Modifier) -> Unit = { opt, modifier ->
            FilledTonalButton(onClick = { onOption(opt) }, enabled = opt.enabled, modifier = modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                ButtonContent(opt)
            }
        }
        if (others.size == 2) {
            TilePair(first = { secondary(others[0], it) }, second = { secondary(others[1], it) }, minHeight = 52.dp)
        } else {
            others.forEach { secondary(it, Modifier) }
        }
    }
}

@Composable
private fun ButtonContent(opt: DeviceOptionUi) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(optionIcon(opt.id), contentDescription = null, modifier = Modifier.size(20.dp))
        Text(opt.title, style = MaterialTheme.typography.titleMedium)
    }
}

/** Rows of a section read as one block: big outer corners, small ones between rows. */
internal fun groupShape(first: Boolean, last: Boolean): Shape {
    val top = if (first) 24.dp else 6.dp
    val bottom = if (last) 24.dp else 6.dp
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

@Composable
private fun OptionRow(opt: DeviceOptionUi, shape: Shape, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick, enabled = opt.enabled, shape = shape, color = scheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth().alpha(if (opt.enabled) 1f else 0.5f),
    ) {
        Row(
            Modifier.heightIn(min = 68.dp).padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier.size(44.dp).clip(CircleShape)
                    .background(if (opt.destructive) scheme.errorContainer else scheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    optionIcon(opt.id), contentDescription = null, modifier = Modifier.size(24.dp),
                    tint = if (opt.destructive) scheme.onErrorContainer else scheme.onSecondaryContainer,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(opt.title, style = MaterialTheme.typography.titleMedium, color = if (opt.destructive) scheme.error else scheme.onSurface)
                if (opt.subtitle != null) {
                    Text(opt.subtitle, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                }
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = scheme.onSurfaceVariant)
        }
    }
}

private fun optionIcon(id: String): ImageVector = when (id) {
    "connect" -> Icons.Filled.Link
    "disconnect" -> Icons.Filled.LinkOff
    "sync" -> Icons.Filled.Sync
    "find" -> Icons.Filled.NotificationsActive
    "settings" -> Icons.Filled.Settings
    "alarms" -> Icons.Filled.Alarm
    "reminders" -> Icons.Filled.TaskAlt
    "worldclocks" -> Icons.Filled.Public
    "timers" -> Icons.Filled.Timer
    "watchfaces" -> Icons.Filled.Watch
    "music" -> Icons.Filled.MusicNote
    "watchapps" -> Icons.Filled.Apps
    "measure_hr" -> Icons.Filled.Favorite
    "health_measurements" -> Icons.Filled.MonitorHeart
    "maps" -> Icons.Filled.Map
    "routes" -> Icons.Filled.Route
    "golf" -> Icons.Filled.GolfCourse
    "agnss", "agps" -> Icons.Filled.SatelliteAlt
    "poweroff" -> Icons.Filled.PowerSettingsNew
    "remove" -> Icons.Filled.Delete
    else -> Icons.Filled.Tune
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1115L)
@Composable
private fun DeviceScreenPreview() {
    val d = DeviceCardUi("A", "HUAWEI WATCH GT Runner 2", "Huawei", "Connected", true, false, 82, "GT Runner 2", R.drawable.ic_device_default)
    val opts = listOf(
        DeviceOptionUi("disconnect", "Desconectar", "Drop the connection"),
        DeviceOptionUi("settings", "Device settings", "Notifications, alarms, displays…"),
        DeviceOptionUi("maps", "Offline maps", "Install and delete watch maps"),
        DeviceOptionUi("routes", "Rutas", "Send a GPX route"),
        DeviceOptionUi("sync", "Sync activity", "Download new data"),
        DeviceOptionUi("find", "Find device", null),
        DeviceOptionUi("remove", "Remove device", null, destructive = true),
    )
    UltimateTheme { UltimateDeviceScreen(d, opts, onBack = {}, onOption = {}) }
}
