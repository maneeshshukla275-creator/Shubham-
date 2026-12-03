package com.example.data.local

import com.example.data.model.StudySubject
import com.example.data.model.TopicStatus

object SeedData {

    fun defaultReminders(): List<ReminderConfigEntity> = listOf(
        ReminderConfigEntity(
            id = 1,
            code = "MORNING_CHECKIN",
            labelHi = "सुबह का Check-in (नींद व थकान)",
            hour = 5,
            minute = 30,
            enabled = true
        ),
        ReminderConfigEntity(
            id = 2,
            code = "MORNING_PRACTICE",
            labelHi = "सुबह का वैकल्पिक अभ्यास",
            hour = 6,
            minute = 0,
            enabled = true
        ),
        ReminderConfigEntity(
            id = 3,
            code = "EVENING_GROUND",
            labelHi = "शाम Chormara Ground (साइकिल निकलने का समय)",
            hour = 14,
            minute = 10,
            enabled = true
        ),
        ReminderConfigEntity(
            id = 4,
            code = "STUDY_SESSION",
            labelHi = "दैनिक 2 घंटे पढ़ाई सत्र",
            hour = 18,
            minute = 30,
            enabled = true
        ),
        ReminderConfigEntity(
            id = 5,
            code = "NIGHT_REPORT",
            labelHi = "Night Report व कल की योजना",
            hour = 21,
            minute = 15,
            enabled = true
        )
    )

    fun defaultStudyTopics(): List<StudyTopicEntity> = listOf(
        // GK (Priority Weight 3 - Weak focus)
        StudyTopicEntity(
            subject = StudySubject.GK,
            titleHi = "भारत का भूगोल: प्रमुख नदियाँ, दर्रे और सीमाएँ",
            explanationHi = "Indian Army GD परीक्षा में भारत की प्रमुख नदियों (गंगा, यमुना, ब्रह्मपुत्र, गोदावरी, नर्मदा), हिमालय के दर्रों (रोहतांग, नाथूला, जोजिला) और पड़ोसी देशों की सीमाओं से हर वर्ष 2–3 प्रश्न आते हैं। नदियों के उद्गम स्थल और सहायक नदियों को मानचित्र से जोड़कर याद करें।",
            keyFactsHi = "• गंगा की सबसे लंबी सहायक नदी: यमुना\n• पश्चिम की ओर बहने वाली प्रमुख नदियाँ: नर्मदा व ताप्ती\n• भारत-चीन सीमा रेखा: मैकमोहन रेखा\n• भारत की सबसे लंबी स्थलीय सीमा: बांग्लादेश (4096 km)\n• नाथूला दर्रा: सिक्किम राज्य में स्थित",
            status = TopicStatus.NOT_STARTED,
            priorityWeight = 3
        ),
        StudyTopicEntity(
            subject = StudySubject.GK,
            titleHi = "भारतीय संविधान: मौलिक अधिकार, अनुच्छेद और राष्ट्रपति",
            explanationHi = "संविधान के भाग-3 (अनुच्छेद 12 से 35) में मौलिक अधिकारों का वर्णन है। Army GD में मूल कर्तव्य, राष्ट्रपति की योग्यता, लोकसभा-राज्यसभा सीटों की संख्या और महत्वपूर्ण संशोधनों पर सीधे प्रश्न पूछे जाते हैं।",
            keyFactsHi = "• संविधान लागू होने की तिथि: 26 जनवरी 1950\n• मौलिक अधिकार (कुल 6): अनुच्छेद 12–35 (भाग 3)\n• अस्पृश्यता का अंत: अनुच्छेद 17\n• राष्ट्रपति बनने की न्यूनतम आयु: 35 वर्ष\n• भारतीय सशस्त्र बलों के सर्वोच्च कमांडर: भारत के राष्ट्रपति",
            status = TopicStatus.NOT_STARTED,
            priorityWeight = 3
        ),
        StudyTopicEntity(
            subject = StudySubject.GK,
            titleHi = "भारतीय इतिहास: 1857 की क्रांति और स्वतंत्रता संग्राम",
            explanationHi = "आधुनिक भारतीय इतिहास में 1857 के विद्रोह के प्रमुख केंद्र, महात्मा गांधी के आंदोलन (चंपारण, असहयोग, सविनय अवज्ञा, भारत छोड़ो) और प्रमुख नारे परीक्षा के लिए सबसे उपयोगी हैं।",
            keyFactsHi = "• 1857 विद्रोह की शुरुआत: 10 मई 1857, मेरठ\n• 'करो या मरो' का नारा: महात्मा गांधी (1942, भारत छोड़ो आंदोलन)\n• 'तुम मुझे खून दो, मैं तुम्हें आज़ादी दूँगा': नेताजी सुभाष चंद्र बोस\n• जलियाँवाला बाग हत्याकांड: 13 अप्रैल 1919, अमृतसर\n• असहयोग आंदोलन: 1920 में प्रारंभ",
            status = TopicStatus.NOT_STARTED,
            priorityWeight = 3
        ),
        StudyTopicEntity(
            subject = StudySubject.GK,
            titleHi = "भारतीय सेना: कमांड मुख्यालय, रैंक और वीरता पुरस्कार",
            explanationHi = "अग्निवीर जीडी अभ्यर्थी होने के नाते भारतीय थल सेना के 7 कमांड मुख्यालय, रक्षा दिवस, परमवीर चक्र विजेता और प्रमुख सैन्य अभ्यासों की जानकारी अनिवार्य है।",
            keyFactsHi = "• थल सेना दिवस (Army Day): 15 जनवरी\n• भारतीय थल सेना के कुल कमांड: 7 (उत्तरी-उधमपुर, मध्य-लखनऊ, पूर्वी-कोलकाता)\n• सर्वोच्च वीरता पुरस्कार (युद्धकाल): परमवीर चक्र\n• प्रथम परमवीर चक्र विजेता: मेजर सोमनाथ शर्मा\n• राष्ट्रीय रक्षा अकादमी (NDA): खडकवासला, पुणे",
            status = TopicStatus.NOT_STARTED,
            priorityWeight = 3
        ),
        // GS (Priority Weight 3 - Weak focus)
        StudyTopicEntity(
            subject = StudySubject.GS,
            titleHi = "मानव शरीर: रक्त, हृदय, विटामिन और प्रमुख रोग",
            explanationHi = "General Science में सबसे अधिक प्रश्न मानव रक्त समूह, विटामिनों की कमी से होने वाले रोग और संक्रामक रोगों (जीवाणु/विषाणु) से पूछे जाते हैं। इन्हें तालिका बनाकर दोहराना बहुत आसान है।",
            keyFactsHi = "• मानव रक्त का pH मान: 7.4 (हल्का क्षारीय)\n• सर्वदाता रक्त समूह: O⁻, सर्वग्राही: AB⁺\n• विटामिन A की कमी: रतौंधी (Night Blindness)\n• विटामिन C की कमी: स्कर्वी, विटामिन D: रिकेट्स\n• हृदय में कक्षों (Chambers) की संख्या: 4",
            status = TopicStatus.NOT_STARTED,
            priorityWeight = 3
        ),
        StudyTopicEntity(
            subject = StudySubject.GS,
            titleHi = "भौतिक विज्ञान: SI मात्रक, बल, गति के नियम और प्रकाश",
            explanationHi = "SI Units (मात्रक), न्यूटन के गति के तीनों नियम, दर्पण व लेंस के उपयोग और ध्वनि की चाल से Army GD में नियमित प्रश्न आते हैं।",
            keyFactsHi = "• बल का SI मात्रक: न्यूटन (Newton)\n• कार्य व ऊर्जा का मात्रक: जूल (Joule)\n• शक्ति का मात्रक: वाट (Watt)\n• दाढ़ी बनाने के लिए प्रयुक्त दर्पण: अवतल दर्पण (Concave)\n• निर्वात में प्रकाश की चाल: 3 × 10⁸ m/s",
            status = TopicStatus.NOT_STARTED,
            priorityWeight = 3
        ),
        StudyTopicEntity(
            subject = StudySubject.GS,
            titleHi = "रसायन विज्ञान: अम्ल-क्षार, धातु-अधातु और रासायनिक सूत्र",
            explanationHi = "दैनिक जीवन में उपयोग होने वाले रासायनिक यौगिकों के सामान्य नाम व सूत्र (धोवन सोडा, बेकिंग सोडा, नीला थोथा) और मुख्य मिश्रधातुएँ याद करना बहुत आवश्यक है।",
            keyFactsHi = "• खाने का सोडा (Baking Soda): NaHCO₃\n• साधारण नमक: NaCl\n• पीतल (Brass) मिश्रधातु: ताँबा + जस्ता (Cu + Zn)\n• सबसे हल्की गैस: हाइड्रोजन (H₂)\n• नींबू व संतरे में पाया जाने वाला अम्ल: सिट्रिक अम्ल",
            status = TopicStatus.NOT_STARTED,
            priorityWeight = 3
        ),
        // Maths (Priority Weight 2)
        StudyTopicEntity(
            subject = StudySubject.MATHS,
            titleHi = "प्रतिशत, लाभ-हानि और साधारण ब्याज",
            explanationHi = "Army GD गणित के 15 प्रश्नों में से 4–5 प्रश्न सीधे प्रतिशत, क्रय-विक्रय मूल्य और साधारण ब्याज (SI = P×R×T / 100) के आसान सूत्रों पर आधारित होते हैं।",
            keyFactsHi = "• प्रतिशत = (भाग / कुल) × 100\n• लाभ % = (लाभ / क्रय मूल्य) × 100\n• साधारण ब्याज (SI) = (मूलधन × दर × समय) / 100\n• भिन्न याद रखें: 1/2=50%, 1/4=25%, 1/5=20%, 1/8=12.5%",
            status = TopicStatus.NOT_STARTED,
            priorityWeight = 2
        ),
        StudyTopicEntity(
            subject = StudySubject.MATHS,
            titleHi = "समय, दूरी, चाल और औसत",
            explanationHi = "km/h को m/s में बदलने के लिए 5/18 से गुणा और m/s को km/h में बदलने के लिए 18/5 से गुणा करें। ट्रेन और औसत के सवाल हर पेपर में आते हैं।",
            keyFactsHi = "• चाल = दूरी / समय\n• km/h → m/s: × (5/18)\n• m/s → km/h: × (18/5)\n• औसत = सभी राशियों का योग / राशियों की संख्या",
            status = TopicStatus.NOT_STARTED,
            priorityWeight = 2
        ),
        // Reasoning (Priority Weight 1)
        StudyTopicEntity(
            subject = StudySubject.REASONING,
            titleHi = "संख्या श्रृंखला, कोडिंग-डिकोडिंग और दिशा परीक्षण",
            explanationHi = "Reasoning के 5 प्रश्न पूरे अंक दिलाते हैं। A=1 से Z=26 तक अक्षर क्रम (EJOTY: E=5, J=10, O=15, T=20, Y=25) और उत्तर-दक्षिण-पूर्व-पश्चिम के 90° मोड़ अभ्यास करें।",
            keyFactsHi = "• EJOTY नियम: E(5), J(10), O(15), T(20), Y(25)\n• विपरीत अक्षर जोड़े: A-Z, B-Y, C-X (योग = 27)\n• समकोण त्रिभुज नियम (पाइथागोरस): कर्ण² = आधार² + लंब²",
            status = TopicStatus.NOT_STARTED,
            priorityWeight = 1
        )
    )

    fun defaultPyqQuestions(): List<PyqQuestionEntity> = listOf(
        PyqQuestionEntity(
            subject = StudySubject.GK,
            topic = "भारतीय सेना",
            questionHi = "भारतीय थल सेना दिवस (Army Day) प्रतिवर्ष किस तिथि को मनाया जाता है?",
            optionA = "4 दिसंबर",
            optionB = "15 जनवरी",
            optionC = "8 अक्टूबर",
            optionD = "26 जुलाई",
            correctOptionIndex = 1,
            explanationHi = "15 जनवरी 1949 को फील्ड मार्शल के.एम. करियप्पा ने भारतीय सेना की कमान संभाली थी, इसलिए हर वर्ष 15 जनवरी को थल सेना दिवस मनाया जाता है।",
            sourcePaperLabel = "Agniveer GD Practice PYQ"
        ),
        PyqQuestionEntity(
            subject = StudySubject.GK,
            topic = "भूगोल",
            questionHi = "निम्नलिखित में से कौन-सी नदी पश्चिम की ओर बहकर अरब सागर में गिरती है?",
            optionA = "गोदावरी",
            optionB = "कृष्णा",
            optionC = "नर्मदा",
            optionD = "महानदी",
            correctOptionIndex = 2,
            explanationHi = "नर्मदा और ताप्ती प्रायद्वीपीय भारत की प्रमुख नदियाँ हैं जो भ्रंश घाटी से होकर पश्चिम दिशा में अरब सागर में गिरती हैं।",
            sourcePaperLabel = "Agniveer GD Practice PYQ"
        ),
        PyqQuestionEntity(
            subject = StudySubject.GK,
            topic = "संविधान",
            questionHi = "भारतीय संविधान के किस अनुच्छेद में 'अस्पृश्यता का अंत' (Abolition of Untouchability) वर्णित है?",
            optionA = "अनुच्छेद 14",
            optionB = "अनुच्छेद 17",
            optionC = "अनुच्छेद 19",
            optionD = "अनुच्छेद 21",
            correctOptionIndex = 1,
            explanationHi = "संविधान के भाग-3 (मौलिक अधिकार) के अनुच्छेद 17 में अस्पृश्यता को समाप्त कर दिया गया है और इसका आचरण दंडनीय अपराध है।",
            sourcePaperLabel = "Agniveer GD Practice PYQ"
        ),
        PyqQuestionEntity(
            subject = StudySubject.GK,
            topic = "इतिहास",
            questionHi = "1857 के स्वतंत्रता संग्राम की शुरुआत भारत में सर्वप्रथम कहाँ से हुई थी?",
            optionA = "झाँसी",
            optionB = "कानपुर",
            optionC = "मेरठ",
            optionD = "लखनऊ",
            correctOptionIndex = 2,
            explanationHi = "10 मई 1857 को मेरठ छावनी से सिपाहियों ने विद्रोह शुरू किया था जो बाद में दिल्ली, कानपुर, लखनऊ और झाँसी तक फैला।",
            sourcePaperLabel = "Agniveer GD Practice PYQ"
        ),
        PyqQuestionEntity(
            subject = StudySubject.GS,
            topic = "जीव विज्ञान",
            questionHi = "विटामिन C की कमी से कौन-सा रोग होता है?",
            optionA = "बेरी-बेरी",
            optionB = "स्कर्वी",
            optionC = "रिकेट्स",
            optionD = "रतौंधी",
            correctOptionIndex = 1,
            explanationHi = "विटामिन C (एस्कॉर्बिक अम्ल) की कमी से मसूड़ों से खून आने वाला रोग 'स्कर्वी' होता है।",
            sourcePaperLabel = "Agniveer GD Practice PYQ"
        ),
        PyqQuestionEntity(
            subject = StudySubject.GS,
            topic = "भौतिक विज्ञान",
            questionHi = "बल (Force) का SI मात्रक क्या होता है?",
            optionA = "जूल",
            optionB = "वाट",
            optionC = "न्यूटन",
            optionD = "पास्कल",
            correctOptionIndex = 2,
            explanationHi = "बल (F = m × a) का SI मात्रक न्यूटन (N) है। जूल कार्य का, वाट शक्ति का और पास्कल दाब का मात्रक है।",
            sourcePaperLabel = "Agniveer GD Practice PYQ"
        ),
        PyqQuestionEntity(
            subject = StudySubject.GS,
            topic = "रसायन विज्ञान",
            questionHi = "पीतल (Brass) किन दो धातुओं की मिश्रधातु है?",
            optionA = "ताँबा और टिन",
            optionB = "ताँबा और जस्ता",
            optionC = "लोहा और कार्बन",
            optionD = "सीसा और टिन",
            correctOptionIndex = 1,
            explanationHi = "पीतल ताँबा (Copper) और जस्ता (Zinc) से बनती है। ताँबा + टिन से कांसा (Bronze) बनता है।",
            sourcePaperLabel = "Agniveer GD Practice PYQ"
        ),
        PyqQuestionEntity(
            subject = StudySubject.GS,
            topic = "मानव शरीर",
            questionHi = "सामान्य मानव रक्त का pH मान लगभग कितना होता है?",
            optionA = "5.5",
            optionB = "6.2",
            optionC = "7.4",
            optionD = "8.8",
            correctOptionIndex = 2,
            explanationHi = "मानव रक्त हल्का क्षारीय होता है और इसका सामान्य pH मान 7.35 से 7.45 (लगभग 7.4) होता है।",
            sourcePaperLabel = "Agniveer GD Practice PYQ"
        ),
        PyqQuestionEntity(
            subject = StudySubject.MATHS,
            topic = "चाल-दूरी",
            questionHi = "72 km/h की चाल को m/s में बदलने पर मान कितना होगा?",
            optionA = "15 m/s",
            optionB = "20 m/s",
            optionC = "25 m/s",
            optionD = "18 m/s",
            correctOptionIndex = 1,
            explanationHi = "km/h को m/s में बदलने के लिए 5/18 से गुणा करते हैं: 72 × (5/18) = 4 × 5 = 20 m/s।",
            sourcePaperLabel = "Agniveer GD Practice PYQ"
        ),
        PyqQuestionEntity(
            subject = StudySubject.MATHS,
            topic = "प्रतिशत",
            questionHi = "यदि किसी वस्तु का क्रय मूल्य ₹400 है और उसे ₹460 में बेचा गया, तो लाभ प्रतिशत कितना होगा?",
            optionA = "12%",
            optionB = "15%",
            optionC = "18%",
            optionD = "20%",
            correctOptionIndex = 1,
            explanationHi = "लाभ = 460 - 400 = ₹60। लाभ % = (60 / 400) × 100 = 15%।",
            sourcePaperLabel = "Agniveer GD Practice PYQ"
        ),
        PyqQuestionEntity(
            subject = StudySubject.REASONING,
            topic = "संख्या श्रृंखला",
            questionHi = "श्रृंखला को पूरा करें: 3, 7, 15, 31, ?",
            optionA = "47",
            optionB = "59",
            optionC = "63",
            optionD = "65",
            correctOptionIndex = 2,
            explanationHi = "प्रत्येक पद में (× 2 + 1) का नियम है: 3×2+1=7, 7×2+1=15, 15×2+1=31, अतः 31×2+1 = 63।",
            sourcePaperLabel = "Agniveer GD Practice PYQ"
        ),
        PyqQuestionEntity(
            subject = StudySubject.REASONING,
            topic = "कोडिंग-डिकोडिंग",
            questionHi = "यदि ARMY को 1-18-13-25 लिखा जाता है, तो GD को क्या लिखा जाएगा?",
            optionA = "7-4",
            optionB = "6-4",
            optionC = "7-5",
            optionD = "8-4",
            correctOptionIndex = 0,
            explanationHi = "अंग्रेजी वर्णमाला में G का स्थान 7 और D का स्थान 4 है, अतः GD = 7-4।",
            sourcePaperLabel = "Agniveer GD Practice PYQ"
        )
    )
}
