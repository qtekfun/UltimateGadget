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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import nodomain.freeyourgadget.gadgetbridge.R
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.health.UltimateHealthMeasurementsActivity
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.readiness.ReadinessData
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.readiness.ReadinessEngine
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.readiness.ReadinessFactorId
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.MetricValueStyle
import java.text.DateFormat
import java.util.Date
import java.util.Locale

/** STEPS (wide): count, progress to the goal, the week. */
@Composable
fun StepsCard(data: StepsData?, onClick: () -> Unit) {
    val tone = Tones.activity
    MetricTile(
        title = stringResource(R.string.ult_steps_today),
        icon = Icons.AutoMirrored.Filled.DirectionsRun,
        tone = tone,
        onClick = onClick,
        trailing = data?.takeIf { it.goal > 0 }?.let { stringResource(R.string.ult_pct_of_goal, pct(it.steps, it.goal)) },
    ) {
        if (data == null) { TileNoData(); return@MetricTile }
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            MetricValue(group(data.steps), stringResource(R.string.ult_metric_steps))
            BarSparkline(
                values = data.weekly.map { it.toFloat() },
                color = tone.accent, trackColor = tone.accent.copy(alpha = 0.35f),
                modifier = Modifier.weight(1f),
            )
        }
        if (data.goal > 0) {
            Spacer(Modifier.height(12.dp))
            WavyProgress(
                progress = data.steps.toFloat() / data.goal,
                color = tone.accent, trackColor = tone.accent.copy(alpha = 0.3f),
            )
        }
        Spacer(Modifier.height(10.dp))
        TileNote(stringResource(R.string.ult_dist_kcal_goal, data.distanceKm, data.kcal, group(data.goal)))
    }
}

/** LAST WORKOUT (wide): what, how long and when. */
@Composable
fun WorkoutCard(data: WorkoutData?, onClick: () -> Unit) {
    MetricTile(
        title = stringResource(R.string.ult_last_workout),
        icon = data?.iconRes?.let { ImageVector.vectorResource(it) } ?: Icons.AutoMirrored.Filled.DirectionsRun,
        tone = neutralTone(),
        onClick = onClick,
    ) {
        if (data == null) { TileNoData(stringResource(R.string.ult_no_workouts_yet)); return@MetricTile }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(data.type, style = MaterialTheme.typography.headlineSmall)
                TileNote(
                    if (data.line.isNotEmpty()) "${data.line} · ${data.whenLabel}"
                    else String.format(Locale.getDefault(), "%.1f km · %s · %s",
                        data.distanceKm, duration(data.durationSeconds), data.whenLabel),
                )
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null)
        }
    }
}

/** HEART (two tiles): pulse and SpO₂, plus the newest ECG when there is one. */
@Composable
fun HeartCard(data: HeartData?, onClick: () -> Unit) {
    val tone = Tones.heart
    Column(verticalArrangement = Arrangement.spacedBy(TileGap)) {
        TilePair(
            first = { modifier ->
                MetricTile(stringResource(R.string.ult_pulse), Icons.Filled.Favorite, tone, onClick, modifier) {
                    if (data == null || data.currentBpm <= 0) { TileNoData(); return@MetricTile }
                    MetricValue("${data.currentBpm}", stringResource(R.string.ult_bpm))
                    if (data.restingBpm > 0) TileNote(stringResource(R.string.ult_resting_bpm, data.restingBpm))
                }
            },
            second = { modifier ->
                MetricTile(stringResource(R.string.ult_spo2), Icons.Filled.WaterDrop, tone, onClick, modifier) {
                    if (data == null || data.spo2 <= 0) TileNoData() else MetricValue("${data.spo2}", "%")
                }
            },
        )
        data?.ecg?.let { ecg ->
            val context = LocalContext.current
            MetricTile(
                title = stringResource(R.string.ult_health_ecg_title),
                icon = Icons.Filled.MonitorHeart,
                tone = tone,
                onClick = { context.startActivity(UltimateHealthMeasurementsActivity.intent(context)) },
            ) {
                TileNote(
                    UltimateHealthMeasurementsActivity.ecgLabel(ecg.classification, ecg.rawCode) + " · " +
                        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(ecg.timestampSec * 1000)),
                )
            }
        }
    }
}

/** SLEEP & STRESS (two tiles). The phase bar only shows when the device reports phases. */
@Composable
fun SleepStressCard(data: SleepStressData?, onClick: () -> Unit) {
    val tone = Tones.sleep
    TilePair(
        first = { modifier ->
            MetricTile(stringResource(R.string.ult_sleep), Icons.Filled.Bedtime, tone, onClick, modifier) {
                if (data == null || data.sleepMinutes <= 0) { TileNoData(); return@MetricTile }
                MetricValue(hoursMinutes(data.sleepMinutes))
                TileNote(stringResource(R.string.ult_last_night))
                if (data.deepMinutes > 0 || data.remMinutes > 0) {
                    Spacer(Modifier.height(8.dp))
                    SegmentBar(
                        segments = listOf(
                            data.deepMinutes.toFloat() to tone.onContainer,
                            data.remMinutes.toFloat() to tone.accent,
                            data.lightMinutes.toFloat() to tone.accent.copy(alpha = 0.5f),
                            data.awakeMinutes.toFloat() to tone.accent.copy(alpha = 0.2f),
                        ),
                    )
                }
            }
        },
        second = { modifier ->
            MetricTile(stringResource(R.string.ult_stress), Icons.Filled.SelfImprovement, neutralTone(), onClick, modifier) {
                if (data == null || data.stressLevel <= 0) { TileNoData(); return@MetricTile }
                MetricValue("${data.stressLevel}")
                TileNote(stressLabel(data.stressLevel))
            }
        },
    )
}

/** READINESS (wide): the only tile with an expressive shape, coloured by range. */
@Composable
fun ReadinessCard(data: ReadinessData?, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val score = data?.score
    MetricTile(
        title = stringResource(R.string.ult_readiness),
        icon = Icons.Filled.BatteryChargingFull,
        tone = neutralTone(),
        onClick = onClick,
        trailing = if (score != null) stringResource(R.string.ult_confidence, data.confidence) else null,
    ) {
        if (score == null) { TileNoData(); return@MetricTile }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ScoreCookie(score, 104.dp)
            Column(Modifier.weight(1f)) {
                Text(ReadinessEngine.label(score), style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    data.factors.forEach { f ->
                        Text(
                            "${factorShort(f.id)} ${f.score}",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.clip(CircleShape).background(scheme.surfaceContainerHighest)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

/** Fill and text colour of a 0..100 score. */
@Composable
internal fun scoreColors(score: Int): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when {
        score >= 75 -> scheme.secondary to scheme.onSecondary
        score >= 35 -> scheme.tertiary to scheme.onTertiary
        else -> scheme.error to scheme.onError
    }
}

/** The readiness score. Only readiness gets this shape, so it stands out from every other number. */
@Composable
internal fun ScoreCookie(score: Int, size: Dp) {
    val (fill, text) = scoreColors(score)
    Box(Modifier.size(size).clip(CookieShape).background(fill), contentAlignment = Alignment.Center) {
        Text("$score", style = MetricValueStyle, color = text)
    }
}

@Composable
private fun factorShort(id: ReadinessFactorId) = stringResource(when (id) {
    ReadinessFactorId.HRV -> R.string.ult_fs_hrv
    ReadinessFactorId.RHR -> R.string.ult_fs_rhr
    ReadinessFactorId.SLEEP -> R.string.ult_fs_sleep
    ReadinessFactorId.LOAD -> R.string.ult_fs_load
})

// --- small formatting helpers ---

private fun pct(v: Int, goal: Int) = if (goal <= 0) 0 else (v * 100 / goal)
private fun group(v: Int): String = String.format(Locale.getDefault(), "%,d", v)
private fun duration(sec: Long): String {
    val h = sec / 3600; val m = (sec % 3600) / 60; val s = sec % 60
    return if (h > 0) String.format(Locale.getDefault(), "%d:%02d:%02d", h, m, s)
    else String.format(Locale.getDefault(), "%d:%02d", m, s)
}
private fun hoursMinutes(min: Int) = String.format(Locale.getDefault(), "%dh %02dm", min / 60, min % 60)
@Composable
private fun stressLabel(level: Int) = stringResource(when {
    level < 30 -> R.string.ult_stress_relaxed; level < 60 -> R.string.ult_stress_normal; level < 80 -> R.string.ult_stress_medium; else -> R.string.ult_stress_high
})
