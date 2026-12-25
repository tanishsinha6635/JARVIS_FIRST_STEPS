# Milestone 8 — Focus Mode (first implementation)

## Added
- Dedicated Focus tab with Study, Deep Work, Reading and Custom profiles.
- Per-profile selected-app block lists populated from launcher apps.
- Explicit Accessibility Service permission flow. Service listens only for app/window changes and does not retrieve screen content.
- When a selected app opens during an active session, JARVIS sends the user to Home. Core dialer package names are exempt.
- Manual Focus ON/OFF, timed sessions (1–240 minutes), temporary 5/10/15-minute break with resume while the app process remains alive, and confirmed emergency exit.
- Emergency exits are counted locally.
- Past reminder-time validation is checked at time selection and again when saving.

## Important limitations — not complete automation yet
- Accessibility-based blocking is best-effort, not an unbreakable Android kiosk. Users can disable the service in Android settings; OEM battery/background management may affect it. Some system screens and app transitions cannot be controlled.
- The timetable toggle is a saved preference only in this first M8 source. Automatic timetable start/end, exceptions for changed/cancelled classes, overlap resolution, and reliable reboot recovery are not yet implemented.
- Timed-session expiry and temporary-break auto-resume are handled while the app process is alive. A persistent AlarmManager-based recovery path is still required for guaranteed background/reboot behavior.
- App selection is per profile. Phone dialer packages are deliberately exempt; the user should not block emergency calling.
- No stealth monitoring, screen-content capture, or network upload is performed by the blocker.
- Build and device testing have not been performed in this environment. Test Accessibility permission and app redirection on the target vivo device before relying on it.


## M8 improvement pass (source updated; device test pending)
- Added launcher-intent package visibility query so the Focus app picker can discover launchable apps on Android 11+. The picker lists apps Android exposes as launchable; hidden, non-launchable, protected and some system components are not guaranteed to appear or be blockable. No broad QUERY_ALL_PACKAGES permission was added.
- Replaced one-tap normal Focus deactivation with a two-stage confirmation flow. Emergency exit and temporary-break controls remain available.
- Added a one-shot microphone speech-recognition control to the Assistant console. It requests RECORD_AUDIO, converts speech to text in the command field, and reports unavailable recognition/permission/error states. The recognized text still requires the user to press EXECUTE; this is a basic speech-input foundation, not continuous conversation or wake-word support.
- Bumped app version to 0.8.0 (versionCode 8).
- Build compilation and vivo Y39 / Android 16 testing have not yet been performed.
