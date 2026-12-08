# Volumetric Map migration (experimental)

Worktree branch: `feature/volumetric-map`. Base: `a5bf157`. Main stays unchanged. SDK BOM: 6.3.4.

## Increment 1: Map container

- Use `DefaultWindowContainer` and PICO template manifest style `2` (Volumetric).
- Reuse existing `CampusStage`, `SpatialView`, entity model, building selection and information bubbles; add a volume-local pose and conservative pan/zoom bounds.
- Use native `Toolbar` with default viewpoint following, hosting the existing timeline and action bar. Keep the Stage-specific camera dock and table tracking only in the existing Stage path.
- Keep the current asset paths and data interfaces unchanged; use the checked-in lightweight GLB for first verification. No modifications to 3D assets.
- Experimental volume dimensions: 1.65 x 1.10 x 1.65 m, fixed world scale, initial map scale 0.98. These are trial values, not product requirements.
- Memory button intentionally disabled until the independently registered Memory Stage and navigation are connected. Existing HomeStage and MemoryStage remain in source.

## Acceptance before merge

1. Compile debug and run unit tests.
2. Run on PICO OS 6 emulator/headset: verify window launch in Shared Space, model and bubbles, selection/details, rotation/scale/reset, clipping, native toolbar on multiple viewpoints, timeline, account panel.
3. Test window resizing and whether HMD tracking is available in Shared Space. Physical table anchoring is not claimed for this volume.
4. Register separate Memory Stage, open and close it from Memory Album/Map, preserve map transform, selected building and timeline state when returning. Verify lifecycle and transition.
5. Coordinate with 3D asset integration team, review changes and merge only after acceptance. No public push without repository checks.

## Build evidence (2026-12-08)

- Project BOM: 6.3.4, declared in gradle/libs.versions.toml.
- Experimental API opt-in consistency check: PASS (no active experimental API opt-in markers).
- Offline assembleDebug and testDebugUnitTest with JDK 21: BUILD SUCCESSFUL.
- The current emulator process still runs the previously installed APK. The newly built APK has not been installed or relaunched; visual verification of opaque panels and the rounded toolbar remains pending.

## Opaque panels and native toolbar correction (2026-12-08)

- Project BOM is 6.3.4 (gradle/libs.versions.toml). Use the official 6.3.4 AttachmentPanelStyle overload for Entity-mounted panels; set Material.None and the designed corner radius before adding the component to an Entity.
- Keep app-owned panel fills opaque (0xFFF8FAFD) and clip the content root before painting its background. Both the building detail panel and account panel previously used alpha 0xF5, which was translucent.
- Keep PICO's native Toolbar, explicitly follow ViewPoint.All, disable its material, and set a 28dp corner radius with a matching clipped content root. Restore the original joined top/bottom corner treatment in the timeline and bottom bar.
- Official references: PICO Spatial SDK 6.3.4 release notes (AttachmentPanelStyle added), attachmentPanelComponent(style, ...), AttachmentPanelStyle, and Toolbar API.
