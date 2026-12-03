package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Profile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    // Daily Mission Tasks
    @Query("SELECT * FROM daily_mission_tasks WHERE dateIso = :dateIso ORDER BY id ASC")
    fun observeTasksForDate(dateIso: String): Flow<List<DailyMissionTaskEntity>>

    @Query("SELECT * FROM daily_mission_tasks WHERE dateIso = :dateIso ORDER BY id ASC")
    suspend fun getTasksForDateOnce(dateIso: String): List<DailyMissionTaskEntity>

    @Query("SELECT * FROM daily_mission_tasks ORDER BY dateIso DESC, id ASC")
    fun observeAllTasks(): Flow<List<DailyMissionTaskEntity>>

    @Query("SELECT * FROM daily_mission_tasks ORDER BY dateIso DESC, id ASC")
    suspend fun getAllTasksOnce(): List<DailyMissionTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<DailyMissionTaskEntity>)

    @Update
    suspend fun updateTask(task: DailyMissionTaskEntity)

    @Query("DELETE FROM daily_mission_tasks WHERE dateIso = :dateIso")
    suspend fun deleteTasksForDate(dateIso: String)

    // Morning & Evening Check-ins
    @Query("SELECT * FROM morning_checkins WHERE dateIso = :dateIso")
    fun observeMorningCheckin(dateIso: String): Flow<MorningCheckinEntity?>

    @Query("SELECT * FROM morning_checkins WHERE dateIso = :dateIso")
    suspend fun getMorningCheckinOnce(dateIso: String): MorningCheckinEntity?

    @Query("SELECT * FROM morning_checkins ORDER BY dateIso DESC")
    fun observeAllMorningCheckins(): Flow<List<MorningCheckinEntity>>

    @Query("SELECT * FROM morning_checkins ORDER BY dateIso DESC")
    suspend fun getAllMorningCheckinsOnce(): List<MorningCheckinEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMorningCheckin(checkin: MorningCheckinEntity)

    @Query("SELECT * FROM evening_checkins WHERE dateIso = :dateIso")
    fun observeEveningCheckin(dateIso: String): Flow<EveningCheckinEntity?>

    @Query("SELECT * FROM evening_checkins WHERE dateIso = :dateIso")
    suspend fun getEveningCheckinOnce(dateIso: String): EveningCheckinEntity?

    @Query("SELECT * FROM evening_checkins ORDER BY dateIso DESC")
    fun observeAllEveningCheckins(): Flow<List<EveningCheckinEntity>>

    @Query("SELECT * FROM evening_checkins ORDER BY dateIso DESC")
    suspend fun getAllEveningCheckinsOnce(): List<EveningCheckinEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEveningCheckin(checkin: EveningCheckinEntity)

    // 1600m Running Records
    @Query("SELECT * FROM run_1600m_records ORDER BY dateIso DESC, createdAtMillis DESC")
    fun observeRun1600mRecords(): Flow<List<Run1600mRecordEntity>>

    @Query("SELECT * FROM run_1600m_records ORDER BY dateIso DESC, createdAtMillis DESC")
    suspend fun getRun1600mRecordsOnce(): List<Run1600mRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRun1600mRecord(record: Run1600mRecordEntity)

    @Query("DELETE FROM run_1600m_records WHERE id = :id")
    suspend fun deleteRun1600mRecord(id: Long)

    // Study Topics
    @Query("SELECT * FROM study_topics ORDER BY priorityWeight DESC, id ASC")
    fun observeStudyTopics(): Flow<List<StudyTopicEntity>>

    @Query("SELECT * FROM study_topics ORDER BY priorityWeight DESC, id ASC")
    suspend fun getStudyTopicsOnce(): List<StudyTopicEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyTopics(topics: List<StudyTopicEntity>)

    @Update
    suspend fun updateStudyTopic(topic: StudyTopicEntity)

    // PYQ Questions
    @Query("SELECT * FROM pyq_questions ORDER BY id DESC")
    fun observePyqQuestions(): Flow<List<PyqQuestionEntity>>

    @Query("SELECT * FROM pyq_questions ORDER BY id DESC")
    suspend fun getPyqQuestionsOnce(): List<PyqQuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPyqQuestion(question: PyqQuestionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPyqQuestions(questions: List<PyqQuestionEntity>)

    @Update
    suspend fun updatePyqQuestion(question: PyqQuestionEntity)

    // Mock Test Attempts
    @Query("SELECT * FROM mock_test_attempts ORDER BY createdAtMillis DESC")
    fun observeMockAttempts(): Flow<List<MockTestAttemptEntity>>

    @Query("SELECT * FROM mock_test_attempts ORDER BY createdAtMillis DESC")
    suspend fun getMockAttemptsOnce(): List<MockTestAttemptEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMockAttempt(attempt: MockTestAttemptEntity)

    // Night Reports
    @Query("SELECT * FROM night_reports ORDER BY dateIso DESC")
    fun observeNightReports(): Flow<List<NightReportEntity>>

    @Query("SELECT * FROM night_reports ORDER BY dateIso DESC")
    suspend fun getNightReportsOnce(): List<NightReportEntity>

    @Query("SELECT * FROM night_reports WHERE dateIso = :dateIso")
    fun observeNightReportForDate(dateIso: String): Flow<NightReportEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNightReport(report: NightReportEntity)

    // Reminders
    @Query("SELECT * FROM reminder_configs ORDER BY id ASC")
    fun observeReminders(): Flow<List<ReminderConfigEntity>>

    @Query("SELECT * FROM reminder_configs ORDER BY id ASC")
    suspend fun getRemindersOnce(): List<ReminderConfigEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminders(reminders: List<ReminderConfigEntity>)

    @Update
    suspend fun updateReminder(reminder: ReminderConfigEntity)

    // Clear all for JSON backup restore
    @Query("DELETE FROM daily_mission_tasks")
    suspend fun clearTasks()
    @Query("DELETE FROM morning_checkins")
    suspend fun clearMorningCheckins()
    @Query("DELETE FROM evening_checkins")
    suspend fun clearEveningCheckins()
    @Query("DELETE FROM run_1600m_records")
    suspend fun clearRun1600mRecords()
    @Query("DELETE FROM study_topics")
    suspend fun clearStudyTopics()
    @Query("DELETE FROM pyq_questions")
    suspend fun clearPyqQuestions()
    @Query("DELETE FROM mock_test_attempts")
    suspend fun clearMockAttempts()
    @Query("DELETE FROM night_reports")
    suspend fun clearNightReports()
    @Query("DELETE FROM reminder_configs")
    suspend fun clearReminders()
}
