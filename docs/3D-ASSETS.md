# Campus 3D assets

The clean public clone uses the lightweight flat Yanyuan tabletop model in `app/src/main/assets/campus/`. It does not need a large 3D campus model and still supports photo memories with the neutral virtual-sky fallback.

## Optional PICO runtime campus asset

The Memory Stage provides an explicit campus-environment selector. Its 2D mode uses the lightweight flat campus GLB already shipped with the app:

`app/src/main/assets/campus/yanyuan-flat.glb` (about 1.1 MB)

Its 3D mode uses the optional local PICO runtime asset:

`assets/bundled-private/campus/yanyuan-v1-pico-runtime.glb`

A photo with GPS inside the Yanyuan boundary automatically opens in the 3D environment, centered on its recorded location. A photo without in-campus GPS starts in the neutral background, but the user can still choose the 2D map or 3D Yanyuan model for browsing. That manual environment choice never writes or invents a photo location; roam and locate remain disabled unless the photo itself has valid in-campus GPS.

When this file exists, Gradle automatically packages `assets/bundled-private/` into the APK. Use `-PrequireBundledCampusAssets=true` to make a local build fail fast if the asset is missing. Without it, the app still builds and the Memory Stage shows the photo over the neutral virtual sky.

PICO 6.3's Assimp loader does not dequantize the previous preview's normalized U8 `COLOR_0`. The runtime derivative therefore uses float32 RGBA vertex colors. It is generated offline from the separately retained no-Meshopt V1 source with `tools/prepare-v1-pico-preview.py`; the 39.4 MB source preview is kept under `assets/debug/campus/` and is not packaged. The current runtime derivative is approximately 54.2 MB.

The main Campus Stage's optional 3D preview additionally requires the private marker `files/preview-v1-3d` in the debuggable app's private files directory. The Memory Stage does not require that marker. It loads the runtime model lazily either when a selected photo has valid in-campus GPS (automatic 3D entry) or when the user explicitly selects 3D in the environment panel. The 2D flat map is loaded only when selected. Neither manual choice invents a photo location; locate and roam remain disabled without real in-campus GPS.

## Distribution boundary

Large 3D models, source exports and detailed build metadata are local-only and ignored by Git. The runtime GLB is not included in a clean remote clone. Do not commit it or upload it to Git LFS/public releases until its provenance, redistribution permission and attribution are explicitly approved. If other computers need the 3D memory experience, distribute the runtime asset separately through an approved release or private asset channel.
