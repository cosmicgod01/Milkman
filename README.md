# DoodhKhata Android App (WebView + Native Home Screen Widget)

Complete Android Studio (Kotlin) project wrapping your offline **DoodhKhata** web app with a live, interactive **Android Home Screen Widget**.

## Features Included
- **Full Offline WebView Host (`MainActivity.kt`)**: Loads `app/src/main/assets/doodh_khata.html` with `localStorage`, microphone permission for voice commands, and native WhatsApp intent routing (`wa.me`).
- **Live Two-Way Bridge (`DairyBridge.kt`)**: Every delivery, payment, expense, or voice update automatically pushes live numbers (Today's Milk, Attendance, Cash In Today, Total Udhaar) to Android `SharedPreferences` and refreshes the home screen widget immediately.
- **Interactive Native Home Screen Widget (`DairyWidgetProvider.kt`)**:
  - Tap **🎤 Voice Absent / Present** directly from your home screen to launch straight into voice listening mode.
  - Tap **All ✓** directly on the home screen to mark all active customers Present and queue sync into the ledger.
  - Tap **Today Milk**, **Cash In**, or **Udhaar** tiles to jump straight to the Daily, Finance, or People/Khata tab.
  - Tap **↻** to refresh the widget immediately.

## How to Build & Install on Your Android Phone
1. Unzip `DoodhKhataAndroid.zip` and open the `DoodhKhataAndroid` folder in **Android Studio** (Iguana / Jellyfish / Koala or newer).
2. Let Gradle sync (requires JDK 17, bundled with Android Studio).
3. Connect your Android phone via USB (with USB Debugging enabled) and click **Run (▶)**, or go to **Build → Build Bundle(s) / APK(s) → Build APK(s)** to copy the `.apk` file to your phone.
4. After installing, long-press your Android home screen → **Widgets** → drag **DoodhKhata Live Dashboard** onto your screen!
