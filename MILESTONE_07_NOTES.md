# Milestone 7 — Tasks, Reminders & Notifications

Implemented in source:
- Create tasks with optional date/time reminder.
- Mark tasks complete/incomplete.
- Delete tasks and cancel pending reminders.
- Show pending/completed counts and reminder date/time.
- Local persistence through existing SharedPreferences task store.
- Android notification channel and broadcast receiver for task reminders.
- JARVIS logo added to launcher icon resources and in-app header.

Limitations:
- Reminder timing uses `AlarmManager.setAndAllowWhileIdle`; Android may defer delivery due to Doze, battery optimisation or OEM background restrictions.
- Notification permission must be granted on Android 13+.
- No recurring tasks, reboot rescheduling, task categories, or cloud sync yet.
- Source not compiled or tested on device in this environment.
