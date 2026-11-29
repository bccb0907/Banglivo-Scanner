# Banglivo Scanner — GitHub APK Build

This project has a GitHub Actions workflow at `.github/workflows/build.yml`.

## Build APK
1. Create a GitHub repository and upload the **contents** of this ZIP (not the ZIP file itself).
2. Ensure the project files such as `settings.gradle.kts`, `build.gradle.kts`, `app/`, and `gradle/` are at the repository root.
3. Open the repository's **Actions** tab.
4. Select **Build Banglivo Scanner APK** and click **Run workflow**.
5. When the run finishes successfully, open the run and download the artifact named `Banglivo-Scanner-debug-APK`.
6. Extract the downloaded artifact ZIP to get the APK.

The uploaded source archive did not include the Gradle wrapper scripts (`gradlew` / `gradlew.bat`), so this workflow installs Gradle 9.3.1 on the GitHub runner and invokes `gradle assembleDebug` directly.

## Notes
- This produces a debug APK for testing, not a Play Store release-signed APK.
- The project uses a Gemini API key placeholder in `.env.example`. Configure a real key securely if the app requires Gemini API calls. Do not commit API keys to a public repository.
- The archive also contained a pre-existing `BanglivoScanner.apk`; this is retained separately in the original archive.
