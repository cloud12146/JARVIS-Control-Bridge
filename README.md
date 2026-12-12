# JARVIS Control Bridge

Native Android companion for the JARVIS assistant, with a local-only screen-control bridge and an initial native Groq chat connection.

## Current implemented features
- User-enabled Accessibility Service for back/home, tap, swipe, visible-text click, focused-field typing, and allowlisted app launching.
- Local HTTP bridge bound only to `127.0.0.1:8765`, protected by a random 192-bit bearer token.
- Runtime permission controls for microphone, contacts, and photos/videos.
- System document picker for user-selected files (the selected document is not yet parsed or uploaded).
- Permission-gated contact lookup helper and safe dialer/SMS composer helpers. These helpers are not yet wired into the chat command flow.
- Native one-message Groq chat screen using `openai/gpt-oss-20b`.
- Groq API key encrypted locally using AES-GCM with a key held in Android Keystore. The key is not committed to the repository.
- Debug APK is built by GitHub Actions.

## Security model
- Bridge binds exclusively to loopback; it is not exposed to Wi-Fi, LAN, or the internet.
- Every bridge command requires the random bearer token shown in the app. Keep it private.
- The bridge accepts a fixed set of actions and app package names.
- No accessibility events or screen content are uploaded by the bridge.
- Typing only enters the currently focused field; it does not press Send.
- Dialer and SMS helpers open system composers; they do not silently place calls or send messages.
- Android permission prompts and protected settings cannot be bypassed.
- Groq chat sends the user prompt to Groq over HTTPS. Do not enter passwords, OTPs, or other highly sensitive information into cloud AI chat.

## Build and verification
- GitHub Actions workflow: `.github/workflows/build-apk.yml`.
- Latest verified build: run #20, commit `51a0de321a264a56a7f30a5593bb22b11e78c142`.
- Result: `gradle assembleDebug` passed and the debug APK artifact uploaded successfully.
- This workflow currently performs a compile/package build only. It does not run unit tests, emulator tests, or physical-device tests.
- APK artifact: `jarvis-control-bridge-debug` (834,357 bytes; GitHub Actions artifact).

## Not yet implemented / not yet device-tested
- Continuous conversation history and streaming responses.
- Native speech recognition, speech synthesis, wake word, and interrupt phrase “Jarvis Ruko”.
- Contact lookup and phone actions connected to natural-language AI commands.
- Parsing selected PDFs, Word, Excel, and image files.
- Notification listener, call-log access, and deeper device integrations.
- Full testing on the OnePlus Nord 3 Lite / Android 15, including Groq API-key entry and live network requests.
- Always-listening wake-word operation is subject to Android foreground microphone and battery restrictions.

## Existing Termux assistant
The existing `~/JARVIS-AI` project and its `.env` remain separate and unchanged. Do not delete the old project or its Groq key until native migration and device testing are complete.


## Proactive intelligence (new)
- Local reminders use Android AlarmManager and a dedicated notification channel. Reminders are scheduled on-device; exact-alarm special access is not requested.
- Optional NotificationListenerService stores only the latest 30 notification title/text snippets locally on the phone. It excludes JARVIS's own notifications and does not upload the digest to Groq automatically.
- User must explicitly enable notification access in Android Settings. Notification contents can be sensitive; review and clear the local digest from the app.
- Reminder scheduling and notification-listener behavior still require physical-device verification. Android/OEM battery policies may delay background delivery.
