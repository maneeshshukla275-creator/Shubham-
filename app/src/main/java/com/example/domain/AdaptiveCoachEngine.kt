package com.example.domain

import com.example.data.local.DailyMissionTaskEntity
import com.example.data.local.EveningCheckinEntity
import com.example.data.local.MockTestAttemptEntity
import com.example.data.local.MorningCheckinEntity
import com.example.data.local.NightReportEntity
import com.example.data.local.PyqQuestionEntity
import com.example.data.local.Run1600mRecordEntity
import com.example.data.local.StudyTopicEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.BodyFeeling
import com.example.data.model.HeatRisk
import com.example.data.model.MissionSession
import com.example.data.model.RunType
import com.example.data.model.StudySubject
import com.example.data.model.TaskStatus
import com.example.data.model.TopicStatus
import java.util.Calendar
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class ReadinessMetrics(
    val runningReadinessPct: Int,
    val runningReasonHi: String,
    val pullUpReadinessPct: Int,
    val pullUpReasonHi: String,
    val generalFitnessPct: Int,
    val generalFitnessReasonHi: String,
    val studyPrepPct: Int,
    val studyPrepReasonHi: String,
    val mockTestPct: Int,
    val mockTestReasonHi: String,
    val overallPct: Int,
    val overallStatusHi: String,
    val hasVerified1600mTest: Boolean
)

data class RecoveryAssessment(
    val scoreOutOf100: Int,
    val labelHi: String,
    val detailHi: String,
    val heatRisk: HeatRisk,
    val safetyWarningHi: String?
)

object AdaptiveCoachEngine {

    fun computeHeatRisk(tempC: Int, thresholdC: Int): HeatRisk {
        return when {
            tempC >= thresholdC -> HeatRisk.HIGH_HEAT
            tempC >= thresholdC - 4 -> HeatRisk.CAUTION
            else -> HeatRisk.SAFE
        }
    }

    fun assessRecovery(
        profile: UserProfileEntity,
        morning: MorningCheckinEntity?,
        yesterdayEvening: EveningCheckinEntity?
    ): RecoveryAssessment {
        val tempC = morning?.ambientTempC ?: profile.currentTempC
        val heatRisk = computeHeatRisk(tempC, profile.heatThresholdC)

        val hasPain = (morning?.hasPain == true) || (yesterdayEvening?.painOrDizzinessReported == true)
        if (hasPain) {
            return RecoveryAssessment(
                scoreOutOf100 = 35,
                labelHi = "चिकित्सीय सुरक्षा सतर्कता",
                detailHi = "दर्द या चक्कर दर्ज हुआ है। आज कठिन दौड़ व जोर वाले सेट रोकें और आराम/चिकित्सकीय सलाह लें।",
                heatRisk = heatRisk,
                safetyWarningHi = "दर्द/चक्कर रिपोर्ट: Chormara Ground पर कठिन दौड़ व अधिकतम रेप्स स्थगित रखें।"
            )
        }

        var score = 82
        if (morning != null) {
            if (morning.sleepHours < 6f) score -= 22
            else if (morning.sleepHours < 7f) score -= 10
            else if (morning.sleepHours >= 7.5f) score += 6

            score -= morning.bodyFeeling.fatiguePenalty * 4
            score -= (morning.fatigueLevel - 3).coerceAtLeast(0) * 4
        }
        if (yesterdayEvening != null) {
            if (yesterdayEvening.cycleCommuteTotalMin >= 100) score -= 8
            if (yesterdayEvening.trainingFeeling == BodyFeeling.EXHAUSTED) score -= 14
            else if (yesterdayEvening.trainingFeeling == BodyFeeling.TIRED) score -= 7
        }
        if (heatRisk == HeatRisk.HIGH_HEAT) score -= 10

        val clamped = score.coerceIn(20, 100)
        val label = when {
            clamped >= 78 -> "उत्तम रिकवरी (Ready)"
            clamped >= 55 -> "मध्यम रिकवरी (नियंत्रित लोड)"
            else -> "उच्च थकान (हल्का दिन आवश्यक)"
        }
        val commuteMin = profile.cycleOneWayMin * 2
        val detail = "18 km साइकिल यात्रा (~$commuteMin मिनट) दैनिक थकान में शामिल है। " +
            if (morning == null) "सुबह का Check-in भरें ताकि सटीक रिकवरी तय हो सके।"
            else "नींद: ${morning.sleepHours} घंटे | थकान: ${morning.fatigueLevel}/10"

        val heatWarning = if (heatRisk == HeatRisk.HIGH_HEAT) {
            "तापमान ${tempC}°C है: 3:00 PM पर कठिन रनिंग टालें, शाम 4:45 के बाद या सुबह हल्की ट्रेनिंग करें।"
        } else null

        return RecoveryAssessment(clamped, label, detail, heatRisk, heatWarning)
    }

    fun generateDailyMission(
        dateIso: String,
        profile: UserProfileEntity,
        morning: MorningCheckinEntity?,
        yesterdayEvening: EveningCheckinEntity?,
        recentEveningCheckins: List<EveningCheckinEntity>,
        run1600mRecords: List<Run1600mRecordEntity>,
        topics: List<StudyTopicEntity>
    ): List<DailyMissionTaskEntity> {
        val recovery = assessRecovery(profile, morning, yesterdayEvening)
        val dayOfWeek = DateUtils.dayOfWeekIndex(dateIso)
        val isSunday = dayOfWeek == Calendar.SUNDAY

        // Detect gap (days without evening check-in) to avoid sudden overload
        val recentGapDays = if (recentEveningCheckins.isEmpty()) {
            7 // Profile notes irregular running in last 7 days
        } else {
            val latestIso = recentEveningCheckins.maxByOrNull { it.dateIso }?.dateIso ?: dateIso
            max(0, DateUtils.daysBetweenIso(latestIso, dateIso) - 1)
        }

        val isSafetyRecoveryDay = recovery.safetyWarningHi != null &&
            ((morning?.hasPain == true) || (yesterdayEvening?.painOrDizzinessReported == true))
        val isFatigueReduction = recovery.scoreOutOf100 < 55 || recovery.heatRisk == HeatRisk.HIGH_HEAT

        // 1) MORNING MODULE (Optional, separate from evening, NEVER doubles evening)
        val morningStatus = when {
            morning != null && morning.morningWorkoutDone -> TaskStatus.COMPLETED
            morning != null && !morning.morningTimeAvailable -> TaskStatus.MISSED
            else -> TaskStatus.PENDING
        }
        val morningTask = if (isSafetyRecoveryDay) {
            DailyMissionTaskEntity(
                dateIso = dateIso,
                session = MissionSession.MORNING,
                taskType = "RECOVERY",
                titleHi = "सुबह: केवल हल्की स्ट्रेचिंग व श्वास व्यायाम",
                subtitleHi = "घर के पास सड़क पर 10–12 मिनट धीमी वॉक व ज्वाइंट मोबिलिटी (दर्द सुरक्षा मोड)",
                status = morningStatus,
                safeEffortHi = "बहुत हल्का (RPE 2/10)",
                coachNoteHi = "सुबह का अभ्यास वैकल्पिक है; समय न मिलने पर शाम का भार दोगुना नहीं होगा।"
            )
        } else {
            DailyMissionTaskEntity(
                dateIso = dateIso,
                session = MissionSession.MORNING,
                taskType = "RUNNING",
                titleHi = "सुबह (वैकल्पिक): 1.2 km हल्की जॉगिंग व वार्म-अप वॉक",
                subtitleHi = "घर के पास सुरक्षित सड़क पर 12–15 मिनट आसान रिदम (शाम के ग्राउंड पर बोझ डाले बिना)",
                status = morningStatus,
                runType = RunType.RECOVERY_RUN,
                targetDistanceKm = 1.2f,
                targetTimeSec = 540,
                safeEffortHi = "आसान बातचीत गति (60% प्रयास)",
                warmupHi = "4 मिनट तेज वॉक + टखना/घुटना रोटेशन",
                cooldownHi = "4 मिनट धीमी वॉक + काफ स्ट्रेच",
                restIntervalHi = "लगातार आसान गति",
                coachNoteHi = "समय न मिले तो इसे Missed चुनें — शाम 3:00 PM का प्लान अपने आप दोगुना नहीं होगा।"
            )
        }

        // 2) EVENING CHORMARA GROUND MODULE (3:00 PM)
        val baseRunKm = when {
            recentGapDays >= 3 -> min(2.0f, profile.currentBaseRunKm)
            else -> profile.currentBaseRunKm
        }

        val (runType, targetDistKm, targetTimeSec, effortHi, restIntervalHi) = when {
            isSafetyRecoveryDay -> Quint(
                RunType.RECOVERY_RUN, 1.0f, 540,
                "केवल धीमी वॉक / रिकवरी (कोई स्प्रिंट नहीं)",
                "हर 400m पर 2 मिनट विश्राम"
            )
            isSunday -> Quint(
                RunType.RECOVERY_RUN, 1.6f, 660,
                "साप्ताहिक रिकवरी दिवस: 55–60% आसान गति",
                "बीच में 2 मिनट धीमी वॉक"
            )
            isFatigueReduction -> Quint(
                RunType.EASY_RUN, (baseRunKm * 0.75f).coerceAtLeast(1.6f), 600,
                "थकान/गर्मी नियंत्रण: 65% सुरक्षित गति",
                "पर्याप्त हाइड्रेशन ब्रेक"
            )
            run1600mRecords.isEmpty() && (dayOfWeek == Calendar.TUESDAY || dayOfWeek == Calendar.SATURDAY) -> Quint(
                RunType.ASSESSMENT_1600M, 1.6f, 410,
                "सुरक्षित Baseline Assessment (अधिकतम जोर नहीं, स्थिर पेस)",
                "दौड़ के बाद 6 मिनट पूरा कूल-डाउन"
            )
            dayOfWeek == Calendar.TUESDAY -> Quint(
                RunType.INTERVAL, 2.0f, 540,
                "5 × 400m नियंत्रित इंटरवल (75–80% प्रयास)",
                "प्रत्येक 400m के बाद 90 सेकंड पैदल रिकवरी"
            )
            dayOfWeek == Calendar.FRIDAY -> Quint(
                RunType.LONG_RUN, (baseRunKm + 0.8f).coerceAtMost(4.5f), 1140,
                "धीमी व स्थिर स्टैमिना दौड़ (65–70% प्रयास)",
                "लगातार सहज श्वास लय"
            )
            dayOfWeek == Calendar.SATURDAY && run1600mRecords.isNotEmpty() -> Quint(
                RunType.SPEED_PRACTICE, 1.8f, 480,
                "4 × 300m पेस अभ्यास + 600m कूल पेस",
                "प्रत्येक 300m के बाद 2 मिनट आराम"
            )
            dayOfWeek == Calendar.THURSDAY -> Quint(
                RunType.SHORT_RUN, 1.8f, 520,
                "कम लोड शॉर्ट रन + स्ट्रेचिंग",
                "1 मिनट वॉक ब्रेक"
            )
            else -> Quint(
                RunType.EASY_RUN, baseRunKm, (baseRunKm * 310).roundToInt(),
                "बेस एरोबिक रन (70% आरामदायक गति)",
                "बिना रुके नियंत्रित लय"
            )
        }

        val eveningRunTask = DailyMissionTaskEntity(
            dateIso = dateIso,
            session = MissionSession.EVENING,
            taskType = "RUNNING",
            titleHi = "शाम ग्राउंड (3:00 PM): ${runType.labelHi}",
            subtitleHi = "${profile.groundName} (आने-जाने 18 km साइकिल लोड सहित समायोजित)",
            runType = runType,
            targetDistanceKm = targetDistKm,
            targetTimeSec = targetTimeSec,
            safeEffortHi = effortHi,
            warmupHi = "8 मिनट: धीमी जॉग, हाई-नी, बटकिक्स और कंधे-घुटने की मोबिलिटी",
            cooldownHi = "7 मिनट: धीमी वॉक, हैमस्ट्रिंग व काफ स्ट्रेच, गहरी साँस",
            restIntervalHi = restIntervalHi,
            coachNoteHi = when {
                recovery.heatRisk == HeatRisk.HIGH_HEAT ->
                    "चेतावनी: ${recovery.safetyWarningHi}"
                recentGapDays >= 3 ->
                    "पिछले दिनों के अंतराल के बाद सुरक्षित शुरुआती बेस से दोबारा शुरुआत की गई है।"
                else -> "साइकिल से पहुँचने के बाद 5 मिनट पानी पीकर और रुककर वार्म-अप शुरू करें।"
            }
        )

        // Strength Exercises adapted to current real level & safety
        val mult = when {
            isSafetyRecoveryDay -> 0f
            isSunday -> 0.5f
            isFatigueReduction -> 0.75f
            else -> 1.0f
        }

        val eveningTasks = mutableListOf(morningTask, eveningRunTask)

        if (!isSafetyRecoveryDay) {
            val pullReps = max(2, (profile.currentLevelPullUps * mult).roundToInt())
            val pushReps = max(4, (profile.currentLevelPushUps * mult).roundToInt())
            val squatReps = max(8, (profile.currentLevelSquats * mult).roundToInt())
            val plankSec = max(25, (profile.currentLevelPlankSec * mult).roundToInt())

            eveningTasks += DailyMissionTaskEntity(
                dateIso = dateIso,
                session = MissionSession.EVENING,
                taskType = "EXERCISE",
                titleHi = "Pull-ups (बीम अभ्यास)",
                subtitleHi = "3 सेट × $pullReps रेप्स | प्रत्येक सेट के बाद 90 सेकंड विश्राम",
                exerciseName = "Pull-ups",
                targetSets = 3,
                targetReps = pullReps,
                restBetweenSetsSec = 90,
                coachNoteHi = "ठोड़ी बीम से ऊपर स्पष्ट ले जाएँ, झटका न दें। असफल होने से पहले रुकें।"
            )
            eveningTasks += DailyMissionTaskEntity(
                dateIso = dateIso,
                session = MissionSession.EVENING,
                taskType = "EXERCISE",
                titleHi = "Push-ups व Squats कॉम्बो",
                subtitleHi = "Push-ups: 3 × $pushReps | Squats: 3 × $squatReps (60s विश्राम)",
                exerciseName = "Push-ups & Squats",
                targetSets = 3,
                targetReps = pushReps,
                restBetweenSetsSec = 60,
                coachNoteHi = "कमर सीधी रखें; घुटनों में दर्द लगे तो Squats की गहराई कम करें।"
            )
            eveningTasks += DailyMissionTaskEntity(
                dateIso = dateIso,
                session = MissionSession.EVENING,
                taskType = "EXERCISE",
                titleHi = "Plank (कोर स्थिरता)",
                subtitleHi = "3 सेट × $plankSec सेकंड | सेट के बीच 45 सेकंड आराम",
                exerciseName = "Plank",
                targetSets = 3,
                targetPlankSec = plankSec,
                restBetweenSetsSec = 45,
                coachNoteHi = "साँस रोकें नहीं, पेट व कमर को सीधा रखें।"
            )
        }

        // 3) STUDY MODULE (120 min/day, GK/GS weak-subject priority + Spaced Revision)
        val dueRevisions = topics.filter {
            it.status == TopicStatus.REVISION_DUE ||
                (it.nextRevisionDateIso != null && it.nextRevisionDateIso <= dateIso && it.status != TopicStatus.STRONG)
        }.sortedByDescending { it.priorityWeight }

        val nextNewTopic = topics.filter {
            it.status == TopicStatus.LEARNING || it.status == TopicStatus.NOT_STARTED
        }.sortedWith(
            compareByDescending<StudyTopicEntity> { it.priorityWeight }
                .thenBy { if (it.subject == StudySubject.GK || it.subject == StudySubject.GS) 0 else 1 }
                .thenBy { it.id }
        ).firstOrNull()

        val focusTopic = nextNewTopic ?: topics.firstOrNull()
        val revisionTopic = dueRevisions.firstOrNull { it.id != focusTopic?.id } ?: dueRevisions.firstOrNull()

        if (focusTopic != null) {
            eveningTasks += DailyMissionTaskEntity(
                dateIso = dateIso,
                session = MissionSession.STUDY,
                taskType = "STUDY",
                titleHi = "नया विषय (${focusTopic.subject.shortEn}): ${focusTopic.titleHi}",
                subtitleHi = "50 मिनट • छोटा हिंदी पाठ पढ़ें और मुख्य तथ्य नोट करें (कमजोर विषय प्राथमिकता)",
                linkedTopicId = focusTopic.id,
                targetStudyMin = 50,
                coachNoteHi = "GK/GS को मजबूत करने के लिए इसे रोज के मुख्य 50 मिनट दें।"
            )
        }

        eveningTasks += DailyMissionTaskEntity(
            dateIso = dateIso,
            session = MissionSession.STUDY,
            taskType = "STUDY",
            titleHi = if (revisionTopic != null) {
                "Spaced Revision: ${revisionTopic.titleHi}"
            } else {
                "तथ्य पुनरावृत्ति (GK/GS Revision Slot)"
            },
            subtitleHi = "30 मिनट • पहले पढ़े गए बिंदुओं को बिना देखे दोहराएँ",
            linkedTopicId = revisionTopic?.id,
            targetStudyMin = 30,
            coachNoteHi = "यदि कल पढ़ाई छूटी थी तो अतिरिक्त भार न डालकर इसी Revision स्लॉट में कवर करें।"
        )

        eveningTasks += DailyMissionTaskEntity(
            dateIso = dateIso,
            session = MissionSession.STUDY,
            taskType = "STUDY",
            titleHi = "PYQ व Daily Quiz अभ्यास (20 प्रश्न)",
            subtitleHi = "40 मिनट • GK/GS + Maths प्रश्न हल करें व गलत उत्तर की सूची देखें",
            targetStudyMin = 40,
            targetQuestionsCount = 20,
            coachNoteHi = "गलत प्रश्नों को Study टैब में दुबारा हल करना अनिवार्य है।"
        )

        return eveningTasks
    }

    fun generateNightReport(
        dateIso: String,
        tasks: List<DailyMissionTaskEntity>,
        morning: MorningCheckinEntity?,
        evening: EveningCheckinEntity?,
        attemptsToday: List<MockTestAttemptEntity>,
        profile: UserProfileEntity
    ): NightReportEntity {
        val physicalTasks = tasks.filter { it.session == MissionSession.MORNING || it.session == MissionSession.EVENING }
        val studyTasks = tasks.filter { it.session == MissionSession.STUDY }

        val physicalPct = computeCompletionPercent(physicalTasks)
        val studyPct = computeCompletionPercent(studyTasks)
        val missedCount = tasks.count { it.status == TaskStatus.MISSED }

        val studyAccuracyPct = if (attemptsToday.isEmpty()) {
            0
        } else {
            attemptsToday.map { it.accuracyPercent }.average().roundToInt()
        }

        val overallScore = when {
            tasks.isEmpty() -> 0
            else -> ((physicalPct * 0.55f) + (studyPct * 0.45f)).roundToInt()
        }

        val runSummary = when {
            evening == null -> "शाम का Ground Check-in अभी दर्ज नहीं हुआ है।"
            !evening.reachedGround -> "आज Chormara Ground नहीं जा पाए (${evening.reasonIfReduced.ifBlank { "कारण दर्ज करें" }})।"
            evening.runningCompleted -> "वास्तविक दूरी: ${evening.actualDistanceKm} km | समय: ${DateUtils.formatDurationSec(evening.actualRunTimeSec)} | साइकिल: ${evening.cycleCommuteTotalMin} मिनट"
            else -> "रनिंग अधूरी रही (${evening.reasonIfReduced.ifBlank { "रिड्यूस्ड लोड" }})"
        }

        val exerciseSummary = if (evening == null) {
            "Pull-ups/Push-ups लॉग लंबित"
        } else {
            "Pull-ups: ${evening.pullUpsDone}, Push-ups: ${evening.pushUpsDone}, Squats: ${evening.squatsDone}, Plank: ${evening.plankSec}s"
        }

        val adjustmentHi = buildString {
            when {
                morning?.hasPain == true || evening?.painOrDizzinessReported == true -> {
                    append("दर्द/चक्कर रिपोर्ट के कारण कल केवल हल्की रिकवरी और स्ट्रेचिंग का सुझाव है। ")
                }
                evening != null && evening.trainingFeeling == BodyFeeling.EXHAUSTED -> {
                    append("आज अत्यधिक थकान रही, इसलिए कल की दौड़ की दूरी 25% कम की जाएगी। ")
                }
                physicalPct >= 85 && evening?.runningCompleted == true -> {
                    append("बहुत बढ़िया निरंतरता! कल योजना के अनुसार क्रमिक प्रगति जारी रहेगी। ")
                }
                missedCount > 0 -> {
                    append("आज $missedCount कार्य छूटे। कल इन्हें दोगुना करके नहीं जोड़ा जाएगा; सुरक्षित गति से आगे बढ़ें। ")
                }
                else -> {
                    append("नियमित लय बनाए रखें और समय पर नींद (7.5+ घंटे) लें। ")
                }
            }
            if (studyPct < 60) {
                append("पढ़ाई में छूटे हिस्से के लिए कल 30 मिनट का Spaced Revision स्लॉट प्राथमिकता में रहेगा।")
            }
        }

        val nextPreview = if (morning?.hasPain == true || evening?.painOrDizzinessReported == true) {
            "कल: रिकवरी व मोबिलिटी + 2h GK/GS Revision"
        } else {
            val nextTemp = profile.currentTempC
            if (nextTemp >= profile.heatThresholdC) {
                "कल: गर्मी के कारण सुबह या 4:45 PM बाद नियंत्रित दौड़ + GK/GS अभ्यास"
            } else {
                "कल: निर्धारित ग्राउंड सत्र (साइकिल थकान समायोजित) + GK/GS व PYQ"
            }
        }

        return NightReportEntity(
            dateIso = dateIso,
            physicalCompletionPct = physicalPct,
            studyCompletionPct = studyPct,
            runningPerformanceSummary = runSummary,
            exercisePerformanceSummary = exerciseSummary,
            studyAccuracyPct = studyAccuracyPct,
            totalDailyScore = overallScore,
            missedTasksCount = missedCount,
            adaptiveAdjustmentHi = adjustmentHi.trim(),
            nextDayPreviewHi = nextPreview
        )
    }

    fun applyProgressionToProfile(
        profile: UserProfileEntity,
        evening: EveningCheckinEntity,
        completedConsecutiveDays: Int
    ): UserProfileEntity {
        if (evening.painOrDizzinessReported || evening.trainingFeeling == BodyFeeling.EXHAUSTED) {
            // Safe step-back on exhaustion or pain
            return profile.copy(
                currentBaseRunKm = max(1.8f, profile.currentBaseRunKm - 0.2f)
            )
        }

        var nextPull = profile.currentLevelPullUps
        var nextPush = profile.currentLevelPushUps
        var nextSquat = profile.currentLevelSquats
        var nextPlank = profile.currentLevelPlankSec
        var nextRunKm = profile.currentBaseRunKm

        // Only advance gradually when user actually completes equal or higher numbers consistently
        if (evening.pullUpsDone >= profile.currentLevelPullUps * 3 && profile.currentLevelPullUps < 12) {
            nextPull += 1
        }
        if (evening.pushUpsDone >= profile.currentLevelPushUps * 3 && profile.currentLevelPushUps < 35) {
            nextPush += 2
        }
        if (evening.squatsDone >= profile.currentLevelSquats * 3 && profile.currentLevelSquats < 45) {
            nextSquat += 2
        }
        if (evening.plankSec >= profile.currentLevelPlankSec + 10 && profile.currentLevelPlankSec < 90) {
            nextPlank += 5
        }
        if (evening.runningCompleted && completedConsecutiveDays >= 3 && profile.currentBaseRunKm < 4.0f) {
            nextRunKm = ((profile.currentBaseRunKm + 0.2f) * 10f).roundToInt() / 10f
        }

        return profile.copy(
            currentLevelPullUps = nextPull,
            currentLevelPushUps = nextPush,
            currentLevelSquats = nextSquat,
            currentLevelPlankSec = nextPlank,
            currentBaseRunKm = nextRunKm
        )
    }

    fun computeReadinessMetrics(
        profile: UserProfileEntity,
        run1600mRecords: List<Run1600mRecordEntity>,
        eveningCheckins: List<EveningCheckinEntity>,
        topics: List<StudyTopicEntity>,
        attempts: List<MockTestAttemptEntity>,
        pyqQuestions: List<PyqQuestionEntity>
    ): ReadinessMetrics {
        // 1. Running Readiness (STRICT: no fake progress from old 6-7 min estimate!)
        val bestRunSec = run1600mRecords.minOfOrNull { it.timeSeconds }
        val hasVerifiedRun = bestRunSec != null
        val runningPct = if (bestRunSec == null) {
            0
        } else {
            // 330s (5:30) = 100%, 450s (7:30) = 25%
            val ratio = (480f - bestRunSec) / (480f - profile.target1600mSec.toFloat())
            (ratio * 100f).roundToInt().coerceIn(15, 100)
        }
        val runningReason = if (bestRunSec == null) {
            "अभी कोई प्रमाणित 1600m टेस्ट सेव नहीं हुआ है (पुराना 6–7 मिनट केवल अनुमान था)।"
        } else {
            "सर्वश्रेष्ठ 1600m: ${DateUtils.formatDurationSec(bestRunSec)} (लक्ष्य: ${DateUtils.formatDurationSec(profile.target1600mSec)})"
        }

        // 2. Pull-up Readiness (from actual evening check-ins; baseline 4-6 is starting point)
        val latestPullUpsTotal = eveningCheckins.firstOrNull { it.pullUpsDone > 0 }?.pullUpsDone
        val pullUpPct = if (latestPullUpsTotal == null) {
            // Reflect starting baseline conservatively (~30% of 10-rep benchmark per set)
            20
        } else {
            val estBestSet = (latestPullUpsTotal / 2.5f)
            ((estBestSet / profile.targetPullUps.toFloat()) * 100f).roundToInt().coerceIn(20, 100)
        }
        val pullUpReason = if (latestPullUpsTotal == null) {
            "शुरुआती क्षमता ${profile.baselinePullUps} रेप्स; अभी वास्तविक ग्राउंड लॉग दर्ज होना बाकी है।"
        } else {
            "अंतिम ग्राउंड लॉग में कुल $latestPullUpsTotal Pull-ups दर्ज (लक्ष्य: 10 क्लीन बीम)।"
        }

        // 3. General Fitness (Push-ups, Squats, Plank + logged sessions)
        val loggedSessions = eveningCheckins.count { it.reachedGround }
        val fitnessPct = if (loggedSessions == 0) {
            15
        } else {
            val latest = eveningCheckins.first()
            val pushScore = (latest.pushUpsDone / 30f).coerceIn(0f, 1f) * 40f
            val squatScore = (latest.squatsDone / 45f).coerceIn(0f, 1f) * 30f
            val plankScore = (latest.plankSec / 90f).coerceIn(0f, 1f) * 30f
            (pushScore + squatScore + plankScore).roundToInt().coerceIn(15, 100)
        }
        val fitnessReason = if (loggedSessions == 0) {
            "सामान्य फिटनेस आधार दर्ज है (Push-ups ${profile.baselinePushUps}, Squats ${profile.baselineSquats}); ग्राउंड सत्र के बाद बढ़ेगा।"
        } else {
            "$loggedSessions ग्राउंड सत्र पूर्ण; हालिया लॉग: ${eveningCheckins.first().pushUpsDone} Push-ups, ${eveningCheckins.first().plankSec}s Plank।"
        }

        // 4. Study Preparation (GK/GS weighted)
        val masteredOrCompleted = topics.count {
            it.status == TopicStatus.COMPLETED || it.status == TopicStatus.STRONG
        }
        val studyPct = if (topics.isEmpty()) 0 else {
            ((masteredOrCompleted.toFloat() / topics.size) * 100f).roundToInt().coerceIn(0, 100)
        }
        val gkGsDone = topics.count {
            (it.subject == StudySubject.GK || it.subject == StudySubject.GS) &&
                (it.status == TopicStatus.COMPLETED || it.status == TopicStatus.STRONG)
        }
        val gkGsTotal = topics.count { it.subject == StudySubject.GK || it.subject == StudySubject.GS }
        val studyReason = "पूर्ण विषय: $masteredOrCompleted/${topics.size} | कमजोर भाग (GK/GS): $gkGsDone/$gkGsTotal"

        // 5. Mock Test Performance
        val attemptedQuestions = pyqQuestions.sumOf { it.attemptCount }
        val mockPct = if (attempts.isEmpty()) {
            0
        } else {
            attempts.take(5).map { it.accuracyPercent }.average().roundToInt().coerceIn(0, 100)
        }
        val mockReason = if (attempts.isEmpty()) {
            "अभी कोई Mock Test पूरा नहीं हुआ (हल किए प्रश्न: $attemptedQuestions)।"
        } else {
            "पिछले ${min(5, attempts.size)} टेस्ट की औसत सटीकता: $mockPct%"
        }

        val overall = (
            runningPct * 0.30f +
                pullUpPct * 0.15f +
                fitnessPct * 0.15f +
                studyPct * 0.20f +
                mockPct * 0.20f
            ).roundToInt()

        val overallStatus = when {
            !hasVerifiedRun -> "प्रारंभिक चरण (प्रमाणित 1600m टेस्ट व Mock Test दर्ज करना बाकी)"
            overall >= 80 && runningPct >= 80 && studyPct >= 75 -> "मजबूत तैयारी स्तर — आधिकारिक मानकों का अलग से सत्यापन करें"
            overall >= 50 -> "प्रगतिशील तैयारी स्तर — निरंतरता बनाए रखें"
            else -> "आधार निर्माण चरण — सुरक्षित और नियमित अभ्यास जारी रखें"
        }

        return ReadinessMetrics(
            runningReadinessPct = runningPct,
            runningReasonHi = runningReason,
            pullUpReadinessPct = pullUpPct,
            pullUpReasonHi = pullUpReason,
            generalFitnessPct = fitnessPct,
            generalFitnessReasonHi = fitnessReason,
            studyPrepPct = studyPct,
            studyPrepReasonHi = studyReason,
            mockTestPct = mockPct,
            mockTestReasonHi = mockReason,
            overallPct = overall,
            overallStatusHi = overallStatus,
            hasVerified1600mTest = hasVerifiedRun
        )
    }

    fun computeCompletionPercent(tasks: List<DailyMissionTaskEntity>): Int {
        if (tasks.isEmpty()) return 0
        val points = tasks.sumOf {
            when (it.status) {
                TaskStatus.COMPLETED -> 100
                TaskStatus.MODIFIED -> 70
                TaskStatus.PENDING, TaskStatus.MISSED, TaskStatus.SKIPPED -> 0
            }
        }
        return (points.toFloat() / tasks.size).roundToInt().coerceIn(0, 100)
    }

    private data class Quint<A, B, C, D, E>(
        val a: A, val b: B, val c: C, val d: D, val e: E
    )
}
