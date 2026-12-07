# Campus 3D assets

The public/default build uses the lightweight flat Yanyuan tabletop model in `app/src/main/assets/campus/`. It does not need the full 3D campus model.

Large 3D models and their detailed build metadata are kept locally in `assets/debug/campus/` and are ignored by Git. Their source provenance and redistribution permissions must be confirmed before they are placed in a public release or Git LFS. The internal handoff notes are kept beside those local assets, not in the public documentation tree.

To enable a local debug preview, obtain the approved preview GLB from the project asset owner, place it at `assets/debug/campus/yanyuan-v1-pico-preview.glb`, and follow `docs/DEVELOPMENT.md`. The opt-in build is `-PincludeCampus3d=true`; without the asset the default flat map remains available.
