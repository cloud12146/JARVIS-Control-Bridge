# JARVIS 2.0 — Integrated Seven-Workstream Plan

All seven workstreams share one Android project. A feature is only called complete when implemented and tested; CI success alone is not physical-device validation.

1. **Document intelligence:** local PDF/TXT/CSV/DOCX/XLSX extraction, bounded parsing, preview, and explicit AI-send action. Scanned-PDF OCR, formula calculation, and full layout preservation remain future work.
2. **Advanced voice:** Hindi/English recognition and device TTS, user-started continuous conversation and stop control, plus an optional user-started visible foreground-service wake-phrase listener. Wake detection currently opens the app by notification; hands-free wake-to-conversation and robust low-power detection remain future work.
3. **Visual intelligence:** on-device Hindi/English OCR, image labels, and user-triggered screen/photo review. Full visual reasoning is not yet implemented.
4. **Mission Control 2.0:** allowlisted actions, per-step preview/confirmation, verification, cancellation and local history.
5. **Personal Memory 2.0:** local conversation history and user-approved notes with review/edit/delete; no passive collection.
6. **Desktop and smart home:** optional authenticated paired devices and provider integrations; no public/LAN bridge exposure by default.
7. **Release/security:** regression tests, CI APK, permission review and one consolidated physical-device verification before retiring legacy Termux.

## Implemented foundation
- Native Android app, Hindi/English speech, selectable installed Hindi voices, Groq chat with Android Keystore-encrypted key.
- User-started foreground wake phrase listener with an ongoing microphone notification and explicit stop control; wake notification opens the app, where the user starts the conversation.
- Local history and approved memory notes with edit/delete.
- Deterministic allowlisted commands, confirmed multi-step missions and local action dashboard.
- User-triggered screen text preview, Hindi/English photo OCR and image labels, reminders, optional notification digest and dialer/SMS composer handoff.
- Authenticated localhost-only control bridge.
- PDF/TXT/CSV extraction and consent-based AI submission.
- DOCX paragraph extraction and XLSX first-worksheet displayed/cached-value extraction, with archive/entry/row/cell/output bounds.

## Limitations
- DOCX extraction is text-oriented; advanced layout and tables may not retain formatting.
- XLSX currently reads first worksheet and cached/displayed values; no formula calculation, all-sheet traversal, charts or macros.
- Scanned-PDF OCR is not integrated into document extraction.
- Hands-free wake-to-conversation, full camera visual reasoning, desktop companion and smart-home provider integrations are not implemented.
- CI PASS confirms included tests and APK compilation, not physical device behavior.

## Safety
No automatic calls, silent SMS, payments, purchases, account changes, destructive actions, arbitrary AI taps or code execution. Screen/photo/notification/document/memory data is shared only after a clear user action. Sensitive permissions remain user-controlled. Keep legacy Termux and its .env until the consolidated native APK is installed and verified.
