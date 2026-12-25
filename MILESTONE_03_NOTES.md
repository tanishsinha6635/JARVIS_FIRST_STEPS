# Milestone 3 — Refined Dashboard + Core Module Foundations

## Appearance
A measured visual refresh: compact header, restrained cyan accents, more varied card hierarchy,
a smaller assistant mark, quick-access module tiles, and a six-destination bottom navigation.
The dark JARVIS navy/cyan identity is retained.

## Added foundations
- Home dashboard with quick access.
- Assistant page with existing offline command router and TTS response path.
- Timetable: add/remove plain-text entries, saved locally.
- Tasks: add/remove plain-text entries, saved locally.
- Gym: add/remove simple workout log entries, saved locally.
- Settings: adaptive proactivity enabled switch, maximum level (default HIGH),
  mood handling (default ASK_WHEN_UNCERTAIN), saved through the existing preferences store.
- Preferences survive app restarts using SharedPreferences.

## Still not implemented
- Timetable calendar, weekdays/date recurrence, alarms, automatic Focus Mode.
- Task due-date notifications, completion workflow and recurring tasks.
- Gym structured exercise/set/rep/weight records, history charts and analytics.
- Adaptive decision engine that actually changes suggestions based on time/activity.
- Mood sensing/interpretation, wake-word detection, live AI conversation.
- Advanced phone control, screen reading/OCR, floating assistant panel.

## Data note
This milestone stores simple text entries in SharedPreferences. It is suitable as a prototype,
not as the final scalable database architecture. A Room database and structured models should
replace it as the modules mature.

## Build
Version 0.3.0, versionCode 3. Open the project in Android Studio, sync, then Build > Make Project
or Build > Generate App Bundles or APKs > Build APK(s). This source has not been compiled here;
verify on the Windows development PC before installing.
