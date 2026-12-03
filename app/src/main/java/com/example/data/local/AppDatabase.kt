package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.BodyFeeling
import com.example.data.model.MissionSession
import com.example.data.model.RunType
import com.example.data.model.StudySubject
import com.example.data.model.TaskStatus
import com.example.data.model.TopicStatus

class AppTypeConverters {
    @TypeConverter fun fromTaskStatus(v: TaskStatus): String = v.name
    @TypeConverter fun toTaskStatus(v: String): TaskStatus = TaskStatus.valueOf(v)

    @TypeConverter fun fromMissionSession(v: MissionSession): String = v.name
    @TypeConverter fun toMissionSession(v: String): MissionSession = MissionSession.valueOf(v)

    @TypeConverter fun fromRunType(v: RunType?): String? = v?.name
    @TypeConverter fun toRunType(v: String?): RunType? = v?.let { RunType.valueOf(it) }

    @TypeConverter fun fromStudySubject(v: StudySubject): String = v.name
    @TypeConverter fun toStudySubject(v: String): StudySubject = StudySubject.valueOf(v)

    @TypeConverter fun fromTopicStatus(v: TopicStatus): String = v.name
    @TypeConverter fun toTopicStatus(v: String): TopicStatus = TopicStatus.valueOf(v)

    @TypeConverter fun fromBodyFeeling(v: BodyFeeling): String = v.name
    @TypeConverter fun toBodyFeeling(v: String): BodyFeeling = BodyFeeling.valueOf(v)
}

@Database(
    entities = [
        UserProfileEntity::class,
        DailyMissionTaskEntity::class,
        MorningCheckinEntity::class,
        EveningCheckinEntity::class,
        Run1600mRecordEntity::class,
        StudyTopicEntity::class,
        PyqQuestionEntity::class,
        MockTestAttemptEntity::class,
        NightReportEntity::class,
        ReminderConfigEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(AppTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE user_profile ADD COLUMN appTitle TEXT NOT NULL DEFAULT 'MANEESH ARMY GD – MISSION 2027'"
                )
                db.execSQL(
                    "ALTER TABLE user_profile ADD COLUMN themePreset TEXT NOT NULL DEFAULT 'MILITARY_GOLD'"
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "maneesh_army_gd_2027.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
