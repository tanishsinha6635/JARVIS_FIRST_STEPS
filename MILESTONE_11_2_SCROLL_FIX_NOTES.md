# M11.2.1 — App-wide scrolling and keyboard access fix

## Changes
- Added vertical scrolling to the Assistant, Timetable, Tasks, Focus Mode, and Settings screens.
- Kept Home, Gym, and Study screens scrollable; Focus app-selection remains a dedicated scrollable list.
- Converted Timetable and Tasks inner lists to content-height columns so they scroll together with their full forms instead of competing with a parent scroll container.
- Added IME-aware page sizing so the keyboard has room and lower controls can be reached while editing.
- Preserved the existing application ID, SharedPreferences keys, records, backend client and backend source.

## Test on device
1. Open every bottom-navigation destination and swipe from the middle of the page upward to reach the last control.
2. Assistant: scroll to the backend URL field, focus it, type, dismiss keyboard, and reach Execute.
3. Timetable: scroll from the entry form to the saved schedule list and delete control.
4. Tasks: scroll from the add-task form through the entire task list.
5. Focus: scroll to Emergency Exit and Temporary Break; open the app chooser and scroll its list independently.
6. Gym and Study: reach the final logging and history controls.
7. Settings: reach the final preferences.
8. Repeat with keyboard open and closed; confirm the bottom navigation remains accessible.

## Verification status
Source edits and ZIP integrity are checked. This environment does not have a configured Android Gradle wrapper/SDK build, so the project is not compile-verified or device-tested.
