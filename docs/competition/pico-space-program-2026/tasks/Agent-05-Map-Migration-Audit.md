# Agent 05 — CIKE Map 迁移盘点与 WebView 验证

## 目标
为“此课 Space”提供从现有网页 Map 到 PICO Spatial 的最快、最稳迁移方案。先保留现有地图体验，再针对头显做优化。

## 必读
- LOCAL_D_DRIVE/memory-castle-pico/AGENTS.md
- LOCAL_D_DRIVE/memory-castle-pico/PROJECT-BRIEF.md
- LOCAL_D_DRIVE/memory-castle-pico/ARCHITECTURE.md
- LOCAL_CIKE/AGENTS.md（只读）
- LOCAL_CIKE/dist/map（只读）
- LOCAL_CIKE/dist/map-app.js
- LOCAL_CIKE/dist/campus-vector-map.js
- LOCAL_CIKE/dist/campus-3d-map.js
- LOCAL_CIKE/dist/campus-3d-engine.js

## 当前已知线索
CIKE 当前 /map 页面入口位于 LOCAL_CIKE/dist/map。该 HTML 当前引入 13 个入口脚本和 29 个样式表；包括 Leaflet、自定义 campus-vector-map、Three.js campus-3d-map、建筑信息、活动覆盖、时间轴、搜索、校区选择等。

## 工作内容
1. 只读梳理现有 Map 的页面结构、核心交互、数据源和依赖。
2. 输出 P0/P1/P2 功能矩阵：P0 至少包括燕园地图、建筑选中、建筑信息、活动点位/时间轴；P1 包括室内地图/教室/班车/校园服务；P2 包括多校区/账户/社区等。
3. 验证 PICO OS 6 的原生 Spatial 应用中是否可以使用 Android WebView/Compose AndroidView 嵌入当前网页；优先做最小独立 PoC，产物只写 experiments/agent-05-map/，严禁修改 app/。
4. 比较三种路线：远程网页 WebView、打包本地静态网页、原生 Spatial UI + 本地 GeoJSON。给出首版推荐与后续渐进原生化方案。
5. 设计 Map 页面到 Spatial 的数据桥：school_id/campus_id/building_id、经纬度/局部坐标、GeoJSON、活动 anchor。不要复制账户或生产写权限。
6. 评估头显输入方式：射线/捏合、拖动、缩放、旋转、重置视角、返回沙盘。只提出能被实际 SDK 支持的交互。
7. 输出 REPORT.md、map-feature-matrix.md、接口/数据清单、WebView PoC 结果（若可行）和截图。

## 目录权限
只写 LOCAL_D_DRIVE/memory-castle-pico/experiments/agent-05-map/。LOCAL_CIKE 全程只读。不得修改 app/、生产网页、后端 API 或共享模型。

## 验收标准
- 能明确说明首版如何快速保留当前 Map。
- WebView 是否可行有代码/编译/运行证据；不能只引用文档。
- 给出 P0 迁移列表与不迁移列表。
