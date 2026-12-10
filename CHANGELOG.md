# Changelog

All notable changes to **PulseDay** are documented in this file.

## [1.1] — 2026-12-10

### Added
- **90-Day Consistency Heatmap (GitHub-Style)**: Added a 13-week × 7-day interactive contribution grid to both the **Today Hub** and **Calendar** screens that lights up in 5 intensity levels based on daily savings, completed habits, fasting sessions, hydration goals, and scheduled events.
- **Interactive Day Inspector & Calendar Jump**: Tap any square in the 90-day heatmap to inspect that day's exact breakdown (amount saved, habits checked off, fasting status) or jump the Calendar directly to that date.
- **Dynamic Time-of-Day Botanical Greeting Banner**: Restored the signature hero greeting card at the top of the Today Hub—automatically adapting its greeting (*"Good morning"*, *"Good afternoon"*, *"Good evening"*, *"Peaceful night"*), sky icon, and atmospheric gradient overlay to the current time of day while blending into the asymmetric bento shape.

---

## [1.0.1] — 2026-12-09

### Added
- **Asymmetric Bento Dashboard UI**: Redesigned the Today Hub, Daily Savings, and Fasting views with a modern asymmetric leaf-corner bento grid, dark squircle icon badges, and pill status tags while preserving PulseDay's *Warm Terracotta & Deep Forest* color palette.
- **Dotted Circular Progress Rings (`DottedProgressRing`)**: Added 24-dot and 32-dot circular progress gauges enclosed in rounded containers for Daily Savings and Intermittent Fasting.
- **Multi-Pill Segmented Capsule Progress Bar (`SegmentedCapsuleProgressBar`)**: Visualizes daily progress across savings, fasting, hydration, and habits in a single multi-segment capsule bar.

---

## [1.0] — 2026-12-07

### Added
- **Initial Release of PulseDay**:
  - **Today Hub** with botanical hero banner, live fasting & daily savings cards, hydration counter, weight snapshot, and daily habits with streaks.
  - **Interactive Calendar** with monthly grid, event & savings dots, and full event CRUD.
  - **Daily Savings Tracker** with daily goal ring, quick-save presets, 7-day bar chart, and streak tracking.
  - **Daily Savings Home Screen Widget** (`SavingsWidgetProvider`) with live Room sync, one-tap `+$5` / `+$10` quick-save buttons, and in-app **Add Widget** pinning.
  - **Wellness Hub** featuring an **Intermittent Fasting** live timer (`14:10`, `16:8`, `18:6`, `20:4`, `OMAD`) with metabolic phases and a **Weight Tracker** with `kg`/`lb` support and trend chart.
  - **Color-Tinted Notes** with live search, category tags, and pin-to-top.
  - **Floating Liquid-Glass Navigation Bar** (`FloatingLiquidNavBar`) with dual-spring elastic droplet motion and haptic feedback.
