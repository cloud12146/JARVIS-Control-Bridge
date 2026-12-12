# JARVIS Control Bridge

A companion Android app for the existing Termux-based JARVIS assistant.

## Current status
This repository is the Android companion app only. It does not modify or replace the existing `~/JARVIS-AI` project, Groq integration, or Edge TTS voice.

## Permissions and safety
- The user must manually enable the JARVIS Accessibility Service in Android Settings.
- Screen actions are limited to an allowlisted local bridge API.
- The bridge is intended to bind to loopback only; it must never be exposed to the LAN or internet.
- Sensitive actions such as sending messages, deleting files, or payments must require a separate confirmation in the JARVIS client.
- Android may restrict background microphone use, screen-off wake words, and some protected settings. This app does not bypass Android security.

## Build
GitHub Actions builds a debug APK on pushes to `main` or via **Actions → Build JARVIS Bridge APK → Run workflow**. Download the APK from the workflow run's Artifacts section.

## Planned
- Local authenticated bridge between Termux and this app.
- User-visible pairing token.
- Accessibility actions (tap, swipe, scroll, type, back, home, notifications).
- Explicit start/stop controls and audit-friendly status.
