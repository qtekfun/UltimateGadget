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
package nodomain.freeyourgadget.gadgetbridge.activities.ultimate

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.compose.ui.res.stringResource
import nodomain.freeyourgadget.gadgetbridge.GBApplication
import nodomain.freeyourgadget.gadgetbridge.R
import nodomain.freeyourgadget.gadgetbridge.util.GBPrefs
import nodomain.freeyourgadget.gadgetbridge.util.PermissionsUtils
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.CrossDeviceSteps
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.DashboardScreen
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.DashboardViewModel
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.detail.UltimateHealthDetailActivity
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.readiness.ReadinessDetailActivity
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.DashboardCardId
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.LocalUltimatePalette
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.UltimateTheme
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.ui.DeviceCardUi
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.ui.DeviceIconCategory
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.ui.HeroStats
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.ui.UltimateHomeScreen
import nodomain.freeyourgadget.gadgetbridge.impl.GBDevice
import nodomain.freeyourgadget.gadgetbridge.model.ActivityUser
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.HealthUnits
import nodomain.freeyourgadget.gadgetbridge.model.DailyTotals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

/**
 * Host for the new UltimateGadget UI. Bottom nav with two sections:
 *  - "Home": placeholder for the health dashboard (built separately). See [HomeDashboardSlot].
 *  - "Devices": the device list (this file).
 *
 * To plug the dashboard in, replace the body of [HomeDashboardSlot] with the dashboard composable;
 * the theme (UltimateTheme / LocalUltimatePalette) and this host are already set up for it.
 */
class UltimateHomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (runStartupGate()) return

        setContent {
            UltimateTheme {
                val palette = LocalUltimatePalette.current
                var tab by remember { mutableStateOf(0) } // start on the health dashboard
                var devices by remember { mutableStateOf(loadDevices(this)) }

                DisposableEffect(Unit) {
                    val receiver = object : BroadcastReceiver() {
                        override fun onReceive(context: Context, intent: Intent) {
                            devices = loadDevices(this@UltimateHomeActivity)
                        }
                    }
                    val lbm = LocalBroadcastManager.getInstance(this@UltimateHomeActivity)
                    lbm.registerReceiver(receiver, IntentFilter(GBDevice.ACTION_DEVICE_CHANGED))
                    onDispose { lbm.unregisterReceiver(receiver) }
                }

                // Reload the device list whenever we return to the foreground. Deleting a device
                // happens in the device detail screen and does not always fire ACTION_DEVICE_CHANGED,
                // so without this the list kept a stale (just-removed) device until next change.
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner) {
                    val obs = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            devices = loadDevices(this@UltimateHomeActivity)
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(obs)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
                }

                // The dashboard VM is hoisted here (not inside the tab-0 slot) so the shared ⋮ menu
                // on BOTH tabs can drive its edit mode via onSortCards.
                val dashboardVm: DashboardViewModel = viewModel()

                // Overflow-menu callbacks, shared by both tabs so the menu is identical everywhere.
                val onSortCards = { tab = 0; dashboardVm.setEditing(true) }
                val onExportImport = { startActivity(Intent(this@UltimateHomeActivity, nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dataio.UltimateDataIOActivity::class.java)) }
                val onPhoneMaps = { startActivity(Intent(this@UltimateHomeActivity, nodomain.freeyourgadget.gadgetbridge.activities.ultimate.phonemaps.PhoneMapsActivity::class.java)) }
                val onNotifications = { startActivity(nodomain.freeyourgadget.gadgetbridge.activities.ultimate.notifications.UltimateNotificationsActivity.intent(this@UltimateHomeActivity)) }
                val onReports = { startActivity(nodomain.freeyourgadget.gadgetbridge.activities.ultimate.reports.UltimateReportsActivity.intent(this@UltimateHomeActivity)) }
                val onPerformance = { startActivity(nodomain.freeyourgadget.gadgetbridge.activities.ultimate.performance.UltimatePerformanceActivity.intent(this@UltimateHomeActivity)) }
                val onSettings = { startActivity(nodomain.freeyourgadget.gadgetbridge.activities.ultimate.settings.UltimateSettingsActivity.intent(this@UltimateHomeActivity)) }
                // Fully quit: disconnect devices + stop Gadgetbridge services, then close the app.
                val onQuit = { GBApplication.quit(); finishAffinity() }

                Scaffold(
                    containerColor = palette.background,
                    bottomBar = {
                        UltimateBottomBar(tab = tab, onTab = { tab = it })
                    },
                ) { inner ->
                    Box(Modifier.padding(inner)) {
                        when (tab) {
                            0 -> HomeDashboardSlot(
                                vm = dashboardVm,
                                onSortCards = onSortCards,
                                onExportImport = onExportImport,
                                onPhoneMaps = onPhoneMaps,
                                onNotifications = onNotifications,
                                onReports = onReports,
                                onPerformance = onPerformance,
                                onSettings = onSettings,
                                onQuit = onQuit,
                            )
                            2 -> if (TRAINING_TAB_ENABLED) nodomain.freeyourgadget.gadgetbridge.activities.ultimate.training.TrainingHome()
                            else -> UltimateHomeScreen(
                                devices = devices,
                                onOpenDevice = { openDevice(it) },
                                onAddDevice = { startActivity(Intent(this@UltimateHomeActivity, UltimateAddDeviceActivity::class.java)) },
                                onSortCards = onSortCards,
                                onExportImport = onExportImport,
                                onPhoneMaps = onPhoneMaps,
                                onNotifications = onNotifications,
                                onReports = onReports,
                                onPerformance = onPerformance,
                                onSettings = onSettings,
                                onQuit = onQuit,
                                loadHeroStats = { address -> loadHeroStats(this@UltimateHomeActivity, address) },
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * First-run / permission gating, mirroring ControlCenterv2 so the new launcher behaves
     * correctly. Returns true if it redirected to the welcome flow (and finished this activity).
     */
    private fun runStartupGate(): Boolean {
        val prefs = GBApplication.getPrefs()
        if (prefs.getBoolean("first_run", true)) {
            startActivity(nodomain.freeyourgadget.gadgetbridge.activities.ultimate.onboarding.UltimateWelcomeActivity.intent(this))
            finish()
            return true
        }
        if (prefs.getBoolean("permission_pestering", true) && !PermissionsUtils.checkAllPermissions(this)) {
            startActivity(
                nodomain.freeyourgadget.gadgetbridge.activities.ultimate.onboarding.UltimatePermissionsActivity
                    .intent(this, showDoNotAskButton = true),
            )
        }
        GBApplication.deviceService().requestDeviceInfo()
        autoReconnectKnownDevices()
        // Keep data fresh: ask the watch to sync every 5 minutes (batched, connected devices only).
        nodomain.freeyourgadget.gadgetbridge.activities.ultimate.sync.PeriodicSync.schedule(this)
        return false
    }

    /**
     * On launch, reconnect ONLY the single most-recently-connected watch (not every known device),
     * and only if nothing is already connected/connecting.
     *
     * This runs once per activity creation, from [runStartupGate] (called in [onCreate]),
     * deliberately not from onResume, so returning to the app from the background does not
     * trigger a reconnect loop. The per-device [GBPrefs.DEVICE_AUTO_RECONNECT] preference is honoured.
     */
    private fun autoReconnectKnownDevices() {
        val app = application as GBApplication
        val prefs = GBApplication.getPrefs()

        // If something is already connected or mid-connection, don't pull in another device.
        val busy = app.deviceManager.devices.any { it.state != GBDevice.State.NOT_CONNECTED }
        if (busy) return

        val last = app.deviceManager.devices
            .filter { it.deviceCoordinator.isConnectable && prefs.getAutoReconnect(it) }
            .maxByOrNull {
                GBApplication.getDeviceSpecificSharedPrefs(it.address)
                    .getLong(GBPrefs.LAST_CONNECTED_TS, 0L)
            }
            ?: return

        // Connect just the last-used watch.
        GBApplication.deviceService(last).connectAutomatically()
    }

    private fun openDevice(d: DeviceCardUi) {
        val device = findDevice(d.address) ?: return
        val intent = Intent(this, UltimateDeviceActivity::class.java)
        intent.putExtra(GBDevice.EXTRA_DEVICE, device)
        startActivity(intent)
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    private fun findDevice(address: String): GBDevice? =
        (application as GBApplication).deviceManager.devices.firstOrNull { it.address == address }

    companion object {
        fun loadDevices(context: Context): List<DeviceCardUi> {
            val app = context.applicationContext as GBApplication
            return app.deviceManager.devices.map { it.toCardUi(context) }
        }

        /**
         * Loads the live health snapshot shown on the home hero card for [address]. Runs on the IO
         * dispatcher: it reads today's step totals and the most recent heart-rate sample straight
         * from Gadgetbridge's own DB, using the same helpers as the dashboard
         * ([DailyTotals] and the coordinator sample providers). Any unavailable metric is null.
         */
        suspend fun loadHeroStats(context: Context, address: String): HeroStats? =
            withContext(Dispatchers.IO) {
                val app = context.applicationContext as GBApplication
                val device = app.deviceManager.devices.firstOrNull { it.address == address }
                    ?: return@withContext null

                // Summed over every watch worn today, not only the one shown.
                val totals = CrossDeviceSteps.dailyTotals(Calendar.getInstance(), device)
                val steps = totals?.steps?.toInt()?.takeIf { it > 0 }
                // Totals are in centimetres; devices without distance fall back to steps x step length.
                val distanceKm = totals?.let {
                    HealthUnits.distanceKm(it.distanceCm, it.steps, ActivityUser().stepLengthCm)
                }?.takeIf { it > 0.0 }
                val goal = runCatching { ActivityUser().stepsGoal }.getOrNull()?.takeIf { it > 0 }

                val heartRate = runCatching {
                    GBApplication.acquireDB().use { db ->
                        val session = db.daoSession
                        val coordinator = device.deviceCoordinator
                        val now = System.currentTimeMillis()
                        val from = now - 6L * 60 * 60 * 1000
                        val activity = coordinator.getSampleProvider(device, session)
                        val recent = activity
                            ?.getAllActivitySamples((from / 1000).toInt(), (now / 1000).toInt())
                            .orEmpty()
                            .map { it.heartRate }
                            .filter { it in 1..250 }
                        // Nothing in the last 6h: show the most recent reading on record (scan the
                        // day up to the device's latest sample) rather than nothing, so an old but
                        // real bpm is still shown.
                        val lastKnown = recent.lastOrNull() ?: runCatching {
                            val prov = activity ?: return@runCatching null
                            val latest = prov.getLatestActivitySample() ?: return@runCatching null
                            val endTs = latest.timestamp
                            prov.getAllActivitySamples(endTs - 24 * 60 * 60, endTs)
                                .map { it.heartRate }.filter { it in 1..250 }.lastOrNull()
                        }.getOrNull()
                        lastKnown
                            ?: coordinator.getHeartRateRestingSampleProvider(device, session)
                                ?.latestSample?.heartRate?.takeIf { it in 1..250 }
                    }
                }.getOrNull()

                HeroStats(
                    steps = steps,
                    stepsGoal = goal,
                    heartRate = heartRate,
                    distanceKm = distanceKm,
                )
            }
    }
}

/**
 * TODO(dashboard): the health dashboard (built in a separate worktree) replaces this body.
 * Keep the signature trivial so wiring is a one-line swap.
 */
@Composable
private fun HomeDashboardSlot(
    vm: DashboardViewModel,
    onSortCards: () -> Unit,
    onExportImport: () -> Unit,
    onPhoneMaps: () -> Unit,
    onNotifications: () -> Unit,
    onReports: () -> Unit,
    onPerformance: () -> Unit,
    onSettings: () -> Unit,
    onQuit: () -> Unit,
) {
    val context = LocalContext.current
    val state = vm.state.collectAsStateWithLifecycle().value
    DashboardScreen(
        state = state,
        onToggleEditing = { vm.setEditing(!state.editing) },
        onToggleCard = vm::toggleCard,
        onMoveCard = vm::moveCard,
        onOpenDetail = { id ->
            when (id) {
                DashboardCardId.READINESS ->
                    context.startActivity(ReadinessDetailActivity.intent(context))
                DashboardCardId.SLEEP_STRESS ->
                    context.startActivity(nodomain.freeyourgadget.gadgetbridge.activities.ultimate.sleep.UltimateSleepActivity.intent(context))
                else ->
                    context.startActivity(UltimateHealthDetailActivity.intent(context, id))
            }
        },
        onRefresh = { vm.sync() },
        onSortCards = onSortCards,
        onExportImport = onExportImport,
        onPhoneMaps = onPhoneMaps,
        onNotifications = onNotifications,
        onReports = onReports,
        onPerformance = onPerformance,
        onSettings = onSettings,
        onQuit = onQuit,
    )
}

/** Maps a GBDevice to its display model using the real coordinator metadata. */
fun GBDevice.toCardUi(context: Context): DeviceCardUi {
    val coordinator = runCatching { deviceCoordinator }.getOrNull()
    val iconRes = coordinator?.defaultIconResource ?: 0
    val typeName = runCatching {
        coordinator?.deviceNameResource?.takeIf { it != 0 }?.let { context.getString(it) }
    }.getOrNull() ?: (coordinator?.manufacturer ?: "")
    val battery = runCatching { getBatteryLevel(0) }.getOrDefault(-1)
    // Categorise the device from its coordinator class (the package segment names the device
    // family) plus name/model, so the card can draw an Ultimate icon instead of the legacy
    // per-model GB drawable. The GT Runner 2 (HuaweiWatchGTRunner2Coordinator) resolves to
    // WATCH_ROUND; anything unrecognised falls back to GENERIC.
    val model = runCatching { model }.getOrNull()
    val category = DeviceIconCategory.of(
        coordinatorFqcn = coordinator?.javaClass?.name,
        name = aliasOrName ?: name,
        model = model,
    )
    return DeviceCardUi(
        address = address,
        name = aliasOrName ?: name ?: address,
        typeName = typeName,
        stateLabel = getStateString(context),
        connected = isConnected,
        connecting = !isConnected && state != GBDevice.State.NOT_CONNECTED,
        busy = isBusy,
        batteryLevel = if (battery in 0..100) battery else -1,
        model = model,
        iconRes = iconRes,
        accentSeed = address.hashCode(),
        category = category,
        supportsHeartRate = runCatching { coordinator?.supportsHeartRateMeasurement(this) }
            .getOrNull() ?: false,
    )
}

/**
 * The workouts tab is unfinished, so it is hidden from the bottom bar. The screens and their
 * code stay in place: flip this to true to bring the tab back (it keeps index 2).
 */
internal const val TRAINING_TAB_ENABLED = false

/** Bottom navigation of the Ultimate home: Home (0), Devices (1) and, when enabled, Workouts (2). */
@Composable
internal fun UltimateBottomBar(tab: Int, onTab: (Int) -> Unit, trainingEnabled: Boolean = TRAINING_TAB_ENABLED) {
    val palette = LocalUltimatePalette.current
    NavigationBar(containerColor = palette.surface) {
        val itemColors = NavigationBarItemDefaults.colors(
            selectedIconColor = palette.onPrimary,
            selectedTextColor = palette.primary,
            indicatorColor = palette.primary,
            unselectedIconColor = palette.onSurfaceVariant,
            unselectedTextColor = palette.onSurfaceVariant,
        )
        NavigationBarItem(
            selected = tab == 0,
            onClick = { onTab(0) },
            icon = { Icon(Icons.Filled.Favorite, contentDescription = null) },
            label = { Text(stringResource(R.string.ult_tab_home)) },
            colors = itemColors,
        )
        NavigationBarItem(
            selected = tab == 1,
            onClick = { onTab(1) },
            icon = { Icon(Icons.Filled.Watch, contentDescription = null) },
            label = { Text(stringResource(R.string.ult_tab_devices)) },
            colors = itemColors,
        )
        if (trainingEnabled) {
            NavigationBarItem(
                selected = tab == 2,
                onClick = { onTab(2) },
                icon = { Icon(Icons.Filled.FitnessCenter, contentDescription = null) },
                label = { Text(stringResource(R.string.ult_tab_training)) },
                colors = itemColors,
            )
        }
    }
}
