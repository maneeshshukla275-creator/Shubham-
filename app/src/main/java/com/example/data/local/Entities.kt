package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.BodyFeeling
import com.example.data.model.MissionSession
import com.example.data.model.RunType
import com.example.data.model.StudySubject
import com.example.data.model.TaskStatus
import com.example.data.model.TopicStatus

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val appTitle: String = "MANEESH ARMY GD – MISSION 2027",
    val themePreset: String = "MILITARY_GOLD",
    val fullName: String = "Maneesh Shukla",
    val village: String = "Bharatpur",
    val district: String = "Ambedkar Nagar",
    val state: String = "Uttar Pradesh",
    val pinCode: String = "224176",
    val targetExam: String = "Indian Army Agniveer GD",
    val startDateIso: String,
    val rallyStartDateIso: String = "2027-03-29",
    val rallyEndDateIso: String = "2027-04-14",
    val weightKg: Float = 60f,
    val heightCm: Float = 180f,
    val chestCm: Float = 80f,
    val oldEstimated1600mMinRange: String = "6–7 मिनट (केवल पुराना अनुमान, प्रमाणित नहीं)",
    val baselinePullUps: String = "4–6",
    val baselinePushUps: String = "6–10",
    val baselineSquats: String = "11–20",
    val baselinePlankSec: String = "30–60 सेकंड",
    val groundName: String = "Chormara Ground",
    val groundOneWayKm: Float = 9f,
    val cycleOneWayMin: Int = 50,
    val dailyStudyTargetMin: Int = 120,
    val target1600mSec: Int = 330, // 5:30 Group-1 benchmark goal
    val targetPullUps: Int = 10,
    val targetPushUps: Int = 40,
    val currentTempC: Int = 27,
    val heatThresholdC: Int = 36,
    val negativeMarkingEnabled: Boolean = true,
    val correctMarks: Float = 2.0f,
    val negativePenalty: Float = 0.5f,
    val currentLevelPullUps: Int = 4,
    val currentLevelPushUps: Int = 7,
    val currentLevelSquats: Int = 14,
    val currentLevelPlankSec: Int = 35,
    val currentBaseRunKm: Float = 2.2f
)

@Entity(tableName = "daily_mission_tasks")
data class DailyMissionTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val session: MissionSession,
    val taskType: String, // RUNNING, EXERCISE, STUDY, RECOVERY
    val titleHi: String,
    val subtitleHi: String,
    val status: TaskStatus = TaskStatus.PENDING,
    val runType: RunType? = null,
    val targetDistanceKm: Float? = null,
    val targetTimeSec: Int? = null,
    val safeEffortHi: String? = null,
    val warmupHi: String? = null,
    val cooldownHi: String? = null,
    val restIntervalHi: String? = null,
    val actualDistanceKm: Float? = null,
    val actualTimeSec: Int? = null,
    val exerciseName: String? = null,
    val targetSets: Int? = null,
    val targetReps: Int? = null,
    val targetPlankSec: Int? = null,
    val restBetweenSetsSec: Int? = null,
    val actualRepsOrSec: Int? = null,
    val linkedTopicId: Long? = null,
    val targetStudyMin: Int? = null,
    val targetQuestionsCount: Int? = null,
    val modificationNote: String? = null,
    val coachNoteHi: String = ""
)

@Entity(tableName = "morning_checkins")
data class MorningCheckinEntity(
    @PrimaryKey val dateIso: String,
    val sleepHours: Float,
    val bodyFeeling: BodyFeeling,
    val fatigueLevel: Int, // 1..10
    val hasPain: Boolean,
    val painDescription: String,
    val morningTimeAvailable: Boolean,
    val morningWorkoutDone: Boolean,
    val ambientTempC: Int,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "evening_checkins")
data class EveningCheckinEntity(
    @PrimaryKey val dateIso: String,
    val reachedGround: Boolean,
    val cycleCommuteTotalMin: Int,
    val runningCompleted: Boolean,
    val actualDistanceKm: Float,
    val actualRunTimeSec: Int,
    val pullUpsDone: Int,
    val pushUpsDone: Int,
    val squatsDone: Int,
    val plankSec: Int,
    val trainingFeeling: BodyFeeling,
    val painOrDizzinessReported: Boolean,
    val reasonIfReduced: String,
    val notes: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "run_1600m_records")
data class Run1600mRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val timeSeconds: Int,
    val location: String = "Chormara Ground",
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_topics")
data class StudyTopicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: StudySubject,
    val titleHi: String,
    val explanationHi: String,
    val keyFactsHi: String, // newline separated bullet points
    val status: TopicStatus = TopicStatus.NOT_STARTED,
    val priorityWeight: Int = 1,
    val lastStudiedDateIso: String? = null,
    val nextRevisionDateIso: String? = null,
    val revisionCount: Int = 0,
    val practiceCorrect: Int = 0,
    val practiceTotal: Int = 0
)

@Entity(tableName = "pyq_questions")
data class PyqQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: StudySubject,
    val topic: String,
    val questionHi: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOptionIndex: Int, // 0..3
    val explanationHi: String,
    val sourcePaperLabel: String = "Army GD PYQ",
    val isBookmarked: Boolean = false,
    val lastAttemptCorrect: Boolean? = null,
    val attemptCount: Int = 0,
    val wrongCount: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "mock_test_attempts")
data class MockTestAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val title: String,
    val subjectFilter: String,
    val totalQuestions: Int,
    val attemptedCount: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val skippedCount: Int,
    val negativeMarkingApplied: Boolean,
    val scoreEarned: Float,
    val maxScore: Float,
    val accuracyPercent: Float,
    val durationSeconds: Int,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "night_reports")
data class NightReportEntity(
    @PrimaryKey val dateIso: String,
    val physicalCompletionPct: Int,
    val studyCompletionPct: Int,
    val runningPerformanceSummary: String,
    val exercisePerformanceSummary: String,
    val studyAccuracyPct: Int,
    val totalDailyScore: Int,
    val missedTasksCount: Int,
    val adaptiveAdjustmentHi: String,
    val nextDayPreviewHi: String,
    val generatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "reminder_configs")
data class ReminderConfigEntity(
    @PrimaryKey val id: Int,
    val code: String,
    val labelHi: String,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true
)
