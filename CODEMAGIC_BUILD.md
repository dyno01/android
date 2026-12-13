# Build Valky UI with Codemagic (no local terminal)

1. Extract the project and upload its contents into your existing ValkyNativeUI GitHub repository (or a new one if not created yet). `codemagic.yaml`, `app/`, `ci/`, `build.gradle`, `settings.gradle`, `gradle.properties` must be at its root. Keep Phonon Studio in its own repo. The existing GitHub Actions workflow is optional.
2. In Codemagic, add the new GitHub repository as an application, select the native Android or Other platform if asked, and use YAML configuration.
3. Choose Start new build, the branch containing the YAML, and **Valky Android APK (M2)**. This uses a Mac build machine only to compile Android Java; no Apple developer account, release keystore, or Android Studio on your Mac is needed.
4. Download `Valky-Lock-Studio-debug.apk` from Artifacts. Transfer it to your Android phone, allow installation from that source if required, then open Valky Lock Studio.
5. Optionally choose **Valky Android APK + Emulator Screenshots (Linux)** for the Android 35 smoke test, screenshots, frame timing and memory reports. Codemagic Linux X2 requires billing-enabled access. Do not choose it if you do not want paid usage. GitHub Actions is an alternative for emulator screenshots. Android emulators cannot run with nested virtualization on Codemagic Apple Silicon hosts.

The debug APK is signed automatically using the build machine's debug key. Future clean CI builds may have a different signing key; if an update fails for that reason, uninstalling the previous demo will erase its local preferences. Use a persistent developer-controlled signing key for an upgradeable preview later. No privileged permissions or ROM changes are required.

Validated locally: YAML parsing, shell syntax, six standalone Java state checks, and project archive integrity. The native performance overlay is available by long-pressing Back. Android SDK compilation and the cloud workflows have not been run in this environment. The emulator uses the Codemagic documented Ubuntu 24.04 `emulator-35` AVD; availability is checked before running. UI runtime results remain pending.
