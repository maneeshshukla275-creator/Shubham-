package com.example.data.model

enum class TaskStatus(val labelHi: String, val labelEn: String) {
    PENDING("लंबित", "Pending"),
    COMPLETED("पूर्ण", "Completed"),
    MISSED("छूटा", "Missed"),
    SKIPPED("छोड़ा गया", "Skipped"),
    MODIFIED("संशोधित", "Modified")
}

enum class MissionSession(val labelHi: String, val badgeEn: String) {
    MORNING("सुबह का अभ्यास (वैकल्पिक)", "MORNING"),
    EVENING("शाम का ग्राउंड (3:00 PM)", "CHORMARA GROUND"),
    STUDY("दैनिक पढ़ाई (2 घंटे)", "STUDY 2H")
}

enum class RunType(val labelHi: String, val labelEn: String) {
    EASY_RUN("ईज़ी रन (एरोबिक बेस)", "Easy Run"),
    LONG_RUN("लॉन्ग रन (स्टैमिना)", "Long Run"),
    SHORT_RUN("शॉर्ट रन (रिदम)", "Short Run"),
    INTERVAL("इंटरवल ट्रेनिंग", "Interval Training"),
    SPEED_PRACTICE("स्पीड प्रैक्टिस", "Speed Practice"),
    RECOVERY_RUN("रिकवरी रन / वॉक", "Recovery Run"),
    ASSESSMENT_1600M("1600m टाइम ट्रायल", "1600m Assessment")
}

enum class StudySubject(val labelHi: String, val shortEn: String, val isWeakFocus: Boolean) {
    GK("सामान्य ज्ञान", "GK", true),
    GS("सामान्य विज्ञान", "GS", true),
    MATHS("गणित", "Maths", false),
    REASONING("तर्कशक्ति", "Reasoning", false)
}

enum class TopicStatus(val labelHi: String, val labelEn: String) {
    NOT_STARTED("शुरू नहीं", "Not Started"),
    LEARNING("सीख रहे हैं", "Learning"),
    COMPLETED("पूर्ण", "Completed"),
    REVISION_DUE("रिवीजन बाकी", "Revision Due"),
    STRONG("मज़बूत", "Strong")
}

enum class BodyFeeling(val labelHi: String, val fatiguePenalty: Int) {
    FRESH("ताज़ा व ऊर्जावान (Fresh)", 0),
    NORMAL("सामान्य (Normal)", 1),
    TIRED("थका हुआ (Tired)", 3),
    EXHAUSTED("बहुत थका / भारी (Exhausted)", 5)
}

enum class HeatRisk(val labelHi: String, val advisoryHi: String) {
    SAFE("सुरक्षित तापमान", "3:00 PM ग्राउंड सत्र सामान्य रूप से कर सकते हैं। पर्याप्त पानी साथ रखें।"),
    CAUTION("गर्मी सावधानी", "धूप व गर्मी अधिक है। बीच में पानी ब्रेक लें और गति 10% नियंत्रित रखें।"),
    HIGH_HEAT("अत्यधिक गर्मी चेतावनी", "3:00 PM पर कठिन रनिंग जोखिम भरी है! सत्र को सुबह शिफ्ट करें या केवल हल्की रिकवरी/स्टैमिना करें।")
}
