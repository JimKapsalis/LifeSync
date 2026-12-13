<div align="center">

<img src="docs/lifesync_icon.png" alt="LifeSync App Icon" width="96" />

# LifeSync

**Your calm, offline-first daily rhythm companion for Android.**  
Track daily savings, intermittent fasting, weight, hydration, habits, calendar events, and personal notes in a fluid Jetpack Compose & Material 3 experience—with zero internet permissions and zero tracking.

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Material 3](https://img.shields.io/badge/UI-Material%203-0F766E?style=flat-square&logo=materialdesign&logoColor=white)
![Room](https://img.shields.io/badge/Storage-Room%20SQLite-C26D4A?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-1B5E4A?style=flat-square)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24-4B5563?style=flat-square)
![Target SDK](https://img.shields.io/badge/Target%20SDK-36-4B5563?style=flat-square)

<br />

[![Download APK](https://img.shields.io/badge/⬇_Download_APK-LifeSync_v1.3-1B5E4A?style=for-the-badge&logo=android&logoColor=white)](releases/LifeSync-v1.3.apk)

</div>

---

## Screenshots

<div align="center">
  <table>
    <tr>
      <td align="center" width="33%">
        <img src="public/assets/aistudio/screenshot_1_c1cd2ee2.png" alt="Today Hub" width="240" /><br />
        <strong>Today Hub</strong><br />
        <sub>Botanical hero, live snapshots, hydration &amp; habits</sub>
      </td>
      <td align="center" width="33%">
        <img src="public/assets/aistudio/screenshot_2_204ec283.png" alt="Calendar" width="240" /><br />
        <strong>Calendar</strong><br />
        <sub>Monthly grid, day selector &amp; daily agenda</sub>
      </td>
      <td align="center" width="33%">
        <img src="public/assets/aistudio/screenshot_3_af2b4e10.png" alt="Daily Savings" width="240" /><br />
        <strong>Daily Savings</strong><br />
        <sub>Goal ring, quick-add wins, 7-day chart &amp; streak</sub>
      </td>
    </tr>
  </table>
  <table>
    <tr>
      <td align="center" width="50%">
        <img src="public/assets/aistudio/screenshot_4_f101775e.png" alt="Wellness - Fasting & Weight" width="240" /><br />
        <strong>Wellness (Fasting &amp; Weight)</strong><br />
        <sub>Live fasting timer, metabolic stages &amp; weight trends</sub>
      </td>
      <td align="center" width="50%">
        <img src="public/assets/aistudio/screenshot_5_801d0b50.png" alt="Notes" width="240" /><br />
        <strong>Notes</strong><br />
        <sub>Live search, category filters &amp; pinned cards</sub>
      </td>
    </tr>
  </table>
</div>

---

## Features

- **Today Hub (Dynamic Greeting + Progress Review)** — Starts with a botanical hero banner that adapts its greeting (*Good morning*, *Good afternoon*, *Good evening*, *Peaceful night*) and atmosphere to the time of day, paired with clean 2-column snapshot cards for fasting, daily savings, hydration, and weight, daily habits with streaks, a **Weekly & Monthly Progress Review** card, upcoming agenda preview, and pinned notes.
- **Weekly & Monthly Review** — Toggle between **Week (7 days)** and **30 Days** right on the Today Hub to see your total saved, habits completed, fasting hours, active days, best streak, and weight delta at a glance.
- **Customizable Savings Goals & Pots** — Create named savings targets (*Emergency Fund*, *Summer Trip*, *New Phone*, etc.) with progress bars, remaining targets, one-tap `+$10` / `+$25` deposits, and optional pot assignment when logging custom savings.
- **90-Day Consistency Heatmap (GitHub-Style)** — A 13-week × 7-day interactive contribution matrix on both the **Today Hub** and **Calendar** screens that lights up across 5 intensity levels as you log savings, complete habits, fast, and check off events. Tap any square to inspect that day's breakdown or jump the calendar straight to that date.
- **Optional Local Reminders** — Opt-in daily habit & savings check-in nudges (with customizable time) and fasting goal alerts inside **Settings**. Notifications run 100% on-device with no internet permission, and `POST_NOTIFICATIONS` is requested only when you enable reminders.
- **Calendar** — Interactive monthly calendar with event and savings indicators, 90-day consistency heatmap, smooth month navigation, one-tap jump to *Today*, and full event creation, editing, and deletion with category tags.
- **Daily Savings & Home Screen Widget** — Smooth circular daily goal ring, one-tap savings presets, named savings pots, rolling 7-day bar chart, all-time total, streak counter, and an interactive Android home screen widget with `+$5` / `+$10` quick-save buttons.
- **Wellness (Fasting & Weight)**
  - **Intermittent Fasting**: Protocol presets (`14:10`, `16:8`, `18:6`, `20:4`, `OMAD`), live circular arc countdown ring with breathing aura while active, real-time metabolic stage insights, and completed fast history.
  - **Weight Tracker**: Target goal comparison, `kg` / `lb` unit toggle, custom Canvas trend chart, and weigh-in history.
- **Notes** — Color-tinted personal notes with instant search, category filters (`All`, `Personal`, `Ideas`, `Health`, `Finance`), and pin-to-top integration with the Today Hub.

---

## Privacy & Permissions

LifeSync is built to be **100% offline**—no accounts, no analytics, and **no `INTERNET` permission**.

- `POST_NOTIFICATIONS` *(optional, Android 13+)*: Requested **only** if you turn on local daily or fasting reminders in Settings. You can use the entire app without ever granting it.

---

## Tech Stack & Architecture

LifeSync follows an offline-first **MVVM + Repository** architecture powered by reactive Kotlin `Flow` streams and local **Room** persistence (`com.lifesync.app`).

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin |
| **UI Toolkit** | Jetpack Compose + Material 3 |
| **State & Concurrency** | `ViewModel`, `StateFlow`, Kotlin Coroutines & Flow |
| **Persistence** | Room SQLite (`lifesync_local.db`, KSP) |
| **Reminders** | Local `AlarmManager` + `NotificationCompat` (`ReminderReceiver`) |
| **Custom Graphics** | Compose `Canvas` (dotted rings, 90-day heatmap, 7-day bars, weight chart, liquid-glass dock) |
| **Release Optimization** | R8 minification, resource shrinking, WebP assets, ARM-only release ABIs (`arm64-v8a`, `armeabi-v7a`) |
| **Testing** | JUnit 4, Robolectric, Compose UI Test, Coroutines Test |

### Project Structure

```text
app/src/main/java/com/lifesync/app/
├── MainActivity.kt                  # Edge-to-edge host, adaptive dock/rail navigation
├── data/
│   ├── Entities.kt                  # Room entities (notes, events, savings, fasts, weights, habits, settings)
│   ├── PulseDayDao.kt               # Reactive Flow queries & CRUD operations
│   ├── PulseDayDatabase.kt          # Room database singleton with migrations
│   └── PulseDayRepository.kt        # Single source of truth repository layer
├── notifications/
│   └── ReminderReceiver.kt          # Opt-in local daily check-in & fasting goal reminders
├── ui/
│   ├── PulseDayViewModel.kt         # @Immutable state aggregation & isolated 1-Hz fasting ticker
│   ├── components/
│   │   ├── FloatingLiquidNavBar.kt  # Dual-spring floating liquid-glass bottom dock
│   │   ├── MotionComponents.kt      # Bouncy press modifiers, staggered entrances & rolling metrics
│   │   └── SharedComponents.kt      # Bento cards, dotted rings, 90-day heatmap & Settings dialog
│   ├── screens/
│   │   ├── TodayScreen.kt           # Dynamic greeting hero, bento snapshots, hydration & habits
│   │   ├── CalendarScreen.kt        # Month grid, 90-day heatmap & daily schedule
│   │   ├── SavingsScreen.kt         # Savings ring, quick-add chips, 7-day chart & pin-widget action
│   │   ├── WellnessScreen.kt        # Intermittent fasting timer & weight trend tracker
│   │   └── NotesScreen.kt           # Searchable, filterable color-tinted notes
│   └── theme/                       # Material 3 colors, typography (Fraunces / Jakarta / JetBrains Mono)
├── util/
│   └── DateUtils.kt                 # Local date & duration formatting helpers
└── widget/
    └── SavingsWidgetProvider.kt     # Interactive Daily Savings Android home screen widget
```

---

## Getting Started

### Prerequisites

- **Android Studio** (Meerkat or newer recommended)
- **JDK 11+**
- **Android SDK 36** (`minSdk 24`, `targetSdk 36`)

### Build & Run

1. **Clone the repository**
   ```bash
   git clone <your-repository-url>
   cd LifeSync
   ```
2. **Open in Android Studio** and let Gradle sync automatically.
3. **Build via CLI**:
   ```bash
   ./gradlew :app:assembleDebug     # Debug build
   ./gradlew :app:assembleRelease   # Minified, resource-shrunk ARM release build
   ```

### Run Unit & Robolectric Tests

```bash
./gradlew :app:testDebugUnitTest
```

---

## Changelog

See [CHANGELOG.md](CHANGELOG.md) for full release notes. All GitHub release tags follow the `vX.Y` convention (`v1.0`, `v1.1`, `v1.2`, `v1.3`).

### v1.3 (Latest)
- Added a **Weekly & Monthly Progress Review** card on Today Hub with 7-day / 30-day totals for savings, habits, fasting, active days, streaks, and weight delta.
- Added customizable **Savings Goals & Pots** with progress bars, quick `+$10`/`+$25` deposits, and optional pot assignment when logging custom savings.
- Restored the clean editorial card UI, fixed same-day greeting refreshes on resume, and hardened battery efficiency.

### v1.2
- Unified the app label, package (`com.lifesync.app`), source tree, tag format (`v1.2`), and APK name (`LifeSync-v1.2.apk`).
- Cut APK size dramatically via R8 minification, resource shrinking, ARM-only release ABIs, and WebP assets.
- Added opt-in local reminders for daily habits/savings and fasting goals (with clear in-app permission explanation) and an MIT `LICENSE`.

### v1.1
- Added the 90-day GitHub-style consistency heatmap to Today Hub and Calendar with tap-to-inspect breakdowns.
- Restored the dynamic time-of-day botanical greeting banner above the asymmetric bento dashboard.

### v1.0.1
- Refreshed Today, Daily Savings, and Fasting cards with asymmetric bento tiles, dotted progress rings, and segmented capsule bars.

### v1.0
- Initial offline release with Today Hub, Calendar, Daily Savings + Home Screen Widget, Fasting & Weight Tracker, Color-Tinted Notes, and Floating Liquid-Glass Navigation Bar.

---

## License

LifeSync is open-source software licensed under the [MIT License](LICENSE).

<div align="center">
  <sub>Built with Jetpack Compose &amp; Material 3</sub>
</div>
