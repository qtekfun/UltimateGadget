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
package nodomain.freeyourgadget.gadgetbridge.activities.ultimate.readiness

import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.groupShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.DashboardCard
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.ScoreCookie
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.SectionLabel
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.TileGap
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.TileNote
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.dashboard.scoreColors
import android.content.Context
import android.content.Intent
import android.os.Bundle
import nodomain.freeyourgadget.gadgetbridge.R
import nodomain.freeyourgadget.gadgetbridge.GBApplication
import nodomain.freeyourgadget.gadgetbridge.activities.ultimate.theme.UltimateTheme
import nodomain.freeyourgadget.gadgetbridge.impl.GBDevice

/** Explains the readiness score: each factor, its weight and the method behind it. */
class ReadinessDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UltimateTheme {
                val data = rememberReadiness()
                ReadinessDetailScreen(
                    data = data,
                    onBack = { finish() },
                    onEditManual = { startActivity(Intent(this, ManualEntryActivity::class.java)) },
                )
            }
        }
    }

    @Composable
    private fun rememberReadiness(): ReadinessData {
        val device = (application as GBApplication).deviceManager.devices
            .firstOrNull { it.isInitialized } ?: (application as GBApplication).deviceManager.devices.firstOrNull()
        return ReadinessRepository(application).load(device as GBDevice?)
    }

    companion object {
        fun intent(context: Context) = Intent(context, ReadinessDetailActivity::class.java)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReadinessDetailScreen(data: ReadinessData, onBack: () -> Unit, onEditManual: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Scaffold(
        containerColor = scheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.ult_readiness), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.ult_back)) }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = scheme.background, titleContentColor = scheme.onSurface,
                    navigationIconContentColor = scheme.onSurface,
                ),
            )
        },
    ) { inner ->
        Column(
            Modifier.fillMaxSize().padding(inner).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(TileGap),
        ) {
            val score = data.score
            DashboardCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    if (score != null) ScoreCookie(score, 120.dp)
                    Column(Modifier.weight(1f)) {
                        Text(
                            score?.let { ReadinessEngine.label(it) } ?: stringResource(R.string.ult_not_enough_data),
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        TileNote(stringResource(R.string.ult_confidence_fmt, data.confidence))
                    }
                }
            }

            if (data.factors.isNotEmpty()) {
                SectionLabel(stringResource(R.string.ult_readiness_factors), Modifier.padding(start = 6.dp, top = 8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    data.factors.forEachIndexed { i, f ->
                        FactorRow(f, groupShape(first = i == 0, last = i == data.factors.lastIndex))
                    }
                }
            }

            DashboardCard(onClick = onEditManual) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.ult_log_by_hand), style = MaterialTheme.typography.titleMedium)
                        TileNote(stringResource(R.string.ult_manual_log_desc))
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null)
                }
            }

            Text(
                stringResource(R.string.ult_readiness_method), Modifier.padding(horizontal = 6.dp),
                style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

/** What was measured, how good it is, and how much it counts. */
@Composable
private fun FactorRow(f: ReadinessFactor, shape: Shape) {
    val scheme = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), shape = shape, color = scheme.surfaceContainerHigh) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Row {
                Text(factorName(f.id), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text("${f.score}", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(scheme.surfaceContainerHighest)) {
                Box(Modifier.fillMaxWidth(f.score / 100f).height(8.dp).clip(CircleShape).background(scoreColors(f.score).first))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                f.detail + " · " + stringResource(R.string.ult_weight_fmt, (f.weight * 100).toInt()),
                style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun factorName(id: ReadinessFactorId) = stringResource(when (id) {
    ReadinessFactorId.HRV -> R.string.ult_factor_hrv
    ReadinessFactorId.RHR -> R.string.ult_factor_rhr
    ReadinessFactorId.SLEEP -> R.string.ult_sleep
    ReadinessFactorId.LOAD -> R.string.ult_workout_load
})
