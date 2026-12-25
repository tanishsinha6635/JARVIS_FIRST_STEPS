# Milestone 6 — Timetable & Smart Scheduling

## Included in v0.6.0
- Replaced the old free-text timetable entry screen with a structured schedule editor.
- Weekly schedule entries by weekday, start/end time, class/activity name, and optional location/notes.
- Date-specific entries for one-day changes or extra classes (YYYY-MM-DD).
- Optional Focus Mode marker stored with each schedule entry.
- Existing entries remain locally stored in SharedPreferences.
- Renamed the narrow bottom navigation label from “Timetable” to “Schedule” to prevent clipping.
- Reworked Gym and Study search suggestions into inline lists below the text field. Suggestions no longer use a popup menu over the text field, so the user can continue typing while suggestions are visible.

## Important limitations
- This is a local schedule foundation, not a full calendar engine. It does not yet expand weekly entries into a date-by-date calendar view or resolve date-specific overrides against recurring entries.
- The Focus Mode marker is saved as metadata only; it does not activate Android app blocking.
- No scheduled reminders/notifications are triggered yet.
- Times and dates are entered as text; strict time validation and calendar/time pickers are future work.
- Existing timetable strings from earlier versions are preserved in storage but are not automatically converted into the new structured format.
- No Android build was run in this environment. Open in Android Studio and build before installing.
