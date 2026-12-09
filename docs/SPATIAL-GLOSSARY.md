# Spatial terminology / 空间计算术语表

This glossary establishes shared English–Chinese vocabulary for 此刻 Space (CIKE Space, pronounced Cǐkè Space). Use the English term and its Chinese counterpart when discussing design or implementation with developers and AI agents. Chinese translations below are project conventions, not necessarily official localized SDK labels.

## Approved product names / 已确认产品术语 (2026-12-07)

| Preferred English | 中文 | Usage |
| --- | --- | --- |
| 3D Campus Map / Campus Map / Map | 三维校园地图 / 校园地图 / 地图（校园沙盘） | Main campus experience; use Map in short labels and conversation. |
| Memory Album | 回忆相册 | Personal photo collection and browsing interface. |
| Memory Space | 回忆空间 | The immersive environment entered through a selected memory. |

These are the canonical product names for design discussions, documentation and new user-facing copy. Prefer Memory Album over Memory Gallery and Campus Map over campus sandbox. Tabletop describes the map's presentation, not its feature name. Existing internal names such as `memory`, `MemoryGalleryPanel` and `CampusStage` may remain; do not rename code solely for terminology. Product names are distinct from SDK container types. Keep the established Chinese labels.

## Containers and space modes / 容器与空间模式

| English | 中文约定 | Meaning and project example |
| --- | --- | --- |
| Spatial app | 空间应用 | The complete application, not a specific container type. 此刻 Space has one app and can use different containers. |
| WindowContainer | 窗口容器 | A bounded region for content; content outside its bounds can be clipped. |
| Planar | 平面窗口 | A primarily flat UI window, e.g. a gallery, activity list or settings. |
| Volumetric / Volume | 立体窗口（体积窗口） | A bounded 3D window with width, height and depth, proposed for the Campus Map. |
| Stage | 空间场景（舞台） | An unbounded spatial container for room-scale content or immersive experiences; not an entire app and not necessarily opaque to reality. |
| Shared Space | 共享空间 | Multiple apps can coexist in the user's environment. |
| Full Space | 独占空间 | The active app has exclusive spatial use; other apps' windows are hidden. Opening a Stage enters Full Space. |
| Mixed Stage | 混合现实场景 | Stage with real-world passthrough and virtual content. This is our current launch configuration. |
| Progressive Stage | 渐进沉浸场景 | Stage with adjustable balance between real and virtual environments. |
| Full Stage / StageStyle.Full | 全沉浸场景 | Stage style that disables real-world passthrough. Do not confuse it with Full Space. |
| Passthrough / VST | 视频透视 | Real-world view delivered through headset cameras. |
| Immersive experience | 沉浸式体验 | A product experience; does not by itself specify the SDK container or Stage style. |

## Position and reference frames / 位置与参考系

| English | 中文约定 | Meaning and project example |
| --- | --- | --- |
| Head-locked / camera-locked | 头部锁定（随头） | Fixed relative to the headset camera. Turn your head and the control moves with your view, remaining at roughly the same relative position. Our current bottom bar and timeline use this. It is not a type of Stage. |
| World-locked | 世界锁定（空间固定） | Fixed in a world coordinate frame; turning or moving your head changes where it appears in your view. |
| Window-relative | 窗口相对定位 | Controls maintain their position relative to the window, not the headset or a rotating model. A candidate for the Volume toolbar. |
| Viewpoint Following (`followViewpoints`) | 视点跟随 | Native window-associated controls can adapt to supported viewing sides; not camera-locked. Proposed for the Campus Map toolbar and subject to runtime validation. |
| Object-relative / object-locked | 物体相对定位（随物体） | Follows the referenced object, e.g. a building label follows its building when the map moves. |
| Wrist-locked | 手腕锁定（随手腕） | UI follows the tracked wrist; proposed for the experimental wrist timeline, not yet a production feature. |
| Anchor | 锚点 | A reference for placement/tracking; a camera anchor is different from a persistent spatial anchor. |
| Spatial anchor | 空间锚点 | A tracked reference in physical space. Persistence and supported modes depend on SDK/device capabilities. |
| Coordinate space / frame | 坐标空间 / 参考系 | The origin and axes relative to which positions and rotations are expressed. |
| Transform / pose | 变换 / 位姿 | Transform describes position, rotation and scale; pose normally means position and orientation. |
| Clipping | 裁切 | Content outside a container boundary is not displayed; important for labels and controls in a Volume. |

Example: turn your head to the left. A head-locked toolbar follows your view; a world-locked map stays where it was placed. Rotate only the campus model: a building-attached bubble rotates with the map, while a window-relative toolbar stays with the window. These are independent placement choices, not container types.

## Interaction and implementation / 交互与实现

| English | 中文约定 | Meaning and project example |
| --- | --- | --- |
| Tabletop campus map | 桌面校园沙盘 | Describes the presentation of the Campus Map; not the canonical feature name. |
| HUD (heads-up display) | 抬头显示层 / HUD | Information and controls presented in the user's view; not necessarily head-locked. |
| Toolbar / bottom action bar | 工具栏 / 底部操作栏 | Buttons for map, memories, reset and other actions. |
| Timeline | 时间轴 | Controls the selected time for course and activity information. |
| Attachment panel | 附着面板 | 2D UI attached to a 3D entity, e.g. a building bubble or detail card. |
| Entity / Component / System (ECS) | 实体 / 组件 / 系统 | Spatial scene object, its data or behavior configuration, and logic operating on entities. |
| SpatialView | 空间视图 | SDK interface for hosting spatial content in Compose. |
| Hit testing | 命中检测 | Determines what a ray or other interaction intersects. |
| Gaze / pinch | 注视 / 捏合 | Focus or pointing with gaze, confirmation with a pinch where supported. |
| Occlusion | 遮挡 | One object hides another along the viewing direction. |
| GLB | 二进制 glTF 模型 | Binary 3D asset format used by our campus assets. |
| State / navigation | 状态 / 导航 | Selected campus, map pose, timeline and memory selection; navigation controls which feature/container is shown. |

## Our current implementation vs proposal / 当前实现与建议

- Current (inspected on 2026-12-07): `Main.kt` creates one `DefaultStage`; `HomeStage.kt` composes `CampusStage` and `MemoryStage`, hiding the campus during memory immersion. AndroidManifest.xml sets stage style to Mixed (1).
- Current head-locked HUD: `campus/CampusControlDock.kt` attaches the timeline and bottom bar to `AnchorTarget.createCameraTarget()` with continuous tracking. It is independent of the map's transform.
- Proposed, not implemented: campus in a Volumetric window, Memory Album/settings in suitable bounded windows or panels, memories in a separate Stage. Consider window-relative controls for the campus instead of assuming head-locked HUD support in Shared Space. Preserve campus navigation state when returning.
- The terms Head-locked, World-locked and Window-relative describe placement; Volumetric, Planar and Stage describe containers; Shared Space and Full Space describe the system's space mode. Keep these three dimensions separate.
- True physical table anchoring, clipping, input, memory transitions and performance must be verified against the actual SDK and headset before implementation is accepted.

## References / 参考

- [Project architecture](ARCHITECTURE-v1.md)
- [Current Stage frontend specification](FRONTEND-SPEC-2D-STAGE.md)
- [Memory design](MEMORY-SPEC.md)
- [PICO container selection guide](../.agents/skills/pico-spatial-app-designer/design/container-selection.md)
- [PICO Spatial SDK guidance](../.agents/skills/spatial-sdk-guideline/SKILL.md)
- [PICO official developer documentation](https://developer.picoxr.com/zh/document/spatial-sdk/llm-resources-for-ai/)

SDK baseline inspected: Spatial BOM 6.3.4 (`gradle/libs.versions.toml`). This glossary describes concepts and project conventions, not a guarantee that every proposed feature is available in this SDK version.
