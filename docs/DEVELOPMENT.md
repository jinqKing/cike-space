# Development setup

## Supported baseline

| Component | Version / requirement |
|---|---|
| JDK | 21 |
| Gradle | Wrapper 8.14.3 |
| Android Gradle Plugin | 8.13.2 |
| Kotlin | 2.1.20 |
| Android compile/target/min SDK | 35 / 35 / 35 |
| PICO Spatial SDK BOM | 6.3.4 |
| ABI | `arm64-v8a` |

The Gradle Wrapper is committed. Do not install a separate Gradle version or depend on a developer's Gradle cache. The first build needs network access to resolve Google, Maven Central and the configured ByteDance/PICO artifacts.

## Windows

Install Android Studio, JDK 21 and Android SDK Platform 35. In Android Studio set **Gradle JDK** to JDK 21. Android Studio creates `local.properties` for the local SDK path; this file is ignored by Git.

For command-line builds, set environment variables (replace the example paths locally):

```powershell
$env:JAVA_HOME = 'C:\Path\To\JDK-21'
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:Path = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:Path"
java -version
.\scripts\check-env.ps1
.\scripts\build.ps1
```

## macOS / Linux

Install JDK 21 and Android SDK Platform 35, then set `JAVA_HOME` and `ANDROID_HOME` (or `ANDROID_SDK_ROOT`). Use the Unix wrapper:

```bash
chmod +x gradlew
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

## Build variants

Default build (recommended for a clean clone):

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

The default APK uses the small flat-campus asset and synthetic debug schedule. It does not require private photos or the large 3D model package.

Optional local PICO runtime model (requires the separately supplied local asset):

```bash
./gradlew :app:assembleDebug -PrequireBundledCampusAssets=true
```

Place `yanyuan-v1-pico-runtime.glb` at `assets/bundled-private/campus/`. When present, Gradle automatically packages `assets/bundled-private/` into the APK; `-PrequireBundledCampusAssets=true` is an optional fail-fast check. The asset is local-only and ignored by Git. A clean clone without it still builds and uses the neutral virtual-sky fallback in Memory Stage.

The main Campus Stage's optional 3D preview additionally requires a marker file in the debuggable app's private files directory:

```bash
adb shell run-as com.cike.space touch files/preview-v1-3d
```

Memory Stage does not require this marker; it lazily loads the PICO runtime GLB only when a selected photo has GPS inside the Yanyuan boundary. See [3D-ASSETS.md](3D-ASSETS.md) for model generation and distribution boundaries.

## Photo parser QA (optional)

Place local test samples and a manifest in `qa-photo/samples/`. Do not use personal photos unless the owner has explicitly approved their use for testing. Do not commit sample files: EXIF may contain precise GPS, capture time, camera model and device identifiers.

```powershell
.\gradlew.bat :app:assembleDebugAndroidTest "-PphotoSamplesDir=qa-photo/samples"
.\gradlew.bat :app:connectedDebugAndroidTest "-PphotoSamplesDir=qa-photo/samples"
```

A compatible connected Android 15+/PICO ARM64 test target is required for instrumentation tests. Unit tests do not require a device:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

## Install and inspect

```powershell
adb devices
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb logcat -s CikeYanyuan AndroidRuntime
```

Final spatial interaction, tracking, gaze/hand input and performance must be verified on a real compatible PICO headset. A generic Android emulator is not a substitute for spatial-device acceptance.

## Rebuild the flat campus map (optional)

The checked-in lightweight map asset is sufficient for a normal build. To regenerate it from the editable ODbL snapshot, install Python and the requirements in `tools/requirements-map.txt`, then run from the project root:

```bash
python -m pip install -r tools/requirements-map.txt
python tools/prepare-yanyuan-flat.py data/odbl/yanyuan app/src/main/assets/campus --font /path/to/your/Chinese-font.ttf
```

Use a lawfully installed font covering Chinese and Latin characters. Raster output can differ by font/Pillow version; building vertices must remain consistent with the source. Retain the OSM attribution in the texture and the About page. Do not distribute regenerated maps before applicable map review and source-rights checks.
