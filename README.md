# SwarVel (स्वरवेळ)

**SwarVel** is a multilingual (**Marathi**, **Hindi**, and **English**) Android app built with Kotlin and Jetpack Compose for exact-time voice reminders, Hindu Panchang, daily Money Given ledger ("Khata"), live news audio, and offline-first local & Google Sheets backup.

---

## Key Features

- **Exact-Time Voice Reminders**: Schedules alarms with `AlarmManager` and speaks reminders aloud using Android Text-to-Speech (TTS) in Marathi, Hindi, or English (with male/female voice selection and voice test screen).
- **Speak-to-Add & Routine Templates**: Parses spoken tasks and times across Marathi, Hindi, and English (relative minutes/hours and explicit clock times), plus one-tap daily routine templates and daily repeat support.
- **Hindu Panchang & Daily Rashi Bhavishya**: Displays daily tithi, festivals, special-day reminder shortcuts, morning Panchang voice alert, daily Rashi forecast, and morning Suvichar card.
- **Money Given Ledger (Khata)**: Track lent money per person with principal vs. remaining balance, partial repayments, due-date extensions, due-tomorrow heads-up alarms, SMS/share reminders, and PDF statement export (individual and full ledger).
- **Live News & Dinvishesh (On This Day)**: Fetches topic-based news and historical "On This Day" entries with caching, in-app reader, and spoken headline/article playback.
- **Home Screen Widget**: Quick glance at upcoming reminders with direct actions to add or voice-capture tasks.
- **Optional Google Sheets Sync & Local Backup**:
  - Back up and sync tasks with your own Google Apps Script Web App URL and optional sync token via `WorkManager`.
  - Export and import 100% offline JSON backups anytime via Android's Storage Access Framework (SAF).
- **Adaptive Design & Accessibility**: Material 3 UI with Light/Dark/System themes, customizable SwarVel color palettes, home dashboard preferences, and full trilingual support (`mr`, `hi`, `en`).

---

## Tech Stack

- **Language & UI**: Kotlin, Jetpack Compose, Material Design 3
- **Architecture**: MVVM (`ViewModel`, `StateFlow`, Kotlin Coroutines & Flow)
- **Local Storage**: Room Database (with migrations), Jetpack DataStore Preferences
- **Background & Alarms**: `AlarmManager`, `WorkManager`, `BroadcastReceiver` (`BootReceiver`, `ReminderReceiver`, `PanchangReminderReceiver`)
- **Networking & Serialization**: Retrofit, OkHttp, Moshi (with KSP codegen)
- **Animations & Media**: Lottie Compose, Android `TextToSpeech` & `SpeechRecognizer`
- **Testing**: JUnit, Robolectric, Coroutines Test, Compose UI Test

---

## Download the Latest APK

The newest debug APK is published automatically through GitHub Releases after each successful build on the `main` branch.

- **[Download SwarVel Reminder Latest APK](https://github.com/Awasthip9003/Swarvel_Reminder/releases/tag/latest)**
- [Open the Latest APK Release Page](https://github.com/Awasthip9003/Swarvel_Reminder/releases/latest)
- [View GitHub Actions Build History](https://github.com/Awasthip9003/Swarvel_Reminder/actions)

## Project Details

| Property | Value |
| --- | --- |
| App Name | `SwarVel` |
| Application ID | `com.aistudio.smaran.vkrptm` |
| Min SDK | `24` (Android 7.0) |
| Target / Compile SDK | `36` |
| Version | `1.1` (`versionCode = 2`) |

---

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt            # Entry point, navigation & permission flows
├── SmaranApp.kt               # Application setup & WorkManager initialization
├── alarm/                     # Alarm scheduling, TTS speaking, voice task parser
├── data/                      # Room DB, DAOs, entities, DataStore prefs, backup & PDF export
├── network/                   # Retrofit/Moshi client for optional Google Sheets sync
├── news/                      # News RSS parser & Dinvishesh repository with disk cache
├── panchang/                  # Hindu Panchang & Rashi Bhavishya engines
├── ui/                        # Jetpack Compose screens, dialogs, components & trilingual strings
│   └── theme/                 # Material 3 color schemes, typography & 3D surface styles
├── widget/                    # Home screen AppWidget provider
└── worker/                    # Periodic & immediate WorkManager sync workers
```

---

## Getting Started

1. Clone the repository and open it in **Android Studio**.
2. Wait for Gradle sync to finish (Java 11+ required).
3. Run unit tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
4. Build the debug APK:
   ```bash
   ./gradlew :app:assembleDebug
   ```

### Optional: Google Sheets Backup Setup

1. Open the app's **Google Sheets Sync** dialog from the navigation drawer.
2. Copy the built-in `Code.gs` Apps Script template into your Google Sheet (**Extensions → Apps Script**).
3. Optionally set a secret `SYNC_TOKEN` in the script and deploy as a **Web App**.
4. Paste the Web App URL (and matching sync token) into SwarVel and tap **Save & Sync**.

---

## Privacy Policy

SwarVel's Privacy Policy is available here:  
<https://sites.google.com/view/swarvel-privacy-policy/home>

It is also accessible inside the app from the **Navigation Drawer** and **Contact** screen.

---

## Developer Contact

- **Developer**: Awasthi Pradip
- **Email**: [awasthip9003@gmail.com](mailto:awasthip9003@gmail.com)
- **GitHub**: [github.com/Awasthip9003](https://github.com/Awasthip9003)
- **Instagram**: [@Awasthip1567](https://www.instagram.com/Awasthip1567)
