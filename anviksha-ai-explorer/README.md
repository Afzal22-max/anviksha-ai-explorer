<div align="center">
<img width="1200" height="475" alt="GHBanner" src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" />
</div>

# Run and deploy your AI Studio app

This contains everything you need to run your app locally.

View your app in AI Studio: https://ai.studio/apps/7f27c2db-30f9-4267-a870-352bea99d71b

## SchoolOS backend and shared data

This Android app uses the existing SchoolOS website as its backend; it does not connect directly to SQLite or carry database credentials. The native notice and store panels read the published data from `/api/notices/public` and `/api/store/public`. Sign-in, admissions, registration, ordering and role-specific tools open the hosted SchoolOS pages inside the app, so those actions use the same server-side database, account sessions and role permissions as the website.

The app's default server URL is the current SchoolOS HTTPS address. If that address changes, update it in **More > Website Server URL**. A Tailscale-only address requires the phone to be connected to the same tailnet; for general access, use the public HTTPS address of the deployed SchoolOS site. Do not put database credentials or private API keys in the Android project.

## Distribute to users

In Android Studio, build a **signed release APK** for this project. In SchoolOS, open **Admin > Mobile App Links** and upload/publish that APK; users can then download it from the homepage or `/explorer`. The server-side automated build currently targets the older Capacitor project in `android/`, not this AI Studio project. This app also uses a different Android application ID, so it installs separately from an existing Capacitor app rather than updating it.

## Run Locally

**Prerequisites:**  [Android Studio](https://developer.android.com/studio)

This project is configured for Android Gradle Plugin 8.13.0 with Gradle 8.13, Kotlin 2.3.0, and Android SDK 36. If Android Studio reports the project needs a Gradle sync, select **Sync Project with Gradle Files**.

1. Open Android Studio
2. Select **Open** and choose the directory containing this project
3. Allow Android Studio to fix any incompatibilities as it imports the project.
4. Create a file named `.env` in the project directory and set `GEMINI_API_KEY` in that file to your Gemini API key (see `.env.example` for an example)
5. Remove this line from the app's `build.gradle.kts` file: `signingConfig = signingConfigs.getByName("debugConfig")`
6. Run the app on an emulator or physical device
7. If you have already published your app in AI Studio, please [request upload key reset](https://support.google.com/googleplay/android-developer/answer/9842756#zippy=%2Crequest-an-upload-key-reset) in Google Play Console.
