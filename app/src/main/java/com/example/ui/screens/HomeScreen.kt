package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DailyMissionTaskEntity
import com.example.data.local.EveningCheckinEntity
import com.example.data.local.MorningCheckinEntity
import com.example.data.model.HeatRisk
import com.example.data.model.MissionSession
import com.example.data.model.TaskStatus
import com.example.domain.AdaptiveCoachEngine
import com.example.domain.DateUtils
import com.example.ui.AppUiState
import com.example.ui.components.CadetAvatarBadge
import com.example.ui.components.MetricMiniCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TacticalCard
import com.example.ui.components.TacticalProgressRing
import com.example.ui.components.statusColor
import com.example.ui.theme.HeatAlertOrange
import com.example.ui.theme.LocalTacticalPalette
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusMissed
import com.example.ui.theme.TacticalDisplayFont
import com.example.ui.theme.TacticalMonoFont

@Composable
fun HomeScreen(
    state: AppUiState,
    onUpdateTaskStatus: (DailyMissionTaskEntity, TaskStatus) -> Unit,
    onSaveMorningCheckin: (MorningCheckinEntity) -> Unit,
    onSaveEveningCheckin: (EveningCheckinEntity) -> Unit,
    onRegenerateMission: () -> Unit,
    onGenerateNightReport: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onNavigateToProgress: () -> Unit,
    onOpenSettings: () -> Unit,
    onDownloadApk: () -> Unit = {}
) {
    val profile = state.profile ?: return
    val palette = LocalTacticalPalette.current
    var showMorningDialog by remember { mutableStateOf(false) }
    var showEveningDialog by remember { mutableStateOf(false) }

    val physicalTasks = state.todayTasks.filter {
        it.session == MissionSession.MORNING || it.session == MissionSession.EVENING
    }
    val studyTasks = state.todayTasks.filter { it.session == MissionSession.STUDY }
    val physicalDonePct = AdaptiveCoachEngine.computeCompletionPercent(physicalTasks)
    val studyDonePct = AdaptiveCoachEngine.computeCompletionPercent(studyTasks)
    val dailyScore = if (state.todayTasks.isEmpty()) 0 else {
        ((physicalDonePct * 0.55f) + (studyDonePct * 0.45f)).toInt()
    }

    val runningTask = state.todayTasks.firstOrNull {
        it.session == MissionSession.EVENING && it.taskType == "RUNNING"
    }
    val pullUpTask = state.todayTasks.firstOrNull { it.exerciseName == "Pull-ups" }
    val pushUpTask = state.todayTasks.firstOrNull { it.exerciseName == "Push-ups & Squats" }

    val morningTasks = state.todayTasks.filter { it.session == MissionSession.MORNING }
    val eveningTasks = state.todayTasks.filter { it.session == MissionSession.EVENING }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header Banner: Mission Title, Date & Rally Countdown
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = palette.surfaceElevated,
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    palette.accent.copy(alpha = 0.14f),
                                    palette.surface,
                                    palette.surfaceElevated
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CadetAvatarBadge(size = 52.dp)
                                Column {
                                    Text(
                                        text = profile.appTitle,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = TacticalDisplayFont,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.accent
                                        )
                                    )
                                    Text(
                                        text = "${profile.fullName} • ${DateUtils.formatHindiDate(state.todayIso)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textMuted
                                    )
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = onRegenerateMission,
                                    modifier = Modifier.testTag("regenerate_mission_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = "मिशन रीफ्रेश करें",
                                        tint = palette.accent
                                    )
                                }
                                IconButton(
                                    onClick = onDownloadApk,
                                    modifier = Modifier.testTag("home_download_apk_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Download,
                                        contentDescription = "APK डाउनलोड करें",
                                        tint = palette.accent
                                    )
                                }
                                IconButton(
                                    onClick = onOpenSettings,
                                    modifier = Modifier.testTag("home_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Settings,
                                        contentDescription = "सेटिंग्स व थीम",
                                        tint = palette.accent
                                    )
                                }
                            }
                        }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                            Column {
                                Text(
                                    text = "रैली में शेष दिन (${profile.rallyStartDateIso})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textMuted
                                )
                                Text(
                                    text = "${state.daysRemainingToRally} दिन",
                                    style = MaterialTheme.typography.displaySmall.copy(color = palette.accent)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.surface,
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.4f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = "Mission 2027 Progress",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textMuted
                                    )
                                    Text(
                                        text = "${state.missionProgressPct}%",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = TacticalMonoFont,
                                            color = palette.secondaryAccent
                                        )
                                    )
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { (state.missionProgressPct / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = palette.accent,
                            trackColor = palette.border
                        )
                    }
                }
            }
        }

        // Dashboard Reminder Banner when notification permission not granted
        if (!state.notificationsGranted) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = palette.accent.copy(alpha = 0.12f),
                    border = BorderStroke(0.8.dp, palette.accent.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = "रिमाइंडर",
                            tint = palette.accent
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "इन-ऐप रिमाइंडर सक्रिय (सूचना अनुमति बंद है)",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.accent
                            )
                            Text(
                                text = "सुबह 5:30 Check-in • 2:10 PM साइकिल निकलना • 6:30 PM पढ़ाई • 9:15 PM Night Report",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        TextButton(
                            onClick = onRequestNotificationPermission,
                            modifier = Modifier.testTag("enable_notif_banner_button")
                        ) {
                            Text("अनुमति दें")
                        }
                    }
                }
            }
        }

        // Heat / Pain Safety Alert Card (when triggered)
        state.recovery?.let { rec ->
            if (rec.safetyWarningHi != null || rec.heatRisk != HeatRisk.SAFE) {
                item {
                    val alertColor = if (rec.safetyWarningHi != null) StatusMissed else HeatAlertOrange
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = alertColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, alertColor.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WarningAmber,
                                contentDescription = "चेतावनी",
                                tint = alertColor
                            )
                            Column {
                                Text(
                                    text = rec.heatRisk.labelHi + " (${profile.currentTempC}°C)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = alertColor
                                )
                                Text(
                                    text = rec.safetyWarningHi ?: rec.heatRisk.advisoryHi,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Dashboard Metrics Rings: Physical Target, Study Target, Daily Score, Rally Readiness
        item {
            TacticalCard(highlightGold = true) {
                Text(
                    text = "आज की स्थिति (Today's Overview)",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.accent
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TacticalProgressRing(
                        progressPct = physicalDonePct,
                        centerLabel = "$physicalDonePct%",
                        subtitle = "Physical",
                        ringColor = palette.secondaryAccent
                    )
                    TacticalProgressRing(
                        progressPct = studyDonePct,
                        centerLabel = "$studyDonePct%",
                        subtitle = "Study (2h)",
                        ringColor = palette.accent
                    )
                    TacticalProgressRing(
                        progressPct = dailyScore,
                        centerLabel = "$dailyScore%",
                        subtitle = "Daily Score",
                        ringColor = StatusCompleted
                    )
                    TacticalProgressRing(
                        progressPct = state.readiness?.overallPct ?: 0,
                        centerLabel = "${state.readiness?.overallPct ?: 0}%",
                        subtitle = "Readiness",
                        ringColor = palette.accent
                    )
                }
            }
        }

        // 3. Running Target, Pull-ups Target, Push-ups Target, Recovery Status, Weekly & Monthly Progress
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniCard(
                    label = "Running Target",
                    value = runningTask?.targetDistanceKm?.let { "$it km" } ?: "Rest",
                    sublabel = runningTask?.runType?.labelEn ?: "Recovery",
                    modifier = Modifier.weight(1f)
                )
                MetricMiniCard(
                    label = "Pull-ups Target",
                    value = pullUpTask?.let { "${it.targetSets}×${it.targetReps}" } ?: "Rest",
                    sublabel = "Rest 90s/set",
                    modifier = Modifier.weight(1f)
                )
                MetricMiniCard(
                    label = "Push-ups Target",
                    value = pushUpTask?.let { "${it.targetSets}×${it.targetReps}" } ?: "Rest",
                    sublabel = "Rest 60s/set",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            val recScore = state.recovery?.scoreOutOf100 ?: 0
            val weeklyDist = state.weeklySummary?.totalRunKm ?: 0f
            val weeklyDays = state.weeklySummary?.trainingDays ?: 0
            val monthlyAvg = if (state.monthlyPoints.isEmpty()) 0 else {
                state.monthlyPoints.map { it.totalScore }.average().toInt()
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricMiniCard(
                    label = "Recovery Status",
                    value = "$recScore/100",
                    sublabel = state.recovery?.labelHi ?: "",
                    accentColor = if (recScore >= 60) StatusCompleted else HeatAlertOrange,
                    modifier = Modifier.weight(1.2f)
                )
                MetricMiniCard(
                    label = "Weekly Progress",
                    value = "$weeklyDist km",
                    sublabel = "$weeklyDays दिन ग्राउंड",
                    modifier = Modifier.weight(1f)
                )
                MetricMiniCard(
                    label = "Monthly Progress",
                    value = "$monthlyAvg%",
                    sublabel = "${state.monthlyPoints.size} रिपोर्ट्स",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. Morning & Evening Check-in Action Bar + Night Report CTA
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showMorningDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_morning_checkin_button"),
                    border = BorderStroke(1.dp, palette.accent)
                ) {
                    Icon(Icons.Filled.WbSunny, contentDescription = null, tint = palette.accent)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (state.morningCheckin == null) "सुबह Check-in" else "सुबह ✓",
                        maxLines = 1
                    )
                }

                Button(
                    onClick = { showEveningDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_evening_checkin_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                ) {
                    Icon(Icons.Filled.DirectionsRun, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (state.eveningCheckin == null) "शाम Check-in" else "शाम ✓",
                        color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 1
                    )
                }
            }
        }

        // 5. TODAY'S MISSION SECTION (Morning, Evening Ground, Study separated)
        item {
            SectionHeader(titleHi = "Today’s Mission (आज का दैनिक मिशन)", badgeEn = "ADAPTIVE")
        }

        if (morningTasks.isNotEmpty()) {
            item {
                Text(
                    text = "1. सुबह का मॉड्यूल (वैकल्पिक — अलग)",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.accent
                )
            }
            items(morningTasks, key = { it.id }) { task ->
                MissionTaskCard(task = task, onUpdateStatus = onUpdateTaskStatus)
            }
        }

        if (eveningTasks.isNotEmpty()) {
            item {
                Text(
                    text = "2. शाम 3:00 PM – ${profile.groundName} (18 km साइकिल लोड सहित)",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.accent
                )
            }
            items(eveningTasks, key = { it.id }) { task ->
                MissionTaskCard(task = task, onUpdateStatus = onUpdateTaskStatus)
            }
        }

        if (studyTasks.isNotEmpty()) {
            item {
                Text(
                    text = "3. दैनिक पढ़ाई – 2 घंटे (GK/GS प्राथमिकता + Spaced Revision)",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.accent
                )
            }
            items(studyTasks, key = { it.id }) { task ->
                MissionTaskCard(task = task, onUpdateStatus = onUpdateTaskStatus)
            }
        }

        // Night Report Generator CTA at bottom of dashboard
        item {
            TacticalCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Night Report व कल का प्लान",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.accent
                        )
                        Text(
                            text = if (state.todayNightReport == null) {
                                "रात में आज का स्कोर सेव करें ताकि कल का मिशन आपके प्रदर्शन के अनुसार बने।"
                            } else {
                                "आज का स्कोर: ${state.todayNightReport.totalDailyScore}% • ${state.todayNightReport.nextDayPreviewHi}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onGenerateNightReport()
                            onNavigateToProgress()
                        },
                        modifier = Modifier.testTag("generate_night_report_home_button")
                    ) {
                        Icon(Icons.Filled.NightlightRound, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("रिपोर्ट")
                    }
                }
            }
        }
    }

    if (showMorningDialog) {
        MorningCheckinDialog(
            dateIso = state.todayIso,
            existing = state.morningCheckin,
            defaultTempC = profile.currentTempC,
            onDismiss = { showMorningDialog = false },
            onSave = {
                onSaveMorningCheckin(it)
                showMorningDialog = false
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

@Composable
fun MissionTaskCard(
    task: DailyMissionTaskEntity,
    onUpdateStatus: (DailyMissionTaskEntity, TaskStatus) -> Unit
) {
    val palette = LocalTacticalPalette.current
    var menuExpanded by remember { mutableStateOf(false) }
    var detailsExpanded by remember { mutableStateOf(false) }
    val hasExtraDetails = task.warmupHi != null || task.cooldownHi != null ||
        task.restIntervalHi != null || task.coachNoteHi.isNotBlank() ||
        task.actualDistanceKm != null

    TacticalCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = task.status == TaskStatus.COMPLETED,
                onCheckedChange = { checked ->
                    onUpdateStatus(task, if (checked) TaskStatus.COMPLETED else TaskStatus.PENDING)
                },
                colors = CheckboxDefaults.colors(
                    checkedColor = StatusCompleted,
                    uncheckedColor = palette.textMuted
                ),
                modifier = Modifier.testTag("task_${task.id}_checkbox")
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 6.dp)
            ) {
                Text(
                    text = task.titleHi,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = task.subtitleHi,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted
                )
            }
            Box(modifier = Modifier.padding(top = 4.dp, start = 6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { menuExpanded = true }
                        .testTag("task_${task.id}_status_menu")
                ) {
                    StatusPill(status = task.status)
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = "स्थिति बदलें",
                        tint = statusColor(task.status)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    TaskStatus.entries.forEach { st ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "${st.labelHi} (${st.labelEn})",
                                    color = statusColor(st)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onUpdateStatus(task, st)
                            },
                            modifier = Modifier.testTag("task_${task.id}_status_${st.name.lowercase()}")
                        )
                    }
                }
            }
        }

        if (hasExtraDetails) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { detailsExpanded = !detailsExpanded }
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = if (detailsExpanded) "विवरण छिपाएँ" else "विवरण व कोच नोट",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accent
                )
                Icon(
                    imageVector = if (detailsExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = palette.accent
                )
            }

            AnimatedVisibility(visible = detailsExpanded) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.surfaceElevated,
                    border = BorderStroke(0.8.dp, palette.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        task.targetDistanceKm?.let {
                            val targetT = task.targetTimeSec?.let { s -> DateUtils.formatDurationSec(s) } ?: "--"
                            Text(
                                text = "लक्ष्य दूरी: $it km | लक्ष्य समय: $targetT | प्रयास: ${task.safeEffortHi ?: ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.accent
                            )
                        }
                        task.warmupHi?.let { Text("Warm-up: $it", style = MaterialTheme.typography.bodySmall, color = palette.textMuted) }
                        task.restIntervalHi?.let { Text("Rest Interval: $it", style = MaterialTheme.typography.bodySmall, color = palette.textMuted) }
                        task.cooldownHi?.let { Text("Cool-down: $it", style = MaterialTheme.typography.bodySmall, color = palette.textMuted) }
                        if (task.actualDistanceKm != null || task.actualTimeSec != null) {
                            val actT = task.actualTimeSec?.let { DateUtils.formatDurationSec(it) } ?: "--"
                            val diffSec = if (task.actualTimeSec != null && task.targetTimeSec != null && task.actualTimeSec > 0) {
                                task.actualTimeSec - task.targetTimeSec
                            } else null
                            val diffStr = diffSec?.let { if (it <= 0) "${-it}s तेज" else "+${it}s धीमा" } ?: ""
                            Text(
                                text = "वास्तविक: ${task.actualDistanceKm ?: 0f} km | समय: $actT ${if (diffStr.isNotEmpty()) "($diffStr)" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusCompleted
                            )
                        }
                        if (task.coachNoteHi.isNotBlank()) {
                            Text(
                                text = "Coach Note: ${task.coachNoteHi}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
