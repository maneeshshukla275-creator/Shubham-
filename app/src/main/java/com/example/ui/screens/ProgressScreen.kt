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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.DateUtils
import com.example.ui.AppUiState
import com.example.ui.components.MetricMiniCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SimpleLineChart
import com.example.ui.components.TacticalCard
import com.example.ui.components.TacticalProgressRing
import com.example.ui.theme.HeatAlertOrange
import com.example.ui.theme.LocalTacticalPalette
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusMissed
import com.example.ui.theme.TacticalMonoFont

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    state: AppUiState,
    onGenerateNightReport: () -> Unit
) {
    val palette = LocalTacticalPalette.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Night Report", "Weekly/Monthly", "Rally Readiness")

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = palette.accent
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, maxLines = 1) },
                    modifier = Modifier.testTag("progress_subtab_$idx")
                )
            }
        }

        when (selectedTab) {
            0 -> NightReportTab(state = state, onGenerateNightReport = onGenerateNightReport)
            1 -> WeeklyMonthlyTab(state = state)
            else -> RallyReadinessTab(state = state)
        }
    }
}

@Composable
private fun NightReportTab(
    state: AppUiState,
    onGenerateNightReport: () -> Unit
) {
    val palette = LocalTacticalPalette.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = onGenerateNightReport,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("generate_night_report_button"),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
            ) {
                Icon(Icons.Filled.NightlightRound, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("आज की Night Report तैयार / अपडेट करें", color = MaterialTheme.colorScheme.onPrimary)
            }
        }

        val todayRep = state.todayNightReport
        if (todayRep != null) {
            item {
                TacticalCard(highlightGold = true) {
                    Text(
                        text = "आज की Night Report (${todayRep.dateIso})",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        TacticalProgressRing(todayRep.physicalCompletionPct, "${todayRep.physicalCompletionPct}%", "Physical", ringColor = palette.secondaryAccent)
                        TacticalProgressRing(todayRep.studyCompletionPct, "${todayRep.studyCompletionPct}%", "Study", ringColor = palette.accent)
                        TacticalProgressRing(todayRep.totalDailyScore, "${todayRep.totalDailyScore}%", "Overall", ringColor = StatusCompleted)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Running: ${todayRep.runningPerformanceSummary}", style = MaterialTheme.typography.bodySmall)
                    Text("Exercises: ${todayRep.exercisePerformanceSummary}", style = MaterialTheme.typography.bodySmall)
                    Text("Study Accuracy: ${todayRep.studyAccuracyPct}% | Missed Tasks: ${todayRep.missedTasksCount}", style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Adaptive Coach सुझाव:", style = MaterialTheme.typography.titleSmall, color = palette.accent)
                    Text(todayRep.adaptiveAdjustmentHi, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("कल का प्लान: ${todayRep.nextDayPreviewHi}", style = MaterialTheme.typography.bodySmall, color = palette.secondaryAccent)
                }
            }
        } else {
            item {
                TacticalCard {
                    Text(
                        text = "आज की Night Report अभी नहीं बनी है। दिन के कार्य पूरे करने के बाद ऊपर बटन दबाकर वास्तविक स्कोर और कल का प्लान बनाएं।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textMuted
                    )
                }
            }
        }

        if (state.nightReports.isNotEmpty()) {
            item {
                SectionHeader(titleHi = "पिछली Night Reports", badgeEn = "${state.nightReports.size}")
            }
            items(state.nightReports, key = { it.dateIso }) { rep ->
                TacticalCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(DateUtils.formatHindiDate(rep.dateIso), style = MaterialTheme.typography.titleSmall, color = palette.accent)
                        Text(
                            text = "Overall: ${rep.totalDailyScore}%",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = TacticalMonoFont, color = StatusCompleted)
                        )
                    }
                    Text(
                        text = "Physical: ${rep.physicalCompletionPct}% | Study: ${rep.studyCompletionPct}% | Missed: ${rep.missedTasksCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted
                    )
                    Text(rep.adaptiveAdjustmentHi, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun WeeklyMonthlyTab(state: AppUiState) {
    val palette = LocalTacticalPalette.current
    val w = state.weeklySummary
    val runsAsc = state.run1600mRecords.sortedBy { it.dateIso }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(titleHi = "Weekly Report (पिछले 7 दिन)", badgeEn = "REAL DATA")
        }
        if (w != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricMiniCard("कुल रनिंग दूरी", "${w.totalRunKm} km", modifier = Modifier.weight(1f))
                        MetricMiniCard("ट्रेनिंग दिन", "${w.trainingDays} दिन", modifier = Modifier.weight(1f))
                        MetricMiniCard("Recovery दिन", "${w.recoveryDays}", modifier = Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricMiniCard("1600m बदलाव", w.run1600mChangeSec?.let { "${it}s" } ?: "--", modifier = Modifier.weight(1f))
                        MetricMiniCard("Pull-ups बदलाव", w.pullUpsDelta?.let { if (it >= 0) "+$it" else "$it" } ?: "--", modifier = Modifier.weight(1f))
                        MetricMiniCard("Push-ups बदलाव", w.pushUpsDelta?.let { if (it >= 0) "+$it" else "$it" } ?: "--", modifier = Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricMiniCard("पढ़ाई समय", "${w.studyMinutes / 60}h ${w.studyMinutes % 60}m", modifier = Modifier.weight(1f))
                        MetricMiniCard("PYQ Accuracy", if (w.pyqAccuracyPct == 0) "--" else "${w.pyqAccuracyPct}%", modifier = Modifier.weight(1f))
                    }
                    TacticalCard {
                        Text("कमजोर Topics (प्राथमिकता):", style = MaterialTheme.typography.titleSmall, color = palette.accent)
                        Spacer(modifier = Modifier.height(4.dp))
                        if (w.weakTopics.isEmpty()) {
                            Text("कोई लंबित कमजोर विषय नहीं।", style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
                        } else {
                            w.weakTopics.forEach { t ->
                                Text("• $t", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(titleHi = "Monthly Progress Graphs (30 दिन)", badgeEn = "TRENDS")
        }

        item {
            TacticalCard {
                Text("Physical Progress Graph (%)", style = MaterialTheme.typography.titleSmall, color = palette.secondaryAccent)
                Spacer(modifier = Modifier.height(8.dp))
                SimpleLineChart(
                    values = state.monthlyPoints.map { it.physicalPct.toFloat() },
                    labels = state.monthlyPoints.map { it.dateIso },
                    lineColor = palette.secondaryAccent,
                    emptyTextHi = "Physical ग्राफ के लिए कम से कम एक Night Report तैयार करें।"
                )
            }
        }

        item {
            TacticalCard {
                Text("Study Progress Graph (%)", style = MaterialTheme.typography.titleSmall, color = palette.accent)
                Spacer(modifier = Modifier.height(8.dp))
                SimpleLineChart(
                    values = state.monthlyPoints.map { it.studyPct.toFloat() },
                    labels = state.monthlyPoints.map { it.dateIso },
                    lineColor = palette.accent,
                    emptyTextHi = "Study ग्राफ के लिए Night Report सेव करें।"
                )
            }
        }

        item {
            TacticalCard {
                Text("1600m Improvement Graph (सेकंड — कम बेहतर)", style = MaterialTheme.typography.titleSmall, color = StatusCompleted)
                Spacer(modifier = Modifier.height(8.dp))
                SimpleLineChart(
                    values = runsAsc.map { it.timeSeconds.toFloat() },
                    labels = runsAsc.map { it.dateIso },
                    lineColor = StatusCompleted,
                    lowerIsBetter = true,
                    emptyTextHi = "कोई वास्तविक 1600m टेस्ट दर्ज नहीं हुआ है।"
                )
            }
        }
    }
}

@Composable
private fun RallyReadinessTab(state: AppUiState) {
    val readiness = state.readiness ?: return
    val profile = state.profile ?: return
    val palette = LocalTacticalPalette.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TacticalCard(highlightGold = true) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    TacticalProgressRing(
                        progressPct = readiness.overallPct,
                        centerLabel = "${readiness.overallPct}%",
                        subtitle = "Overall",
                        size = 94.dp,
                        ringColor = if (readiness.hasVerified1600mTest) palette.accent else StatusMissed
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Overall Preparation", style = MaterialTheme.typography.titleMedium, color = palette.accent)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(readiness.overallStatusHi, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Mandatory Official Verification & Chest Measurement Disclaimer
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = HeatAlertOrange.copy(alpha = 0.14f),
                border = BorderStroke(0.8.dp, HeatAlertOrange.copy(alpha = 0.6f))
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = "आधिकारिक सत्यापन चेतावनी", tint = HeatAlertOrange)
                    Column {
                        Text(
                            text = "आधिकारिक भर्ती मानक सत्यापन चेतावनी",
                            style = MaterialTheme.typography.titleSmall,
                            color = HeatAlertOrange
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "यह ऐप केवल आपकी तैयारी को ट्रैक करता है और किसी को 'Eligible' या 'Rally Ready' घोषित नहीं करता। आपकी वर्तमान ऊँचाई ${profile.heightCm.toInt()} cm, वजन ${profile.weightKg.toInt()} kg और छाती ${profile.chestCm.toInt()} cm है। कृपया Join Indian Army की आधिकारिक Agniveer GD भर्ती अधिसूचना व मापदंडों से अलग से मिलान व सत्यापन अवश्य करें।",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        item {
            ReadinessMeterCard("1. Running Readiness", readiness.runningReadinessPct, readiness.runningReasonHi)
        }
        item {
            ReadinessMeterCard("2. Pull-up Readiness", readiness.pullUpReadinessPct, readiness.pullUpReasonHi)
        }
        item {
            ReadinessMeterCard("3. General Fitness", readiness.generalFitnessPct, readiness.generalFitnessReasonHi)
        }
        item {
            ReadinessMeterCard("4. Study Preparation (GK/GS Focus)", readiness.studyPrepPct, readiness.studyPrepReasonHi)
        }
        item {
            ReadinessMeterCard("5. Mock Test Performance", readiness.mockTestPct, readiness.mockTestReasonHi)
        }
    }
}

@Composable
private fun ReadinessMeterCard(title: String, pct: Int, reason: String) {
    val palette = LocalTacticalPalette.current
    TacticalCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = palette.accent)
            Text(
                text = "$pct%",
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = TacticalMonoFont),
                color = if (pct >= 70) StatusCompleted else if (pct >= 40) palette.accent else StatusMissed
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (pct / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = if (pct >= 70) StatusCompleted else palette.accent,
            trackColor = palette.border
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(reason, style = MaterialTheme.typography.bodySmall, color = palette.textMuted)
    }
}
