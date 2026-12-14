# Compass (native Android, Kotlin + Jetpack Compose, Material 3)

## Open it
1. Unzip, then in Android Studio: **File > Open** and pick the `CompassAndroid` folder.
2. Wait for Gradle sync (it downloads Gradle 8.9 and the libraries). If Android Studio offers to upgrade the Android Gradle Plugin, you can accept.
3. Plug in a **real phone** (USB debugging on) and press Run. Emulators have no compass sensor.

## Features
- Material 3 UI: wallpaper (dynamic) colors, tonal cards, tabular numerals, custom-drawn tick ring and arrow needle
- Shortest-path angle + spring damping (no backwards spin at 359 -> 0)
- Tick sound + haptic every 5 degrees, accent at E/S/W, strongest pulse + chime at North, mute button
- Settings: wallpaper colors, 5 theme colors, Light / Dark / Auto, sound and haptics, developer card, check for update
- Update popup on app start: Download & install, View notes, Later

## Where to change things (`app/src/main/java/com/raihan/compass/`)
| What | File |
|---|---|
| Developer name, lines, GitHub link, update repo | `AppConfig.kt` |
| The 5 theme colors | `AppSettings.kt` (`SEEDS`) |
| Spring feel, tick spacing, snap zone | top of `CompassScreen.kt` |
| Dial and needle drawing | `CompassDial.kt` |
| Sounds | `app/src/main/res/raw/*.wav` |
| App version | `app/build.gradle.kts` (`versionCode`, `versionName`) |

## Releasing an update
1. In `AppConfig.kt`, set `UPDATE_REPO_NAME` to your real GitHub repo.
2. Raise `versionCode` and `versionName` in `app/build.gradle.kts` (for example `1.1.0`).
3. In Android Studio: **Build > Generate Signed App Bundle / APK > APK**. Always sign with the same key.
4. On GitHub, create a Release with tag `v1.1.0`. Write the "what's new" text in the description (this is what **View notes** shows) and attach the `.apk`.
5. When users open the app, the update popup appears.

"Download & install" opens the APK link, Android downloads it, and the user taps the file to install.
