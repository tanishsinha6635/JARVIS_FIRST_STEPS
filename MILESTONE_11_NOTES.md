# Milestone 11 — JARVIS Intelligence Foundation

## Included in this source package
- Continues the same JARVIS FIRST STEPS Android project and application ID (`com.jarvis.firststeps`).
- Version updated to 1.1.0 / versionCode 11.
- Introduces a shared `AssistantEngine` contract, normalized input/output models, chat message model, and an `OfflineAssistantEngine` adapter. This creates a clean seam for a future online AI provider without coupling UI code to a vendor SDK.
- Improves deterministic offline navigation intent recognition. Singular/plural and natural variations such as “open task”, “open my tasks”, “show tasks”, “go to tasks”, and similar section requests route to the existing app pages.
- Adds confidence/intent metadata and clarification responses for ambiguous navigation rather than silently choosing a possibly wrong page.
- Keeps the existing `AssistantCommandEngine.respond()` API so the M10 UI integration remains compatible.
- Documents the privacy and safety requirements for future remote AI integration.

## Not included / still required
- No general-purpose online AI model is connected in this milestone. Open-ended conversation, factual Q&A, reasoning, summarization, and natural-language task/timetable edits are not yet powered by a model.
- No API key or provider secret is embedded in the Android app. A secure backend, authentication, consent, rate limiting, and data-retention controls are required before online AI can be enabled.
- The current Assistant screen still uses the existing local console UI. The new engine contract is a foundation; persistent multi-turn chat UI/history and provider selection remain follow-up implementation work.
- File attachments are still selected by the existing UI; document parsing, OCR, summarization, and grounded question answering are not connected yet.
- Voice input remains one-shot Android speech recognition. Continuous dialogue, wake word, streaming speech-to-text, interruption, and spoken streaming responses are not included.
- Existing M10 issues reported by the user (global scrolling, launcher/notification icons, reminders, Focus Mode app/site blocking, Gym set/rest/workout timing, Study reports, and recurring-task lifecycle) remain open and should be fixed alongside testing rather than treated as resolved by M11.
- Android Studio compilation and device testing have not been performed in this environment. Build and test on Windows/Android Studio before installing.
