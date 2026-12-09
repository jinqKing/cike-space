# Optional local Yanyuan 3D assets

This folder is intentionally local-only and ignored by Git. The public/default clone runs with `app/src/main/assets/campus/yanyuan-flat.glb`.

This folder retains local source and historical preview inputs. The old preview GLB is not the PICO 6.3 runtime asset because its normalized U8 vertex colors are unsupported by the loader.

The PICO runtime derivative is generated into `assets/bundled-private/campus/yanyuan-v1-pico-runtime.glb` with `tools/prepare-v1-pico-preview.py` from the retained no-Meshopt V1 source and the flat-campus frame JSON.

The main Campus Stage's optional 3D preview uses the runtime derivative and requires the `files/preview-v1-3d` marker in the debuggable app's private files directory. Memory Stage loads the same runtime asset automatically only for an in-campus GPS photo. No `includeCampus3d` Gradle property is used; Gradle packages `assets/bundled-private/` when the runtime GLB exists.

- `yanyuan-v1-pico-preview.glb` (historical 39.4 MB preview; not packaged directly)
- `yanyuan-v1.glb` (full model; optional for current preview code)
- corresponding scene/build metadata JSON files, if needed

These source and preview files remain local-only and are not included in public Git. The runtime GLB is also local-only; any future redistribution of a specific model must follow its separately documented asset rights and attribution.

Historical rollback assets are kept under the local-only ignored rchive/ subfolder. It includes the original 318 MB non-Meshopt V1 export and migration receipt. Earlier 62 MB sandbox model and its evidence are preserved in the local-only legacy project snapshot under qa-artifacts/archive/legacy-projects/. These are recovery inputs, not default runtime assets or public distribution targets.
