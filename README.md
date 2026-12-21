# FocusFlow Android

A native Android study planner built with Kotlin and Jetpack Compose.

## Features
- Add, complete and delete study tasks
- Daily completion percentage
- Offline persistence using Android DataStore
- Subject focus selector
- Light and dark theme toggle
- No account, analytics, ads, or network permission

## Build an APK / Play Store AAB
1. Install the latest stable Android Studio.
2. Open this folder as an existing project.
3. Allow Gradle sync and install the Android SDK platform requested by the project (API 35).
4. For a test APK: **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. For Play Store: **Build > Generate Signed Bundle / APK > Android App Bundle**.
6. Create and securely store your own upload key. Do not share the keystore or passwords.
7. Upload the signed `.aab` in Google Play Console and complete the required testing, app content, data safety and store listing declarations.

Package: `com.focusflow.studentplanner`
Version: `1.0.0` (versionCode 1)

## Notes
This is a build-ready source project, not a precompiled APK/AAB. Google Play publishing requires a developer account, signing credentials, and the account owner's review/submission.

## Build in GitHub Actions (when Android Studio is not installed)
1. Create a private or public GitHub repository and upload this project.
2. Open the repository's **Actions** tab and run **Build FocusFlow Android** (or push to `main`).
3. When the workflow succeeds, download the `focusflow-android-builds` artifact.
4. The debug APK can be installed for testing. The release AAB produced here is unsigned; configure a private upload keystore in Gradle/CI before using an AAB for Play Console.

Never commit a keystore or signing passwords to a public repository. Store signing credentials as protected GitHub Actions secrets.
