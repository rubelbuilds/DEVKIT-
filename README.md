# DEVKIT

Offline developer tools for Android, by [RubelBuilds](https://rubelbuilds.github.io/rubelbuilds-portfolio/).

Native Java, single activity, no internet permission — every tool runs locally on your phone.

## Tools

1. **JSON Formatter** — format, validate and minify JSON
2. **Base64** — encode / decode (UTF-8 safe)
3. **URL Encoder / Decoder**
4. **UUID Generator** — 1 or 5 at a time
5. **Password Strength Checker** — checked on-device, never sent anywhere
6. **Text Case Converter** — UPPER, lower, Title, Sentence, camelCase, snake_case, kebab-case
7. **Color Code Converter** — HEX ⇄ RGB ⇄ HSL with live preview
8. **Timestamp Converter** — epoch seconds / milliseconds ⇄ date (local + UTC)

Every result can be copied with one tap.

## Download the APK

1. Open the **Actions** tab of this repository
2. Open the latest green **Build DEVKIT Android APK** run
3. Download the **DEVKIT-debug-APK** artifact and unzip it
4. Install `app-debug.apk`

> Note: debug builds are signed with a fresh key each time, so uninstall the old
> DEVKIT before installing a new build.

## Build

- Android SDK 35, minSdk 26, Java 17
- Gradle 8.7 / Android Gradle Plugin 8.6.1
- `gradle assembleDebug`

## Tech

Android · Java · GitHub Actions
