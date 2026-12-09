# Private Yanyuan campus bundle

Place the separately approved Yanyuan preview assets in this folder:

- `yanyuan-v1-pico-runtime.glb` — PICO 6.3 runtime derivative, with float32 RGBA vertex colors; generated offline from the verified no-Meshopt V1 source using `tools/prepare-v1-pico-preview.py`
- `yanyuan-v1-scene.json` — scene/building metadata
- `yanyuan-v1-pico-preview.json` — source preview scale, offset and SHA-256 receipt
- `yanyuan-v1-pico-runtime.json` — runtime derivative size/hash receipt

The app Gradle build adds this directory to the main APK assets when the GLB is present, so the installed app does not download the campus model. This folder is deliberately ignored by Git: the campus model is an internal project asset and is not licensed for public repository redistribution. A public clone still builds and uses the truthful neutral fallback until the approved bundle is provided locally. Use `-PrequireBundledCampusAssets=true` for a release build that must contain the campus model.
