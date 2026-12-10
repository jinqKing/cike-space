# Private Yanyuan campus bundle

Place the separately approved Yanyuan preview assets in this folder:

- `yanyuan-v1-pico-runtime.glb` — PICO 6.3 runtime derivative, with float32 RGBA vertex colors; generated offline from the verified no-Meshopt V1 source using `tools/prepare-v1-pico-preview.py`
- `yanyuan-v1-scene.json` — scene/building metadata
- `yanyuan-v1-pico-preview.json` — source preview scale, offset and SHA-256 receipt
- `yanyuan-v1-pico-runtime.json` — runtime derivative size/hash receipt

The app includes this directory in the APK only when the build explicitly opts in with `-PrequireBundledCampusAssets=true` (or `-PincludeBundledCampusAssets=true`). The main Campus Stage then loads this model automatically; no runtime marker file is needed. This folder is deliberately ignored by Git: the campus model is an internal project asset and is not licensed for public redistribution by the current file-level license record. A public clone builds without it and uses the lightweight Yanyuan flat map. Do not upload an APK containing this model to a public GitHub Release until redistribution rights are cleared.
