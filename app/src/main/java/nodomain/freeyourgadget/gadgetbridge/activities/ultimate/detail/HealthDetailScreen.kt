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
package nodomain.freeyourgadget.gadgetbridge.activities.ultimate.detail

import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.workout.WorkoutMath
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import nodomain.freeyourgadget.gadgetbridge.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.DayBars
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.DashboardCard
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.DashboardCardId
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.DashboardData
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.MetricValue
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.SectionLabel
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.Sparkline
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.TileGap
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.TileNoData
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.TileNote
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.TilePair
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.Tones
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.WavyProgress
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.health.UltimateHealthMeasurementsActivity
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.MetricTone
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthDetailScreen(
    card: DashboardCardId,
    data: DashboardData?,
    workouts: List<WorkoutRow>,
    loading: Boolean,
    onBack: () -> Unit,
    onOpenWorkout: (WorkoutRow) -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    Scaffold(
        containerColor = scheme.background,
        topBar = {
            TopAppBar(
                title = { Text(titleFor(card), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.ult_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = scheme.background,
                    titleContentColor = scheme.onSurface,
                    navigationIconContentColor = scheme.onSurface,
                ),
            )
        },
    ) { inner ->
        if (loading) {
            Box(Modifier.fillMaxSize().padding(inner), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = scheme.primary)
            }
            return@Scaffold
        }
        Column(
            Modifier.fillMaxSize().padding(inner).verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(TileGap),
        ) {
            when (card) {
                DashboardCardId.STEPS -> StepsDetail(data)
                DashboardCardId.HEART -> HeartDetail(data)
                DashboardCardId.LAST_WORKOUT -> WorkoutsDetail(workouts, onOpenWorkout)
                // These two have their own screens: ReadinessDetailActivity and UltimateSleepActivity.
                DashboardCardId.READINESS, DashboardCardId.SLEEP_STRESS -> Unit
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StepsDetail(data: DashboardData?) {
    val s = data?.steps
    if (s == null) { EmptyCard(stringResource(R.string.ult_no_step_data)) ; return }
    val tone = Tones.activity
    DashboardCard(tone = tone) {
        Row {
            SectionLabel(stringResource(R.string.ult_today), Modifier.weight(1f))
            if (s.goal > 0) SectionLabel(stringResource(R.string.ult_pct_of_goal, s.steps * 100 / s.goal))
        }
        Spacer(Modifier.height(8.dp))
        MetricValue("%,d".format(s.steps), stringResource(R.string.ult_metric_steps))
        if (s.goal > 0) {
            Spacer(Modifier.height(14.dp))
            WavyProgress(s.steps.toFloat() / s.goal, color = tone.accent, trackColor = tone.accent.copy(alpha = 0.3f))
            Spacer(Modifier.height(10.dp))
            TileNote(
                if (s.steps >= s.goal) stringResource(R.string.ult_goal_met)
                else stringResource(R.string.ult_steps_left, s.goal - s.steps),
            )
        }
    }
    StatPair(
        stringResource(R.string.ult_distance), "%.1f".format(s.distanceKm), "km",
        stringResource(R.string.ult_energy), "%,d".format(s.kcal), "kcal",
        tone,
    )
    if (s.weekly.isEmpty()) return
    val dates = remember(s.weekly.size) { lastDays(s.weekly.size) }
    val short = remember { SimpleDateFormat("EEE", Locale.getDefault()) }
    val long = remember { SimpleDateFormat("EEEE d", Locale.getDefault()) }
    DashboardCard(tone = tone) {
        SectionLabel(stringResource(R.string.ult_last_7_days))
        if (s.goal > 0) {
            Spacer(Modifier.height(4.dp))
            TileNote(stringResource(R.string.ult_days_on_goal, s.weekly.count { it >= s.goal }, s.weekly.size))
        }
        Spacer(Modifier.height(14.dp))
        DayBars(s.weekly, dates.map { short.format(it) }, tone, s.goal)
        Spacer(Modifier.height(10.dp))
        for (i in s.weekly.indices.reversed()) {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    if (i == s.weekly.lastIndex) stringResource(R.string.ult_today)
                    else long.format(dates[i]).replaceFirstChar { it.titlecase(Locale.getDefault()) },
                    style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f),
                )
                if (s.goal > 0 && s.weekly[i] >= s.goal) {
                    Icon(Icons.Filled.Check, stringResource(R.string.ult_goal_met), Modifier.size(18.dp), tint = tone.accent)
                }
                Text("%,d".format(s.weekly[i]), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/** The last [count] days, oldest first and today last. */
private fun lastDays(count: Int): List<Date> = List(count) { i ->
    Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, i - count + 1) }.time
}

@Composable
private fun HeartDetail(data: DashboardData?) {
    val h = data?.heart
    if (h == null) { EmptyCard(stringResource(R.string.ult_no_hr_data)) ; return }
    val tone = Tones.heart
    val readings = h.recent.filter { it > 0 }
    DashboardCard(tone = tone) {
        SectionLabel(stringResource(R.string.ult_pulse))
        Spacer(Modifier.height(8.dp))
        if (h.currentBpm > 0) MetricValue("${h.currentBpm}", stringResource(R.string.ult_bpm)) else TileNoData()
        if (readings.size >= 2) {
            Spacer(Modifier.height(14.dp))
            Sparkline(readings.map { it.toFloat() }, tone.accent, height = 96.dp)
            Spacer(Modifier.height(8.dp))
            TileNote(
                stringResource(R.string.ult_recent_readings) + " · " +
                    stringResource(R.string.ult_readings_range, readings.min(), readings.max()),
            )
        }
    }
    StatPair(
        stringResource(R.string.ult_resting), h.restingBpm.takeIf { it > 0 }?.toString(), stringResource(R.string.ult_bpm),
        stringResource(R.string.ult_spo2), h.spo2.takeIf { it > 0 }?.toString(), "%",
        tone,
    )
    if (h.ecg != null) {
        val context = LocalContext.current
        DashboardCard(onClick = { context.startActivity(UltimateHealthMeasurementsActivity.intent(context)) }, tone = tone) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.ult_health_measurements), style = MaterialTheme.typography.titleMedium)
                    TileNote(stringResource(R.string.ult_health_measurements_sub))
                }
                Icon(Icons.Filled.ChevronRight, contentDescription = null)
            }
        }
    }
}

/** Two small tiles side by side; a null value reads as "no data yet". */
@Composable
private fun StatPair(
    title1: String, value1: String?, unit1: String,
    title2: String, value2: String?, unit2: String,
    tone: MetricTone,
) {
    @Composable
    fun Stat(title: String, value: String?, unit: String, modifier: Modifier) = DashboardCard(modifier = modifier, tone = tone) {
        SectionLabel(title)
        Spacer(Modifier.height(8.dp))
        if (value != null) MetricValue(value, unit) else TileNoData()
    }
    TilePair(first = { Stat(title1, value1, unit1, it) }, second = { Stat(title2, value2, unit2, it) }, minHeight = 96.dp)
}

/** One activity type present in the workout list, for the filter chips. */
private data class WorkoutType(val code: Int, val label: String, val iconRes: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorkoutsDetail(workouts: List<WorkoutRow>, onOpenWorkout: (WorkoutRow) -> Unit = {}) {
    val scheme = MaterialTheme.colorScheme
    if (workouts.isEmpty()) { EmptyCard(stringResource(R.string.ult_no_workouts_yet)) ; return }

    // Distinct activity types present in the data, in order of first appearance.
    val types = remember(workouts) {
        workouts.distinctBy { it.activityKindCode }
            .map { WorkoutType(it.activityKindCode, it.typeLabel, it.iconRes) }
    }
    // null = "Todos"; otherwise the selected ActivityKind code.
    var selected by remember(workouts) { mutableStateOf<Int?>(null) }

    // Show the type filter only when there is more than one type to choose from.
    if (types.size > 1) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = selected == null,
                onClick = { selected = null },
                label = { Text(stringResource(R.string.ult_all)) },
            )
            types.forEach { t ->
                FilterChip(
                    selected = selected == t.code,
                    onClick = { selected = if (selected == t.code) null else t.code },
                    label = { Text(t.label.ifEmpty { "—" }) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(t.iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize),
                        )
                    },
                )
            }
        }
        Spacer(Modifier.height(2.dp))
    }

    val shown = if (selected == null) workouts else workouts.filter { it.activityKindCode == selected }

    shown.forEach { w ->
        DashboardCard(onClick = { onOpenWorkout(w) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Type icon in a tinted circle.
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(scheme.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(w.iconRes),
                        contentDescription = w.typeLabel.ifEmpty { null },
                        colorFilter = ColorFilter.tint(scheme.onSecondaryContainer),
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    // Localized activity type name as the primary line.
                    Text(
                        w.typeLabel.ifEmpty { w.title },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurface,
                    )
                    // Custom device name, only when it differs from the type.
                    if (w.title.isNotBlank() && w.title != w.typeLabel) {
                        Text(
                            w.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        w.line.ifEmpty { WorkoutMath.shortDuration(w.durationSeconds) },
                        color = scheme.onSurface,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        w.whenLabel,
                        color = scheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyCard(text: String) {
    val scheme = MaterialTheme.colorScheme
    DashboardCard {
        Text(text, color = scheme.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun titleFor(card: DashboardCardId) = stringResource(when (card) {
    DashboardCardId.STEPS -> R.string.ult_steps_activity
    DashboardCardId.HEART -> R.string.ult_hr_spo2
    DashboardCardId.SLEEP_STRESS -> R.string.ult_sleep_stress
    DashboardCardId.LAST_WORKOUT -> R.string.ult_workouts
    DashboardCardId.READINESS -> R.string.ult_readiness
})
