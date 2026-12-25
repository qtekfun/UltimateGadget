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

import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.SectionLabelStyle
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.groupShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DropdownMenu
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import nodomain.freeyourgadget.gadgetbridge.R
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.LocalUltimatePalette
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.UltimateTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UltimateHomeScreen(
    devices: List<DeviceCardUi>,
    onOpenDevice: (DeviceCardUi) -> Unit,
    onAddDevice: () -> Unit,
    onSortCards: () -> Unit = {},
    onExportImport: () -> Unit = {},
    onPhoneMaps: () -> Unit = {},
    onNotifications: () -> Unit = {},
    onReports: () -> Unit = {},
    onPerformance: () -> Unit = {},
    onSettings: () -> Unit = {},
    onQuit: () -> Unit = {},
) {
    val palette = LocalUltimatePalette.current
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val filtering = searching && query.isNotBlank()
    // The watch in use gets the big card; the list only holds the others, so nothing shows twice.
    val connected = if (filtering) null else devices.firstOrNull { it.connected }
    val shown = if (filtering) {
        devices.filter { it.name.contains(query.trim(), ignoreCase = true) || it.typeName.contains(query.trim(), ignoreCase = true) }
    } else devices.filter { it !== connected }

    Scaffold(
        containerColor = palette.background,
        topBar = {
            TopAppBar(
                title = {
                    if (searching) {
                        androidx.compose.material3.TextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            placeholder = { Text(stringResource(R.string.ult_search)) },
                            colors = androidx.compose.material3.TextFieldDefaults.colors(
                                focusedContainerColor = palette.background,
                                unfocusedContainerColor = palette.background,
                            ),
                        )
                    } else {
                        Text(
                            "UltimateGadget",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { if (searching) query = ""; searching = !searching }) {
                        Icon(
                            if (searching) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = stringResource(R.string.ult_search),
                        )
                    }
                    UltimateOverflowMenu(
                        onSortCards = onSortCards,
                        onExportImport = onExportImport,
                        onPhoneMaps = onPhoneMaps,
                        onNotifications = onNotifications,
                        onReports = onReports,
                        onPerformance = onPerformance,
                        onSettings = onSettings,
                        onQuit = onQuit,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = palette.background,
                    titleContentColor = palette.onSurface,
                    actionIconContentColor = palette.onSurfaceVariant,
                ),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddDevice,
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.ult_add_device), fontWeight = FontWeight.Bold) },
            )
        },
    ) { inner ->
        if (devices.isEmpty()) {
            EmptyState(Modifier.padding(inner))
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = inner.calculateTopPadding(), bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            if (connected != null) {
                item(key = "connected") { DeviceHeader(connected, onClick = { onOpenDevice(connected) }) }
            }
            if (filtering && shown.isEmpty()) {
                item(key = "none") { Text(stringResource(R.string.ult_no_results), color = palette.onSurfaceVariant) }
            }
            if (shown.isNotEmpty()) {
                item(key = "header") {
                    Box(Modifier.padding(top = 6.dp, bottom = 2.dp)) {
                        SectionHeader(stringResource(if (connected != null) R.string.ult_other_devices else R.string.ult_your_devices))
                    }
                }
            }
            itemsIndexed(shown, key = { _, d -> d.address }) { i, d ->
                DeviceCard(d, groupShape(first = i == 0, last = i == shown.lastIndex), onClick = { onOpenDevice(d) })
            }
        }
    }
}

/**
 * Shared ⋮ overflow menu used by the TopAppBar of BOTH home tabs ("Home" / dashboard and
 * "Devices"), so the two menus stay identical. "Ordenar tarjetas" activates the dashboard's
 * card-edit mode (the host switches to the Inicio tab first if needed); the rest open the matching
 * Ultimate activities.
 */
@Composable
fun UltimateOverflowMenu(
    onSortCards: () -> Unit,
    onExportImport: () -> Unit,
    onPhoneMaps: () -> Unit,
    onNotifications: () -> Unit,
    onReports: () -> Unit,
    onPerformance: () -> Unit,
    onSettings: () -> Unit,
    onQuit: () -> Unit = {},
) {
    Box {
        var menuOpen by remember { mutableStateOf(false) }
        IconButton(onClick = { menuOpen = true }) { Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.ult_more)) }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(text = { Text(stringResource(R.string.ult_menu_sort_cards)) }, onClick = { menuOpen = false; onSortCards() })
            DropdownMenuItem(text = { Text(stringResource(R.string.ult_menu_export_import)) }, onClick = { menuOpen = false; onExportImport() })
            DropdownMenuItem(text = { Text(stringResource(R.string.ult_menu_phone_maps)) }, onClick = { menuOpen = false; onPhoneMaps() })
            DropdownMenuItem(text = { Text(stringResource(R.string.ult_menu_notifications)) }, onClick = { menuOpen = false; onNotifications() })
            DropdownMenuItem(text = { Text(stringResource(R.string.ult_menu_reports)) }, onClick = { menuOpen = false; onReports() })
            DropdownMenuItem(text = { Text(stringResource(R.string.ult_menu_performance)) }, onClick = { menuOpen = false; onPerformance() })
            DropdownMenuItem(text = { Text(stringResource(R.string.ult_menu_settings)) }, onClick = { menuOpen = false; onSettings() })
            HorizontalDivider()
            DropdownMenuItem(text = { Text(stringResource(R.string.ult_menu_exit)) }, onClick = { menuOpen = false; onQuit() })
        }
    }
}

@Composable
fun SectionHeader(text: String) {
    val palette = LocalUltimatePalette.current
    Text(
        text,
        style = SectionLabelStyle,
        color = palette.onSurfaceVariant,
        modifier = Modifier.padding(top = 10.dp, bottom = 4.dp, start = 6.dp),
    )
}

@Composable
fun DeviceCard(d: DeviceCardUi, shape: Shape, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(onClick = onClick, shape = shape, color = scheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier.size(48.dp).clip(CircleShape).background(scheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) { DeviceIcon(d.category, tint = scheme.onSecondaryContainer) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    d.name, style = MaterialTheme.typography.titleMedium, color = scheme.onSurface,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusChip(d.stateLabel, d.connected, d.connecting)
                    if (d.batteryLevel in 0..100) BatteryPill(d.batteryLevel)
                }
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = scheme.onSurfaceVariant)
        }
    }
}

/**
 * Device badge icon. Draws the Ultimate per-[DeviceIconCategory] vector
 * ([R.drawable.ic_ultimate_dev_watch_round] and siblings). These vectors are monochrome (white
 * fills with per-path alpha for a light duotone), so `Icon`'s SrcIn [tint] recolours them with the
 * theme accent while preserving the duotone — they read correctly in light, dark, AMOLED and
 * dynamic colour. This replaces the legacy multi-colour GB drawables, whose `?attr/deviceIcon*`
 * fills did not resolve under Compose `painterResource` and came back transparent.
 */
@Composable
fun DeviceIcon(category: DeviceIconCategory, tint: Color, size: androidx.compose.ui.unit.Dp = 28.dp) {
    Icon(
        painter = painterResource(category.iconRes),
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(size),
    )
}

@Composable
fun StatusChip(label: String, connected: Boolean, connecting: Boolean = false) {
    val palette = LocalUltimatePalette.current
    val bg = when {
        connected -> palette.secondaryContainer
        connecting -> palette.tertiary.copy(alpha = 0.20f)
        else -> palette.surfaceHigh
    }
    val fg = when {
        connected -> palette.onSecondaryContainer
        connecting -> palette.tertiary
        else -> palette.onSurfaceVariant
    }
    Row(
        Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (connecting) {
            CircularProgressIndicator(
                modifier = Modifier.size(11.dp),
                strokeWidth = 2.dp,
                color = fg,
            )
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = fg)
    }
}

@Composable
fun BatteryPill(level: Int) {
    val palette = LocalUltimatePalette.current
    val tint = when {
        level <= 15 -> palette.error
        level <= 35 -> palette.tertiary
        else -> palette.secondary
    }
    Row(
        Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(palette.surfaceHigh)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(Icons.Filled.BatteryFull, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Text(
            "$level%",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = palette.onSurface,
        )
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    val palette = LocalUltimatePalette.current
    Column(
        modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(Icons.Filled.Watch, contentDescription = null, tint = palette.onSurfaceVariant, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.ult_no_devices), style = MaterialTheme.typography.titleLarge, color = palette.onSurface)
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.ult_no_devices_sub),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1115L)
@Composable
private fun HomePreview() {
    val sample = listOf(
        DeviceCardUi("A", "HUAWEI WATCH GT Runner 2", "Huawei", "Connected", true, false, 82, "GT Runner 2", R.drawable.ic_device_default, category = DeviceIconCategory.WATCH_ROUND),
        DeviceCardUi("B", "HUAWEI Band 9", "Huawei", "Desconectado", false, false, -1, "Band 9", R.drawable.ic_device_default, category = DeviceIconCategory.BAND),
        DeviceCardUi("C", "HUAWEI FreeBuds 6", "Huawei", "Desconectado", false, false, 40, "FreeBuds 6", R.drawable.ic_device_default, category = DeviceIconCategory.EARBUDS),
    )
    UltimateTheme {
        UltimateHomeScreen(sample, onOpenDevice = {}, onAddDevice = {})
    }
}
