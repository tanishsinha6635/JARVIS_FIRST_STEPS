# Milestone 11.2 — Online AI integration (initial integration)

## Included
- Android HTTP client calls a configurable HTTPS JARVIS backend `/chat` endpoint.
- Backend uses OpenAI Responses API; provider key is read from server environment only.
- Android keeps offline app-data answers and known navigation commands local; general chat can fall through to online AI.
- Assistant screen contains a backend URL field; no API key field exists in the APK.
- Backend includes `/health`, request validation, rate limiting, security headers and `store:false`.

## Important deployment dependency
This source ZIP does not contain an API credential or a hosted backend. Online answers become live only after an adult-managed API project is configured on a secure HTTPS server and its URL is entered in the app. Never embed the provider key in Android source, APK, Git, or chat.

## Not yet implemented
- Persistent multi-turn chat memory (M11.3).
- AI tool/function calling to mutate Tasks, Timetable, Gym or Study data (M11.4).
- Streaming responses, realtime voice, document Q&A, and web search.
- Production user authentication and per-user server quotas.

## Build status
Source package assembled; Android Gradle build and device tests have not been run in this environment.
