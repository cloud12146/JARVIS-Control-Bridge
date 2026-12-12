# JARVIS 2.0 — Build Plan

This roadmap describes the intended real-world Android assistant. It is a staged engineering plan, not a claim that every capability is already implemented.

## Existing foundation
- Native Android assistant with Hindi/English speech recognition and device TTS.
- Groq chat with an Android Keystore-encrypted API key.
- Local conversation history and user-approved memory notes.
- Deterministic allowlisted phone commands and user-confirmed multi-step missions.
- Fresh screen snapshot review between mission steps when Accessibility is enabled.
- On-device Hindi/English photo OCR; user-selected screen text review.
- Local reminders, optional notification digest, contact lookup, dialer/SMS composer handoff.
- Localhost-only authenticated control bridge.

## JARVIS 2.0 workstreams

### 1. Mission control
- Dashboard for action totals, recent activity, bridge/accessibility status.
- Active mission state, step progress, cancellation and recovery.
- Structured mission plans with per-step confirmation and observable verification.
- Unit tests for mission state transitions and cancellation.

### 2. Visual intelligence
- User-triggered camera and screen understanding.
- Add on-device image classification/object understanding where compatible.
- Clearly distinguish OCR text from visual descriptions.
- Explicit preview/consent before any image or screen data leaves the phone.

### 3. Personal memory
- Searchable user-approved memory, edit/delete individual notes, retention controls.
- Context retrieval with limits and clear local/cloud boundaries.
- No passive collection of private screen, notification, microphone, or contact data.

### 4. App and computer control
- Expand supported apps through explicit, tested integrations.
- Prefer official Android intents, accessibility labels, and documented APIs over coordinate guessing.
- Optional desktop companion with authenticated pairing and per-device permissions.
- AI may propose actions; deterministic policy and user confirmation govern execution.

### 5. Documents and productivity
- Local PDF/TXT/CSV/DOCX/XLSX extraction with size limits and clear file preview.
- Calendar/task integrations only after explicit connection and permission.
- Summaries, reminders, and drafts; no silent send, payment, purchase, or deletion.

### 6. Smart environment and sensors
- Optional smart-home integrations through user-configured providers.
- Battery/network/device health and supported sensor summaries.
- No hidden tracking, surveillance, or remote access exposure.

### 7. Proactive intelligence
- Opt-in scheduled briefings and reminders.
- User-configured triggers with visible logs, pause, and revoke controls.
- No always-on microphone by default; wake-word support requires a separate battery/privacy design.

### 8. Interface and reliability
- Persistent chat workspace, mission timeline, accessible controls, animated HUD.
- Streaming responses, clear offline/error states, crash-safe persistence.
- Automated tests, CI APK build, then one-time physical-device verification.

## Non-negotiable safety rules
- No auto-answering calls.
- No silent SMS, calls, payments, purchases, account changes, or destructive actions.
- No arbitrary AI-generated taps or code execution.
- No uploading screen, photo, notification, document, or memory data without a clear user action.
- Keep legacy Termux `~/JARVIS-AI` and its `.env` intact until the native app is installed and verified.
- A green CI build is not a substitute for physical-device testing.

## Current release status
The Mission Dashboard is a local, read-only overview of recorded actions and service status. It is not yet a live autonomous mission monitor. Other workstreams above remain planned until implemented and tested.