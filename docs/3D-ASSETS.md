# Campus 3D assets

After `git lfs pull`, the standard build includes the public Yanyuan PICO assets in `assets/campus-runtime/campus/`. A lightweight build using `-PincludeBundledCampusAssets=false` uses the bundled flat map in `app/src/main/assets/campus/`.

## PICO runtime campus assets

The Memory Stage provides an explicit campus-environment selector. Its 2D mode uses the lightweight flat campus GLB already shipped with the app:

`app/src/main/assets/campus/yanyuan-flat.glb` (about 1.1 MB)

Its 3D mode uses the single PICO runtime asset.

`assets/campus-runtime/campus/yanyuan-v1-pico-runtime.glb`

A photo with GPS inside the Yanyuan boundary automatically opens in the 3D environment, centered on its recorded location. A photo without in-campus GPS starts in the neutral background, but the user can still choose the 2D map or 3D Yanyuan model for browsing. That manual environment choice never writes or invents a photo location; roam and locate remain disabled unless the photo itself has valid in-campus GPS.

## Default 3D tabletop

The main Yanyuan tabletop prefers the building-focused model in `assets/campus-runtime/campus/yanyuan-tabletop/`. A complete set contains `environment.glb` and the nine building files declared in `YanyuanTabletopModel`. The app attaches the environment first and loads the building regions sequentially. The set covers all 254 source building IDs, uses the source medium level of detail for architecture, and retains the original meshes for ordinary building components.

If the detailed set is incomplete or a model fails to load, the tabletop falls back to the single runtime GLB when it is available, then to the bundled flat map. The Memory Stage keeps its independent environment selection and uses the single runtime GLB for 3D.

PICO 6.3's Assimp loader does not dequantize the previous preview's normalized U8 `COLOR_0`. The runtime derivative therefore uses float32 RGBA vertex colors. It is generated offline from the separately retained no-Meshopt V1 source with `tools/prepare-v1-pico-preview.py`; the 39.4 MB source preview is kept under `assets/debug/campus/` and is not packaged. The current runtime derivative is approximately 54.2 MB.

The Memory Stage loads its runtime model when a selected photo has valid in-campus GPS or the user selects 3D in the environment panel. It loads the 2D flat map when selected. Locate and roam require valid in-campus GPS.

## Provenance and attribution

The eleven public GLBs are PICO derivatives of the Cike3D V1 Yanyuan release `0665d795e281dd8839d241696af9b34d3e8dfe1f3c726df174f9d260bc6b010f`, with Centennial Hall pass 12. Both exports use the preserved no-Meshopt source with SHA-256 `b0cb922845f2479b8395b15056bc87b1921d75ea0fb1a8468b0da7e8db1cbcc7`. The building-focused export contains 2,330,758 triangles across its ten files. Cike3D authored the model geometry using the [Yanyuan Digital Heritage Museum](https://pku-relics.yuancj.com/) as a visual reference for shape and proportions.

The project owner cleared the packaged derivatives for public distribution on 2026-12-11. Credit Cike3D for the original separable artwork under [CC BY-NC-SA 4.0](../LICENSES/CC-BY-NC-SA-4.0.txt). Map data © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright) under [ODbL 1.0](../LICENSES/ODbL-1.0.txt). The editable data and source attribution are in [data/odbl/yanyuan](../data/odbl/yanyuan/README.md). Original survey material, full source exports, and unpublished archive previews stay in local storage.
