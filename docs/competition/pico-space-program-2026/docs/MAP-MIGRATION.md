# CIKE Map → 此课 Space 迁移方案（v0.1）

更新时间：2026-12-06

## 已确认的网页结构

只读检查 Lenovo 主机 LOCAL_CIKE 当前 main 工作区的 dist 产物：
- 页面入口：LOCAL_CIKE/dist/map
- 当前 HTML 引入 13 个入口脚本和 29 个样式表。
- 2D 地图使用 Leaflet，并有自定义 campus-vector-map。
- 3D 校园地图使用 campus-3d-map.js、campus-3d-engine.js 和 Three.js。
- map-app.js 是地图页的 composition root，连接校区选择、地图、时间轴、搜索、建筑信息、课程/活动覆盖和详情导航。
- 已发现相关模块：map-building-info、map-event-overlay、map-search、map-exploration、map-location、map-course-overlay、map-shuttle-overlay、campus-map-registry、map-feature-registry 等。

这说明当前网页 Map 是一个较完整的功能系统，不适合在 6 天内逐模块重写。

## 推荐路线：先 WebView 迁移，再原生空间化

### Phase 1：保留现有 Map（最快出效果）
- 在 Kotlin Spatial app 中嵌入一个 Planar WebView 面板。
- 首先加载现有公开 Map 页面，验证学校/校区选择、搜索、建筑卡片、活动层和时间轴。
- WebView 作为 2D 地图 UI；不要把整个网页当成 3D 场景。
- 页面地址、登录、网络、cookie、定位权限、控制器/手势输入都要在 PICO 环境实测。
- 这一阶段的目标是让用户戴上头显后立刻能看到熟悉的校园地图。

### Phase 2：叠加原生 3D 沙盘
- 用当前燕园地图的建筑 ID、GeoJSON/轮廓和本地坐标作为空间索引。
- 选 1–3 栋真实建筑导出轻量模型，加载到原生 Spatial Volumetric 场景。
- 地图上的 building_id 与 3D entity 使用同一个稳定 ID。
- 选中建筑时，地图高亮与原生 3D 模型/信息面板同步。
- 2D 地图继续负责搜索和复杂信息；原生 3D 负责空间尺度、模型和交互。

### Phase 3：按使用价值原生化
优先原生化建筑选中、建筑卡片、图层开关、时间轴、照片记忆入口。账户、班车、室内地图、完整课程覆盖等不属于首版硬指标。

## 功能迁移分级

| 优先级 | 功能 | 首版策略 |
|---|---|---|
| P0 | 燕园地图视图 | WebView 先保留 |
| P0 | 建筑/地点搜索 | 先 WebView，随后原生化 |
| P0 | 建筑选中与高亮 | 共享 building_id，同步到 3D |
| P0 | 建筑信息卡片 | Spatial 附着/浮动面板 |
| P0 | 1–3 栋真实建筑 | 原生 3D 模型 |
| P0 | 沙盘视角重置、缩放、平移 | 原生控件优先，手势作为增强 |
| P1 | 活动点位与时间轴 | 先静态快照，再同步到 3D 锚点 |
| P1 | 照片记忆入口 | 从建筑卡片进入照片层 |
| P2 | 教室/室内地图 | 延后 |
| P2 | 班车、校园服务、天气 | 延后 |
| P2 | 多校区、账户、社区 | 延后 |

## PICO 平台可行性线索

PICO OS 6 的 Web 文档说明提供三种 Web Runtime：Web App Runtime、PICO Browser 和 WebView。WebView 用于在原生应用中嵌入网页；各运行时共享 Chromium 内核，支持标准 Web API、WebXR、Unified Web Rendering、Natural Interaction 和控制器输入。当前只有 Web App Runtime 支持 WebSpatial API。

因此，原生 Spatial app + WebView 作为第一阶段迁移路径有官方平台依据，但仍须用当前 Spatial SDK 6.3.4 的最小 PoC 验证 WebView 能否作为 Planar 面板正常显示、缩放和交互。

官方资料：
- PICO Web: https://developer.picoxr.com/document/web/
- PICO Spatial SDK 6.3.4 Release Notes: https://developer.picoxr.com/document/spatial-sdk/release-notes/

## 风险与验证清单

- WebView 在 Volumetric/Planar 容器中的宿主方式。
- WebView 中 Leaflet 地图的拖动、双指缩放、射线/控制器输入体验。
- 远程页面的网络访问、登录 cookie、本地存储和定位权限。
- 远程 WebView 的冷启动与页面资源加载时间。
- WebView 与原生 3D 场景的坐标、选中状态和导航桥接。
- 若远程页面网络不稳定，准备本地 GeoJSON + 原生 Compose/Spatial UI 降级方案。

当前结论：WebView 路线值得优先验证，但尚未完成 PICO 真机或模拟器运行测试。
