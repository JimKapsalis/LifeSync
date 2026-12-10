# Changelog

All notable changes to **LifeSync** are documented here. Release tags always follow `vX.Y` matching the app version and APK filename (`LifeSync-vX.Y.apk`).

## [v1.2] — 2026-12-10

- **Unified LifeSync identity**: App label, package (`com.lifesync.app`), source tree, release tags (`v1.2`), and APK name (`LifeSync-v1.2.apk`) now all match cleanly.
- **Dramatically smaller APK**: Enabled R8 code minification, resource shrinking, ARM-only release ABIs (`arm64-v8a`, `armeabi-v7a`), and WebP image compression to cut the APK size by over 75%.
- **Optional local reminders & MIT License**: Added opt-in daily habit/savings nudges and fasting goal alerts in Settings (requesting `POST_NOTIFICATIONS` only when you turn them on, still 100% offline with zero internet permission) plus an open-source MIT `LICENSE`.

---

## [v1.1] — 2026-12-10

- **90-Day Consistency Heatmap**: Added an interactive 13-week × 7-day GitHub-style activity grid to the Today Hub and Calendar screens with tap-to-inspect daily breakdowns.
- **Dynamic Time-of-Day Greeting Banner**: Restored the botanical hero banner at the top of Today Hub, adapting its greeting and sky atmosphere to morning, afternoon, evening, and night alongside the bento grid.

---

## [v1.0.1] — 2026-12-09

- **Asymmetric Bento Dashboard**: Refreshed Today, Daily Savings, and Fasting cards with leaf-corner bento tiles, dark squircle icon badges, and pill status tags while keeping the Warm Terracotta & Deep Forest palette.
- **Dotted Progress Rings & Segmented Bars**: Added 24/32-dot circular progress gauges and a multi-pill segmented capsule progress bar.

---

## [v1.0] — 2026-12-07

- **Initial Release**: Offline-first daily companion with Today Hub, Calendar, Daily Savings + Home Screen Widget, Intermittent Fasting & Weight Tracker, Color-Tinted Notes, and Floating Liquid-Glass Navigation Bar.
