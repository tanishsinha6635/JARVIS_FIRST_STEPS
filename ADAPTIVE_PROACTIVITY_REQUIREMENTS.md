# Adaptive Proactivity — JARVIS FIRST STEPS

## Current provisional preferences
- Adaptive proactivity: enabled by default.
- Maximum proactivity: HIGH.
- Mood handling: ASK_WHEN_UNCERTAIN.
- All settings remain user-adjustable; these are not permanent decisions.

## Intended behaviour
JARVIS may adapt how often it initiates suggestions based on time of day,
the user's current activity (such as a scheduled focus session), and mood
information the user explicitly provides or confirms.

The maximum proactivity setting is a ceiling: automatic adaptation must
never exceed it. Important schedule information is handled separately from
optional suggestions.

## Mood handling
When mood is unclear, ask rather than claiming to know how the user feels.
The user can change or disable mood-related adaptation at any time.

## Implementation status
`AdaptiveProactivityPreferences.kt` defines the adjustable settings and
stores them locally with Android SharedPreferences. It does not yet implement
the adaptive behaviour engine, mood interpretation, a settings screen, or
time/activity-based decision logic. Those remain future implementation tasks.
