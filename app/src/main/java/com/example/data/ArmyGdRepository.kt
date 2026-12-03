package com.example.data

import com.example.data.local.AppDao
import com.example.data.local.DailyMissionTaskEntity
import com.example.data.local.EveningCheckinEntity
import com.example.data.local.MockTestAttemptEntity
import com.example.data.local.MorningCheckinEntity
import com.example.data.local.NightReportEntity
import com.example.data.local.PyqQuestionEntity
import com.example.data.local.ReminderConfigEntity
import com.example.data.local.Run1600mRecordEntity
import com.example.data.local.SeedData
import com.example.data.local.StudyTopicEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.MissionSession
import com.example.data.model.TaskStatus
import com.example.data.model.TopicStatus
import com.example.domain.AdaptiveCoachEngine
import com.example.domain.BackupManager
import com.example.domain.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ArmyGdRepository(private val dao: AppDao) {

    fun observeProfile(): Flow<UserProfileEntity?> = dao.observeProfile()
    fun observeTasksForDate(dateIso: String): Flow<List<DailyMissionTaskEntity>> = dao.observeTasksForDate(dateIso)
    fun observeAllTasks(): Flow<List<DailyMissionTaskEntity>> = dao.observeAllTasks()
    fun observeMorningCheckin(dateIso: String): Flow<MorningCheckinEntity?> = dao.observeMorningCheckin(dateIso)
    fun observeEveningCheckin(dateIso: String): Flow<EveningCheckinEntity?> = dao.observeEveningCheckin(dateIso)
    fun observeAllEveningCheckins(): Flow<List<EveningCheckinEntity>> = dao.observeAllEveningCheckins()
    fun observeRun1600mRecords(): Flow<List<Run1600mRecordEntity>> = dao.observeRun1600mRecords()
    fun observeStudyTopics(): Flow<List<StudyTopicEntity>> = dao.observeStudyTopics()
    fun observePyqQuestions(): Flow<List<PyqQuestionEntity>> = dao.observePyqQuestions()
    fun observeMockAttempts(): Flow<List<MockTestAttemptEntity>> = dao.observeMockAttempts()
    fun observeNightReports(): Flow<List<NightReportEntity>> = dao.observeNightReports()
    fun observeNightReportForDate(dateIso: String): Flow<NightReportEntity?> = dao.observeNightReportForDate(dateIso)
    fun observeReminders(): Flow<List<ReminderConfigEntity>> = dao.observeReminders()

    suspend fun ensureInitializedAndTodayMission() {
        val today = DateUtils.todayIso()
        var profile = dao.getProfileOnce()
        if (profile == null) {
            profile = UserProfileEntity(startDateIso = today)
            dao.upsertProfile(profile)
        }
        if (dao.getStudyTopicsOnce().isEmpty()) {
            dao.insertStudyTopics(SeedData.defaultStudyTopics())
        }
        if (dao.getPyqQuestionsOnce().isEmpty()) {
            dao.insertPyqQuestions(SeedData.defaultPyqQuestions())
        }
        if (dao.getRemindersOnce().isEmpty()) {
            dao.insertReminders(SeedData.defaultReminders())
        }
        // Automatically mark due topics as REVISION_DUE when their spaced revision date arrives
        val topics = dao.getStudyTopicsOnce()
        topics.forEach { topic ->
            if (topic.status == TopicStatus.COMPLETED &&
                topic.nextRevisionDateIso != null &&
                topic.nextRevisionDateIso <= today
            ) {
                dao.updateStudyTopic(topic.copy(status = TopicStatus.REVISION_DUE))
            }
        }
        // Generate today's adaptive mission if not generated yet
        if (dao.getTasksForDateOnce(today).isEmpty()) {
            regenerateMissionForDate(today)
        }
    }

    suspend fun regenerateMissionForDate(dateIso: String) {
        val profile = dao.getProfileOnce() ?: return
        val morning = dao.getMorningCheckinOnce(dateIso)
        val yesterdayIso = DateUtils.addDaysIso(dateIso, -1)
        val yesterdayEvening = dao.getEveningCheckinOnce(yesterdayIso)
        val recentEvening = dao.getAllEveningCheckinsOnce()
        val runRecords = dao.getRun1600mRecordsOnce()
        val topics = dao.getStudyTopicsOnce()

        val generated = AdaptiveCoachEngine.generateDailyMission(
            dateIso = dateIso,
            profile = profile,
            morning = morning,
            yesterdayEvening = yesterdayEvening,
            recentEveningCheckins = recentEvening,
            run1600mRecords = runRecords,
            topics = topics
        )
        dao.deleteTasksForDate(dateIso)
        dao.insertTasks(generated)
    }

    suspend fun updateTaskStatus(
        task: DailyMissionTaskEntity,
        newStatus: TaskStatus,
        actualDistanceKm: Float? = task.actualDistanceKm,
        actualTimeSec: Int? = task.actualTimeSec,
        actualRepsOrSec: Int? = task.actualRepsOrSec,
        modificationNote: String? = task.modificationNote
    ) {
        dao.updateTask(
            task.copy(
                status = newStatus,
                actualDistanceKm = actualDistanceKm,
                actualTimeSec = actualTimeSec,
                actualRepsOrSec = actualRepsOrSec,
                modificationNote = modificationNote
            )
        )
    }

    suspend fun saveMorningCheckin(checkin: MorningCheckinEntity) {
        dao.upsertMorningCheckin(checkin)
        val profile = dao.getProfileOnce()
        if (profile != null) {
            dao.upsertProfile(profile.copy(currentTempC = checkin.ambientTempC))
        }
        // Update morning task only (never doubles evening workload!)
        val tasks = dao.getTasksForDateOnce(checkin.dateIso)
        val morningTask = tasks.firstOrNull { it.session == MissionSession.MORNING }
        if (morningTask != null) {
            val status = when {
                checkin.morningWorkoutDone -> TaskStatus.COMPLETED
                !checkin.morningTimeAvailable -> TaskStatus.MISSED
                else -> TaskStatus.PENDING
            }
            dao.updateTask(morningTask.copy(status = status))
        }
        // If pain or extreme heat or extreme fatigue reported and evening hasn't started, adapt today's evening tasks safely
        val eveningPending = tasks.filter { it.session == MissionSession.EVENING && it.status == TaskStatus.PENDING }
        if (eveningPending.isNotEmpty() && (checkin.hasPain || checkin.fatigueLevel >= 8 || checkin.ambientTempC >= (profile?.heatThresholdC ?: 36))) {
            // Preserve completed tasks, adapt pending ones safely by regenerating and keeping completed morning status
            regenerateMissionForDate(checkin.dateIso)
        }
    }

    suspend fun saveEveningCheckin(checkin: EveningCheckinEntity) {
        dao.upsertEveningCheckin(checkin)
        val tasks = dao.getTasksForDateOnce(checkin.dateIso)
        tasks.filter { it.session == MissionSession.EVENING }.forEach { task ->
            when (task.taskType) {
                "RUNNING" -> {
                    val status = when {
                        checkin.runningCompleted -> TaskStatus.COMPLETED
                        !checkin.reachedGround -> TaskStatus.MISSED
                        checkin.actualDistanceKm > 0f -> TaskStatus.MODIFIED
                        else -> TaskStatus.MISSED
                    }
                    dao.updateTask(
                        task.copy(
                            status = status,
                            actualDistanceKm = checkin.actualDistanceKm,
                            actualTimeSec = checkin.actualRunTimeSec
                        )
                    )
                }
                "EXERCISE" -> {
                    val actual = when (task.exerciseName) {
                        "Pull-ups" -> checkin.pullUpsDone
                        "Push-ups & Squats" -> checkin.pushUpsDone
                        "Plank" -> checkin.plankSec
                        else -> 0
                    }
                    val status = when {
                        !checkin.reachedGround -> TaskStatus.MISSED
                        actual > 0 -> TaskStatus.COMPLETED
                        else -> TaskStatus.SKIPPED
                    }
                    dao.updateTask(task.copy(status = status, actualRepsOrSec = actual))
                }
            }
        }
        // Update progressive level safely on profile
        val profile = dao.getProfileOnce()
        if (profile != null) {
            val allCheckins = dao.getAllEveningCheckinsOnce()
            val streak = allCheckins.takeWhile { it.runningCompleted }.size
            val updated = AdaptiveCoachEngine.applyProgressionToProfile(profile, checkin, streak)
            dao.upsertProfile(updated)
        }
    }

    suspend fun addRun1600mRecord(dateIso: String, timeSeconds: Int, location: String, notes: String) {
        dao.insertRun1600mRecord(
            Run1600mRecordEntity(
                dateIso = dateIso,
                timeSeconds = timeSeconds,
                location = location.ifBlank { "Chormara Ground" },
                notes = notes
            )
        )
    }

    suspend fun deleteRun1600mRecord(id: Long) {
        dao.deleteRun1600mRecord(id)
    }

    suspend fun updateTopicProgress(topic: StudyTopicEntity, newStatus: TopicStatus) {
        val today = DateUtils.todayIso()
        val nextRevDays = when (newStatus) {
            TopicStatus.COMPLETED -> if (topic.revisionCount == 0) 2 else 5
            TopicStatus.STRONG -> 14
            TopicStatus.LEARNING -> 1
            else -> null
        }
        val nextRevIso = nextRevDays?.let { DateUtils.addDaysIso(today, it) }
        val newRevCount = if (newStatus == TopicStatus.COMPLETED || newStatus == TopicStatus.STRONG) {
            topic.revisionCount + 1
        } else topic.revisionCount

        dao.updateStudyTopic(
            topic.copy(
                status = newStatus,
                lastStudiedDateIso = today,
                nextRevisionDateIso = nextRevIso,
                revisionCount = newRevCount
            )
        )
    }

    suspend fun addPyqQuestion(question: PyqQuestionEntity) {
        dao.insertPyqQuestion(question)
    }

    suspend fun toggleBookmark(question: PyqQuestionEntity) {
        dao.updatePyqQuestion(question.copy(isBookmarked = !question.isBookmarked))
    }

    suspend fun recordPyqAnswer(question: PyqQuestionEntity, selectedOption: Int) {
        val isCorrect = selectedOption == question.correctOptionIndex
        dao.updatePyqQuestion(
            question.copy(
                lastAttemptCorrect = isCorrect,
                attemptCount = question.attemptCount + 1,
                wrongCount = if (isCorrect) question.wrongCount else question.wrongCount + 1
            )
        )
    }

    suspend fun saveMockAttempt(attempt: MockTestAttemptEntity) {
        dao.insertMockAttempt(attempt)
    }

    suspend fun generateAndSaveNightReport(dateIso: String): NightReportEntity {
        val profile = dao.getProfileOnce() ?: UserProfileEntity(startDateIso = dateIso)
        val tasks = dao.getTasksForDateOnce(dateIso)
        val morning = dao.getMorningCheckinOnce(dateIso)
        val evening = dao.getEveningCheckinOnce(dateIso)
        val attemptsToday = dao.getMockAttemptsOnce().filter { it.dateIso == dateIso }
        val report = AdaptiveCoachEngine.generateNightReport(
            dateIso = dateIso,
            tasks = tasks,
            morning = morning,
            evening = evening,
            attemptsToday = attemptsToday,
            profile = profile
        )
        dao.upsertNightReport(report)
        // Automatically prepare tomorrow's mission based on tonight's real performance!
        val tomorrowIso = DateUtils.addDaysIso(dateIso, 1)
        if (dao.getTasksForDateOnce(tomorrowIso).isEmpty()) {
            val recentEvening = dao.getAllEveningCheckinsOnce()
            val runRecords = dao.getRun1600mRecordsOnce()
            val topics = dao.getStudyTopicsOnce()
            val tomorrowTasks = AdaptiveCoachEngine.generateDailyMission(
                dateIso = tomorrowIso,
                profile = profile,
                morning = null,
                yesterdayEvening = evening,
                recentEveningCheckins = recentEvening,
                run1600mRecords = runRecords,
                topics = topics
            )
            dao.insertTasks(tomorrowTasks)
        }
        return report
    }

    suspend fun updateProfile(profile: UserProfileEntity) {
        dao.upsertProfile(profile)
    }

    suspend fun updateReminder(reminder: ReminderConfigEntity) {
        dao.updateReminder(reminder)
    }

    suspend fun exportBackupJson(): String = BackupManager.exportJsonBackup(dao)
    suspend fun importBackupJson(json: String) {
        BackupManager.importJsonBackup(dao, json)
        ensureInitializedAndTodayMission()
    }
    suspend fun exportCsv(): String = BackupManager.exportCsvSummary(dao)
}
