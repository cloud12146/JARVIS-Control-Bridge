# JARVIS Control Bridge

Android companion for the existing Termux-based JARVIS assistant.

## Project boundary
- The existing `~/JARVIS-AI` project, Groq API integration, and Edge TTS voices remain separate and unchanged.
- This Android app supplies an explicitly user-enabled Accessibility Service and a local command bridge.
- No screen content or accessibility events are recorded or uploaded.

## Security model
- The command server binds only to `127.0.0.1:8765`; it is not exposed to Wi-Fi, LAN, or the internet.
- Every command requires the random 192-bit Bearer pairing token displayed in the app.
- Only allowlisted actions and app package names are accepted.
- The token must remain private. Do not paste it into GitHub, chats, or public files.
- Typing text only enters the currently focused field; it does not press Send.
- Sending messages, deleting files, payments, purchases, and sensitive settings are intentionally not implemented as automatic actions. The JARVIS client must ask for explicit confirmation before any such action.
- Android permission prompts and protected settings cannot be bypassed.

## Current bridge actions
- `status`, `back`, `home`
- `tap`, `swipe`, `click_text`, `type_text`
- `launch_app` for a fixed allowlist (WhatsApp, Instagram, YouTube, Chrome, Maps, Facebook, Telegram, Play Store, Gmail, Spotify, Settings)

## Termux client module
The standalone client is in `termux/bridge_client.py`. Copy it into `~/JARVIS-AI/bridge_client.py` only after reviewing it. Set `JARVIS_BRIDGE_TOKEN` in your private Termux environment, then run it to check bridge status. Do not modify the existing voice assistant until its current source has been reviewed.

## Important limitations / next phases
- This is not yet an always-listening wake-word engine. Screen-off microphone access is constrained by Android; a user-started microphone foreground service, visible notification, runtime permission, and battery testing are needed.
- “Jarvis Ruko” speech interruption must be wired into the existing Edge TTS playback loop after reviewing the current Termux voice assistant source.
- Calls, SMS, notification reading/replies, file operations, and settings changes require separate permissions and explicit user confirmation. They are not enabled by this starter bridge.
- Accessibility actions depend on the user manually enabling the service in Android Settings.

## Build
GitHub Actions builds a debug APK on pushes to `main` or via **Actions → Build JARVIS Bridge APK → Run workflow**. The APK is a test build, not a completed JARVIS assistant.
