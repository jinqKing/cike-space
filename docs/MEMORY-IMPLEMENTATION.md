# Memory 独立开发任务与现状审查
适用正式仓库 cike-space-app；设计基准 [MEMORY-SPEC.md](MEMORY-SPEC.md)。

自 2026-12-11 起，回忆空间的燕园运行 GLB 随标准构建打包。当前入口默认加载燕园 3D，有燕园 GPS 时对准拍摄点，其余照片使用模型原点。背景采用内向球面。下文关于默认通用背景、本地资产和远端克隆的描述记录当时状态。 [当前资产路径和授权](3D-ASSETS.md)

## 现有基础审查（2026-12-06）
实际读取了 exif、importer、repository、location、ui 源码、PHOTO_QA.md 以及已有 photo-qa 测试报告。
| 部分 | 结论 | 接下来 |
|---|---|---|
| ExifMetadataReader / PhotoMetadata | 保留；AndroidX ExifInterface 已读取 GPS、高度、精度、时间/时区、方向、焦距等，缺值可空并返回 warnings | 不手写通用 EXIF 解析；导入时保持原始值 |
| PhotoFileFormat / LivePhotoIdentifiers | 保留；JPEG/HEIC/DNG 签名验证、Apple 静态图/MOV content ID 配对 | 当前不拓展格式；图库验证实际解码能力，DNG 元数据成功不等于可显示 |
| PhotoImporter | 保留；IO 协程、原件临时复制、注入 resolver、保存及清理 | 后续图库复用，不新建导入链路；处理批次大小、解码/存储失败 |
| MemoryRepository / JSON | 保留；UUID、私有 noBackupFilesDir、原件、metadata.json、原子移动 | 不另建数据库；单记录损坏隔离、缩略图缓存、用户校准持久化可按需扩展，保持 v1 可读 |
| CampusLocationResolver | 接口合适；Mock 使用近似矩形及临时原点、无建筑级匹配 | 不作为正式定位；生产注入校园统一坐标服务，重新从原始 GPS 解析旧 Mock 记录，保留来源/可信度 |
| MemoryImportPanel | 原生按钮、系统文件选择器，当前仅显示数量/结果，并内建 Mock resolver | M1 提取导入交互复用，图库从共享数据读取，resolver 由集成方注入；不要直接用其作为最终图库 |
| HomeStage | 目前仅挂载 MemoryImportPanel | 本轮不覆盖主入口，后续通过回忆入口接线 |
历史本机 QA 曾运行照片解析与合成回归用例；原始照片、EXIF 明细、仪器日志和解析报告均属于本地测试材料，不纳入公开仓库。历史报告不能证明所有图片格式的渲染、真实定位、沉浸运行或当前修改后重新测试。
没有发现必须重写解析器的架构问题。M0 先冻结现有数据合同，文档纠正 Mock/生产边界；不要为重构而重构。

## M2 集成补充（2026-12-08）
- `Main.kt` 统一持有 Memory Stage 与 HomeVolume 之间的可见性状态；Stage 进入 onstage 后将 `CampusStage.visible=false`，应用内关闭或系统关闭/返回后恢复。HomeVolume 保留图库打开状态、当前照片及分组选择，不在进入 Stage 成功后调用 `closeGallery()`。
- `MemoryStage.kt` 不再创建近距离六面房间。`StageStyle.Full` 的通用兜底始终启用 MemorySkybox 与虚拟光照；照片 GPS 命中燕园时默认加载并对准 3D 校园模型；无 GPS/范围外时默认通用背景，但环境面板允许手动选择已有的 2D/3D 燕园资产用于浏览。照片原件仍可独立显示，手动选择不改变照片定位事实。
- PICO Spatial SDK 6.3.4 的 `LocalSpatialContainerStateManager.isOnstage` 用于检测系统关闭路径；`SpatialNavigator.closeStage()` 负责应用内返回。API 依据项目缓存的 6.3.4 AAR 编译，并对照官方 Stage/空间状态文档。
- `MemoryCampusEnvironment` 使用可选本地资产 `assets/bundled-private/campus/yanyuan-v1-pico-runtime.glb`。原 39.4 MB 预览 GLB 的 normalized U8 `COLOR_0` 不被 PICO 6.3 Assimp loader 支持；从本地保留的无 Meshopt V1 源重新生成 54.2 MB float32 RGBA 运行时版本。`Entity.loadSuspend` 通过 SpatialView 初始化时启动的懒加载协程执行：选中照片有燕园 GPS 时自动请求 3D；无 GPS 时不自动加载，但用户可在环境面板主动选择 2D/3D，仍不写入或推断拍摄位置。
- 运行时资产与原始/旧预览模型均为本地忽略文件，不进入 Git。干净远端 clone 不含该 GLB 时仍可编译，Memory Stage 会保留照片并回退到虚拟天空；如需让其他电脑显示燕园模型，须另行提供经确认可分发的 runtime GLB（例如独立 release/LFS），不能只同步源码。
- 2026-12-08 PICO 6.3.0 x86_64 模拟器回归：无 GPS 合成照片显示虚拟天空与原片；合成燕园 GPS 被解析并命中校园，runtime GLB 成功加载并显示建筑环境；点击「沙盘」返回后地图、图库和照片选择状态恢复。测试照片与导入记录已从模拟器清理，原有照片记录保留。
- Spatial inventory / Contract 覆盖 15/15，未解决声明 0；Project Audit 通过；校园基础、图库、GPS Memory、无 GPS Memory 四个运行时场景均通过对应 Contract 节点审计。`:app:testDebugUnitTest` 18/18 通过，`:app:assembleDebug` 通过，更新安装及重启后未发现应用崩溃。
- 本轮仅完成模拟器验收，不等同于 PICO 真机视觉/舒适度验收；`StageStyle.Full` 仍关闭真实环境透视，当前兜底是虚拟天空，不是现实房间透视。

## M2 生命周期与 2D/3D 环境切换（2026-12-09）
- 根因：原「沙盘」按钮直接调用 `closeStage()`，没有经过 `MemorySession.returnToEntry()`；系统关闭 Stage 时，`Main.kt` 只恢复 HomeVolume 可见性，没有清空 `MemoryStage` 内的 `remember` 状态。Stage 内容若被保留，旧 `selectedId` 会使重入请求被 `session.immersive` 守卫忽略；请求 effect 原先也没有把 Stage 再次 onstage 作为触发键。
- 修复：`Main.kt` 将 `isOnstage` 传入 `MemoryStage(stageActive)`；Stage 从 onstage 到 offstage 时取消照片生成/环境加载任务，清空选中照片、派生图、图库分组、漫游/环境面板和过渡状态；`mapRequest` effect 同时以 `stageActive` 为键，因此即使重入使用同一个 Bundle/请求对象也会重新处理。应用内「沙盘」先执行 380 ms 返回过渡并提交 session reset，再关闭 Stage；系统返回/关闭走 offstage reset。
- 2D/3D 切换位于现有「环境」面板，不新增底栏入口或重做背景。2D 使用 `asset://campus/yanyuan-flat.glb`；3D 使用 `asset://campus/yanyuan-v1-pico-runtime.glb`。两者都在 Stage 初始时检查资源可用性，按需加载并缓存。
- 照片 GPS 在燕园范围内时默认 3D 并以拍摄点为中心；无 GPS 或范围外时默认通用背景，但用户仍可手动选择燕园 2D/3D 作为浏览环境。手动选择不会伪造 GPS，定位和漫游仍要求照片有真实的燕园坐标。
- 2026-12-09 构建与资产核验：APK 包含 `assets/campus/yanyuan-v1-pico-runtime.glb`（54,190,220 bytes）及 `assets/campus/yanyuan-flat.glb`（1,135,100 bytes），与本地源文件 SHA-256 一致；DEX 中可检索到 `MemoryCampusMode`、`resetForStageExit` 和 `YanyuanMemory2DMap`。`:app:testDebugUnitTest` 19/19 通过，`:app:assembleDebug` 通过，Spatial accessibility project audit 0 error / 0 warning。
- 2026-12-09 PICO 6.3.0 x86_64 模拟器部署回归：通过 `pico-cli app install --replace` 原位替换 APK，没有清除数据；原有 2 条本地 Memory 记录仍在。首次 ADB 启动出现一次 `ApplicationExitInfo reason=ANR`（startup state=empty）；第二次启动后 `app watch-crash` 连续监测 45 秒无崩溃，之后 5 轮 Stage 进出测试期间 PID 11845 持续运行，未出现新的 ANR/FATAL。
- 2026-12-09 生命周期验收：对同一张 `CIKE-QA-NO-GPS.jpg` 连续完成 5/5 次「进入回忆空间 → 沙盘退出 → 返回校园图库详情」。每轮重入均恢复同一照片、无 GPS 提示与 Memory Stage；每轮退出后校园地图可见，图库详情及「进入回忆空间」入口恢复。无 GPS 不触发虚假定位，漫游/定位按钮保持 disabled。
- 2026-12-09 环境切换验收：无 GPS 照片进入后默认通用背景；环境面板可手动切换 2D 与 3D。运行日志确认 `yanyuan-flat.glb` 与 `yanyuan-v1-pico-runtime.glb` 均实际加载成功，UI 分别显示「燕园 2D 地图」「燕园 3D 环境」；切换不修改照片 GPS，漫游/定位仍禁用。2D/3D 空间验收截图留存在开发机本地临时目录，不纳入公开仓库。
- 2026-12-09 Spatial runtime A11Y 场景审计：`campus-home`、`campus-gallery`、`memory-no-gps`、`memory-environment` 各自覆盖当前场景必需组件，均 0 error / 0 warning；最终返回校园后再次审计 `campus-gallery` 仍通过。全量 15 项 Contract 不适合在单一场景同时要求全部实体可见，场景审计是正确验收范围。
- 模拟器 3D 截图可见燕园场景，但部分树木/植被在当前 emulator 渲染下呈现较暗、棱角明显；尚未确认这是模型材质本身还是模拟器光照差异，需在 PICO 头显再验视觉效果。此次完成的是模拟器交互回归，不替代真机舒适度/视觉验收；`StageStyle.Full` 仍关闭真实环境透视，通用兜底是虚拟天空。
## 任务清单（交付小切口、按阶段）
| ID | 阶段 | 范围与交付 | 验收 |
|---|---|---|---|
| MEM-00 | M0 基础 | 复用现有 exif/importer/repository；小调整仅在有证据时实施；建立缩略图与显示适配合同 | 原件不变；无 GPS/坏 EXIF 不伪造；已有 5 项回归重跑 |
| MEM-01 | M1 图库 | memory/gallery：原生平面图库、选择、筛选、导入、空态；不碰主 Stage | 独立预览；同 UUID；有 GPS/无 GPS/解码失败均可见；导入后刷新 |
| MEM-02 | M1 标记 | memory/marker：用统一 CampusLocal 锚点显示缩略图/聚合；Mock 可运行 | 2D/3D 同位置；重叠聚合、双向高亮；无 GPS 不显示；回调 enterMemory(UUID) |
| MEM-03 | M2 沉浸 | memory/scene：原片、真实尺度或通用环境、六项 Bar、复用图库 | Full Stage 可进入/退出；原片固定，布局及原生控件验证；未实现动作明确禁用 |
| MEM-04 | M2 过渡 | core/transition：沙盘展开、淡入淡出、返回快照、准备/取消/失败；Mock 目标即可 | 双入口等效、加载失败回滚、重复点击保护、实机舒适性；不改其他入口 |
| MEM-05 | M3 漫游 | campus/locomotion：安全地面传送、定位返回、照片跨地点切换（复用 MEM-04） | 可移动且照片不跟随；同地点直接切换；跨地点不重复加载资产 |
| MEM-06 | M4 空间照片 | memory/spatializer + pose：先选已有授权样本离线生成深度/双目；验证 StereoImage 或 Mesh | 原片对照、视觉舒适度、派生资产与缓存，GPU/内存测量 |
| MEM-07 | M5 环境 | campus/environment：时间/季节/天气/环境音（资产支持才启用）；可另做 Portal/3DGS/Seedance 实验 | 能力分别验证；失败不影响原片、漫游和图库 |
## 并行协作
A：MEM-01 图库与基础数据适配，只改 memory/gallery、必要的 memory/ui 和测试；B：MEM-02 缩略图及校园 resolver 接线，复用地图组合同；C：MEM-03 与 MEM-04 可用 mock 独立推进；D：MEM-06 可在离线环境提前探索，不能成为 M1/M2 前置依赖。MEM-05、07 后置。各 Agent 先读 AGENTS.md/设计规范/对应代码；独立分支或工作区，不抢 Main/HomeStage/Gradle/Manifest；集成者统一接线。不要同时启动多个模拟器占用 Lenovo 资源，测试按需串行。
交付每个任务须说明文件/接口、原生 PICO 控件与参考、独立运行方法、测试与实际截图/设备证据、限制；先验收最小可用再进入下一阶段。禁止把网页预览当真机实现。
