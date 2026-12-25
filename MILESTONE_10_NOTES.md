# Milestone 10 — M9 stability and usability improvements

## Included in this source package
- Continues the same JARVIS FIRST STEPS Android project and package ID (`com.jarvis.firststeps`).
- Version updated to 1.0.0 / versionCode 10.
- Uses the user-supplied neon orbital robot artwork for launcher icons and in-app logo; adds an adaptive icon resource for Android 8+.
- Locks the app to portrait orientation to avoid the broken landscape layouts reported during M9 testing.
- Gym screen is vertically scrollable; workout history is placed in the same scroll flow so set/rep/load controls remain reachable.
- Dumbbell exercises have independent left/right weight and rep fields. Other equipment uses one shared weight/rep entry. Sets are shared for the movement.
- Study records are now stored as an ordered JSON array in `study_items_v2`, rather than a StringSet, so identical sessions are preserved as separate entries. Existing M9 StringSet records are migrated on first load.
- Focus app selector is expanded into a near-full-screen scrollable picker with search, selected count, select-all and clear-all. Per-profile selections remain stored.
- Accessibility blocker also reacts to windows-changed events as well as window-state changes, improving Recent Apps re-checking. Android/OEM restrictions still apply; it is not unbreakable.
- Assistant microphone orb remains in the main Assistant console. Voice transcription now applies conservative sentence capitalization and end punctuation; it does not infer punctuation beyond a basic question-word heuristic.
- Offline assistant command router now opens Tasks, Timetable, Gym, Study and Focus Mode from supported phrases. This is deterministic local routing, not a connected general-purpose AI model.
- Task reminders use the custom monochrome JARVIS notification vector. Exact alarms are used when Android allows them, with an inexact fallback. Added reboot/package-replacement receiver to reschedule stored one-time task reminders.
- Task creation includes basic Never/Daily/Weekly/Monthly recurrence. A fired recurring reminder schedules its next notification while the app's alarm process remains supported by Android.

## Not yet complete / important limitations
- No online AI backend or general-knowledge conversation has been connected. This requires a secure backend and explicit service configuration; no API secret is embedded in the APK.
- Speech remains one-shot recognition. Continuous natural voice conversation, wake word, streaming responses and speech interruption are not included.
- The orb uses SpeechRecognizer RMS callbacks; some recognition providers may not report levels reliably.
- Task recurrence currently offers Never/Daily/Weekly/Monthly only. Custom weekdays, multiple selected dates, end dates, skip/edit-one-occurrence, and robust recurring-series persistence across reboot are not implemented yet.
- Focus blocking remains best-effort through Android Accessibility. System/OEM restrictions and certain protected screens can prevent enforcement. Emergency calling is intentionally excluded.
- App selector shows launchable apps visible through Android's launcher query, not every system package or non-launchable component.
- Exercise form visuals remain icon/placeholder guidance rather than per-exercise demonstration images or animations. Dumbbell left/right inputs are independent, but set-by-set history is not yet modelled.
- The full-screen app picker is presented as a full-width modal surface, not a separate Android Activity.
- No compilation or vivo Y39 / Android 16 device test has been completed in this environment. Verify in Android Studio before installing.
