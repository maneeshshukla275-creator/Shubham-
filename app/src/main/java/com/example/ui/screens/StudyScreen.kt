package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DailyMissionTaskEntity
import com.example.data.local.PyqQuestionEntity
import com.example.data.local.StudyTopicEntity
import com.example.data.model.MissionSession
import com.example.data.model.StudySubject
import com.example.data.model.TaskStatus
import com.example.data.model.TopicStatus
import com.example.domain.DateUtils
import com.example.ui.AppUiState
import com.example.ui.components.MetricMiniCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.theme.LocalTacticalPalette
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.StatusMissed
import com.example.ui.theme.StatusPending
import com.example.ui.theme.TacticalMonoFont
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    state: AppUiState,
    onUpdateTaskStatus: (DailyMissionTaskEntity, TaskStatus) -> Unit,
    onUpdateTopicStatus: (StudyTopicEntity, TopicStatus) -> Unit,
    onAddPyqQuestion: (StudySubject, String, String, String, String, String, String, Int, String, String) -> Unit,
    onToggleBookmark: (PyqQuestionEntity) -> Unit,
    onRecordPyqAnswer: (PyqQuestionEntity, Int) -> Unit,
    onSaveMockAttempt: (String, String, Int, Int, Int, Int, Int, Boolean, Float, Float, Int) -> Unit
) {
    val palette = LocalTacticalPalette.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("दैनिक पाठ (2h)", "PYQ बैंक", "Mock Test")

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = palette.accent
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, maxLines = 1) },
                    modifier = Modifier.testTag("study_subtab_$idx")
                )
            }
        }

        when (selectedTab) {
            0 -> StudyLessonsTab(
                state = state,
                onUpdateTaskStatus = onUpdateTaskStatus,
                onUpdateTopicStatus = onUpdateTopicStatus
            )
            1 -> PyqBankTab(
                state = state,
                onAddPyqQuestion = onAddPyqQuestion,
                onToggleBookmark = onToggleBookmark,
                onRecordPyqAnswer = onRecordPyqAnswer
            )
            else -> MockTestTab(
                state = state,
                onRecordPyqAnswer = onRecordPyqAnswer,
                onSaveMockAttempt = onSaveMockAttempt
            )
        }
    }
}

@Composable
private fun StudyLessonsTab(
    state: AppUiState,
    onUpdateTaskStatus: (DailyMissionTaskEntity, TaskStatus) -> Unit,
    onUpdateTopicStatus: (StudyTopicEntity, TopicStatus) -> Unit
) {
    val palette = LocalTacticalPalette.current
    var subjectFilter by remember { mutableStateOf<StudySubject?>(null) }
    var expandedTopicId by remember { mutableStateOf<Long?>(null) }

    val studyTasks = state.todayTasks.filter { it.session == MissionSession.STUDY }
    val revisionDueCount = state.studyTopics.count { it.status == TopicStatus.REVISION_DUE }
    val filteredTopics = if (subjectFilter == null) state.studyTopics else {
        state.studyTopics.filter { it.subject == subjectFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TacticalCard(highlightGold = true) {
                Text(
                    text = "दैनिक 2 घंटे Study Coach (GK/GS कमजोर विषय प्राथमिकता)",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.accent
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Spaced Revision सक्रिय है • रिवीजन बाकी विषय: $revisionDueCount • GK व GS को प्रतिदिन प्राथमिकता दी जाती है।",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted
                )
            }
        }

        if (studyTasks.isNotEmpty()) {
            item {
                SectionHeader(titleHi = "आज के पढ़ाई टास्क", badgeEn = "120 MIN")
            }
            items(studyTasks, key = { it.id }) { task ->
                MissionTaskCard(task = task, onUpdateStatus = onUpdateTaskStatus)
            }
        }

        item {
            SectionHeader(titleHi = "छोटे हिंदी पाठ व Spaced Revision", badgeEn = "${state.studyTopics.size} TOPICS")
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = subjectFilter == null,
                    onClick = { subjectFilter = null },
                    label = { Text("सभी विषय") }
                )
                StudySubject.entries.forEach { subj ->
                    FilterChip(
                        selected = subjectFilter == subj,
                        onClick = { subjectFilter = subj },
                        label = { Text("${subj.shortEn} (${subj.labelHi})") }
                    )
                }
            }
        }

        items(filteredTopics, key = { it.id }) { topic ->
            val expanded = expandedTopicId == topic.id
            TacticalCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedTopicId = if (expanded) null else topic.id },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = palette.accent.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = topic.subject.shortEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.accent,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            if (topic.subject.isWeakFocus) {
                                Text("कमजोर फोकस", style = MaterialTheme.typography.labelSmall, color = StatusPending)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = topic.titleHi,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "स्थिति: ${topic.status.labelHi} (${topic.status.labelEn})" +
                                (topic.nextRevisionDateIso?.let { " • अगला रिवीजन: $it" } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = "पाठ खोलें",
                        tint = palette.accent
                    )
                }

                AnimatedVisibility(visible = expanded) {
                    Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = topic.explanationHi,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.surfaceElevated,
                            border = BorderStroke(0.8.dp, palette.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("महत्वपूर्ण तथ्य (Key Facts)", style = MaterialTheme.typography.titleSmall, color = palette.accent)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(topic.keyFactsHi, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                        Text("Topic Status अपडेट करें:", style = MaterialTheme.typography.labelMedium, color = palette.textMuted)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TopicStatus.entries.forEach { st ->
                                FilterChip(
                                    selected = topic.status == st,
                                    onClick = { onUpdateTopicStatus(topic, st) },
                                    label = { Text(st.labelHi) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PyqBankTab(
    state: AppUiState,
    onAddPyqQuestion: (StudySubject, String, String, String, String, String, String, Int, String, String) -> Unit,
    onToggleBookmark: (PyqQuestionEntity) -> Unit,
    onRecordPyqAnswer: (PyqQuestionEntity, Int) -> Unit
) {
    val palette = LocalTacticalPalette.current
    var filterSubject by remember { mutableStateOf<StudySubject?>(null) }
    var onlyWrong by remember { mutableStateOf(false) }
    var onlyBookmarked by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    val selectedOptionMap = remember { mutableStateMapOf<Long, Int>() }

    val totalAttempts = state.pyqQuestions.sumOf { it.attemptCount }
    val totalWrong = state.pyqQuestions.sumOf { it.wrongCount }
    val accuracyPct = if (totalAttempts == 0) 0 else {
        (((totalAttempts - totalWrong).toFloat() / totalAttempts) * 100f).toInt().coerceIn(0, 100)
    }

    val filtered = state.pyqQuestions.filter { q ->
        (filterSubject == null || q.subject == filterSubject) &&
            (!onlyWrong || q.wrongCount > 0) &&
            (!onlyBookmarked || q.isBookmarked)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricMiniCard("कुल PYQ", "${state.pyqQuestions.size}", modifier = Modifier.weight(1f))
                MetricMiniCard("Accuracy", if (totalAttempts == 0) "--" else "$accuracyPct%", accentColor = StatusCompleted, modifier = Modifier.weight(1f))
                MetricMiniCard("गलत प्रश्न", "${state.pyqQuestions.count { it.wrongCount > 0 }}", accentColor = StatusMissed, modifier = Modifier.weight(1f))
            }
        }

        item {
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_pyq_button"),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("अपना PYQ प्रश्न जोड़ें", color = MaterialTheme.colorScheme.onPrimary)
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = filterSubject == null && !onlyWrong && !onlyBookmarked, onClick = {
                    filterSubject = null; onlyWrong = false; onlyBookmarked = false
                }, label = { Text("सभी") })
                FilterChip(selected = onlyWrong, onClick = { onlyWrong = !onlyWrong }, label = { Text("गलत सूची") })
                FilterChip(selected = onlyBookmarked, onClick = { onlyBookmarked = !onlyBookmarked }, label = { Text("Bookmarked") })
                StudySubject.entries.forEach { s ->
                    FilterChip(
                        selected = filterSubject == s,
                        onClick = { filterSubject = if (filterSubject == s) null else s },
                        label = { Text(s.shortEn) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                TacticalCard {
                    Text(
                        text = "इस फ़िल्टर में कोई प्रश्न नहीं मिला। नया PYQ जोड़ें या फ़िल्टर बदलें।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textMuted
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { q ->
            val picked = selectedOptionMap[q.id]
            TacticalCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${q.subject.shortEn} • ${q.topic} • ${q.sourcePaperLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accent,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onToggleBookmark(q) }) {
                        Icon(
                            imageVector = if (q.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = palette.accent
                        )
                    }
                }
                Text(text = q.questionHi, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))

                val options = listOf(q.optionA, q.optionB, q.optionC, q.optionD)
                options.forEachIndexed { idx, opt ->
                    val isPicked = picked == idx
                    val isRight = idx == q.correctOptionIndex
                    val borderColor = when {
                        picked == null -> palette.border
                        isRight -> StatusCompleted
                        isPicked -> StatusMissed
                        else -> palette.border
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable(enabled = picked == null) {
                                selectedOptionMap[q.id] = idx
                                onRecordPyqAnswer(q, idx)
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = if (picked != null && isRight) StatusCompleted.copy(alpha = 0.14f)
                        else if (picked != null && isPicked && !isRight) StatusMissed.copy(alpha = 0.14f)
                        else palette.surfaceElevated,
                        border = BorderStroke(0.8.dp, borderColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${'A' + idx}. $opt",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (picked != null && isRight) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "सही", tint = StatusCompleted)
                            } else if (picked != null && isPicked && !isRight) {
                                Icon(Icons.Filled.Close, contentDescription = "गलत", tint = StatusMissed)
                            }
                        }
                    }
                }

                if (picked != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "व्याख्या (Explanation): ${q.explanationHi}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.secondaryAccent
                    )
                    TextButton(onClick = { selectedOptionMap.remove(q.id) }) {
                        Text("फिर से अभ्यास करें")
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddPyqDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { subj, topic, qText, a, b, c, d, corrIdx, exp, paper ->
                onAddPyqQuestion(subj, topic, qText, a, b, c, d, corrIdx, exp, paper)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun MockTestTab(
    state: AppUiState,
    onRecordPyqAnswer: (PyqQuestionEntity, Int) -> Unit,
    onSaveMockAttempt: (String, String, Int, Int, Int, Int, Int, Boolean, Float, Float, Int) -> Unit
) {
    val profile = state.profile ?: return
    val palette = LocalTacticalPalette.current
    var selectedSubject by remember { mutableStateOf<StudySubject?>(null) }
    var negativeMarking by remember { mutableStateOf(profile.negativeMarkingEnabled) }
    var activeQuestions by remember { mutableStateOf<List<PyqQuestionEntity>>(emptyList()) }
    var currentIdx by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<Long, Int>() }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(1000L)
            elapsedSeconds += 1
        }
    }

    if (isRunning && activeQuestions.isNotEmpty()) {
        val q = activeQuestions[currentIdx]
        val picked = answers[q.id]
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "प्रश्न ${currentIdx + 1} / ${activeQuestions.size}",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.accent
                )
                Text(
                    text = DateUtils.formatDurationSec(elapsedSeconds),
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = TacticalMonoFont),
                    color = palette.secondaryAccent
                )
            }
            TacticalCard(highlightGold = true) {
                Text("${q.subject.shortEn} • ${q.topic}", style = MaterialTheme.typography.labelSmall, color = palette.accent)
                Spacer(modifier = Modifier.height(6.dp))
                Text(q.questionHi, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))
                listOf(q.optionA, q.optionB, q.optionC, q.optionD).forEachIndexed { idx, opt ->
                    val selected = picked == idx
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { answers[q.id] = idx },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) palette.accent.copy(alpha = 0.2f) else palette.surfaceElevated,
                        border = BorderStroke(0.8.dp, if (selected) palette.accent else palette.border)
                    ) {
                        Text(
                            text = "${'A' + idx}. $opt",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedButton(
                    onClick = { if (currentIdx > 0) currentIdx -= 1 },
                    enabled = currentIdx > 0
                ) { Text("पिछला") }
                if (currentIdx < activeQuestions.lastIndex) {
                    Button(onClick = { currentIdx += 1 }) { Text("अगला") }
                } else {
                    Button(
                        onClick = {
                            isRunning = false
                            var correct = 0
                            var wrong = 0
                            var skipped = 0
                            activeQuestions.forEach { item ->
                                val ans = answers[item.id]
                                if (ans == null) {
                                    skipped++
                                } else {
                                    onRecordPyqAnswer(item, ans)
                                    if (ans == item.correctOptionIndex) correct++ else wrong++
                                }
                            }
                            val attempted = correct + wrong
                            val subjName = selectedSubject?.shortEn ?: "All Subjects"
                            onSaveMockAttempt(
                                "Army GD Mock (${activeQuestions.size}Q)",
                                subjName,
                                activeQuestions.size,
                                attempted,
                                correct,
                                wrong,
                                skipped,
                                negativeMarking,
                                profile.correctMarks,
                                profile.negativePenalty,
                                elapsedSeconds
                            )
                            activeQuestions = emptyList()
                            answers.clear()
                            elapsedSeconds = 0
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = StatusCompleted),
                        modifier = Modifier.testTag("submit_mock_test_button")
                    ) {
                        Text("टेस्ट जमा करें", color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TacticalCard(highlightGold = true) {
                Text("Army GD Mock Test कॉन्फ़िगरेशन", style = MaterialTheme.typography.titleMedium, color = palette.accent)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Negative Marking लागू करें", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "सही: +${profile.correctMarks} • गलत: -${profile.negativePenalty} (आधिकारिक अधिसूचना अनुसार Profile में बदलें)",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                    Switch(checked = negativeMarking, onCheckedChange = { negativeMarking = it })
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(selected = selectedSubject == null, onClick = { selectedSubject = null }, label = { Text("Full Mixed") })
                    StudySubject.entries.forEach { s ->
                        FilterChip(selected = selectedSubject == s, onClick = { selectedSubject = s }, label = { Text(s.shortEn) })
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        val pool = state.pyqQuestions.filter { selectedSubject == null || it.subject == selectedSubject }
                        if (pool.isNotEmpty()) {
                            activeQuestions = pool.shuffled().take(15)
                            currentIdx = 0
                            answers.clear()
                            elapsedSeconds = 0
                            isRunning = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_mock_test_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Mock Test शुरू करें", color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }

        item {
            SectionHeader(titleHi = "Attempt History (पिछले टेस्ट)", badgeEn = "${state.mockAttempts.size}")
        }

        if (state.mockAttempts.isEmpty()) {
            item {
                TacticalCard {
                    Text(
                        text = "अभी कोई Mock Test हल नहीं किया गया है। ऊपर से पहला टेस्ट शुरू करें।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textMuted
                    )
                }
            }
        } else {
            items(state.mockAttempts, key = { it.id }) { attempt ->
                TacticalCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(attempt.title, style = MaterialTheme.typography.titleSmall, color = palette.accent)
                        Text(
                            text = "${attempt.scoreEarned} / ${attempt.maxScore}",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = TacticalMonoFont, color = StatusCompleted)
                        )
                    }
                    Text(
                        text = "${attempt.dateIso} • ${attempt.subjectFilter} • सटीकता: ${attempt.accuracyPercent}% • समय: ${DateUtils.formatDurationSec(attempt.durationSeconds)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted
                    )
                    Text(
                        text = "सही: ${attempt.correctCount} | गलत: ${attempt.wrongCount} | छोड़े: ${attempt.skippedCount} | Negative Marking: ${if (attempt.negativeMarkingApplied) "हाँ" else "नहीं"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun AddPyqDialog(
    onDismiss: () -> Unit,
    onAdd: (StudySubject, String, String, String, String, String, String, Int, String, String) -> Unit
) {
    var subject by remember { mutableStateOf(StudySubject.GK) }
    var topic by remember { mutableStateOf("") }
    var question by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var explanation by remember { mutableStateOf("") }
    var paper by remember { mutableStateOf("Army GD PYQ") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("नया PYQ प्रश्न जोड़ें") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StudySubject.entries.forEach { s ->
                        FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s.shortEn) })
                    }
                }
                OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Topic (उदा: इतिहास)") }, singleLine = true)
                OutlinedTextField(value = paper, onValueChange = { paper = it }, label = { Text("Paper / वर्ष") }, singleLine = true)
                OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text("प्रश्न (हिंदी में)") })
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("विकल्प A") }, singleLine = true)
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("विकल्प B") }, singleLine = true)
                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("विकल्प C") }, singleLine = true)
                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("विकल्प D") }, singleLine = true)
                Text("सही उत्तर चुनें:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("A", "B", "C", "D").forEachIndexed { idx, lbl ->
                        FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text(lbl) })
                    }
                }
                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("हिंदी में व्याख्या") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (question.isNotBlank() && optA.isNotBlank() && optB.isNotBlank()) {
                        onAdd(subject, topic, question, optA, optB, optC.ifBlank { "-" }, optD.ifBlank { "-" }, correctIdx, explanation, paper)
                    }
                },
                modifier = Modifier.testTag("save_new_pyq_button")
            ) { Text("जोड़ें") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("रद्द करें") }
        }
    )
}
