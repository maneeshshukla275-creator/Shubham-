# MANEESH ARMY GD – MISSION 2027 (Native Android App)

यह प्रोजेक्ट पहले से एक **100% Native Android App** (Kotlin + Jetpack Compose + Material 3 + Room SQLite) है — यह React Web App नहीं है।

## APK बनाने के तरीके (How to Build APK)

### 1. Android Studio (PC/Laptop) से
1. पूरा प्रोजेक्ट ZIP में डाउनलोड करें या GitHub से Clone करें।
2. **Android Studio** में प्रोजेक्ट खोलें (`Open`).
3. Gradle Sync पूरा होने के बाद ऊपर मेनू से **Build → Build Bundle(s) / APK(s) → Build APK(s)** चुनें।
4. तैयार APK फ़ाइल यहाँ मिलेगी:
   `app/build/outputs/apk/debug/app-debug.apk`

### 2. Command Line से
```bash
chmod +x gradlew
./gradlew assembleDebug
```
(यदि `debug.keystore` मौजूद न हो, तो `base64 -d debug.keystore.base64 > debug.keystore` चलाएँ।)

### 3. बिना PC के (GitHub Actions से सीधे फ़ोन पर APK पाएँ)
1. प्रोजेक्ट को GitHub पर Push करें।
2. GitHub रिपॉज़िटरी में **Actions → Build Android APK → Run workflow** चलाएँ (या किसी भी `push` पर यह अपने-आप चलेगा)।
3. बिल्ड पूरा होने पर **Artifacts → Army-GD-Mission-2027-APK** से `.apk` सीधे अपने फ़ोन में डाउनलोड करें।
