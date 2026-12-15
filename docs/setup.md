# Installation and execution

## Requirements

Install a trusted Temurin JDK 25 distribution and Google's Android command-line tools. Review SDK terms personally before accepting licenses. No Android Studio IDE is required; it may be used if already installed. The recorded environment used JDK 25.0.5.1+2, Gradle 9.5.0, AGP 9.3.3, Build Tools 36.0.0 and platform tools 37.0.3. The application compiles to Java 11 compatibility; this does not replace the Java 25 daemon requirement.

Set JAVA_HOME to the JDK root and ANDROID_HOME to your SDK root. Add their bin/platform-tools directories and cmdline-tools/latest/bin to PATH using your operating system's environment settings. Do not commit machine-specific local.properties. Windows users can run gradlew.bat instead of ./gradlew; the following examples use a POSIX shell.

## Exact SDK packages

These identifiers were matched against installed package.xml and Google's repository2-3.xml listing. The older repository2-1.xml listing omits this platform. Do not substitute platforms;android-37 for platforms;android-37.0.

```sh
sdkmanager --list
sdkmanager --licenses
sdkmanager --install "platforms;android-37.0" "build-tools;36.0.0" "platform-tools"
```

Review and accept required terms interactively; do not blindly pipe acceptance. The existing sdkmanager compatibility tool is deprecated in favor of Android CLI, but the included workflow uses its documented --install interface. If a newer installation provides a different CLI, inspect its supported package listing rather than guessing identifiers.

[Google SDK manager documentation](https://developer.android.com/tools/sdkmanager) · [Official package listing](https://dl.google.com/android/repository/repository2-3.xml).

## Build

From the repository root:

```sh
java -version
./gradlew --version
./gradlew --no-daemon assembleDebug testDebugUnitTest lintDebug
./gradlew --no-daemon :app:dependencies --configuration debugRuntimeClasspath
```

Gradle downloads its checksum-pinned distribution and resolves dependencies on first use. Internet access is needed for dependency setup; the installed application has no Internet permission. The Gradle daemon criteria request Java 25.

## Disposable emulator

Use the Android SDK emulator and a compatible system image. The recorded Mac target was the ARM64 package system-images;android-37.0;google_apis;arm64-v8a. On another host select a supported architecture; that host/image combination is not verified by the recorded results. Create/start an AVD with the SDK's supported AVD tools, then check adb devices. Avoid running tests on a personal device.

```sh
adb devices
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb install -r app/build/outputs/apk/debug/app-debug.apk
./gradlew --no-daemon connectedDebugAndroidTest
```

These settings affect the selected emulator only. With multiple devices, select one explicitly using adb -s and the corresponding Gradle device configuration. Restore animation settings if reusing that device. No emulator SDK packages are installed by the prepared CI workflow.

## Synthetic use

Launch Coursework Planner from the emulator launcher. Add course DEMO101 / Software Design, then create an assignment with a title, date and priority. Change completion and inspect dashboard/filter changes. Course deletion is restricted while assignments reference it. The proposed steps illustrate supported use, not a separate automated course-creation demonstration.

## Troubleshooting

- Java daemon mismatch: ensure a Java 25 installation is discoverable, not only a Java 11 compiler.
- Platform missing: inspect the exact package listing; API level and package path are different concepts.
- License prompt: review terms and accept personally before installation.
- No connected device: start the disposable emulator and check adb devices.
- UI test transition errors: use the documented emulator animation configuration.
- Build/lint warnings: compare docs/verification.md; 36 lint warnings remain in the recorded baseline.

These commands were checked against scripts, installed metadata and official listings. That review does not establish a fresh emulator-suite execution or successful setup on a second computer.
