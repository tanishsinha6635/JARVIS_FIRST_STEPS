# JARVIS FIRST STEPS — Milestone 4 (v0.4.0)

## New gym exercise selection
- Built-in catalogue of 45 exercise options across Chest, Back, Shoulders, Biceps,
  Triceps, Legs, Core and Cardio.
- Equipment/machine labels include barbell, dumbbell, cable, machine, treadmill,
  bike, elliptical, EZ bar, bench and bodyweight.
- Search by exercise or equipment and filter by category.
- Select an exercise and record sets, reps and optional load in kg.
- Add entries to the local workout log and remove entries.

The list is a starter catalogue, not a medical or coaching prescription. Use the
equipment and exercises available at your gym and follow qualified instruction
for unfamiliar movements.

## Chat attachments foundation
- Assistant screen now has an Attach Files action using Android's system document picker.
- Supports selecting multiple files, including PDFs, images and common documents.
- Selected filenames appear in the conversation composer and can be removed.
- The app takes persistable read permission where the document provider supports it.

Important limitation: this build has no connected AI/backend service. Selecting a file
attaches its URI to the local composer state; it does NOT upload the file to a server,
read its contents, analyse an image/PDF, or send it to an AI model. That requires the
next chat/backend integration and explicit upload/privacy handling. Attachments currently
remain queued only while the app process is alive; persistent chat history is future work.

## Existing milestone foundations retained
- Home dashboard, assistant command page, timetable list, tasks list, adaptive settings.
- Adaptive maximum proactivity default HIGH and mood handling default ASK_WHEN_UNCERTAIN.
- Existing simple timetable/tasks/workout records stored locally.

## Not yet complete
- Full timetable calendar, recurring schedules, reminders and Focus Mode.
- Structured Room database and migrations.
- Workout history by date, separate sets per exercise, charts and export.
- AI chat backend, true file upload, document parsing/OCR and conversation memory.
- Voice transcription, wake phrase model, adaptive proactivity decision engine.
- Floating panel, screen intelligence and advanced phone-control integrations.

## Build and test
1. Extract the ZIP into a new folder; keep the previous milestone as a backup.
2. Open the extracted `JARVIS_FIRST_STEPS` folder in Android Studio.
3. Sync Gradle and choose Build > Make Project.
4. If successful, choose Build > Generate App Bundles or APKs > Build APK(s).
5. Install the debug APK on the phone and test the Gym and Assistant pages.

This source has not been compiled or run in this environment. Android Studio on the
Windows development PC must verify compilation and device behaviour.
