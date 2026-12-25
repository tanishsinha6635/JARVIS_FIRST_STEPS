# JARVIS FIRST STEPS — Android source (Milestone 1)

Native Android application for the user's vivo Y39 / Android 16 target. This is an Android-only Kotlin + Jetpack Compose project.

## Included in this milestone
- JARVIS-inspired dark/cyan assistant dashboard.
- Master assistant ON/OFF setting persisted locally.
- Background-listening preference ON by default, separately switchable.
- Spoken response preference and Android TextToSpeech integration.
- Small offline command router for greeting/help and opening timetable/gym/focus sections (module actions are placeholders until those screens are built).
- Foreground-service and permission foundation, with a persistent notification when started.

## Important limitation — wake phrase
The background service is currently a lifecycle/notification foundation. It does NOT capture audio and does NOT detect a wake phrase yet. A real always-on wake phrase needs an on-device wake-word model, microphone audio pipeline, battery/performance testing, and Android 16/vivo-specific testing. The UI labels this honestly; the listening preference is saved but does not claim that wake-word detection is already working. No audio is uploaded.

## Build
1. On Windows, install Android Studio and JDK 17.
2. Open this folder in Android Studio and allow Gradle sync.
3. Install Android SDK Platform 36 when prompted.
4. Connect the vivo Y39 with USB debugging enabled, or use an emulator.
5. Run the `app` configuration.

The APK is not included because this environment does not have a verified Android SDK/Gradle build setup. Compile and test on Windows before installing.

## Next milestones
- Timetable + Room persistence.
- Real on-device wake-word engine and microphone pipeline.
- Speech-to-text command handling.
- Focus Mode integration and emergency override.
- Gym logging/history/charts.
- Wake/sleep alarms and silent daytime notifications.

## Adaptive proactivity preferences (new foundation)
- Provisional maximum proactivity: HIGH.
- Mood handling: ASK_WHEN_UNCERTAIN.
- Preferences are adjustable and stored locally by `AdaptiveProactivityPreferencesStore`.
- This is a settings/data foundation only; adaptive decision logic and its UI are not implemented yet. See `ADAPTIVE_PROACTIVITY_REQUIREMENTS.md`.


## Milestone 4 (v0.4.0)
See `MILESTONE_04_NOTES.md` for the exercise catalogue, equipment selection, chat attachment picker, limitations and build steps.


## Milestone 5 + Gym/Study expansion (0.5.0)
- Expanded exercise catalogue with calisthenics and bodyweight progressions.
- Search suggestions dropdown for exercise selection.
- Exercise detail card with safe beginner-oriented text guidance and a clearly-labelled illustration placeholder.
- Date-labelled workout logging and day-wise workout history.
- New Study Tracker with date, subject suggestions, topic, duration, notes and day-wise history.
- Existing assistant chat console and Android document picker retained as the Milestone 5 chat foundation.

### Important limitations
- The form visual is currently a placeholder panel, not a real exercise photograph or animated demonstration. Real per-exercise illustrations need to be added as reviewed assets.
- Exercise instructions are introductory text, not personalised coaching; use qualified supervision for unfamiliar or loaded movements.
- Study and gym records currently use local SharedPreferences string lists, not a Room database or cloud sync.
- The chat still uses the local command router. Attachments can be selected, but are not uploaded, parsed, OCR-processed or sent to an AI model. There is no connected AI backend or live speech recognition/wake-word engine yet.
- Build and test this source in Android Studio; this archive has not been compiled or device-tested in this environment.


## Milestone 6 (v0.6.0)
Structured weekly and date-specific schedule entries, optional Focus Mode markers, and inline autocomplete suggestions for Gym and Study search. See `MILESTONE_06_NOTES.md` for limitations. The app has not been compiled in this environment.

## Milestone 7 — Tasks, reminders and branding (v0.7.0)
- Replaced the simple task text list with a task manager supporting completion, deletion, optional date/time reminders, and pending/completed counts.
- Reminders use Android AlarmManager `setAndAllowWhileIdle` and a notification receiver. Android 13+ notification permission is required for notifications; the app's existing notification permission flow can be used.
- Added a permanent JARVIS logo as the launcher icon and in-app header branding.
- Task records are stored locally in SharedPreferences. Existing legacy task strings remain visible as untimed tasks.
- Reminder delivery can be delayed by Android battery/doze policies and OEM battery management. Exact-to-the-minute delivery is not guaranteed. Reboot rescheduling and recurring reminders are not included yet.
- This source package has not been compiled or device-tested; build in Android Studio before installing.

## Milestone 8 — Focus Mode
See `MILESTONE_08_NOTES.md` for implemented behavior and limitations. Focus app blocking requires the user to enable JARVIS's Accessibility service in Android Settings. This is best-effort app-switch blocking, not device-owner kiosk enforcement.

## Milestone 9
See `MILESTONE_09_NOTES.md` for the gym/study dashboard summaries and microphone-level orb updates. Device testing is still required.


## Milestone 10
See `MILESTONE_10_NOTES.md` for changes, limitations, and device verification steps. M10 continues the existing project and uses versionCode 10 / versionName 1.0.0.

## Milestone 11 — Intelligence foundation
See `MILESTONE_11_NOTES.md`. M11 introduces an engine abstraction and better offline navigation intent matching. It does not claim general-purpose AI is connected; online intelligence requires a secure backend and explicit privacy controls.

## M11.2 online AI integration
See `MILESTONE_11_2_NOTES.md` and `backend/README.md`. The Android assistant can call a configurable HTTPS backend. The backend calls the OpenAI Responses API using a server-side environment variable; never place an API key in the APK or Android source. A deployed HTTPS backend and an adult-managed provider configuration are required before online AI can respond.


## M11.2.1 — App-wide scrolling fix
See `MILESTONE_11_2_SCROLL_FIX_NOTES.md`. The Assistant, Timetable, Tasks, Focus Mode and Settings pages now use vertical scrolling; Home, Gym and Study already had scroll containers. Keyboard insets are handled at the page viewport. Test on the vivo device before relying on the changes.
