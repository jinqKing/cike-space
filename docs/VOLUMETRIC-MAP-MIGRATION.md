# Volumetric Map migration (experimental)

Worktree branch: `feature/volumetric-map`. Base: `a5bf157`. Main stays unchanged. SDK BOM: 6.3.4.

## Increment 1: Map container

- Use `DefaultWindowContainer` and PICO template manifest style `2` (Volumetric).
- Reuse existing `CampusStage`, `SpatialView`, entity model, building selection and information bubbles; add a volume-local pose and conservative pan/zoom bounds.
- Use native `Toolbar` with default viewpoint following, hosting the existing timeline and action bar. Keep the Stage-specific camera dock and table tracking only in the existing Stage path.
- Keep the current asset paths and data interfaces unchanged; use the checked-in lightweight GLB for first verification. No modifications to 3D assets.
- Experimental volume dimensions: 1.65 x 1.10 x 1.65 m, fixed world scale, initial map scale 0.75. These are trial values, not product requirements.
- Memory button intentionally disabled until the independently registered Memory Stage and navigation are connected. Existing HomeStage and MemoryStage remain in source.

## Acceptance before merge

1. Compile debug and run unit tests.
2. Run on PICO OS 6 emulator/headset: verify window launch in Shared Space, model and bubbles, selection/details, rotation/scale/reset, clipping, native toolbar on multiple viewpoints, timeline, account panel.
3. Test window resizing and whether HMD tracking is available in Shared Space. Physical table anchoring is not claimed for this volume.
4. Register separate Memory Stage, open and close it from Memory Album/Map, preserve map transform, selected building and timeline state when returning. Verify lifecycle and transition.
5. Coordinate with 3D asset integration team, review changes and merge only after acceptance. No public push without repository checks.

## Build evidence

- Offline `:app:assembleDebug` with existing JDK 21: BUILD SUCCESSFUL. Kotlin compilation produced one existing MemoryStage warning; runtime and unit tests are not yet verified.
