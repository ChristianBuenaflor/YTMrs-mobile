# Native Android app

This Gradle project packages the Rust ytm-rs application in AndroidX GameActivity. It
builds an ARM64 APK; it is no longer the earlier YouTube Music WebView wrapper. YouTube
Music's ads are unchanged.

On Windows, install the Android SDK with NDK `27.1.12297006`, the Rust
`aarch64-linux-android` target, and LLVM with `libclang` under
`%ProgramFiles%\LLVM`. Then run:

```powershell
rustup target add aarch64-linux-android
.\gradlew.bat assembleDebug
```

The APK is written to `app\build\outputs\apk\debug\app-debug.apk`.

Android does not yet support changing the downloads folder or selecting files for
uploads and playlist covers. Chromecast and the system tray are also unavailable.
