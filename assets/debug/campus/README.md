# Optional local Yanyuan 3D assets

This folder is intentionally local-only and ignored by Git. The public/default clone runs with `app/src/main/assets/campus/yanyuan-flat.glb`.

For a local debug 3D preview, place the separately approved assets here:

- `yanyuan-v1-pico-preview.glb` (required by the opt-in preview build)
- `yanyuan-v1.glb` (full model; optional for current preview code)
- corresponding scene/build metadata JSON files, if needed

Then build with `-PincludeCampus3d=true`. The in-app preview also requires the `files/preview-v1-3d` marker in the debuggable app's private files directory. Do not redistribute these files until source provenance, survey/data rights and model redistribution permission have been confirmed.
