package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DailyMissionTaskEntity
import com.example.data.local.EveningCheckinEntity
import com.example.data.model.MissionSession
import com.example.data.model.TaskStatus
import com.example.domain.DateUtils
import com.example.ui.AppUiState
import com.example.ui.components.MetricMiniCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SimpleLineChart
import com.example.ui.components.TacticalCard
import com.example.ui.theme.LocalTacticalPalette
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusMissed
import com.example.ui.theme.TacticalMonoFont

@Composable
fun PhysicalScreen(
    state: AppUiState,
    stopwatchRunning: Boolean,
    stopwatchElapsedSec: Int,
    onToggleStopwatch: () -> Unit,
    onResetStopwatch: () -> Unit,
    onSave1600mRecord: (timeSec: Int, location: String, notes: String) -> Unit,
    onDelete1600mRecord: (Long) -> Unit,
    onUpdateTaskStatus: (DailyMissionTaskEntity, TaskStatus) -> Unit,
    onSaveEveningCheckin: (EveningCheckinEntity) -> Unit
) {
    val profile = state.profile ?: return
    val palette = LocalTacticalPalette.current
    var showLog1600mDialog by remember { mutableStateOf(false) }
    var showEveningDialog by remember { mutableStateOf(false) }

    val recordsDesc = state.run1600mRecords
    val recordsAsc = recordsDesc.sortedBy { it.dateIso }
    val latestTime = recordsDesc.firstOrNull()?.timeSeconds
    val previousTime = recordsDesc.getOrNull(1)?.timeSeconds
    val bestTime = recordsDesc.minOfOrNull { it.timeSeconds }

    val weekAgoIso = DateUtils.addDaysIso(state.todayIso, -7)
    val monthAgoIso = DateUtils.addDaysIso(state.todayIso, -30)
    val weekRuns = recordsAsc.filter { it.dateIso >= weekAgoIso }
    val monthRuns = recordsAsc.filter { it.dateIso >= monthAgoIso }
    val weeklyDelta = if (weekRuns.size >= 2) weekRuns.last().timeSeconds - weekRuns.first().timeSeconds else null
    val monthlyDelta = if (monthRuns.size >= 2) monthRuns.last().timeSeconds - monthRuns.first().timeSeconds else null

    val physicalTasks = state.todayTasks.filter {
        it.session == MissionSession.MORNING || it.session == MissionSession.EVENING
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Ground & Cycle Fatigue Summary
        item {
            TacticalCard(highlightGold = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.DirectionsBike, contentDescription = null, tint = palette.accent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${profile.groundName} • शाम 3:00 PM प्रशिक्षण",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.accent
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "घर से दूरी: ${profile.groundOneWayKm} km एक तरफ (कुल 18 km आना-जाना) • साइकिल समय: ~${profile.cycleOneWayMin * 2} मिनट कुल। यह थकान आज के लोड में स्वतः गिनी गई है।",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "वर्तमान तापमान: ${profile.currentTempC}°C (${state.recovery?.heatRisk?.labelHi ?: ""})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Button(
                        onClick = { showEveningDialog = true },
                        modifier = Modifier.testTag("physical_evening_checkin_btn")
                    ) {
                        Text("Ground लॉग")
                    }
                }
            }
        }

        // 1600m Running Tracker & Stopwatch
        item {
            SectionHeader(titleHi = "1600 Meter Running Tracker", badgeEn = "REAL TESTS ONLY")
        }

        item {
            TacticalCard {
                Text(
                    text = "लाइव स्टॉपवॉच (1600m टाइम ट्रायल)",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.accent
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Timer, contentDescription = null, tint = palette.accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = DateUtils.formatDurationSec(stopwatchElapsedSec),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = TacticalMonoFont,
                                fontSize = 34.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onToggleStopwatch,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (stopwatchRunning) StatusMissed else palette.secondaryAccent
                            ),
                            modifier = Modifier.testTag("stopwatch_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (stopwatchRunning) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = if (stopwatchRunning) "रोकें" else "शुरू करें",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        IconButton(
                            onClick = onResetStopwatch,
                            modifier = Modifier.testTag("stopwatch_reset_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "रीसेट", tint = palette.textMuted)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (stopwatchElapsedSec > 0) {
                                onSave1600mRecord(stopwatchElapsedSec, profile.groundName, "Stopwatch Trial")
                                onResetStopwatch()
                            } else {
                                showLog1600mDialog = true
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_1600m_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (stopwatchElapsedSec > 0) "स्टॉपवॉच समय सेव करें" else "टेस्ट समय दर्ज करें")
                    }
                    if (stopwatchElapsedSec > 0) {
                        OutlinedButton(onClick = { showLog1600mDialog = true }) {
                            Text("मैन्युअल")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricMiniCard(
                        label = "Target Time",
                        value = DateUtils.formatDurationSec(profile.target1600mSec),
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniCard(
                        label = "Latest Time",
                        value = latestTime?.let { DateUtils.formatDurationSec(it) } ?: "कोई टेस्ट नहीं",
                        accentColor = if (latestTime != null) StatusCompleted else palette.textMuted,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricMiniCard(
                        label = "Previous",
                        value = previousTime?.let { DateUtils.formatDurationSec(it) } ?: "--:--",
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniCard(
                        label = "Best Time",
                        value = bestTime?.let { DateUtils.formatDurationSec(it) } ?: "--:--",
                        accentColor = palette.accent,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricMiniCard(
                        label = "Weekly सुधार",
                        value = formatDeltaSec(weeklyDelta),
                        accentColor = if ((weeklyDelta ?: 0) < 0) StatusCompleted else palette.textMuted,
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniCard(
                        label = "Monthly सुधार",
                        value = formatDeltaSec(monthlyDelta),
                        accentColor = if ((monthlyDelta ?: 0) < 0) StatusCompleted else palette.textMuted,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "नोट: पुराना 6–7 मिनट का समय केवल शुरुआती अनुमान है। जब तक आप वास्तविक 1600m टेस्ट सेव नहीं करते, ऐप कोई काल्पनिक समय नहीं दिखाएगा।",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted
                )

                Spacer(modifier = Modifier.height(12.dp))
                SimpleLineChart(
                    values = recordsAsc.map { it.timeSeconds.toFloat() },
                    labels = recordsAsc.map { it.dateIso },
                    lineColor = palette.accent,
                    lowerIsBetter = true,
                    emptyTextHi = "1600m Progress Graph खाली है — पहला वास्तविक टेस्ट सेव करने पर ग्राफ दिखेगा।"
                )
            }
        }

        // 1600m Test History
        if (recordsDesc.isNotEmpty()) {
            item {
                SectionHeader(titleHi = "1600m Test History", badgeEn = "${recordsDesc.size} TESTS")
            }
            items(recordsDesc, key = { it.id }) { rec ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceElevated,
                    border = BorderStroke(0.8.dp, palette.border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${DateUtils.formatDurationSec(rec.timeSeconds)} (${rec.timeSeconds}s)",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = TacticalMonoFont,
                                    color = palette.accent
                                )
                            )
                            Text(
                                text = "${rec.dateIso} • ${rec.location}" + if (rec.notes.isNotBlank()) " • ${rec.notes}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted
                            )
                        }
                        IconButton(onClick = { onDelete1600mRecord(rec.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "हटाएं", tint = StatusMissed)
                        }
                    }
                }
            }
        }

        // Today's Physical Tasks (Running + Exercises with Sets, Reps, Rest)
        item {
            SectionHeader(titleHi = "आज के फिजिकल मॉड्यूल (Running व Exercises)", badgeEn = "ADAPTIVE")
        }
        items(physicalTasks, key = { it.id }) { task ->
            MissionTaskCard(task = task, onUpdateStatus = onUpdateTaskStatus)
        }
    }

    if (showLog1600mDialog) {
        Log1600mDialog(
            defaultLocation = profile.groundName,
            onDismiss = { showLog1600mDialog = false },
            onSave = { sec, loc, notes ->
                onSave1600mRecord(sec, loc, notes)
                showLog1600mDialog = false
            }
        )
    }

    if (showEveningDialog) {
        EveningCheckinDialog(
            dateIso = state.todayIso,
            existing = state.eveningCheckin,
            defaultCycleRoundTripMin = profile.cycleOneWayMin * 2,
            onDismiss = { showEveningDialog = false },
            onSave = {
                onSaveEveningCheckin(it)
                showEveningDialog = false
            }
        )
    }
}

private fun formatDeltaSec(delta: Int?): String {
    if (delta == null) return "2+ टेस्ट आवश्यक"
    return when {
        delta < 0 -> "${-delta}s तेज ✓"
        delta > 0 -> "+${delta}s धीमा"
        else -> "0s समान"
    }
}

@Composable
private fun Log1600mDialog(
    defaultLocation: String,
    onDismiss: () -> Unit,
    onSave: (Int, String, String) -> Unit
) {
    var mins by remember { mutableStateOf("6") }
    var secs by remember { mutableStateOf("20") }
    var location by remember { mutableStateOf(defaultLocation) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("1600m वास्तविक समय दर्ज करें") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = mins,
                        onValueChange = { mins = it.filter { c -> c.isDigit() } },
                        label = { Text("मिनट") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = secs,
                        onValueChange = { secs = it.filter { c -> c.isDigit() } },
                        label = { Text("सेकंड") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("स्थान (Ground)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("टिप्पणी (जैसे: हवा, जूते, थकान)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val total = (mins.toIntOrNull() ?: 0) * 60 + (secs.toIntOrNull() ?: 0)
                    onSave(total, location, notes)
                },
                modifier = Modifier.testTag("confirm_1600m_save")
            ) {
                Text("सेव करें")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("रद्द करें") }
        }
    )
}
