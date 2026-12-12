# JARVIS Control Bridge

Native Android assistant companion for the JARVIS project.

## Implemented in the current codebase

- Groq chat completion client using `openai/gpt-oss-20b`.
- Recent on-device conversation history (up to 20 messages) plus up to 30 explicit user-approved memory notes in private app storage; notes can be reviewed and cleared in the app.
- Groq API key encrypted with AES-GCM; encryption key is held in Android Keystore.
- Android-native Hindi speech recognition and Hindi text-to-speech, including a user-started continuous voice conversation that listens after each spoken reply while the app remains active. It is not an always-on wake word or background listener.
- Speech stop control through the app and recognized stop phrases while listening.
- Holographic animated core UI.
- Deterministic English/Hinglish/Hindi command parser for supported app launches, Back, Home, visible-text click, and focused-field text entry.
- Click and text-entry actions require a confirmation dialog. Typing does not press Send.
- Supported app launch allowlist: WhatsApp, Instagram, YouTube, Chrome, Google, Maps, Facebook, Telegram, Play Store, Gmail, Spotify, and Settings.
- Permission-gated contact lookup; call opens the system dialer after confirmation; SMS opens a prefilled system composer and is not silently sent.
- User-enabled Accessibility Service for back/home, tap, swipe, visible-text click, and focused-field typing.
- Local HTTP bridge bound exclusively to `127.0.0.1:8765`, protected by a random 192-bit bearer token.
- Local reminders through Android AlarmManager; scheduled reminders are persisted and restored after device reboot. Delivery can be delayed by Android/OEM battery policy.
- Optional notification listener storing the latest 30 notification title/text snippets locally. It does not automatically upload them to Groq.
- Runtime permission controls for microphone, contacts, photos/videos, and notifications.
- System document picker for user-selected files. File parsing is not implemented yet.

## Security and platform limits

- The local bridge is not exposed to Wi-Fi, LAN, or the public internet.
- Keep the pairing token private.
- Accessibility and notification access must be explicitly enabled by the user in Android settings.
- Calls, SMS sending, payments, purchases, and protected settings are not silently executed.
- Groq chat sends the prompt, recent conversation context, and explicit saved memory notes to Groq over HTTPS. Review/clear saved notes before sharing the device. Do not send passwords, OTPs, or highly sensitive information.\n- JARVIS does not auto-answer incoming calls; call handling remains under the user's control.
- Android restrictions and OEM battery management can affect background operation.

## Current development phase

The deterministic command engine is the first command-execution layer. It handles only explicit supported commands; unmatched requests are sent to Groq as ordinary questions. It does not yet use AI function/tool calling to plan multi-step actions.

## Not yet implemented

- Always-on wake word / hands-free background listening (the new continuous voice mode is user-started and foreground-only).
- True interruption detection while the assistant is speaking without an active listening session.
- Camera vision, screen capture/understanding, OCR, and visual grounding.
- AI tool/function calling and safe multi-step task planning.
- PDF, DOCX, XLSX, CSV, and image document parsing.
- Calendar integration, call-log access, and broader device integrations.
- Persistent reminder restore after device reboot.
- Streaming chat UI and a full chat-workspace interface.
- Automated emulator and physical-device tests.

## Build and tests

GitHub Actions runs `gradle testDebugUnitTest`, then `gradle assembleDebug`, and uploads the debug APK artifact. A green CI build verifies compilation and the included unit tests; it does not prove the app works on a physical phone.

## Existing Termux assistant

The existing `~/JARVIS-AI` project and its `.env` are separate and must remain untouched until the native app has been installed, tested, and its Groq connection verified on the phone.
