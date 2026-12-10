<div align="center">

<img src="app/src/main/res/drawable/app_icon_pulseday_1796575952686.jpg" alt="PulseDay App Icon" width="96" />

# PulseDay

**Your calm, all-in-one daily rhythm companion for Android.**  
Track daily savings, intermittent fasting, weight, hydration, habits, calendar events, and personal notes in a fluid Jetpack Compose & Material 3 experience.

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Material 3](https://img.shields.io/badge/UI-Material%203-0F766E?style=flat-square&logo=materialdesign&logoColor=white)
![Room](https://img.shields.io/badge/Storage-Room%20SQLite-C26D4A?style=flat-square)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24-4B5563?style=flat-square)
![Target SDK](https://img.shields.io/badge/Target%20SDK-36-4B5563?style=flat-square)

<br />

[![Download APK](https://img.shields.io/badge/⬇_Download_APK-PulseDay_v1.1-1B5E4A?style=for-the-badge&logo=android&logoColor=white)](releases/PulseDay-v1.1.apk)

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

- **Today Hub (Dynamic Greeting + Asymmetric Bento Grid)** — Starts with a botanical hero banner that adapts its greeting (*Good morning*, *Good afternoon*, *Good evening*, *Peaceful night*) and atmosphere to the time of day, paired with a dotted-ring bento summary card, 2-column & 4-column asymmetric leaf-corner bento tiles, hydration controls, daily habits with streaks, upcoming agenda preview, and pinned notes.
- **90-Day Consistency Heatmap (GitHub-Style)** — A 13-week × 7-day interactive contribution matrix on both the **Today Hub** and **Calendar** screens that lights up across 5 intensity levels as you log savings, complete habits, fast, and check off events. Tap any square to inspect that day's breakdown or jump the calendar straight to that date.
- **Calendar** — Interactive monthly calendar with event and savings indicators, 90-day consistency heatmap, smooth month navigation, one-tap jump to *Today*, and full event creation, editing, and deletion with category tags.
- **Daily Savings** — Dotted circular daily goal ring, one-tap savings presets (e.g., *+$5 Skipped coffee*, *+$12 Packed lunch*), rolling 7-day bar chart, all-time total, savings streak counter, and entry log.
- **Daily Savings Home Screen Widget** — Interactive Android AppWidget right on your home screen showing today's saved amount, goal progress bar, all-time total, streak badge, one-tap `+$5` / `+$10` quick-save buttons, and direct tap-to-open navigation into Daily Savings (plus a one-tap **Add Widget** button inside the app).
- **Wellness (Fasting & Weight)**
  - **Intermittent Fasting**: Protocol presets (`14:10`, `16:8`, `18:6`, `20:4`, `OMAD`), live 32-dot circular countdown ring with breathing glow, real-time metabolic stage insights, and completed fast history.
  - **Weight Tracker**: Target goal comparison, `kg` / `lb` unit toggle, custom Canvas trend chart, and weigh-in history.
- **Notes** — Color-tinted personal notes with instant search, category filters (`All`, `Personal`, `Ideas`, `Health`, `Finance`), and pin-to-top integration with the Today Hub.

---

## Design & Motion Craft

- **Floating Liquid-Glass Navigation Bar (`FloatingLiquidNavBar`)** — A translucent floating capsule dock featuring a dual-spring elastic droplet indicator that stretches as it glides between tabs, complete with specular glass highlights, bouncy icon springs, and tactile haptic feedback.
- **Warm Editorial Aesthetic** — Styled in a *Warm Terracotta & Deep Forest Atelier* Material 3 palette paired with **Fraunces** display serif headings, **Plus Jakarta Sans** UI typography, and **JetBrains Mono** tabular numerals for crisp timers and financial counters.
- **Silky-Smooth Performance** — Built with `@Immutable` UI state models, off-main-thread `Dispatchers.Default` aggregation, staggered entrance animations, and an isolated 1-Hz fasting timer stream that only ticks and recomposes while a fast is active.
- **Adaptive & Edge-to-Edge** — Full `enableEdgeToEdge()` inset support across phones, foldables, and tablets, automatically transitioning from the floating liquid dock on compact screens to a `NavigationRail` on expanded screens.

---

## Tech Stack & Architecture

PulseDay follows an offline-first **MVVM + Repository** architecture powered by reactive Kotlin `Flow` streams and local **Room** persistence—keeping your personal data fast, private, and available without requiring an account.

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin |
| **UI Toolkit** | Jetpack Compose + Material 3 |
| **State & Concurrency** | `ViewModel`, `StateFlow`, Kotlin Coroutines & Flow |
| **Persistence** | Room SQLite (`PulseDayDatabase`, `PulseDayDao`, KSP) |
| **Custom Graphics** | Compose `Canvas` (savings ring, 7-day bars, fasting timer, weight chart, liquid-glass dock) |
| **Testing** | JUnit 4, Robolectric, Compose UI Test, Coroutines Test |

### Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # Edge-to-edge host, adaptive dock/rail navigation
├── data/
│   ├── Entities.kt                  # Room entities (notes, events, savings, fasts, weights, habits, profile)
│   ├── PulseDayDao.kt               # Reactive Flow queries & CRUD operations
│   ├── PulseDayDatabase.kt          # Room database singleton
│   └── PulseDayRepository.kt        # Single source of truth repository layer
├── ui/
│   ├── PulseDayViewModel.kt         # @Immutable state aggregation & isolated 1-Hz fasting ticker
│   ├── components/
│   │   ├── FloatingLiquidNavBar.kt  # Dual-spring floating liquid-glass bottom dock
│   │   ├── MotionComponents.kt      # Bouncy press modifiers, staggered entrances & rolling metrics
│   │   └── SharedComponents.kt      # Reusable cards, rings, and visual primitives
│   ├── screens/
│   │   ├── TodayScreen.kt           # Daily dashboard, hydration & habits
│   │   ├── CalendarScreen.kt        # Month grid & daily schedule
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
   cd PulseDay
   ```
2. **Open in Android Studio** and let Gradle sync automatically.
3. **Run the app** on an Android device or emulator, or build via CLI:
   ```bash
   ./gradlew :app:assembleDebug
   ```

### Run Unit & Robolectric Tests

```bash
./gradlew :app:testDebugUnitTest
```

---

## Changelog

See [CHANGELOG.md](CHANGELOG.md) for full release notes.

### v1.1 (Latest)
- **90-Day Consistency Heatmap**: Added an interactive 13-week × 7-day GitHub-style contribution grid to the **Today Hub** and **Calendar** screens with 5 intensity levels and tap-to-inspect daily breakdowns.
- **Dynamic Time-of-Day Greeting Banner + Bento UI Fusion**: Combined the time-aware botanical greeting card (*"Good morning"*, *"Good afternoon"*, *"Good evening"*, *"Peaceful night"*) at the top of Today Hub with the asymmetric bento dashboard grid below it.

### v1.0.1
- **Asymmetric Bento UI & Dotted Progress Gauges**: Added leaf-corner bento tiles, dark squircle icon badges, 24/32-dot circular progress rings, and multi-pill segmented capsule bars across Today, Savings, and Fasting screens.

### v1.0
- **Initial Release**: Today Hub, Interactive Calendar, Daily Savings + Home Screen Widget, Intermittent Fasting & Weight Tracker, Color-Tinted Notes, and Floating Liquid-Glass Navigation Bar.

---

<div align="center">
  <sub>Built with Jetpack Compose &amp; Material 3</sub>
</div>
