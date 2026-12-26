# Testing & Build Guide (Run Locally in Android Studio / CLI)

Inside the offline Linux sandbox used to generate this project, Android SDK, Gradle, and Kotlin compiler are **not** installed and outbound internet access is disabled. Run the following commands on your machine with Android Studio (Ladybug+ / JDK 17) and Android SDK 35:

1. Open the `SECURE-SCOPE` folder in Android Studio and let Gradle sync (`libs.versions.toml`).
2. Generate the Gradle wrapper locally if needed: `gradle wrapper --gradle-version 8.10.2`.
3. Build Debug APK: `./gradlew :app:assembleDebug`
4. Run Unit Tests (JUnit 4): `./gradlew :app:testDebugUnitTest`
5. Run Instrumentation Tests (Emulator/Device): `./gradlew :app:connectedDebugAndroidTest`
6. Check Dependency Updates & Verify Lockfile if enabled.
