# JARVIS online AI backend

The Android app calls `POST /chat` on this service. The OpenAI API key stays on the server and is never included in the APK.

## Requirements
- Node.js 20 or newer
- An adult-managed OpenAI API project and server-side API key, with billing/usage controls configured by the account owner
- A hosting service that provides HTTPS

## Run locally for development
1. Open a terminal in this folder.
2. Run `npm install`.
3. Set the `OPENAI_API_KEY` environment variable in the terminal/server environment. Do not commit it or send it in chat.
4. Optionally set `OPENAI_MODEL`; default is `gpt-6.3-astra`.
5. Run `npm start`.
6. Check `GET /health`; `providerConfigured` should be true.

The Android app must use the public HTTPS URL of the deployed backend, not a private API key. A local `http://localhost` URL on the phone points to the phone itself, not the Windows PC. For local-network testing, use a properly configured HTTPS development endpoint.

## Endpoints
- `GET /health`: reports whether the server has a provider key configured; never returns the key.
- `POST /chat`: JSON `{ "message": "Hello" }`; responds `{ "reply": "...", "model": "...", "provider": "openai" }`.

The server applies basic rate limiting, request-size limits, security headers, and disables response storage in the Responses API request. Add authenticated user sessions, stricter per-user quotas, monitoring, and a privacy notice before public production deployment.
