package com.example

import com.example.data.local.MorningCheckinEntity
import com.example.data.local.SeedData
import com.example.data.local.UserProfileEntity
import com.example.data.model.BodyFeeling
import com.example.data.model.MissionSession
import com.example.data.model.RunType
import com.example.data.model.TaskStatus
import com.example.domain.AdaptiveCoachEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveCoachEngineTest {

    private val baseProfile = UserProfileEntity(startDateIso = "2026-12-03")
    private val topics = SeedData.defaultStudyTopics()

    @Test
    fun missingMorningDoesNotDoubleEveningWorkload() {
        val noMorningTime = MorningCheckinEntity(
            dateIso = "2026-12-03",
            sleepHours = 7.5f,
            bodyFeeling = BodyFeeling.NORMAL,
            fatigueLevel = 3,
            hasPain = false,
            painDescription = "",
            morningTimeAvailable = false,
            morningWorkoutDone = false,
            ambientTempC = 26
        )
        val normalMorning = noMorningTime.copy(morningTimeAvailable = true, morningWorkoutDone = true)

        val tasksMissedMorning = AdaptiveCoachEngine.generateDailyMission(
            dateIso = "2026-12-03",
            profile = baseProfile,
            morning = noMorningTime,
            yesterdayEvening = null,
            recentEveningCheckins = emptyList(),
            run1600mRecords = emptyList(),
            topics = topics
        )
        val tasksDoneMorning = AdaptiveCoachEngine.generateDailyMission(
            dateIso = "2026-12-03",
            profile = baseProfile,
            morning = normalMorning,
            yesterdayEvening = null,
            recentEveningCheckins = emptyList(),
            run1600mRecords = emptyList(),
            topics = topics
        )

        val morningTask = tasksMissedMorning.first { it.session == MissionSession.MORNING }
        assertEquals(TaskStatus.MISSED, morningTask.status)

        val eveningRunMissed = tasksMissedMorning.first { it.session == MissionSession.EVENING && it.taskType == "RUNNING" }
        val eveningRunDone = tasksDoneMorning.first { it.session == MissionSession.EVENING && it.taskType == "RUNNING" }
        assertEquals(eveningRunDone.targetDistanceKm, eveningRunMissed.targetDistanceKm)
    }

    @Test
    fun painTriggersRecoverySafetyProtocol() {
        val painMorning = MorningCheckinEntity(
            dateIso = "2026-12-03",
            sleepHours = 7f,
            bodyFeeling = BodyFeeling.TIRED,
            fatigueLevel = 6,
            hasPain = true,
            painDescription = "Shin pain",
            morningTimeAvailable = false,
            morningWorkoutDone = false,
            ambientTempC = 27
        )
        val tasks = AdaptiveCoachEngine.generateDailyMission(
            dateIso = "2026-12-03",
            profile = baseProfile,
            morning = painMorning,
            yesterdayEvening = null,
            recentEveningCheckins = emptyList(),
            run1600mRecords = emptyList(),
            topics = topics
        )
        val eveningRun = tasks.first { it.session == MissionSession.EVENING && it.taskType == "RUNNING" }
        assertEquals(RunType.RECOVERY_RUN, eveningRun.runType)
        val recovery = AdaptiveCoachEngine.assessRecovery(baseProfile, painMorning, null)
        assertNotNull(recovery.safetyWarningHi)
    }

    @Test
    fun readinessDoesNotFabricate1600mFromOldEstimate() {
        val readiness = AdaptiveCoachEngine.computeReadinessMetrics(
            profile = baseProfile,
            run1600mRecords = emptyList(),
            eveningCheckins = emptyList(),
            topics = topics,
            attempts = emptyList(),
            pyqQuestions = SeedData.defaultPyqQuestions()
        )
        assertFalse(readiness.hasVerified1600mTest)
        assertEquals(0, readiness.runningReadinessPct)
        assertEquals(0, readiness.mockTestPct)
    }

    @Test
    fun nightReportComputesRealCompletionOnly() {
        val tasks = AdaptiveCoachEngine.generateDailyMission(
            dateIso = "2026-12-03",
            profile = baseProfile,
            morning = null,
            yesterdayEvening = null,
            recentEveningCheckins = emptyList(),
            run1600mRecords = emptyList(),
            topics = topics
        )
        val reportPending = AdaptiveCoachEngine.generateNightReport(
            dateIso = "2026-12-03",
            tasks = tasks,
            morning = null,
            evening = null,
            attemptsToday = emptyList(),
            profile = baseProfile
        )
        assertEquals(0, reportPending.physicalCompletionPct)
        assertEquals(0, reportPending.studyCompletionPct)
        assertEquals(0, reportPending.totalDailyScore)

        val allCompleted = tasks.map { it.copy(status = TaskStatus.COMPLETED) }
        val reportDone = AdaptiveCoachEngine.generateNightReport(
            dateIso = "2026-12-03",
            tasks = allCompleted,
            morning = null,
            evening = null,
            attemptsToday = emptyList(),
            profile = baseProfile
        )
        assertEquals(100, reportDone.physicalCompletionPct)
        assertEquals(100, reportDone.studyCompletionPct)
        assertTrue(reportDone.totalDailyScore == 100)
    }
}
