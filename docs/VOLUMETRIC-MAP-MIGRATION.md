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
- Offline :app:assembleDebug and :app:testDebugUnitTest with JDK 21: BUILD SUCCESSFUL.
- Updated APK installed and launched on emulator-5554 at 10:44; app PID 9548. Default-state screenshot saved locally at qa-artifacts/volumetric-detail-fix-default.png.
- The emulator's standard ADB/mouse input did not exercise the PICO spatial gaze/pinch click path. The selected-building panel's live visual state and orientation still need headset or supported PICO spatial-input verification; they are not claimed as visually accepted.

## Building detail panel correction (2026-12-08)

- Root cause: the original detail panel was created with attachmentPanelComponent() while selectedBuilding == null. PICO's 6.3.4 API docs state that changes after the returned component is mounted on an Entity do not take effect.
- Fix: declare the detail card through the standard SpatialView(attachments = { AttachmentPanel(...) }) builder. Its composable content reads selectedBuilding and the selected timeline, and the attachment entity is retrieved by stable ID in initial.
- Volumetric orientation: attach PICO's native LookAtComponent with POSITIVE_Z, alignLocalUpToWorldUp = true, and setViewerAsTarget(). Keep manual Euler facing only for the legacy Stage path.
- The detail card keeps its opaque app-owned content surface and BOTTOM_CENTER anchor above the selected building.

## Opaque panels and native toolbar correction (2026-12-08)

- Project BOM is 6.3.4 (gradle/libs.versions.toml). Use the official 6.3.4 AttachmentPanelStyle API for panel material and radius. For stateful detail content, prefer SpatialView's AttachmentPanel builder; attachmentPanelComponent() is a one-shot factory once mounted on an Entity.
- Keep app-owned panel fills opaque (0xFFF8FAFD) and clip the content root before painting its background. Both the building detail panel and account panel previously used alpha 0xF5, which was translucent.
- Keep PICO's native Toolbar, explicitly follow ViewPoint.All, disable its material, and set a 28dp corner radius with a matching clipped content root. Restore the original joined top/bottom corner treatment in the timeline and bottom bar.
- Official references: PICO Spatial SDK 6.3.4 release notes (AttachmentPanelStyle added), attachmentPanelComponent(style, ...), AttachmentPanelStyle, and Toolbar API.

## Account panel facing correction (2026-12-08)

- Confirmed the Volumetric account overlay was still using the legacy manually calculated Euler faceViewer() path, while building details and map bubbles already used PICO's native LookAtComponent.
- Updated AccountOverlay.attach() to attach LookAtComponent with POSITIVE_Z, alignLocalUpToWorldUp = true, and setViewerAsTarget() for the Volumetric path. The manual Euler path remains only for the legacy Stage path; HMD position updates no longer overwrite the native Volumetric orientation.
- :app:assembleDebug and :app:testDebugUnitTest: BUILD SUCCESSFUL (2026-12-08). APK installed/launched on emulator-5554; app PID 17603; no Android crash-buffer match in the observation window. This is launch evidence, not a visual acceptance of the account panel in a PICO headset.
- The connected physical Android device is an OPPO phone, not a PICO headset; no headset was available for visual verification during this increment.

## Current action-bar implementation status (2026-12-08)

- 搜索 remains a disabled placeholder. 图层 now opens a native viewer-facing AttachmentPanel; course and activity bubbles can be hidden independently without mutating schedule data. The panel explicitly marks 3D model and photo-memory layers as unavailable in this app build.
- 回忆 is also disabled in the Volumetric Map-only increment: HomeVolume currently passes onMemory = {} and memoryAvailable = false. Memory/gallery source code exists but is not connected to this app entry or the Volumetric navigation yet.

## Native map layers (2026-12-08)

- Enabled the bottom-bar 图层 action and added a stateful SpatialView AttachmentPanel, mutually exclusive with the account overlay.
- Native Switch rows independently control course and activity map bubbles. Filtering is a pure projection over BuildingCounts; the schedule, timeline and building detail data remain unchanged. Turning both off removes all schedule bubbles; turning either back on recreates the corresponding markers.
- The panel reports the actual current asset boundary: this app build contains only yanyuan-flat.glb; 3D building assets and photo-memory navigation are not connected here, so those rows are informational rather than fake switches.
- Added unit coverage for both-on, each independently hidden, both-off, and empty counts. Updated the browser component preview with the interactive layer panel.

- Verification (2026-12-08): experimental API consistency check passed; offline JDK 21 :app:assembleDebug and :app:testDebugUnitTest succeeded. All 12 unit tests passed, including 4 new CampusLayerFilterTest cases (0 failures/errors).
- Updated APK installed/launched on emulator-5554 (app PID 20969); no Android crash-buffer matches in the observation window. UIAutomator confirms the native toolbar exposes a clickable 图层 control. ADB touch injection did not activate the PICO spatial control, so opening and toggling the native AttachmentPanel still requires supported PICO gaze/pinch or headset verification.
- Browser mock preview was exercised end-to-end: open/close panel, hide courses independently, hide activities independently, hide both, restore both; no console or page errors. The preview is not a substitute for PICO runtime interaction.

## M1 integration (2026-12-08)
The formal HomeVolume entry now enables building-name search and the Memory Album (图库), original-photo detail, local import and GPS marker linkage; no immersive transition or Stage is mounted. See SEARCH-MEMORY-INTEGRATION-DRAFT.md for the exact scope and verified limitations. The spatial-photo worktree is not merged.
