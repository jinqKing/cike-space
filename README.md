# Cike Space

**Cike Space** is an experimental PICO Spatial SDK application that brings a campus tabletop, campus activities/courses, and personal-memory exploration into a spatial interface. The project is an early prototype, not a production release.

## Modules

- `campus/`: tabletop map, building anchors, course/activity bubbles, timeline and HUD.
- `memory/`: local photo import, EXIF metadata parsing, gallery, map markers and memory-scene prototype.
- `account/`: local account/settings surface.
- `core/`: shared spatial and coordinate utilities.

The current default build uses the lightweight Yanyuan flat-campus model. Large optional 3D models and real photo QA samples are deliberately kept local and are not part of a normal clone/build.

## Quick start (Windows)

Clone with Git LFS installed, then run `git lfs pull` to obtain the flat map asset.

1. Install JDK 21, Android Studio and Android SDK Platform 35.
2. Open this folder in Android Studio, let it create the machine-local `local.properties`, and select JDK 21 as the Gradle JDK.
3. Or set `JAVA_HOME` and `ANDROID_HOME`/`ANDROID_SDK_ROOT`, then run:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

Install on a compatible PICO Spatial device (Android API 35+, ARM64):

```powershell
adb devices
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

See [Development setup](docs/DEVELOPMENT.md) for Windows/macOS/Linux instructions, environment checks, photo QA and optional 3D assets.

## Data and privacy

- Synthetic demo schedule data lives in `app/src/debug/assets/` and is only packaged in debug builds.
- User-imported photos and memory records belong in the app-private data directory on the device. They must never be copied into source control.
- Original photo QA samples belong in the local-only `qa-photo/samples/` directory. Their EXIF may contain GPS, timestamps and device metadata.
- QA screenshots and reports belong in `qa-artifacts/` and are ignored by Git.
- Optional campus 3D assets belong in `assets/debug/campus/`; they are excluded from Git and normal APK builds unless explicitly enabled.
- Never commit `local.properties`, signing keys, credentials, `.env` files or personal data.

See [Data layout](docs/DATA-LAYOUT.md) and [Public release checklist](docs/PUBLIC-RELEASE-CHECKLIST.md).

## Project status

This repository contains an active prototype. Some spatial interactions, device validation, full campus 3D integration and production memory-scene behavior remain under development. Do not treat mock/demo data as live campus information.

## License / 授权

Cike Space is an independent campus spatial-computing prototype; it is not an official product of Peking University, PICO, or any other institution. The Cike website and backend are separate projects and are not licensed by this repository.

- Original source code, technical documentation, build/test tools and synthetic demo fixtures: [Apache-2.0](LICENSE).
- OpenStreetMap-derived map databases, including the Yanyuan building hit geometry and [editable basemap](data/odbl/yanyuan/): [ODbL-1.0](LICENSES/ODbL-1.0.txt). © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright).
- Original, independently licensable map artwork and 3D models: [CC BY-NC-SA 4.0](LICENSES/CC-BY-NC-SA-4.0.txt), only when specifically identified. This does not restrict the underlying ODbL data.
- Cike name, logo and brand assets: all rights reserved. Third-party assets retain their original terms; unresolved assets are not granted a new license here.

See [LICENSE-SCOPE.md](LICENSE-SCOPE.md), [NOTICE](NOTICE), and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for exact file-level scopes. Private photos, raw survey material, local QA and uncleared large models are not distributed.
