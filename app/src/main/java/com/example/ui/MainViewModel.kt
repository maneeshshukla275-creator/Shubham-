package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ArmyGdRepository
import com.example.data.local.AppDatabase
import com.example.data.local.DailyMissionTaskEntity
import com.example.data.local.EveningCheckinEntity
import com.example.data.local.MockTestAttemptEntity
import com.example.data.local.MorningCheckinEntity
import com.example.data.local.NightReportEntity
import com.example.data.local.PyqQuestionEntity
import com.example.data.local.ReminderConfigEntity
import com.example.data.local.Run1600mRecordEntity
import com.example.data.local.StudyTopicEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.MissionSession
import com.example.data.model.StudySubject
import com.example.data.model.TaskStatus
import com.example.data.model.TopicStatus
import com.example.domain.AdaptiveCoachEngine
import com.example.domain.DateUtils
import com.example.domain.ReadinessMetrics
import com.example.domain.RecoveryAssessment
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class WeeklyProgressSummary(
    val totalRunKm: Float,
    val trainingDays: Int,
    val run1600mChangeSec: Int?, // negative = faster (improvement)
    val pullUpsDelta: Int?,
    val pushUpsDelta: Int?,
    val studyMinutes: Int,
    val pyqAccuracyPct: Int,
    val weakTopics: List<String>,
    val recoveryDays: Int
)

data class MonthlyProgressPoint(
    val dateIso: String,
    val physicalPct: Int,
    val studyPct: Int,
    val totalScore: Int
)

data class AppUiState(
    val isLoading: Boolean = true,
    val todayIso: String = DateUtils.todayIso(),
    val profile: UserProfileEntity? = null,
    val todayTasks: List<DailyMissionTaskEntity> = emptyList(),
    val morningCheckin: MorningCheckinEntity? = null,
    val eveningCheckin: EveningCheckinEntity? = null,
    val allEveningCheckins: List<EveningCheckinEntity> = emptyList(),
    val run1600mRecords: List<Run1600mRecordEntity> = emptyList(),
    val studyTopics: List<StudyTopicEntity> = emptyList(),
    val pyqQuestions: List<PyqQuestionEntity> = emptyList(),
    val mockAttempts: List<MockTestAttemptEntity> = emptyList(),
    val nightReports: List<NightReportEntity> = emptyList(),
    val todayNightReport: NightReportEntity? = null,
    val reminders: List<ReminderConfigEntity> = emptyList(),
    val recovery: RecoveryAssessment? = null,
    val readiness: ReadinessMetrics? = null,
    val weeklySummary: WeeklyProgressSummary? = null,
    val monthlyPoints: List<MonthlyProgressPoint> = emptyList(),
    val daysRemainingToRally: Int = 0,
    val missionProgressPct: Int = 0,
    val notificationsGranted: Boolean = false,
    val snackbarMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).appDao()
    private val repo = ArmyGdRepository(dao)

    private val todayIso = DateUtils.todayIso()
    private val _notificationsGranted = MutableStateFlow(ReminderScheduler.hasNotificationPermission(application))
    private val _snackbar = MutableStateFlow<String?>(null)

    // 1600m Stopwatch state
    private val _stopwatchRunning = MutableStateFlow(false)
    val stopwatchRunning: StateFlow<Boolean> = _stopwatchRunning
    private val _stopwatchElapsedSec = MutableStateFlow(0)
    val stopwatchElapsedSec: StateFlow<Int> = _stopwatchElapsedSec
    private var stopwatchJob: Job? = null

    init {
        viewModelScope.launch {
            repo.ensureInitializedAndTodayMission()
        }
    }

    private val coreFlowA = combine(
        repo.observeProfile(),
        repo.observeTasksForDate(todayIso),
        repo.observeMorningCheckin(todayIso),
        repo.observeEveningCheckin(todayIso),
        repo.observeAllEveningCheckins()
    ) { profile, tasks, morning, evening, allEvening ->
        CoreA(profile, tasks, morning, evening, allEvening)
    }

    private val coreFlowB = combine(
        repo.observeRun1600mRecords(),
        repo.observeStudyTopics(),
        repo.observePyqQuestions(),
        repo.observeMockAttempts(),
        repo.observeNightReports()
    ) { runs, topics, pyqs, attempts, reports ->
        CoreB(runs, topics, pyqs, attempts, reports)
    }

    private val coreFlowC = combine(
        repo.observeAllTasks(),
        repo.observeReminders(),
        _notificationsGranted,
        _snackbar
    ) { allTasks, reminders, notifGranted, snack ->
        CoreC(allTasks, reminders, notifGranted, snack)
    }

    val uiState: StateFlow<AppUiState> = combine(coreFlowA, coreFlowB, coreFlowC) { a, b, c ->
        val profile = a.profile
        if (profile == null) {
            AppUiState(isLoading = true)
        } else {
            val yesterdayIso = DateUtils.addDaysIso(todayIso, -1)
            val yesterdayEvening = a.allEvening.firstOrNull { it.dateIso == yesterdayIso }
            val recovery = AdaptiveCoachEngine.assessRecovery(profile, a.morning, yesterdayEvening)
            val readiness = AdaptiveCoachEngine.computeReadinessMetrics(
                profile = profile,
                run1600mRecords = b.runs,
                eveningCheckins = a.allEvening,
                topics = b.topics,
                attempts = b.attempts,
                pyqQuestions = b.pyqs
            )

            val daysRemaining = DateUtils.daysBetweenIso(todayIso, profile.rallyStartDateIso).coerceAtLeast(0)
            val totalSpan = DateUtils.daysBetweenIso(profile.startDateIso, profile.rallyStartDateIso).coerceAtLeast(1)
            val elapsed = DateUtils.daysBetweenIso(profile.startDateIso, todayIso).coerceAtLeast(0)
            val timeProgress = ((elapsed.toFloat() / totalSpan) * 100f).roundToInt().coerceIn(0, 100)

            val weekCutoff = DateUtils.addDaysIso(todayIso, -6)
            val weekEvening = a.allEvening.filter { it.dateIso >= weekCutoff }
            val weekTasks = c.allTasks.filter { it.dateIso >= weekCutoff }
            val weekStudyMin = weekTasks.filter {
                it.session == MissionSession.STUDY && it.status == TaskStatus.COMPLETED
            }.sumOf { it.targetStudyMin ?: 30 }

            val weekRuns = b.runs.filter { it.dateIso >= weekCutoff }.sortedBy { it.dateIso }
            val runDelta = if (weekRuns.size >= 2) weekRuns.last().timeSeconds - weekRuns.first().timeSeconds else null

            val sortedWeekEv = weekEvening.sortedBy { it.dateIso }
            val pullDelta = if (sortedWeekEv.size >= 2) sortedWeekEv.last().pullUpsDone - sortedWeekEv.first().pullUpsDone else null
            val pushDelta = if (sortedWeekEv.size >= 2) sortedWeekEv.last().pushUpsDone - sortedWeekEv.first().pushUpsDone else null

            val weekAttempts = b.attempts.filter { it.dateIso >= weekCutoff }
            val weekAcc = if (weekAttempts.isEmpty()) 0 else weekAttempts.map { it.accuracyPercent }.average().roundToInt()
            val weakTopics = b.topics.filter {
                it.status == TopicStatus.REVISION_DUE ||
                    ((it.subject == StudySubject.GK || it.subject == StudySubject.GS) && it.status == TopicStatus.NOT_STARTED)
            }.take(4).map { it.titleHi }
            val recoveryDaysCount = weekTasks.count {
                it.session == MissionSession.EVENING && it.taskType == "RUNNING" &&
                    it.runType?.name == "RECOVERY_RUN" && it.status == TaskStatus.COMPLETED
            }

            val weekly = WeeklyProgressSummary(
                totalRunKm = ((weekEvening.sumOf { it.actualDistanceKm.toDouble() }) * 10.0).roundToInt() / 10f,
                trainingDays = weekEvening.count { it.reachedGround },
                run1600mChangeSec = runDelta,
                pullUpsDelta = pullDelta,
                pushUpsDelta = pushDelta,
                studyMinutes = weekStudyMin,
                pyqAccuracyPct = weekAcc,
                weakTopics = weakTopics,
                recoveryDays = recoveryDaysCount
            )

            val monthCutoff = DateUtils.addDaysIso(todayIso, -29)
            val monthly = b.reports.filter { it.dateIso >= monthCutoff }
                .sortedBy { it.dateIso }
                .map { MonthlyProgressPoint(it.dateIso, it.physicalCompletionPct, it.studyCompletionPct, it.totalDailyScore) }

            AppUiState(
                isLoading = false,
                todayIso = todayIso,
                profile = profile,
                todayTasks = a.tasks,
                morningCheckin = a.morning,
                eveningCheckin = a.evening,
                allEveningCheckins = a.allEvening,
                run1600mRecords = b.runs,
                studyTopics = b.topics,
                pyqQuestions = b.pyqs,
                mockAttempts = b.attempts,
                nightReports = b.reports,
                todayNightReport = b.reports.firstOrNull { it.dateIso == todayIso },
                reminders = c.reminders,
                recovery = recovery,
                readiness = readiness,
                weeklySummary = weekly,
                monthlyPoints = monthly,
                daysRemainingToRally = daysRemaining,
                missionProgressPct = maxOf(timeProgress, (readiness.overallPct * 0.25f).roundToInt()),
                notificationsGranted = c.notifGranted,
                snackbarMessage = c.snackbar
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppUiState(isLoading = true)
    )

    fun refreshNotificationPermission() {
        _notificationsGranted.value = ReminderScheduler.hasNotificationPermission(getApplication())
    }

    fun clearSnackbar() {
        _snackbar.value = null
    }

    fun showMessage(msg: String) {
        _snackbar.value = msg
    }

    fun updateTaskStatus(
        task: DailyMissionTaskEntity,
        status: TaskStatus,
        actualDist: Float? = task.actualDistanceKm,
        actualTimeSec: Int? = task.actualTimeSec,
        actualReps: Int? = task.actualRepsOrSec,
        note: String? = task.modificationNote
    ) {
        viewModelScope.launch {
            repo.updateTaskStatus(task, status, actualDist, actualTimeSec, actualReps, note)
        }
    }

    fun regenerateTodayMission() {
        viewModelScope.launch {
            repo.regenerateMissionForDate(todayIso)
            _snackbar.value = "आज का Mission नवीनतम स्थिति के अनुसार अपडेट किया गया।"
        }
    }

    fun saveMorningCheckin(checkin: MorningCheckinEntity) {
        viewModelScope.launch {
            repo.saveMorningCheckin(checkin)
            _snackbar.value = "सुबह का Check-in सेव हुआ और आज का प्लान समायोजित किया गया।"
        }
    }

    fun saveEveningCheckin(checkin: EveningCheckinEntity) {
        viewModelScope.launch {
            repo.saveEveningCheckin(checkin)
            _snackbar.value = if (checkin.painOrDizzinessReported) {
                "सुरक्षा चेतावनी: दर्द/चक्कर दर्ज हुआ। कठिन अभ्यास रोकें और आराम करें।"
            } else {
                "शाम की Ground रिपोर्ट सेव हुई! प्रगति अपडेट की गई।"
            }
        }
    }

    // 1600m Stopwatch controls
    fun toggleStopwatch() {
        if (_stopwatchRunning.value) {
            _stopwatchRunning.value = false
            stopwatchJob?.cancel()
        } else {
            _stopwatchRunning.value = true
            stopwatchJob?.cancel()
            stopwatchJob = viewModelScope.launch {
                while (_stopwatchRunning.value) {
                    delay(1000L)
                    _stopwatchElapsedSec.value += 1
                }
            }
        }
    }

    fun resetStopwatch() {
        _stopwatchRunning.value = false
        stopwatchJob?.cancel()
        _stopwatchElapsedSec.value = 0
    }

    fun save1600mRecord(timeSeconds: Int, location: String, notes: String) {
        if (timeSeconds <= 0) {
            _snackbar.value = "कृपया सही समय (सेकंड) दर्ज करें।"
            return
        }
        viewModelScope.launch {
            repo.addRun1600mRecord(todayIso, timeSeconds, location, notes)
            _snackbar.value = "1600m वास्तविक समय (${DateUtils.formatDurationSec(timeSeconds)}) सेव हो गया!"
        }
    }

    fun delete1600mRecord(id: Long) {
        viewModelScope.launch {
            repo.deleteRun1600mRecord(id)
        }
    }

    fun updateTopicStatus(topic: StudyTopicEntity, status: TopicStatus) {
        viewModelScope.launch {
            repo.updateTopicProgress(topic, status)
            _snackbar.value = "विषय स्थिति '${status.labelHi}' में अपडेट हुई।"
        }
    }

    fun addPyqQuestion(
        subject: StudySubject,
        topic: String,
        questionHi: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctIndex: Int,
        explanationHi: String,
        sourcePaper: String
    ) {
        viewModelScope.launch {
            repo.addPyqQuestion(
                PyqQuestionEntity(
                    subject = subject,
                    topic = topic.ifBlank { subject.labelHi },
                    questionHi = questionHi,
                    optionA = optionA,
                    optionB = optionB,
                    optionC = optionC,
                    optionD = optionD,
                    correctOptionIndex = correctIndex,
                    explanationHi = explanationHi.ifBlank { "PYQ उत्तर कुंजी के अनुसार सही विकल्प चुनें।" },
                    sourcePaperLabel = sourcePaper.ifBlank { "मेरा PYQ पेपर" }
                )
            )
            _snackbar.value = "नया PYQ प्रश्न सफलतापूर्वक जोड़ा गया।"
        }
    }

    fun toggleBookmark(question: PyqQuestionEntity) {
        viewModelScope.launch {
            repo.toggleBookmark(question)
        }
    }

    fun recordPyqAnswer(question: PyqQuestionEntity, selectedOption: Int) {
        viewModelScope.launch {
            repo.recordPyqAnswer(question, selectedOption)
        }
    }

    fun saveMockAttempt(
        title: String,
        subjectFilter: String,
        totalQuestions: Int,
        attemptedCount: Int,
        correctCount: Int,
        wrongCount: Int,
        skippedCount: Int,
        negativeMarkingApplied: Boolean,
        correctMark: Float,
        negativePenalty: Float,
        durationSeconds: Int
    ) {
        val rawScore = (correctCount * correctMark) - if (negativeMarkingApplied) (wrongCount * negativePenalty) else 0f
        val maxScore = totalQuestions * correctMark
        val accuracy = if (attemptedCount == 0) 0f else (correctCount.toFloat() / attemptedCount) * 100f

        viewModelScope.launch {
            repo.saveMockAttempt(
                MockTestAttemptEntity(
                    dateIso = todayIso,
                    title = title,
                    subjectFilter = subjectFilter,
                    totalQuestions = totalQuestions,
                    attemptedCount = attemptedCount,
                    correctCount = correctCount,
                    wrongCount = wrongCount,
                    skippedCount = skippedCount,
                    negativeMarkingApplied = negativeMarkingApplied,
                    scoreEarned = rawScore,
                    maxScore = maxScore,
                    accuracyPercent = (accuracy * 10f).roundToInt() / 10f,
                    durationSeconds = durationSeconds
                )
            )
            _snackbar.value = "Mock Test सहेजा गया! स्कोर: $rawScore / $maxScore"
        }
    }

    fun generateNightReport() {
        viewModelScope.launch {
            repo.generateAndSaveNightReport(todayIso)
            _snackbar.value = "आज की Night Report तैयार हो गई और कल का प्लान अपडेट किया गया।"
        }
    }

    fun updateProfile(profile: UserProfileEntity) {
        viewModelScope.launch {
            repo.updateProfile(profile)
            _snackbar.value = "प्रोफाइल और मानक सहेजे गए।"
        }
    }

    fun toggleReminder(reminder: ReminderConfigEntity) {
        viewModelScope.launch {
            val updated = reminder.copy(enabled = !reminder.enabled)
            repo.updateReminder(updated)
            val all = uiState.value.reminders.map { if (it.id == updated.id) updated else it }
            ReminderScheduler.syncReminders(getApplication(), all)
        }
    }

    fun syncAllReminders() {
        ReminderScheduler.syncReminders(getApplication(), uiState.value.reminders)
        ReminderScheduler.sendTestNotification(getApplication())
    }

    suspend fun buildBackupJson(): String = repo.exportBackupJson()
    suspend fun buildCsvText(): String = repo.exportCsv()

    fun restoreFromJson(json: String) {
        viewModelScope.launch {
            try {
                repo.importBackupJson(json)
                _snackbar.value = "बैकअप सफलतापूर्वक रीस्टोर हो गया!"
            } catch (e: Exception) {
                _snackbar.value = "बैकअप रीस्टोर विफल: ${e.message ?: "अमान्य फ़ाइल"}"
            }
        }
    }

    private data class CoreA(
        val profile: UserProfileEntity?,
        val tasks: List<DailyMissionTaskEntity>,
        val morning: MorningCheckinEntity?,
        val evening: EveningCheckinEntity?,
        val allEvening: List<EveningCheckinEntity>
    )

    private data class CoreB(
        val runs: List<Run1600mRecordEntity>,
        val topics: List<StudyTopicEntity>,
        val pyqs: List<PyqQuestionEntity>,
        val attempts: List<MockTestAttemptEntity>,
        val reports: List<NightReportEntity>
    )

    private data class CoreC(
        val allTasks: List<DailyMissionTaskEntity>,
        val reminders: List<ReminderConfigEntity>,
        val notifGranted: Boolean,
        val snackbar: String?
    )
}
