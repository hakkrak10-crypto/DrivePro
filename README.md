<div align="center">

<img src="android/src/main/res/mipmap-xxxhdpi/ic_launcher.webp" width="120" alt="CloudPro icon">

# DrivePro

Android personal cloud drive backed by a private Telegram channel.

[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](#requirements)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.5-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![License](https://img.shields.io/badge/license-Apache%202.0-6750A4?style=for-the-badge&logo=apache&logoColor=white)](LICENSE)

</div>

## About

-DrivePro stores files in a private Telegram channel on your own account. A local index keeps browsing and search fast and available offline.

This repository is the Android line: the Android app plus the shared storage/UI
modules it needs.
JVM targets remain only so engine and UI tests can run without an emulator.

## Features

- Automatic folder backup with schedules, exclusions, Wi-Fi and charging rules
- Large files split across Telegram messages when needed
- Optional AES-256-GCM encryption per drive, with passphrase-based key recovery
- Folders, favorites, hidden/archived items, trash and bulk actions
- Streaming, previews, multiple drives and Android share-sheet import
- Parallel transfers with pause/resume
- Storage statistics by category
- Backup failure and backup-result notifications
- Exportable JSON backup manifest for recovery inventory (metadata only; it contains no
  file contents, local paths, Telegram identifiers or encryption keys)

## Download

Latest release: [v1.8.1](https://github.com/hakkrak10-crypto/DrivePro/releases/tag/v1.8.1)

| Architecture | Size | Download | For |
| --- | --- | --- | --- |
| arm64-v8a | 33.6 MB | [DrivePro-1.8.1-arm64-v8a-release.apk](https://github.com/hakkrak10-crypto/DrivePro/releases/download/v1.8.1/DrivePro-1.8.1-arm64-v8a-release.apk) | Almost every phone made since 2017 |
| armeabi-v7a | 27.1 MB | [DrivePro-1.8.1-armeabi-v7a-release.apk](https://github.com/hakkrak10-crypto/DrivePro/releases/download/v1.8.1/DrivePro-1.8.1-armeabi-v7a-release.apk) | Older 32-bit phones |
| x86_64 | 36.1 MB | [DrivePro-1.8.1-x86_64-release.apk](https://github.com/hakkrak10-crypto/DrivePro/releases/download/v1.8.1/DrivePro-1.8.1-x86_64-release.apk) | Android emulators and the few Intel tablets |
| x86 | 37.6 MB | [DrivePro-1.8.1-x86-release.apk](https://github.com/hakkrak10-crypto/DrivePro/releases/download/v1.8.1/DrivePro-1.8.1-x86-release.apk) | Older 32-bit emulators |
| universal | 106.2 MB | [DrivePro-1.8.1-universal-release.apk](https://github.com/hakkrak10-crypto/DrivePro/releases/download/v1.8.1/DrivePro-1.8.1-universal-release.apk) | Every architecture in one file, the safe choice when unsure |

The `DrivePro-1.8.1-release.aab` file on the same release is the Android App Bundle for Google Play. It does not install on a phone.

All of these APKs need Android 8.0 (API 26) or newer.

All files are signed with the same key, so a new version installs over the old one without uninstalling it first. Certificate SHA-256: `7E:0E:1A:1B:90:CA:83:2F:56:1F:AC:64:6B:DD:8A:6B:33:9F:84:F5:2E:EC:6E:26:2A:CB:1F:13:DC:70:0B:35`

## Requirements

- Android 8.0 (API 26) or newer ✔️
- A Telegram account ✔️
- Your own Telegram API credentials, free from
  [my.telegram.org](https://my.telegram.org) under *API development tools*

Enter the `api_id` and `api_hash` at first launch. They are stored encrypted on device
and are never bundled into the app. Keep them private.✔️

## Build

```bash
./gradlew :android:assembleDebug
```

Install a debug build on a connected device:

```bash
./gradlew :android:installDebug
```

## Architecture

```text
shared/   storage engine, crypto, sync, transfers
ui/       Compose screens and presentation logic
android/  Android shell, WorkManager, Media3, TDLib integration
```

Dependency rule: `presentation -> domain <- data`. No TDLib type leaves the Telegram
core package.

## Security notes

- Optional encryption seals file bodies, names, captions and the folder tree in Telegram.
- The local Room index still contains file metadata; protect the device and app lock.
- A lost encryption passphrase cannot be reset.
- The exported backup manifest is an inventory checklist, not a content backup.

## Testing

```bash
./gradlew :shared:desktopTest :ui:desktopTest testDebugUnitTest
./gradlew :android:assembleDebug
```

## Attribution and license

DrivePro apk is delivered from here [Drive Pro](https://github.com/hakkrak10-crypto/DrivePro/releases/tag/v1.8.1) by
hakkrak10-crypto and contributors. It is an independent project, not affiliated with or
endorsed by Telegram.

Licensed under the [Apache License 2.0](LICENSE). TDLib is BSL-1.0; the prebuilt
Android wrapper (`tdlibx/td`) is Apache-2.0.



## Support

thanks everyone for everything done for support project 
