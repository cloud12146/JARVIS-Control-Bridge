# JARVIS Control Bridge

Native Android companion for the JARVIS personal-assistant project.

## Current capabilities

- Groq chat using openai/gpt-oss-20b; the user enters the API key inside the app.
- API key encrypted with AES-GCM; encryption key stored in Android Keystore.
- Hindi/English speech recognition and device text-to-speech.
- User-started continuous foreground voice conversation with a visible stop control. No always-on wake word or background microphone.
- Animated holographic JARVIS core.
- On-device conversation history and explicit user-approved saved memory notes, with review and clear controls.
- Deterministic English/Hinglish/Hindi command parser for allowlisted app launches, Back, Home, visible-text click, focused-field text entry, explicit Google web-search handoff, and natural-language minute/hour reminders. Every action is previewed and confirmed before execution.
- Multi-step command preview, confirmation before every step, stop-on-cancel/failure, and local action history. Maximum five steps.
- Screen text understanding on explicit request, with preview and confirmation before sending extracted text to Groq.
- Hindi (Devanagari) and English (Latin) OCR for user-selected images; OCR output stays on-device until the user chooses to send it to AI.
- Camera-app thumbnail OCR; full-resolution OCR is available through the system photo picker.
- Permission-gated contact lookup. Calling opens the system dialer after confirmation; it never places a call automatically. SMS opens a prefilled composer and is never silently sent.
- Local reminders persisted across reboot; Android/OEM battery policies may delay delivery. Voice/text commands such as “remind me in 10 minutes to drink water” and “15 minute baad pani peena yaad dilana” are supported.
- Explicit web-search commands such as “search web for latest RBI rules” open browser search results. Siri does not yet automatically read or summarize the browser results.
- Optional notification listener with a local digest of recent notifications; no automatic notification upload to Groq.
- User-selected PDF, TXT, CSV, DOCX and XLSX extraction. Office files are parsed locally with size limits and previewed before any optional AI submission.
- Optional local HTTP bridge bound only to 127.0.0.1:8765, protected by a random 192-bit bearer token.

## Setup

1. Build the debug APK from the GitHub Actions workflow.
2. Install it on the Android phone and open JARVIS.
3. Tap Connect Groq AI securely and enter your own Groq API key on the phone. Never paste the key into GitHub, chat, or source files.
4. Grant microphone, notification, contacts, media, and Accessibility permissions only when you want the corresponding feature.
5. Test voice, reminders, OCR, screen understanding, and app actions individually.
6. Keep the existing Termux ~/JARVIS-AI project and its .env unchanged until the native app has been installed and verified on the phone.

## Security and privacy

- The local bridge is not exposed to Wi-Fi, LAN, or the public internet. Keep its pairing token private.
- Accessibility access is user-enabled. Screen text is captured only on an explicit user request; no accessibility events are passively stored or uploaded.
- Notification access is optional. Notification snippets are stored locally and are not automatically sent to Groq.
- OCR runs on-device. Extracted text is sent to Groq only after the user taps the send/ask button.
- Groq receives the prompt, recent conversation context, and saved memory notes over HTTPS. Do not send passwords, OTPs, or highly sensitive information.
- Calls, SMS sending, payments, purchases, and protected settings are not silently executed. JARVIS does not auto-answer incoming calls.
- Android and OEM background restrictions can affect voice, reminders, and service availability.

## Known limitations — not yet implemented

- Always-on wake word and background hands-free listening.
- Reliable interruption/barge-in while JARVIS is speaking.
- Full camera vision/image understanding; current photo feature is OCR, not visual reasoning.
- PDF/DOCX/XLSX/CSV document content extraction and analysis.
- Calendar integration, call-log access, and broader system integrations.
- Automatic in-app web browsing and reading/summarizing search-result pages; current research action hands off to the browser.
- Full streaming chat workspace and persistent chat UI.
- Automated emulator tests and physical-device validation.

## Build and verification

GitHub Actions runs gradle testDebugUnitTest, then gradle assembleDebug, and uploads a debug APK artifact. A green CI run confirms that the included unit tests pass and the APK compiles. It does not prove that every feature works on a physical OnePlus device. Physical-device validation is still required before treating the app as production-ready.

See FINAL_RELEASE_CHECKLIST.md for the one-time installation and verification sequence.