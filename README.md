# SM CONTROLLER

Native Android app with two independent modules:

- **MAKE APP** — creates and exports a JSON project specification. This is not yet an APK compiler.
- **MAKE BLUETOOTH** — requests Android Bluetooth permissions, scans nearby classic Bluetooth devices, lists paired devices, and starts the Android pairing flow.

## Build
Open in Android Studio (Hedgehog or newer) and sync Gradle. GitHub Actions runs `gradle :app:assembleDebug` and uploads a debug APK artifact when the build succeeds.

## Current implementation status
- [x] Native Compose dashboard with separate MAKE APP and MAKE BLUETOOTH modules.
- [x] Project detail form and JSON specification export using Android's document picker.
- [x] Runtime Bluetooth permission request for Android 12+ and legacy location permission for Android 11 and below.
- [x] Nearby Bluetooth discovery, paired-device listing, and Android system pairing request.
- [ ] APK compilation service and downloadable project-specific APKs.
- [ ] Receiver APK, authenticated device registration, online/offline presence.
- [ ] Consent-based live screen sharing and remote input.
- [ ] Direct Bluetooth file-transfer protocol and transfer progress UI.

## Safety and platform boundaries
Remote support must require the receiver owner to knowingly install the receiver, grant Android's visible permissions, approve each session, see an active-session indicator, and stop sharing immediately. Secure screens, password fields, protected apps, and content that blocks screen capture cannot be viewed. Touch control requires separate receiver-side implementation and explicit consent. Bluetooth pairing alone does not provide screen viewing or remote touch control.

The current project does not implement hidden access, permission bypass, or background remote control.
