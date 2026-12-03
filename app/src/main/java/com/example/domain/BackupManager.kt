package com.example.domain

import com.example.data.local.AppDao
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
import com.example.data.model.BodyFeeling
import com.example.data.model.MissionSession
import com.example.data.model.RunType
import com.example.data.model.StudySubject
import com.example.data.model.TaskStatus
import com.example.data.model.TopicStatus
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {

    suspend fun exportJsonBackup(dao: AppDao): String {
        val root = JSONObject()
        root.put("app", "MANEESH ARMY GD – MISSION 2027")
        root.put("version", 1)
        root.put("exportedAtMillis", System.currentTimeMillis())

        dao.getProfileOnce()?.let { p ->
            root.put("profile", JSONObject().apply {
                put("appTitle", p.appTitle)
                put("themePreset", p.themePreset)
                put("fullName", p.fullName)
                put("village", p.village)
                put("district", p.district)
                put("state", p.state)
                put("pinCode", p.pinCode)
                put("targetExam", p.targetExam)
                put("startDateIso", p.startDateIso)
                put("rallyStartDateIso", p.rallyStartDateIso)
                put("rallyEndDateIso", p.rallyEndDateIso)
                put("weightKg", p.weightKg.toDouble())
                put("heightCm", p.heightCm.toDouble())
                put("chestCm", p.chestCm.toDouble())
                put("groundName", p.groundName)
                put("groundOneWayKm", p.groundOneWayKm.toDouble())
                put("cycleOneWayMin", p.cycleOneWayMin)
                put("dailyStudyTargetMin", p.dailyStudyTargetMin)
                put("target1600mSec", p.target1600mSec)
                put("targetPullUps", p.targetPullUps)
                put("targetPushUps", p.targetPushUps)
                put("currentTempC", p.currentTempC)
                put("heatThresholdC", p.heatThresholdC)
                put("negativeMarkingEnabled", p.negativeMarkingEnabled)
                put("correctMarks", p.correctMarks.toDouble())
                put("negativePenalty", p.negativePenalty.toDouble())
                put("currentLevelPullUps", p.currentLevelPullUps)
                put("currentLevelPushUps", p.currentLevelPushUps)
                put("currentLevelSquats", p.currentLevelSquats)
                put("currentLevelPlankSec", p.currentLevelPlankSec)
                put("currentBaseRunKm", p.currentBaseRunKm.toDouble())
            })
        }

        root.put("tasks", JSONArray().apply {
            dao.getAllTasksOnce().forEach { t ->
                put(JSONObject().apply {
                    put("dateIso", t.dateIso)
                    put("session", t.session.name)
                    put("taskType", t.taskType)
                    put("titleHi", t.titleHi)
                    put("subtitleHi", t.subtitleHi)
                    put("status", t.status.name)
                    put("runType", t.runType?.name ?: JSONObject.NULL)
                    put("targetDistanceKm", t.targetDistanceKm?.toDouble() ?: JSONObject.NULL)
                    put("targetTimeSec", t.targetTimeSec ?: JSONObject.NULL)
                    put("actualDistanceKm", t.actualDistanceKm?.toDouble() ?: JSONObject.NULL)
                    put("actualTimeSec", t.actualTimeSec ?: JSONObject.NULL)
                    put("coachNoteHi", t.coachNoteHi)
                })
            }
        })

        root.put("morningCheckins", JSONArray().apply {
            dao.getAllMorningCheckinsOnce().forEach { m ->
                put(JSONObject().apply {
                    put("dateIso", m.dateIso)
                    put("sleepHours", m.sleepHours.toDouble())
                    put("bodyFeeling", m.bodyFeeling.name)
                    put("fatigueLevel", m.fatigueLevel)
                    put("hasPain", m.hasPain)
                    put("painDescription", m.painDescription)
                    put("morningTimeAvailable", m.morningTimeAvailable)
                    put("morningWorkoutDone", m.morningWorkoutDone)
                    put("ambientTempC", m.ambientTempC)
                })
            }
        })

        root.put("eveningCheckins", JSONArray().apply {
            dao.getAllEveningCheckinsOnce().forEach { e ->
                put(JSONObject().apply {
                    put("dateIso", e.dateIso)
                    put("reachedGround", e.reachedGround)
                    put("cycleCommuteTotalMin", e.cycleCommuteTotalMin)
                    put("runningCompleted", e.runningCompleted)
                    put("actualDistanceKm", e.actualDistanceKm.toDouble())
                    put("actualRunTimeSec", e.actualRunTimeSec)
                    put("pullUpsDone", e.pullUpsDone)
                    put("pushUpsDone", e.pushUpsDone)
                    put("squatsDone", e.squatsDone)
                    put("plankSec", e.plankSec)
                    put("trainingFeeling", e.trainingFeeling.name)
                    put("painOrDizzinessReported", e.painOrDizzinessReported)
                    put("reasonIfReduced", e.reasonIfReduced)
                    put("notes", e.notes)
                })
            }
        })

        root.put("run1600mRecords", JSONArray().apply {
            dao.getRun1600mRecordsOnce().forEach { r ->
                put(JSONObject().apply {
                    put("dateIso", r.dateIso)
                    put("timeSeconds", r.timeSeconds)
                    put("location", r.location)
                    put("notes", r.notes)
                    put("createdAtMillis", r.createdAtMillis)
                })
            }
        })

        root.put("studyTopics", JSONArray().apply {
            dao.getStudyTopicsOnce().forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("subject", s.subject.name)
                    put("titleHi", s.titleHi)
                    put("explanationHi", s.explanationHi)
                    put("keyFactsHi", s.keyFactsHi)
                    put("status", s.status.name)
                    put("priorityWeight", s.priorityWeight)
                    put("lastStudiedDateIso", s.lastStudiedDateIso ?: JSONObject.NULL)
                    put("nextRevisionDateIso", s.nextRevisionDateIso ?: JSONObject.NULL)
                    put("revisionCount", s.revisionCount)
                    put("practiceCorrect", s.practiceCorrect)
                    put("practiceTotal", s.practiceTotal)
                })
            }
        })

        root.put("pyqQuestions", JSONArray().apply {
            dao.getPyqQuestionsOnce().forEach { q ->
                put(JSONObject().apply {
                    put("subject", q.subject.name)
                    put("topic", q.topic)
                    put("questionHi", q.questionHi)
                    put("optionA", q.optionA)
                    put("optionB", q.optionB)
                    put("optionC", q.optionC)
                    put("optionD", q.optionD)
                    put("correctOptionIndex", q.correctOptionIndex)
                    put("explanationHi", q.explanationHi)
                    put("sourcePaperLabel", q.sourcePaperLabel)
                    put("isBookmarked", q.isBookmarked)
                    put("lastAttemptCorrect", q.lastAttemptCorrect ?: JSONObject.NULL)
                    put("attemptCount", q.attemptCount)
                    put("wrongCount", q.wrongCount)
                })
            }
        })

        root.put("mockAttempts", JSONArray().apply {
            dao.getMockAttemptsOnce().forEach { a ->
                put(JSONObject().apply {
                    put("dateIso", a.dateIso)
                    put("title", a.title)
                    put("subjectFilter", a.subjectFilter)
                    put("totalQuestions", a.totalQuestions)
                    put("attemptedCount", a.attemptedCount)
                    put("correctCount", a.correctCount)
                    put("wrongCount", a.wrongCount)
                    put("skippedCount", a.skippedCount)
                    put("negativeMarkingApplied", a.negativeMarkingApplied)
                    put("scoreEarned", a.scoreEarned.toDouble())
                    put("maxScore", a.maxScore.toDouble())
                    put("accuracyPercent", a.accuracyPercent.toDouble())
                    put("durationSeconds", a.durationSeconds)
                    put("createdAtMillis", a.createdAtMillis)
                })
            }
        })

        root.put("nightReports", JSONArray().apply {
            dao.getNightReportsOnce().forEach { n ->
                put(JSONObject().apply {
                    put("dateIso", n.dateIso)
                    put("physicalCompletionPct", n.physicalCompletionPct)
                    put("studyCompletionPct", n.studyCompletionPct)
                    put("runningPerformanceSummary", n.runningPerformanceSummary)
                    put("exercisePerformanceSummary", n.exercisePerformanceSummary)
                    put("studyAccuracyPct", n.studyAccuracyPct)
                    put("totalDailyScore", n.totalDailyScore)
                    put("missedTasksCount", n.missedTasksCount)
                    put("adaptiveAdjustmentHi", n.adaptiveAdjustmentHi)
                    put("nextDayPreviewHi", n.nextDayPreviewHi)
                })
            }
        })

        return root.toString(2)
    }

    suspend fun importJsonBackup(dao: AppDao, jsonString: String) {
        val root = JSONObject(jsonString)
        require(root.has("version") && root.has("profile")) {
            "अमान्य बैकअप फ़ाइल (Invalid backup format)"
        }

        val p = root.getJSONObject("profile")
        val currentProfile = dao.getProfileOnce() ?: UserProfileEntity(startDateIso = DateUtils.todayIso())
        dao.upsertProfile(
            currentProfile.copy(
                appTitle = p.optString("appTitle", currentProfile.appTitle),
                themePreset = p.optString("themePreset", currentProfile.themePreset),
                fullName = p.optString("fullName", currentProfile.fullName),
                village = p.optString("village", currentProfile.village),
                district = p.optString("district", currentProfile.district),
                state = p.optString("state", currentProfile.state),
                pinCode = p.optString("pinCode", currentProfile.pinCode),
                startDateIso = p.optString("startDateIso", currentProfile.startDateIso),
                rallyStartDateIso = p.optString("rallyStartDateIso", currentProfile.rallyStartDateIso),
                rallyEndDateIso = p.optString("rallyEndDateIso", currentProfile.rallyEndDateIso),
                weightKg = p.optDouble("weightKg", currentProfile.weightKg.toDouble()).toFloat(),
                heightCm = p.optDouble("heightCm", currentProfile.heightCm.toDouble()).toFloat(),
                chestCm = p.optDouble("chestCm", currentProfile.chestCm.toDouble()).toFloat(),
                groundName = p.optString("groundName", currentProfile.groundName),
                groundOneWayKm = p.optDouble("groundOneWayKm", currentProfile.groundOneWayKm.toDouble()).toFloat(),
                cycleOneWayMin = p.optInt("cycleOneWayMin", currentProfile.cycleOneWayMin),
                dailyStudyTargetMin = p.optInt("dailyStudyTargetMin", currentProfile.dailyStudyTargetMin),
                target1600mSec = p.optInt("target1600mSec", currentProfile.target1600mSec),
                currentTempC = p.optInt("currentTempC", currentProfile.currentTempC),
                heatThresholdC = p.optInt("heatThresholdC", currentProfile.heatThresholdC),
                negativeMarkingEnabled = p.optBoolean("negativeMarkingEnabled", currentProfile.negativeMarkingEnabled),
                currentLevelPullUps = p.optInt("currentLevelPullUps", currentProfile.currentLevelPullUps),
                currentLevelPushUps = p.optInt("currentLevelPushUps", currentProfile.currentLevelPushUps),
                currentLevelSquats = p.optInt("currentLevelSquats", currentProfile.currentLevelSquats),
                currentLevelPlankSec = p.optInt("currentLevelPlankSec", currentProfile.currentLevelPlankSec),
                currentBaseRunKm = p.optDouble("currentBaseRunKm", currentProfile.currentBaseRunKm.toDouble()).toFloat()
            )
        )

        dao.clearTasks()
        dao.clearMorningCheckins()
        dao.clearEveningCheckins()
        dao.clearRun1600mRecords()
        dao.clearMockAttempts()
        dao.clearNightReports()

        root.optJSONArray("tasks")?.let { arr ->
            val list = mutableListOf<DailyMissionTaskEntity>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list += DailyMissionTaskEntity(
                    dateIso = o.getString("dateIso"),
                    session = MissionSession.valueOf(o.getString("session")),
                    taskType = o.getString("taskType"),
                    titleHi = o.getString("titleHi"),
                    subtitleHi = o.getString("subtitleHi"),
                    status = TaskStatus.valueOf(o.getString("status")),
                    runType = o.optString("runType").takeIf { it.isNotBlank() && it != "null" }?.let { RunType.valueOf(it) },
                    targetDistanceKm = if (o.isNull("targetDistanceKm")) null else o.optDouble("targetDistanceKm").toFloat(),
                    targetTimeSec = if (o.isNull("targetTimeSec")) null else o.optInt("targetTimeSec"),
                    actualDistanceKm = if (o.isNull("actualDistanceKm")) null else o.optDouble("actualDistanceKm").toFloat(),
                    actualTimeSec = if (o.isNull("actualTimeSec")) null else o.optInt("actualTimeSec"),
                    coachNoteHi = o.optString("coachNoteHi", "")
                )
            }
            dao.insertTasks(list)
        }

        root.optJSONArray("morningCheckins")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                dao.upsertMorningCheckin(
                    MorningCheckinEntity(
                        dateIso = o.getString("dateIso"),
                        sleepHours = o.getDouble("sleepHours").toFloat(),
                        bodyFeeling = BodyFeeling.valueOf(o.getString("bodyFeeling")),
                        fatigueLevel = o.getInt("fatigueLevel"),
                        hasPain = o.getBoolean("hasPain"),
                        painDescription = o.optString("painDescription", ""),
                        morningTimeAvailable = o.getBoolean("morningTimeAvailable"),
                        morningWorkoutDone = o.getBoolean("morningWorkoutDone"),
                        ambientTempC = o.optInt("ambientTempC", 27)
                    )
                )
            }
        }

        root.optJSONArray("eveningCheckins")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                dao.upsertEveningCheckin(
                    EveningCheckinEntity(
                        dateIso = o.getString("dateIso"),
                        reachedGround = o.getBoolean("reachedGround"),
                        cycleCommuteTotalMin = o.getInt("cycleCommuteTotalMin"),
                        runningCompleted = o.getBoolean("runningCompleted"),
                        actualDistanceKm = o.getDouble("actualDistanceKm").toFloat(),
                        actualRunTimeSec = o.getInt("actualRunTimeSec"),
                        pullUpsDone = o.getInt("pullUpsDone"),
                        pushUpsDone = o.getInt("pushUpsDone"),
                        squatsDone = o.getInt("squatsDone"),
                        plankSec = o.getInt("plankSec"),
                        trainingFeeling = BodyFeeling.valueOf(o.getString("trainingFeeling")),
                        painOrDizzinessReported = o.getBoolean("painOrDizzinessReported"),
                        reasonIfReduced = o.optString("reasonIfReduced", ""),
                        notes = o.optString("notes", "")
                    )
                )
            }
        }

        root.optJSONArray("run1600mRecords")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                dao.insertRun1600mRecord(
                    Run1600mRecordEntity(
                        dateIso = o.getString("dateIso"),
                        timeSeconds = o.getInt("timeSeconds"),
                        location = o.optString("location", "Chormara Ground"),
                        notes = o.optString("notes", ""),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                    )
                )
            }
        }

        root.optJSONArray("studyTopics")?.let { arr ->
            if (arr.length() > 0) {
                dao.clearStudyTopics()
                val list = mutableListOf<StudyTopicEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list += StudyTopicEntity(
                        subject = StudySubject.valueOf(o.getString("subject")),
                        titleHi = o.getString("titleHi"),
                        explanationHi = o.getString("explanationHi"),
                        keyFactsHi = o.getString("keyFactsHi"),
                        status = TopicStatus.valueOf(o.getString("status")),
                        priorityWeight = o.optInt("priorityWeight", 1),
                        lastStudiedDateIso = o.optString("lastStudiedDateIso").takeIf { it.isNotBlank() && it != "null" },
                        nextRevisionDateIso = o.optString("nextRevisionDateIso").takeIf { it.isNotBlank() && it != "null" },
                        revisionCount = o.optInt("revisionCount", 0),
                        practiceCorrect = o.optInt("practiceCorrect", 0),
                        practiceTotal = o.optInt("practiceTotal", 0)
                    )
                }
                dao.insertStudyTopics(list)
            }
        }

        root.optJSONArray("pyqQuestions")?.let { arr ->
            if (arr.length() > 0) {
                dao.clearPyqQuestions()
                val list = mutableListOf<PyqQuestionEntity>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list += PyqQuestionEntity(
                        subject = StudySubject.valueOf(o.getString("subject")),
                        topic = o.getString("topic"),
                        questionHi = o.getString("questionHi"),
                        optionA = o.getString("optionA"),
                        optionB = o.getString("optionB"),
                        optionC = o.getString("optionC"),
                        optionD = o.getString("optionD"),
                        correctOptionIndex = o.getInt("correctOptionIndex"),
                        explanationHi = o.getString("explanationHi"),
                        sourcePaperLabel = o.optString("sourcePaperLabel", "Army GD PYQ"),
                        isBookmarked = o.optBoolean("isBookmarked", false),
                        lastAttemptCorrect = if (o.isNull("lastAttemptCorrect")) null else o.optBoolean("lastAttemptCorrect"),
                        attemptCount = o.optInt("attemptCount", 0),
                        wrongCount = o.optInt("wrongCount", 0)
                    )
                }
                dao.insertPyqQuestions(list)
            }
        }

        root.optJSONArray("mockAttempts")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                dao.insertMockAttempt(
                    MockTestAttemptEntity(
                        dateIso = o.getString("dateIso"),
                        title = o.getString("title"),
                        subjectFilter = o.getString("subjectFilter"),
                        totalQuestions = o.getInt("totalQuestions"),
                        attemptedCount = o.getInt("attemptedCount"),
                        correctCount = o.getInt("correctCount"),
                        wrongCount = o.getInt("wrongCount"),
                        skippedCount = o.getInt("skippedCount"),
                        negativeMarkingApplied = o.getBoolean("negativeMarkingApplied"),
                        scoreEarned = o.getDouble("scoreEarned").toFloat(),
                        maxScore = o.getDouble("maxScore").toFloat(),
                        accuracyPercent = o.getDouble("accuracyPercent").toFloat(),
                        durationSeconds = o.getInt("durationSeconds"),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                    )
                )
            }
        }

        root.optJSONArray("nightReports")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                dao.upsertNightReport(
                    NightReportEntity(
                        dateIso = o.getString("dateIso"),
                        physicalCompletionPct = o.getInt("physicalCompletionPct"),
                        studyCompletionPct = o.getInt("studyCompletionPct"),
                        runningPerformanceSummary = o.getString("runningPerformanceSummary"),
                        exercisePerformanceSummary = o.getString("exercisePerformanceSummary"),
                        studyAccuracyPct = o.getInt("studyAccuracyPct"),
                        totalDailyScore = o.getInt("totalDailyScore"),
                        missedTasksCount = o.getInt("missedTasksCount"),
                        adaptiveAdjustmentHi = o.getString("adaptiveAdjustmentHi"),
                        nextDayPreviewHi = o.getString("nextDayPreviewHi")
                    )
                )
            }
        }
    }

    suspend fun exportCsvSummary(dao: AppDao): String {
        val sb = StringBuilder()
        sb.appendLine("RecordType,Date,Metric1,Metric2,Metric3,Metric4,Summary")
        dao.getNightReportsOnce().forEach { r ->
            sb.appendLine(
                csvRow(
                    "NightReport",
                    r.dateIso,
                    "Physical:${r.physicalCompletionPct}%",
                    "Study:${r.studyCompletionPct}%",
                    "Score:${r.totalDailyScore}",
                    "Accuracy:${r.studyAccuracyPct}%",
                    r.adaptiveAdjustmentHi
                )
            )
        }
        dao.getAllEveningCheckinsOnce().forEach { e ->
            sb.appendLine(
                csvRow(
                    "GroundSession",
                    e.dateIso,
                    "Dist:${e.actualDistanceKm}km",
                    "Time:${DateUtils.formatDurationSec(e.actualRunTimeSec)}",
                    "Pull:${e.pullUpsDone}",
                    "Push:${e.pushUpsDone}",
                    "Cycle:${e.cycleCommuteTotalMin}m | Squats:${e.squatsDone} | Plank:${e.plankSec}s"
                )
            )
        }
        dao.getRun1600mRecordsOnce().forEach { r ->
            sb.appendLine(
                csvRow(
                    "1600mTest",
                    r.dateIso,
                    DateUtils.formatDurationSec(r.timeSeconds),
                    "${r.timeSeconds}s",
                    r.location,
                    "",
                    r.notes
                )
            )
        }
        dao.getMockAttemptsOnce().forEach { m ->
            sb.appendLine(
                csvRow(
                    "MockTest",
                    m.dateIso,
                    m.title,
                    "Score:${m.scoreEarned}/${m.maxScore}",
                    "Acc:${m.accuracyPercent}%",
                    "Correct:${m.correctCount}/${m.totalQuestions}",
                    m.subjectFilter
                )
            )
        }
        return sb.toString()
    }

    private fun csvRow(vararg cols: String): String {
        return cols.joinToString(",") { value ->
            val escaped = value.replace("\"", "\"\"").replace("\n", " ")
            "\"$escaped\""
        }
    }
}
