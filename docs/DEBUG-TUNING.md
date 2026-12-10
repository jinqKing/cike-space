# Exportable debug tuning

The debug build exposes **Account → Developer → Debug Parameters**. The controls adjust three runtime values immediately:

| Parameter | Range | Effect |
|---|---:|---|
| Campus model scale | 0.65–1.45 | Scales the map/model while preserving the current center |
| Panel scale | 0.75–1.35 | Scales the timeline, toolbar, selector, details and account panels |
| Activity bubble scale | 0.65–1.50 | Scales activity bubble panels and their spatial hit layout |

Values persist on the device. Use **Export Debug Config JSON** to write a versioned file named `cike-space-tuning-<timestamp>.json` directly into the device's `Download` folder through MediaStore. No storage permission or file-picker interaction is required.

## Apply an exported profile to a formal build

Copy the exported JSON from `Download` to the build computer, then run:

```powershell
.\gradlew.bat :app:assembleRelease `
  -PspaceTuningFile="D:\path\to\cike-space-tuning.json"
```

To include the separately supplied local Yanyuan PICO runtime model as well:

```powershell
.\gradlew.bat :app:assembleRelease `
  -PspaceTuningFile="D:\path\to\cike-space-tuning.json" `
  -PrequireBundledCampusAssets=true
```

macOS/Linux can use the same Gradle properties with `./gradlew` and an absolute POSIX path. The Gradle task copies the profile to `assets/config/space-tuning.json`; the app validates `schemaVersion` and parameter ranges before using it as the packaged default. If the profile changes between builds, the app resets previous device overrides to the new packaged defaults. If the file is malformed or unsupported, safe defaults are used.

Release builds do not expose the debug adjustment page. The imported values still apply as their initial defaults. The normal app reset gesture returns the map to its configured initial pose; Account → Developer → Restore Build Defaults resets the debug profile while in a debuggable build.

## Profile format

```json
{
  "schemaVersion": 1,
  "app": "com.cike.space",
  "exportedAt": "2026-12-10T00:00:00Z",
  "settings": {
    "modelScale": 1.0,
    "panelScale": 1.0,
    "bubbleScale": 1.0
  }
}
```

Do not edit exported values outside the supported ranges. The build task does not upload or publish the profile.
