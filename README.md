# 🗺️ Calorie Mapper — Android App

Colorful, playful Jetpack Compose calorie tracker. Meal logging, macro tracking, daily goals with animated progress bars, and persistent DataStore storage.

## Tech Stack

| Layer | Library |
|-------|---------|
| UI | Jetpack Compose + Material 3 |
| Navigation | Navigation Compose |
| State | ViewModel + StateFlow |
| Persistence | DataStore Preferences + Gson |
| Language | Kotlin 2.0 |
| Build | Gradle 8.9 + AGP 8.5 |
| Min SDK | 26 (Android 8.0) |

---

## Option A — Build in Android Studio (recommended)

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17 (bundled with Android Studio)

### Steps

1. **Open project**
   ```
   File → Open → select the CalorieMapper folder
   ```

2. **Let Gradle sync** (first sync downloads ~500 MB of dependencies)

3. **Generate a keystore** (first time only)
   ```bash
   chmod +x generate_keystore.sh
   ./generate_keystore.sh
   ```
   Edit the passwords in the script before running.

4. **Build the AAB**
   ```
   Build → Generate Signed Bundle / APK
   → Android App Bundle → Next
   → Select keystore.jks, enter passwords
   → Release → Finish
   ```
   Output: `app/release/app-release.aab`

5. **Run on device / emulator**
   - Connect device with USB debugging ON, or start an AVD
   - Press the ▶ Run button

---

## Option B — GitHub Actions (cloud build)

Every push to `main` triggers a build. The signed AAB is available as a downloadable artifact.

### One-time setup

1. **Push this project to a GitHub repo**

2. **Generate keystore** (if you haven't already)
   ```bash
   chmod +x generate_keystore.sh
   ./generate_keystore.sh
   ```

3. **Encode the keystore**
   ```bash
   # macOS
   base64 -i keystore.jks | pbcopy

   # Linux
   base64 -w0 keystore.jks
   ```

4. **Add GitHub repository secrets**
   Go to `Settings → Secrets and variables → Actions → New repository secret`

   | Secret name | Value |
   |-------------|-------|
   | `KEYSTORE_BASE64` | base64-encoded keystore string |
   | `KEYSTORE_PASSWORD` | your store password |
   | `KEY_ALIAS` | `calorie-mapper` (or whatever you set) |
   | `KEY_PASSWORD` | your key password |

5. **Push to main** — the workflow runs automatically.

6. **Download the AAB**
   ```
   GitHub repo → Actions tab → latest workflow run → Artifacts → calorie-mapper-release-aab
   ```

---

## Project Structure

```
CalorieMapper/
├── app/src/main/
│   ├── java/com/caloriemapper/
│   │   ├── MainActivity.kt          # Entry point + navigation
│   │   ├── data/
│   │   │   ├── model/MealEntry.kt   # Data models + constants
│   │   │   └── repository/          # DataStore persistence
│   │   ├── viewmodel/               # CalorieViewModel + DailySummary
│   │   └── ui/
│   │       ├── theme/Theme.kt       # Colors, typography, shapes
│   │       ├── components/          # Reusable Composables
│   │       └── screens/             # LogScreen + GoalsScreen
│   └── res/
│       ├── drawable/ic_splash.xml
│       └── values/                  # strings, themes, colors
├── .github/workflows/build.yml      # CI/CD pipeline
├── generate_keystore.sh             # Keystore helper
└── gradle/libs.versions.toml        # Version catalog
```

---

## Uploading to Google Play

1. Create a Google Play Developer account ($25 one-time fee)
2. Create a new app in the Play Console
3. Upload your signed `.aab` under `Production → Releases`
4. Fill in store listing (screenshots, description, etc.)
5. Submit for review (~3 days for first submission)

> **Important:** Keep `keystore.jks` backed up securely. If you lose it, you cannot publish updates to the same app listing.
