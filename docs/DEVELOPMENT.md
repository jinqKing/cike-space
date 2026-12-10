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

The default APK includes the Yanyuan offline map, building index and public-event snapshot. It fetches the current campus registry, campus map geometry and event index over HTTPS; successful non-Yanyuan downloads are cached for later offline use. A first-use offline Yanyuan install still opens with its bundled snapshot. Other campuses need a successful first network load. See [Campus Data](CAMPUS-DATA.md).

The default build does not include the 54.2 MB local-only PICO runtime model. To opt in for a local test build (the file must already exist at `assets/bundled-private/campus/yanyuan-v1-pico-runtime.glb`):

```powershell
.\gradlew.bat :app:assembleDebug -PrequireBundledCampusAssets=true
```

The model is included only when `-PrequireBundledCampusAssets=true` or `-PincludeBundledCampusAssets=true` is explicitly supplied. The asset is ignored by Git and is not licensed for public redistribution by the current file-level license record. Do not upload an APK containing it to a public Release until redistribution rights are cleared. Without it, Yanyuan uses the bundled lightweight flat map; other campuses use online/cached GeoJSON vector maps.

The main Campus Stage no longer requires a private marker file to activate the packaged PICO runtime model. Memory Stage retains its own staged model-loading behavior. See [3D-ASSETS.md](3D-ASSETS.md) for model generation and distribution boundaries.

## Debug tuning profile

In a debuggable build open **Account → Developer → Debug Parameters**, adjust model/panel/activity-bubble scale and export `cike-space-tuning.json`. Inject it into a formal build with:

```powershell
.\gradlew.bat :app:assembleRelease `
  -PspaceTuningFile="D:\path\to\cike-space-tuning.json"
```

Add `-PrequireBundledCampusAssets=true` only for a local build that intentionally includes the private 3D model. Full steps and the versioned schema are in [DEBUG-TUNING.md](DEBUG-TUNING.md).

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
