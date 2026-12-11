# Private Yanyuan campus bundle

This folder holds local archived Yanyuan files.

- `yanyuan-v1-pico-runtime.glb` — PICO 6.3 runtime derivative, with float32 RGBA vertex colors; generated offline from the verified no-Meshopt V1 source using `tools/prepare-v1-pico-preview.py`
- `yanyuan-v1-scene.json` — scene/building metadata
- `yanyuan-v1-pico-preview.json` — source preview scale, offset and SHA-256 receipt
- `yanyuan-v1-pico-runtime.json` — runtime derivative size/hash receipt

Standard builds use the approved derivatives under `assets/campus-runtime/`. Git ignores the local archives listed here. See [Campus 3D assets](../../../docs/3D-ASSETS.md) for the public asset set and license scope.
