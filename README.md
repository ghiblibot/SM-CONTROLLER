# SM CONTROLLER

Native Android app with two independent modules:

- **MAKE APP** — disclosed APK project builder and consent-based remote-support foundation.
- **MAKE BLUETOOTH** — Bluetooth device discovery and connection-management foundation.

## Build
Open in Android Studio (Hedgehog or newer) and sync Gradle. GitHub Actions runs the Android debug build.

## Safety and platform boundaries
Remote support requires the device owner to knowingly install the receiver, grant Android's visible permissions, approve each session, and stop sharing at any time. Android protected screens, secure content, password fields, and apps that block screen capture cannot be viewed or controlled. Bluetooth pairing does not provide remote screen viewing or touch control.

## Current status
This first commit establishes the native Android project, navigation, module screens, and CI build. APK compilation workflow, receiver-side consent/session service, secure signaling, and live remote input are later stages and are not represented as complete.
