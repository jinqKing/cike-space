# Optional local Yanyuan 3D assets

This folder is intentionally local-only and ignored by Git. The public/default clone runs with `app/src/main/assets/campus/yanyuan-flat.glb`.

For a local debug 3D preview, place the separately approved assets here:

- `yanyuan-v1-pico-preview.glb` (required by the opt-in preview build)
- `yanyuan-v1.glb` (full model; optional for current preview code)
- corresponding scene/build metadata JSON files, if needed

Then build with `-PincludeCampus3d=true`. The in-app preview also requires the `files/preview-v1-3d` marker in the debuggable app's private files directory. These model files remain local-only and are not included in public Git or the default APK. The owner has confirmed the current distribution boundary; any future redistribution of a specific model must follow its separately documented asset rights and attribution.

Historical rollback assets are kept under the local-only ignored rchive/ subfolder. It includes the original 318 MB non-Meshopt V1 export and migration receipt. Earlier 62 MB sandbox model and its evidence are preserved in the local-only legacy project snapshot under qa-artifacts/archive/legacy-projects/. These are recovery inputs, not default runtime assets or public distribution targets.
