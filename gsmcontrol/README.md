# GSM Force Control

Android companion app for network status monitoring, with Samsung Galaxy A15 5G as the target device.

## Features
- Internet validation and active transport status.
- Mobile radio technology display when Android grants READ_PHONE_STATE.
- Manual refresh and 15-second foreground refresh.
- Shortcuts to Android connectivity and network-operator settings.
- Recovery checklist.

## Important Android limitation
A normal third-party app cannot toggle cellular radio or mobile data programmatically on modern Android without privileged/system access. Device Administrator permission does not grant that capability. This app intentionally uses public Android APIs and system settings screens; it does not pretend to perform a modem reset.

## Build
From the repository root:
```bash
gradle :gsmcontrol:assembleDebug
```
The APK is also built by the GitHub Actions workflow **Build GSM Force Control APK** and uploaded as an Actions artifact.
