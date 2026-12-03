# MANEESH ARMY GD – MISSION 2027 (Native Android App)

यह प्रोजेक्ट एक **100% Native Android App** (Kotlin + Jetpack Compose + Material 3 + Room SQLite) है।

## शामिल Gradle Wrapper और CI/CD फ़ाइलें
- `gradlew` (Linux/macOS executable Gradle Wrapper script)
- `gradlew.bat` (Windows Gradle Wrapper script)
- `gradle/wrapper/gradle-wrapper.jar`
- `gradle/wrapper/gradle-wrapper.properties` (Gradle `9.3.1`, AGP `9.1.1` के साथ compatible)
- `.github/workflows/build-apk.yml` (GitHub Actions APK Build Workflow)

## APK बनाने के तरीके (How to Build APK)

### 1. GitHub Actions से (बिना PC के सीधे फ़ोन पर APK पाएँ)
1. पूरा प्रोजेक्ट GitHub रिपॉज़िटरी में Push करें (`gradlew`, `gradlew.bat`, `gradle/wrapper/` और `.github/workflows/build-apk.yml` सहित)।
2. GitHub रिपॉज़िटरी के **Actions** टैब में जाएँ → **Build Android APK** → **Run workflow** (या किसी भी `main`/`master` push पर यह अपने-आप चलेगा)।
3. बिल्ड पूरा होने पर नीचे **Artifacts → Army-GD-Mission-2027-APK** से `app-debug.apk` डाउनलोड करें।

### 2. Android Studio (PC/Laptop) से
1. प्रोजेक्ट ZIP डाउनलोड करें या GitHub से Clone करें।
2. **Android Studio** में प्रोजेक्ट खोलें (`Open`)।
3. Gradle Sync के बाद **Build → Build Bundle(s) / APK(s) → Build APK(s)** चुनें।
4. तैयार APK फ़ाइल यहाँ मिलेगी:
   `app/build/outputs/apk/debug/app-debug.apk`

### 3. Command Line से
```bash
chmod +x gradlew
./gradlew assembleDebug
```
(यदि `debug.keystore` मौजूद न हो, तो `tr -d '\r\n ' < debug.keystore.base64 | base64 -d > debug.keystore` चलाएँ।)
