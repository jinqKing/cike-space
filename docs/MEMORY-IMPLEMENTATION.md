# Memory 独立开发任务与现状审查
适用正式仓库 cike-space-app；设计基准 [MEMORY-SPEC.md](MEMORY-SPEC.md)。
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
