# Skydive Lite — Android starter

An independent, free-first Android accessibility agent prototype. It is **not** OpenAI Skydive and does not reproduce its proprietary model or real-time inference stack.

## What works in this starter
- Android speech-to-text through the device's speech recognizer.
- Text commands.
- Launch supported apps and open websites.
- Web search.
- Accessibility-based tap-by-visible-text, type into a focused field, scroll, Back and Home.
- A visible Stop control.

## Important limitations
- This is a starter implementation, not a finished autonomous AI.
- It does not yet stream live screen video, reason over screenshots, or run an LLM.
- App package names vary by device and installed version.
- Android restricts background control. You must explicitly enable the Accessibility Service.
- Speech recognition may use your phone's configured recognition provider and may require internet.
- Do not use automation for payments, trading orders, sending messages, deleting data, or other consequential actions without personally checking each step.

## Build
1. Install Android Studio on a computer.
2. Open this folder as an existing Gradle project.
3. Let Gradle sync. If prompted, install Android SDK 35 and a compatible JDK.
4. Connect your Android phone with USB debugging enabled, or use an emulator.
5. Build and install the `app` configuration.
6. Open **Skydive Lite** and tap **Enable screen-control permission**.
7. In Android Settings > Accessibility, enable **Skydive Lite control service**.
8. Return to the app and try:
   - `open YouTube`
   - `open tradingview`
   - `search for BTC market structure`
   - `tap Search`
   - `type hello`
   - `scroll down`
   - `go back`

## Privacy
The app source contains no analytics or telemetry. This starter does not send screen contents to a server. Android's speech recognizer may process voice according to the provider's own privacy policy. Review permissions before enabling the service.
