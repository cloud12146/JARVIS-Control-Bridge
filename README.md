# JARVIS Control Bridge

Native Android companion for the JARVIS personal-assistant project.

## Current capabilities

- Groq chat using openai/gpt-oss-20b; the user enters the API key inside the app.
- API key encrypted with AES-GCM; encryption key stored in Android Keystore.
- Hindi/English speech recognition and device text-to-speech, with selectable installed Hindi voices.
- User-started continuous foreground voice conversation with a visible stop control.
- Optional user-started Hey JARVIS wake-phrase listener using a visible microphone foreground-service notification. It detects a phrase and opens JARVIS; the user must still start the conversation in the app. This is not silent or hidden listening.
- Animated holographic JARVIS core.
- On-device conversation history and explicit user-approved saved memory notes, with review and clear controls.
- Deterministic English/Hinglish/Hindi command parser for allowlisted app launches, Back, Home, visible-text click, and focused-field text entry.
- Multi-step command preview, confirmation before every step, stop-on-cancel/failure, and local action history. Maximum five steps.
- Screen text understanding on explicit request, with preview and confirmation before sending extracted text to Groq.
- Hindi (Devanagari) and English (Latin) OCR for user-selected images; OCR output stays on-device until the user chooses to send it to AI.
- On-device image labels and OCR for user-selected photos; this is not full visual reasoning.
- Camera-app thumbnail OCR; full-resolution OCR is available through the system photo picker.
- Permission-gated contact lookup. Calling opens the system dialer after confirmation; it never places a call automatically. SMS opens a prefilled composer and is never silently sent.
- Local reminders persisted across reboot; Android/OEM battery policies may delay delivery.
- Optional notification listener with a local digest of recent notifications; no automatic notification upload to Groq.
- User-selected PDF, TXT, CSV, DOCX and XLSX extraction. Office files are parsed locally with size limits and previewed before any optional AI submission.
- Optional local HTTP bridge bound only to 127.0.0.1:8765, protected by a random 192-bit bearer token.

## Setup

1. Build the debug APK from the GitHub Actions workflow.
2. Install it on the Android phone and open JARVIS.
3. Tap Connect Groq AI securely and enter your own Groq API key on the phone. Never paste the key into GitHub, chat, or source files.
4. Grant microphone, notification, contacts, media, and Accessibility permissions only when you want the corresponding feature.
5. For wake phrase detection, open JARVIS and explicitly start the background wake-word listener. Android must show its ongoing microphone notification; use its Stop microphone action to stop listening. After a wake notification opens JARVIS, tap Start JARVIS voice conversation.
6. Test voice, reminders, OCR, screen understanding, and app actions individually.
7. Keep the existing Termux ~/JARVIS-AI project and its .env unchanged until the native app has been installed and verified on the phone.

## Security and privacy

- The local bridge is not exposed to Wi-Fi, LAN, or the public internet. Keep its pairing token private.
- The wake listener is user-started, uses a visible foreground-service microphone notification, and can be stopped from that notification. Android speech recognition availability and OEM battery policies can interrupt it.
- Accessibility access is user-enabled. Screen text is captured only on an explicit user request; no accessibility events are passively stored or uploaded.
- Notification access is optional. Notification snippets are stored locally and are not automatically sent to Groq.
- OCR and image labels run on-device. JARVIS displays a local preview first; extracted text and labels are sent to Groq only after the user explicitly taps Send to JARVIS AI.
- Groq receives the prompt, recent conversation context, and saved memory notes over HTTPS. Do not send passwords, OTPs, or highly sensitive information.
- Calls, SMS sending, payments, purchases, and protected settings are not silently executed. JARVIS does not auto-answer incoming calls.
- Android and OEM background restrictions can affect voice, reminders, and service availability.

## Known limitations — not yet implemented

- Fully hands-free wake-to-conversation: wake detection currently opens the app by notification; the user must tap Start voice conversation.
- Reliable interruption/barge-in while JARVIS is speaking.
- Full camera visual reasoning; current image understanding uses on-device labels and OCR.
- Scanned-PDF OCR inside document extraction.
- Calendar integration, call-log access, and broader system integrations.
- Full streaming chat workspace and persistent chat UI.
- Automated emulator tests and physical-device validation.

## Build and verification

GitHub Actions runs gradle testDebugUnitTest, then gradle assembleDebug, and uploads a debug APK artifact. A green CI run confirms that the included unit tests pass and the APK compiles. It does not prove that every feature works on a physical OnePlus device. Physical-device validation is still required before treating the app as production-ready.

See FINAL_RELEASE_CHECKLIST.md for the one-time installation and verification sequence.
