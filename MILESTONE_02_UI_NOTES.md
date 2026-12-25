# Milestone 2 — JARVIS Tactical Minimal UI

This update refreshes the Compose dashboard while preserving the existing assistant ON/OFF
state, background-listening preference, spoken-response preference, local command router,
TextToSpeech response path, and foreground-service permission flow.

## UI changes
- Refined dark navy / cyan visual system.
- Animated-style microphone orb with subtle pulsing rings.
- Clearer online / standby status and primary action.
- More consistent settings cards and command console.
- Bottom navigation for Home, Assistant, Schedule, Tasks, and Gym.
- Planned modules are clearly identified as not yet implemented.

## Important status notes
- Background listening is still only a saved preference and service foundation.
  Wake-word detection is NOT implemented.
- The Schedule, Tasks, and Gym navigation destinations are placeholders.
- Adaptive proactivity preference storage exists, but its settings UI and adaptive
  decision engine are not yet implemented.
- No APK is included. Build and test this source in Android Studio on Windows.

## Build and test
Open the `JARVIS_FIRST_STEPS` folder in Android Studio, sync Gradle, then use
Build > Build APK(s). Install the new debug APK and compare it with the previous
version. The app version is now 0.2.0 (versionCode 2).
