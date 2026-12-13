# JARVIS — Final installation checklist

This checklist is intended for the one-time installation after the planned code work is complete.

## Before installation

- [ ] Confirm the latest GitHub Actions run is green.
- [ ] Download the jarvis-control-bridge-debug artifact from that successful run.
- [ ] Keep the existing Termux ~/JARVIS-AI folder and .env untouched.
- [ ] Keep the Groq API key private; enter it only inside the installed app.

## First launch

- [ ] Install the APK and launch JARVIS.
- [ ] Save the Groq API key using Connect Groq AI securely.
- [ ] Test one text chat and one Hindi voice request.
- [ ] Test Jarvis Ruko and confirm speech stops.
- [ ] Test the Hey JARVIS listener: start it from the app, confirm the ongoing microphone notification appears, say the wake phrase, and confirm the notification opens JARVIS. Then tap Start JARVIS voice conversation.
- [ ] Use Stop microphone in the ongoing notification and confirm the wake listener stops.
- [ ] Create a short reminder and confirm notification permission.
- [ ] Test app launch and Back/Home actions with per-action confirmation.
- [ ] Test screen understanding; inspect the preview before choosing whether to send it to AI.
- [ ] Test Hindi/English OCR with a photo that contains no private information.
- [ ] Test notification insights only if notification access is wanted.
- [ ] Test contacts only if contacts permission is wanted. Confirm that calling opens the dialer and does not place a call.

## Security checks

- [ ] Do not share screenshots containing the API key or local pairing token.
- [ ] Do not enable Accessibility or notification access unless the related features are needed.
- [ ] Confirm JARVIS does not auto-answer incoming calls.
- [ ] Confirm SMS opens the messaging composer and requires the user's own Send action.
- [ ] Confirm the local bridge remains bound to localhost only.
- [ ] Confirm the wake listener shows an ongoing microphone notification and can be stopped.

## Important

A successful GitHub Actions build is not a substitute for testing on the actual phone. Do not delete the old Termux assistant or its .env until the native app has been tested and the Groq connection is confirmed on-device.

This repository currently produces a debug APK. A Play Store/release-signed APK or AAB requires a separately managed signing key and release configuration; no signing secret should be committed to this repository.
