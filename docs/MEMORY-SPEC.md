# CIKE Space — 回忆空间设计与实现规范 v1
状态：产品交互已确认；按阶段实现。日期：2026-12-06。
总架构：[ARCHITECTURE-v1.md](ARCHITECTURE-v1.md)；公共设计：[FRONTEND-SPEC-2D-STAGE.md](FRONTEND-SPEC-2D-STAGE.md)。
交互基准：[独立 Memory 预览](memory-preview/index.html)；解析基础验收：[PHOTO_QA.md](PHOTO_QA.md)；开发分工：[MEMORY-IMPLEMENTATION.md](MEMORY-IMPLEMENTATION.md)。
2026-12-07 调试版更新：底栏按模式精简，地图模式为搜索、图层、回忆、复位、账户；回忆入口打开图库即变为地图，进入照片空间后仍可从地图返回，保留图库、照片和账户。原六项沉浸功能仍是后续规划，未实现的漫游、环境、定位暂不占常驻栏。默认展开，品牌 Icon 收缩后置。

## 1. 产品主流程
校园沙盘 → 底部「回忆」 → 同时打开悬浮图库与地图照片图层 → 选择任意照片 → 沙盘围绕拍摄点放大、环境过渡 → 全沉浸校园 → 自由漫游/调出图库/切换回忆 → 返回原沙盘。
两个入口必须调用同一 enterMemory(memoryId)；图库不是独立的沉浸空间。无 GPS 照片仍可从图库进入通用照片空间，不捏造拍摄点。
## 2. 沙盘回忆模式
- 复用现有底部 Bar「回忆」入口（未集成时提供接线事件），一次点击同时打开/关闭图库和照片图层。保留原沙盘时间轴及其他组件，不增加右上角入口。
- MemoryGalleryPanel：普通正对人的悬浮平面窗口，可略靠右；使用 PICO 原生滚动、图片、Button、Tab/筛选控件。顶部「回忆图库」及导入、关闭；网格照片保持比例；全部/时间/地点筛选，沉浸中可增加「附近」。支持加载、空、无 GPS、解码失败状态。主动打开时面向用户，之后空间位置稳定，不持续贴脸跟随。
- MemoryMarkerLayer：在 2D/3D 沙盘中的实际拍摄点显示小型缩略图，不使用照片所拍建筑中心代替 GPS。标记与照片以 memoryId 关联。相近地点可聚合为叠放缩略图及数量，展开该组后再选择具体照片；不能把不同拍摄点写成同一坐标。
- 地图与图库选中/悬停状态联动，悬停只高亮，确认才进入。不能仅凭凝视自动进入。选中当前照片时可切换照片信息而不重建环境。
- 图库不重复读取原始照片；按需读取缩略图、限制解码尺寸；导入完成刷新同一数据源。

## 3. 全沉浸空间（已确认）
环境为真实尺度校园，照片是空间中的锚定内容，不是背景壁纸。优先使用现有燕园 GLB，保留头部追踪，允许自然走动、虚拟移动和转向；视觉模型不等于可行走模型。
初次进入时隐藏沙盘、其时间轴与普通 Bar；默认展示照片、校园环境与下方单行模式 Bar。图库通过 Bar 随时调出，默认关闭（是本轮对未指定初始状态的建议，可后续验收调整）。
| 控件 | 职责 | 阶段 |
|---|---|---|
| 沙盘 | 返回进入前的视角、模式、图库状态 | M2 |
| 图库 | 同一个 MemoryGalleryPanel，全部/附近/时间/地点 | M1/M2 |
| 漫游 | 选择移动目标、确认/取消；连续移动后置 | M3 |
| 照片 | 显隐、原片/立体、景深；只启用实际能力 | M2/M4 |
| 环境 | 2D地图/3D校园/通用背景；白天/黄昏/夜晚 | M2；季节/天气/环境音后置 |
| 定位 | 返回当前照片的拍摄点；未定位时禁用 | M3 |
无常驻「下一张」；在图库选择任意照片，系统判断目标位置，复用传送。原六项能力作为规划；调试版只展示已可用的控件，分阶段未实现的控件不占常驻位置，不用无效回调伪装功能。若后续自动淡出 Bar，必须有明确唤出机制，退出一直可达。
M2 环境切换复用已有资产：2D 使用 `yanyuan-flat.glb`，3D 使用 `yanyuan-v1-pico-runtime.glb`。照片 GPS 命中燕园时默认以拍摄点进入 3D；无 GPS 或不在燕园时默认通用背景，但仍可手动浏览燕园 2D/3D。手动选择环境不写入、不推断照片 GPS；定位/漫游仅对真实有效的燕园坐标开放。
照片固定在世界坐标；图库打开时不得为了排版平移真实锚定照片。默认保留拍摄画面完整比例、适当距离、可读日期/地点。深度可调，原始照片永远可恢复。

## 4. 空间转换与漫游
统一 SceneTransition（公共能力，非 Memory 专属）：准备目标 → 选择合适过渡 → 提交场景/位置 → 结束/失败回滚。禁止重复进入，资源未就绪时保留当前环境、显示加载和取消；异步加载失败保留旧场景。避免强制旋转/连续加速用户视角；保留头部追踪。
- 沙盘 → 沉浸：以目标 CampusLocal 为锚点，缩放/平移沙盘，最后淡入真实尺度环境及照片；反向返回恢复状态。建议视觉过渡约 1.2–1.8 s，实际舒适度验收后定。
- 同一位置：照片淡出/淡入，环境不动。
- 同校园不同地点：近距离短过渡、远距离淡出/换位/淡入；复用已加载场景资产，不重新加载整个 GLB。位置阈值由真机测试确定。
- 跨校园：先预加载目标环境，再过渡；无模型或全景时明确显示通用空间。
- 漫游：优先安全的注视/指向地面＋捏合确认传送，不依赖手柄；实时设备能力为准。自然走动由头显追踪；连续漫游与舒适模式后置。验证地面高度、可行走区域、碰撞，禁止落入水面/穿墙；现实安全边界由平台控制，不绕过。
- 场景坐标：WGS84 → CampusLocal（真实米制）→ StageWorld；沙盘缩放只是渲染变换。拍摄点与照片呈现锚点应区分，照片距用户的合理位置由位姿及显示布局共同确定。

## 5. 技术实现选择与能力边界
SDK 版本以工程为准（总架构记录 6.3.4）。参考 PICO 官方 https://developer.picoxr.com/zh/document/spatial-sdk/llm-resources-for-ai/ 与本地 SDK Skill，实际代码前查证 API、设备支持、权限和样例。
| 能力 | 优先技术/候选 | 备注 |
|---|---|---|
| 沉浸环境 | Stage / Full Space / StageStyle.Full | 使用实际 SDK 支持的沉浸样式，不另建 Unity 项目 |
| 图库、Bar | PicoTheme + SpatialUI + Planar/空间面板 | 原生 Button、Text、列表、选择控件优先 |
| 沙盘缩略图 | Entity/AttachmentPanel 或原生等效锚定组件 | 图像解码缓存、碰撞/命中与语义 |
| 传送 | TransformComponent + SDK 支持的补间/材质动画 | 动画控制公共化，先验证再用 |
| 校园场景 | 现有 GLB、天空/IBL | 不复制模型仓库；按统一资产接口消费 |
| 原片 | 纹理平面或 SDK 图片控件 | 保持正确 EXIF 方向、比例 |
| 立体照片 | StereoImage（核实输入格式）；或深度纹理 Mesh | StereoImage 是显示能力，不等于自动生成深度 |
| 深度生成 | 先离线测试 Depth Anything 等模型，或经过验证的设备原生能力 | 单图仅近似深度，限制视差、处理遮挡，保留原片 |
| 扩展 | Portal、3DGS、Seedance 等 | 后置实验；公开 API、输出格式、权限、成本需另核验 |
GPS 和 GPSImgDirection 不能推出完整相机六自由度位姿。区分真北/磁北、方向缺失、定位误差；手动校准作为回退。AI 补全属于生成内容，不标记为真实历史。原片、GPS 默认本地私有保存；云端处理需单独授权，不在日志/公开证据暴露。
## 6. 模块与合同（按功能 package，不新增 Gradle module）
| 模块 | 输入与输出 | 不负责 |
|---|---|---|
| memory/exif（已有） | File → PhotoReadResult(metadata,warnings) | UI、校园定位 |
| memory/importer（已有） | Uri 列表 → PhotoImportResult；注入 repository、resolver | 场景渲染 |
| memory/repository（已有） | list/find(UUID)、本地 MemoryRecord | 图片空间化 |
| memory/location（已有） | GPS → CampusLocation?；生产接入公共校园坐标服务 | 自造坐标系 |
| memory/gallery | MemoryGalleryPanel(items,filter,selectedId,callbacks)；复用现有导入入口 | 传送、直接读数据库 |
| memory/marker | MemoryMarkerLayer(锚点、缩略图引用、选择事件) | 计算独立 GPS 体系 |
| memory/pose | 原始元数据、校准点 → 拍摄位姿及可信度 | 渲染 |
| memory/spatializer | 原片 → 可选深度图/左右眼/网格派生资产 | 原片覆写、上传默认开启 |
| memory/scene | ImmersiveMemoryStage 只装配；SpatialPhotoLayer 锚定图片；MemoryBar 发出六类事件 | 资产加载算法、传送细节 |
| campus/environment | CampusEnvironment（共享 GLB/全景资产与环境状态） | 图库、照片导入 |
| campus/locomotion | 移动目标校验、漫游事件、地面/碰撞 | 图库业务 |
| core/transition | SceneTransition（目标、状态、取消、回滚） | 照片解析、具体 UI |
保留现有 package 路径和 UUID；不另建平行 MemoryRecord 或解析器。新增 UI 使用轻量展示数据，可由现有记录映射得到，不直接在 Composable 访问文件或网络。共享状态最少包含 selectedMemoryId、galleryVisible、sceneMode、transitionStatus、photoDisplayMode；原沙盘状态作为返回快照。主 Stage 由集成人员统一接线。接口示意而非已编译 API，实际按现有代码适配。
## 7. 分阶段交付
M0 解析与数据契约（现有基础，核验而非重写）→ M1 图库＋地图缩略图 → M2 最小沉浸＋双入口传送/返回 → M3 漫游＋跨照片位置切换＋定位 → M4 立体化 → M5 环境增强。每一阶段独立验收、保留降级路径。
优先做 M1 和可独立验证的 M2；M3/M4 并行小实验但不阻塞 M1。详细任务见 MEMORY-IMPLEMENTATION.md。所有原生 UI 优先 PICO 原生控件，设计预览只是参考。

## 8. Volumetric M1 接入（2026-12-08）
当前正式入口为 HomeVolume。底栏「回忆」→「图库」及 GPS 照片标记；照片详情可进入独立 Memory Stage。图库使用原生响应式 AttachmentPanel，原始照片与示例分离，无 GPS 不捏造地点。详见 SEARCH-MEMORY-INTEGRATION-DRAFT.md。

## 9. M2 Full Space 场景与窗口显隐（2026-12-08）
- Memory 使用 `StageStyle.Full`。按 PICO 官方定义，Full 会关闭真实环境 VST，因此不能把「保留真实房间透视」当作 Full 的兜底；若产品要显示真实房间，应另行选择 Mixed/Progressive，并重新验收整体体验。
- 当前 Full 的通用兜底使用 MemorySkybox 虚拟背景，不创建六面墙/地板/天花板的近距离房间。无 GPS、GPS 不在燕园范围、GLB 缺失或加载失败时，只展示通用背景与照片，不虚构拍摄位置；燕园 GLB 仅在 GPS 匹配且加载成功时启用。
- `mainApp` 持有跨 WindowContainer / Stage 的 `memoryStageOpen` 状态。Memory Stage onstage 时 `HomeVolume` 将 `CampusStage.visible` 设为 false；Stage 关闭（应用内「沙盘」或系统关闭/返回）后恢复。HomeVolume 不清空图库、当前照片或分组选择，返回时恢复原图库详情与沙盘状态。
- Stage 的容器状态使用当前 SDK 的 `LocalSpatialContainerStateManager.isOnstage` 监听；`openStage` 成功回调作为即时隐藏信号，容器状态用于覆盖系统关闭路径。
- 本轮模拟器验证仅覆盖编译、单元测试、安装与进程启动；空间背景视觉、Stage 开关交互、真实头显舒适度及 SpatialML NPU 仍须在 PICO 真机验收。
