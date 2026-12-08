# 此课 Space — 搜索与回忆入口接入规格（草案）

状态：M1 范围已确认并接入 Volumetric 主入口；M2 及以上另行评估。本文件记录设计、验收边界与后续计划。
日期：2026-12-08
关联规格：[FRONTEND-SPEC-2D-STAGE.md](FRONTEND-SPEC-2D-STAGE.md)、[MEMORY-SPEC.md](MEMORY-SPEC.md)、[MEMORY-IMPLEMENTATION.md](MEMORY-IMPLEMENTATION.md)。

## 1. 接入前代码审查（历史基线）

当前启动入口为 Main.kt → HomeVolume()，运行的是 Volumetric Campus Map：

- 底栏「搜索」仍为禁用按钮，onClick 为空，没有 SearchPanel。
- Volumetric 分支的「回忆」被 memoryAvailable = false 禁用；HomeVolume 传入的 onMemory = {} 也是空回调。
- 旧 HomeStage 路径已有 Gallery / MemoryStage 的初步连接，但不是当前启动路径，不能视为 Volumetric 版本已经接入。
- 已有可复用模块：MemoryGalleryPanel、MemoryLibrary、MemoryMapMarkers、MemoryStage、MemorySession、照片 EXIF / 导入 / 私有存储。
- 当前 MemoryStage 使用 NeutralMemoryEnvironment，代码明确说明它不是地理实景重建；尚未完成与正式燕园 GLB 的沉浸场景融合。
- MemoryLibrary 在新安装时读取到空的本地图库；当前 APK assets 没有默认照片样例。
- docs/memory-preview/fixtures.js 的照片是 SVG 示意图，不是真实照片。
- 尚无 Search 功能包或搜索数据层。

以上为接入前的状态；实际 M1 接入结果见第 11 节。

## 2. 术语建议

| 层级 | 中文显示 | 英文统一术语 | 说明 |
|---|---|---|---|
| 地图模块 | 校园地图 / 地图 | Campus Map | 当前沙盘 |
| 底栏入口 | 回忆 | Memory | 用户进入照片与回忆体验的入口 |
| 照片集合面板 | 图库（回忆相册） | Memory Album | 浏览、筛选、导入照片 |
| 沉浸式体验 | 回忆空间 | Memory Space | 以照片地点为线索的空间体验 |

建议保留底栏「回忆」，将面板标题从「回忆图库」简化为「图库」。不建议将底栏按钮改为「图库」，因为它未来不仅打开照片列表，还负责进入 Memory Space。

正式产品术语沿用 Memory Album / Memory Space，图库是短标签，Gallery 保留为既有实现类名。

## 3. 搜索入口（建议 M1）

### 3.1 打开与布局
- 底栏「搜索」打开独立、完全不透明的原生 AttachmentPanel，关闭后回到原地图。
- 面板正对用户，打开时定位，之后保持空间位置稳定；不随地图拖动。
- 与账户、图层、图库面板互斥，避免多张面板重叠。
- 标题「搜索建筑」；输入提示「输入建筑名称」。
- 搜索输入使用当前 SDK 提供的 SpatialUI SearchField；结果优先使用原生 ListItem / Button，不自绘整套控件。
- 输入即时过滤；支持清空、无结果和关闭状态。

### 3.2 首版数据范围
- M1 先接入当前 CampusMap 已加载的真实建筑索引，支持建筑名称匹配。
- 本轮明确只支持建筑名称（含部分名称），不搜索课程、活动或日期。重复建筑名称只展示一次，选择时沿用地图中对应的第一个匹配建筑。

### 3.3 选择行为
- 选择建筑结果：关闭搜索面板，复用现有 selectByName / BuildingDetail 面板与高亮状态。
- M1 不承诺自动移动地图或缩放地图；只保证选中建筑、显示高亮与详情。
- 课程/活动搜索不在本期范围。

## 4. 回忆 / Gallery 入口（建议 M1）

### 4.1 打开行为
- 点击底栏「回忆」：同时打开 Gallery 面板和地图照片标记层。
- 再次点击底栏「地图」或关闭 Gallery：关闭 Gallery 与照片标记层，恢复普通校园地图气泡。
- 保留原地图、时间轴、建筑选择与账户状态；Gallery 不创建第二份校园地图。
- 面板使用原生 AttachmentPanel、PicoTheme、Button / Text；图片本身使用 Image，照片项使用清晰的可访问名称。
- 面板背景必须不透明，避免此前建筑详情窗口出现半透明空白的问题。

### 4.2 Gallery 内容
- 标题「图库」，副标题可为「校园照片 · 按时间与地点整理」。
- 顶部：导入、关闭；筛选：全部、时间、地点；进入沉浸空间后可追加「附近」。
- 网格照片保持原始宽高比；默认缩略图，按需加载较大图像，不一次性解码全部原片。
- 显示拍摄日期、地点和定位状态；缺失元数据明确显示「未记录 / 未定位」，不得推测。
- 使用现有 MemoryRepository、PhotoImporter、ExifMetadataReader；不另建导入链路或平行记录模型。
- 用户照片仍保存在应用私有目录，不默认上传。

### 4.3 地图照片标记
- 只对真实 GPS 可投影到当前校园边界的照片显示地图标记。
- 无 GPS / 越界 / 无法匹配的照片仍可在 Gallery 浏览，但不伪造地图位置。
- 近距离照片按现有 memoryMapGroups 规则聚合；地图标记与照片以同一个 memoryId 关联。
- 点击地图标记打开同一 Gallery 并选中对应照片；图库选中状态与地图标记高亮同步。

## 5. 默认示例照片与隐私边界

- 视觉预览和本地 Debug 使用此课 Demos 本机缓存中的 4 张真实燕园照片，不再使用 SVG 假图。
- 本轮 QA 预览副本经过重新编码并移除 EXIF；存放在 qa-artifacts/memory-search-review/，其中四张副本同时复制到本地 Debug 专用 assets/local-memory/demo-memory/。不属于正式发行资源或用户图库。
- 当前仅在 Debug 构建提供单独的「示例照片」区，明确标注「示例」，与用户导入照片分开；不写入用户 MemoryRepository，不计入用户照片数量，不出现在 Release。
- 示例照片的原件、GPS、拍摄时间、设备信息不进入公开仓库、APK Release、截图或日志。若要随公开仓库/正式 APK 分发，须另行确认照片授权并制作无 EXIF 的可分发样例；未确认前不发布。

## 6. Memory Space 边界（M2）

- M1 只交付可用图库、导入、照片详情和地图标记。点击照片停留在 Volume 中的照片详情，不触发 Stage 或传送。
- M2 再完成选中照片后的空间过渡、原片展示、返回沙盘与状态快照恢复。
- 当前 NeutralMemoryEnvironment 只能作为非地理的照片展示环境，不得称为真实校园重建。
- 真实校园 Memory Space 应复用 Campus 资产与坐标体系；无 GPS 照片可以进入通用照片空间，但不能伪造拍摄点。
- 沉浸 Bar 只显示已实现能力；未完成的漫游、定位、环境控制不以可点击空壳展示。

## 7. 原生组件与实现边界

- Search：PICO SpatialUI SearchField + ListItem / Button + 原生 AttachmentPanel。
- Gallery：PICO SpatialUI Button / Text，配合图片 Image 和滚动/网格布局；不把网页搬入 WebView。
- 面板位姿：沿用当前 Volumetric 面板的 viewer-facing / LookAt 方案；面板状态由 HomeVolume / feature state 统一持有。
- Stage 只负责装配；搜索过滤、Gallery 状态和 MemorySession 由明确的状态与回调驱动。
- 搜索、图库、账户、图层互斥；不得互相修改对方内部状态。
- 真实 SDK 参数以项目锁定版本和 PICO 官方文档为准；实现前核对组件签名与当前工程依赖。

## 8. 验收清单

### Search
- [ ] 搜索按钮启用并打开不透明面板
- [ ] 中文关键词即时过滤建筑名称
- [ ] 清空、无结果、关闭行为正确
- [ ] 选择建筑关闭搜索、打开对应建筑详情并高亮
- [ ] 与账户、图层、图库面板互斥
- [ ] 原生 SearchField / ListItem 语义与焦点反馈可用

### Gallery
- [ ] 回忆按钮打开图库与地图照片图层
- [ ] 默认示例照片为真实照片并标注「示例」
- [ ] 用户导入照片显示真实缩略图、日期和元数据状态
- [ ] 有 GPS / 无 GPS / EXIF 不完整 / 不支持解码状态正确
- [ ] 导入后刷新；不重复、不丢原件
- [ ] 地图标记与 Gallery 选中状态同步
- [ ] 关闭后恢复地图，保留原地图状态
- [ ] 示例照片与用户照片分离；Release 不含本地样例

### Memory Space
- [ ] 从 Gallery 选择照片进入
- [ ] 有 GPS 使用真实校园坐标；无 GPS 不伪造位置
- [ ] 过渡失败可取消并恢复原沙盘
- [ ] 返回后恢复原视角、时间轴、图层与选中状态
- [ ] 真实校园环境资产与非地理照片空间明确区分

## 9. 推荐推进顺序

1. 已确认 M1 搜索范围为建筑名称；真实样例仅本地 Debug，正式分发边界不变。
2. M1-A：SearchPanel（建筑名称搜索）及原生交互。
3. M1-B：把已有 Gallery / MemoryLibrary 接入当前 HomeVolume；加入 Debug-only 示例照片区。
4. M1-C：接入照片地图标记与 Gallery 双向选择。
5. M2：再把照片选择、MemorySession、过渡和真实校园环境接通。

本草案不授权将 Demos 原始照片提交到 Git 或放入 Release。

## 10. 官方资料

- [PICO Spatial UI 官方组件总览](https://developer.picoxr.com/document/spatial-ui/)：官方列出 SearchField、ListItem、Button 等标准组件，并说明 SearchField 用于输入并触发搜索。
- [PICO SpatialUI API 参考（6.2.8）](https://developer.picoxr.com/spatial-api/6.2.8/spatialui/design/com.pico.spatial.ui.design/index.html)：列出 SearchField 的 Compose 参数 value、onValueChange、onSearch、placeholder、leadingContent 等。
- 当前工程在 gradle/libs.versions.toml 中锁定 spatialBom = 6.3.4。上述 API 参考用于确认标准组件能力；正式实现仍需以本机 6.3.4 依赖签名和对应官方文档核对，不直接把 6.2.8 的示例当作版本证明。

## 11. M1 实施记录（2026-12-08）

- 保留 Main → DefaultWindowContainer → HomeVolume → CampusStage(volumetric=true)。
- 原生 SearchField 按当前建筑索引筛选，使用原生按钮选中建筑、关闭搜索并显示详情。
- HomeVolume 复用 MemoryLibrary 与系统本地文件选择器；图库和详情使用同一个响应式 AttachmentPanel；不创建 MemoryStage。账户、图层、搜索、图库打开互斥，普通地图气泡和照片标记按模式切换。
- GPS 映射复用真实 flat frame 边界与 FlatCampusProjection，校园局部米制位置由同一边界中心换算；没有 GPS 或超出边界的照片不生成地图标记。使用原始 GPS 重新投影已有记录，不信任旧 Mock 定位。
- 地图点击照片组可进入该组列表或单张详情；选中照片对应组使用高亮缩略图。没有伪造 EXIF。
- 本地示例照片配置：在 assets/local-memory/demo-memory/ 放置去除 EXIF 的 sample-01.jpg 等文件，Gradle 只向 Debug source set 加入该目录（Git 忽略）；默认公开克隆可正常构建，若未准备本地样例则仅显示导入入口。四张真实样例不进入用户数据库、不计入用户数量、无 GPS 不生成标记，Release 不含此目录。
- 本轮保留 UI 短标签「回忆」「图库」和既有代码名称；产品术语表中的 Memory Album / Memory Space 与实现类名分别管理。
- M2 容器切换、校园 GLB 环境和立体照片实验不合并；后续审查 feature/spatial-photo。

## 12. 验证记录
- Gradle assembleDebug 和 testDebugUnitTest 构建成功，13 项测试零失败、零错误；APK 37,065,687 字节，含 4 张独立 Debug 示例照片。
- PICO OS 模拟器 emulator-5554 安装、冷启动成功；日志证实 Flat map ready、160 个建筑索引和时间轴就绪，未发现应用启动崩溃。
- 本地浏览器真实照片预览加载成功，按「理科」检索出 5 个实际建筑名、无页面错误。
- 模拟器 UIAutomator 返回 Bad file descriptor，未完成原生搜索输入/图库点击/系统导入端到端自动验收；这些以及 GPS 标记、头显视觉仍需真实空间交互验证。不得把 HTML 预览或单元测试当作原生操作通过。
