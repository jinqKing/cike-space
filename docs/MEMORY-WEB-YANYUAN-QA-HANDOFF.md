# PICO 回忆空间：网页版燕园 3D 分块加载 QA 验收与交接

> **状态：HANDOFF / NOT_VERIFIED**
> **编写日期：2026-12-11**
> **适用仓库：** `cike-space-app`
> **当前 QA 分支：** `codex/memory-web-yanyuan-qa`
> **目的：** 将当前网页版燕园模型接入 Memory Space 的实现交给后续 Agent/开发者完成修复、验证和交付。本文件是执行说明，不代表功能已经验收通过。

---

## 1. 目标与范围

本轮要验证的是：用户通过**正常的 Memory Album（回忆相册）入口**选择一张照片后，进入 **Memory Space（回忆空间）**，系统能否在正确的校园坐标位置加载燕园 3D 模型，并在漫游时按需加载周围 GLB 分块。

最终用户体验应为：

1. 从 Campus Map 进入回忆图库。
2. 通过系统照片选择器导入本地合成测试照片，而不是调用内部测试入口。
3. 选择照片并进入 Memory Space。
4. 有效的燕园 GPS 被转换为统一的校园米制坐标，照片和场景位置正确。
5. 燕园地形及附近建筑正确显示；移动到其他区域时，分块按需加载。
6. 退出回忆空间后返回校园沙盘；再次进入时状态正常。

本轮仅针对独立 QA/debug 路径，不授权合并、发布 stable、替换正式资源或修改正式线上数据。

**模型版本不锁定为本次网页导出的 257 个 GLB。** 接手者可以使用仓库中已有的 Cike3D V1 资产，也可以使用另一份更新的 Cike3D 燕园模型；必须先核验模型发布版本、坐标参考、地理原点、轴向、单位、缩放/偏移、覆盖范围、LOD、分块清单和来源许可，再决定使用单体 GLB 还是分块流式加载。模型更换不能改变照片 GPS 与校园坐标的统一定义。

### 不在本轮范围内

- 不重做 Memory Album、照片导入器、EXIF 解析器或 MemoryRecord 数据结构。
- 不把网页直接搬进 VR；只验证导出的 GLB 资产在 PICO Spatial 场景中的加载。
- 不将测试 GPS 写回原始照片或伪造成真实用户位置。
- 不要求一次性将 257 个 GLB 全部附着到场景；当前设计是动态分块加载。
- 不把模拟器结果当作 PICO 真机的空间舒适度、追踪或 SpatialML 验收。

## 2. 接手前必须阅读

按仓库规范，先阅读：

1. `AGENTS.md`
2. `docs/ARCHITECTURE-v1.md`
3. `docs/MEMORY-SPEC.md`
4. `docs/MEMORY-IMPLEMENTATION.md`
5. `docs/3D-ASSETS.md`
6. `docs/PHOTO_QA.md`
7. 本文档

以 `MEMORY-IMPLEMENTATION.md` 的较新实现记录为准；若早期设计段落与后续实现记录冲突，先核对当前代码和最新决策，不要机械照搬过时描述。

## 3. 当前现场快照（2026-12-11）

### 3.1 Git 与工作区

当前检查到：

- 分支：`codex/memory-web-yanyuan-qa`
- HEAD：`ea7124812df1fda8f492c18a81becae69825ced7`
- 初始检查时该分支尚未配置 upstream，GitHub 上尚未发现同名远端分支；本次交接推送会创建远端 QA 分支。`origin/main` 当时为 `f2c4e71`，本地 HEAD 比它领先 1 个已提交 commit（`ea71248`），推送 QA 分支会一并使该父提交可见，但不会更新或合并 `main`。
- 当前工作区存在未提交改动，不能把 HEAD 当作完整 QA 实现。

当时发现的本地改动：

- 已修改：`app/build.gradle.kts`
- 已修改：`app/src/main/java/com/cike/space/memory/scene/MemoryStage.kt`
- 未跟踪：`app/src/main/java/com/cike/space/memory/scene/MemoryWebYanyuan.kt`
- 未跟踪：`app/src/debug/assets/campus/yanyuan-web-test/`
- 未跟踪：`app/src/debug/assets/demo-memory/`

接手者必须先检查 `git status` 和完整 diff，确认哪些源代码要纳入 QA 分支。不要覆盖或清理已有修改。

### 3.2 已有导出与设备记录

本机此前的导出记录显示：

| 项目 | 已记录数值 |
|---|---:|
| 通过校验的网页源分块 | 62 |
| 导出的 GLB 文件 | 257（含 base 与分块，按导出清单核对） |
| 三角面 | 23,305,424 |
| 导出文件总字节数 | 2,623,864,356 |
| 独立 QA 包名 | `com.cike.space.geometryqa` |
| 已记录 QA versionCode | 6 |
| 已记录单元测试 | 21/21 |

此前一次设备侧检查记录了 257 个网页导出 GLB 已传入模拟器，并对文件哈希做过核对。但这些是**该网页导出版本的本地 QA 证据**，不是远端仓库内容，也不能替代接手者对所选模型版本的重新核验。它们不应被视为 Cike3D 模型的组成部分或唯一可用模型。

仓库已经有另一套 Cike3D V1 模型资源（详见 `docs/3D-ASSETS.md`）：

| 资产 | 已知用途/状态 | 对本任务的意义 |
|---|---|---|
| `assets/campus-runtime/campus/yanyuan-v1-pico-runtime.glb`（约 54.2 MB） | Cike3D V1 的 PICO runtime 单体 GLB；`MemoryCampusEnvironment` 已有加载路径 | 可作为 Memory Space 的单体模型基线；不代表已经验证动态分块 |
| `assets/campus-runtime/campus/yanyuan-tabletop/` | `environment.glb` 加 9 个建筑区域 GLB；当前主校园沙盘的建筑分区模型 | 可作为更新模型/建筑数据的参考，但它的场景组织和 Memory Space 需求不同，不能直接假设可替换 Memory Space 环境 |
| 本次网页导出 `base.glb + tile_x_z.glb` | 本地曾导出 257 个 GLB、62 个源分块 | 只适用于与该导出 manifest、坐标框架和 tile 网格匹配的 `MemoryWebYanyuan` QA 流程 |

当前已知 Cike3D V1 来源 release 为 `0665d795e281dd8839d241696af9b34d3e8dfe1f3c726df174f9d260bc6b010f`；`docs/3D-ASSETS.md` 记录了其 no-Meshopt 源模型及 PICO 衍生关系。V1 是仓库中已知、已有加载路径的基线，不应被误称为对方手中模型的最新版本。若对方有更新的 Cike3D release，应以该 release 的 manifest 和哈希为准，并把精确版本写入 QA 记录。

当前工作区的 `app/src/debug/assets/campus/yanyuan-web-test/` 只有 6 个网页导出 GLB（base 加少量近场样本），不是完整 257 个文件。完整网页导出及运行证据位于被 Git 忽略的 `qa-artifacts/` 本地目录。新机器/新模拟器必须重新取得所选模型的完整资产并执行哈希校验。

### 3.3 当前加载器行为

`MemoryWebYanyuan.kt` 是 debug-only 的网页版燕园 GLB 加载器，只有 debuggable 应用才允许启用。它从应用外部文件目录 `yanyuan-web-test/` 和 debug assets 中读取 `base.glb` 与数值命名的 `tile_x_z.glb`。

当前实现参数：

| 参数 | 当前值 | 含义 |
|---|---:|---|
| `TILE_METRES` | 80 m | 单个分块边长 |
| `STREAM_RADIUS` | 100 m | 当前视点周围的轴向筛选范围 |
| `MAX_TILES` | 5 | 单次最多附着的分块数 |
| `BYTE_BUDGET` | 60 MiB | 当前选择分块的文件字节预算 |

当前算法按视点距离排序，受数量及文件字节预算限制后加载；旧分块先卸载，再加载。60 MiB 是 GLB 文件大小预算，不等于 GPU 显存或解码后内存预算。

**以上参数只属于本次网页导出原型，不是 Cike3D 模型的通用参数。** 当前本地未提交原型在 debug 包存在 `base.glb` 时优先加载 `MemoryWebYanyuan`，否则回退到 `MemoryCampusEnvironment.load()` 的 Cike3D V1 单体 GLB。本文档提交后，远端分支并不包含这份未提交加载器源码；接手者应以远端代码为准，重新实现或移植经审查的部分，不要假设该加载器已经在远端存在。

若采用 Cike3D 单体 GLB，先验证现有单体加载路径、模型变换和 GPS 对齐即可；这只能验收单体模型加载，不能宣称分块流式加载通过。若要测试分块流式加载，必须从选定的 Cike3D release 导出/生成具有共同世界坐标的 tile，并提供 manifest；不得把网页导出的 tile 与 Cike3D 模型混合加载，除非已证明两者具有完全相同的几何版本、原点、轴向、尺度和 tile 网格。

### 3.4 已知问题与风险

**P0：漫游坐标系不一致（代码路径已确认，必须修复）**

`MemoryRoamPanel.kt` 的 `readMemoryWaypoints()` 当前从 `readCampusMap(context).buildings` 读取 `building.anchor.x/z`，再直接包装成 `CampusLocalPoint`。

但 `readCampusMap()` 使用的是平面校园图数据。`yanyuan-flat-buildings.json` 的画布尺寸约为 `width=0.9056`、`depth=1.15`，例如博雅塔的平面锚点坐标约为 `(0.1, -0.08)`。这些是经过平面地图缩放的显示坐标，不是 `MemoryCampusCoordinates` 定义的真实米制校园坐标。

直接把平面图坐标作为 `CampusLocalPoint` 会使漫游目标落在错误位置附近。修复要求：

- 使用原始地理坐标/统一 CampusLocal 数据，或通过有依据的逆投影恢复地理坐标。
- 再通过项目统一的坐标转换得到 `CampusLocalPoint`。
- 不得另造一套原点、比例尺、轴向或单位。
- 当前 Cike3D V1 的 `MemoryCampusCoordinates` 使用 WGS84 原点 `longitude=116.304, latitude=39.992`，并按米制 X-east / Y-up / Z-south 转换；`MemoryCampusEnvironment` 中的模型 scale/offset 是针对该 V1 runtime GLB 的变换。更换 Cike3D release 时必须从该版本 metadata/导出配置重新确认变换，不得把 V1 的常量直接套到新模型。
- 为已知建筑位置增加 JVM 单测，覆盖方向、尺度、原点和误差；至少用原点及两个有可信坐标的建筑点验证模型位置。

**P1：分块切换可能出现短暂空缺（仅适用于 tile 模式）**

当前网页导出原型先销毁不再需要的分块，再加载新分块。跨越 80 m 分块边界时，可能出现旧场景已卸载、新场景尚未加载的空档。需要录屏验证；若可见，调整为先准备新分块、成功附着后再卸载旧分块，并处理加载失败和取消。若改用 Cike3D 单体 GLB，此项不适用，应改验单体模型的加载/卸载耗时、内存和稳定性。

**P1：分块筛选覆盖范围需要验证（仅适用于 tile 模式）**

当前网页导出原型以 X/Z 两轴分别不超过 100 m 作为候选条件，再按距离、数量和字节预算筛选，最多保留 5 个分块。视点位于网格中心附近时，候选区域可能达到 3×3；但最终只加载最多 5 个。需要用所选模型的实际视野、地形和建筑分布验证，不可仅凭文件已存在判定场景完整。更换 tile 尺寸、LOD 或模型版本后必须重新评估这些参数。

**P1：导出异常文件需要检查**

此前设备目录出现过 `tile_NaN_NaN.glb`（约 844 bytes，内部没有有效网格）。当前加载器的数值文件名正则会忽略它，但导出流程应查明来源，确保 NaN 文件不被计入有效分块数量、三角面统计或完整性验收。

**P1：实际视觉与性能尚未完成最终验收**

模拟器中曾观察到部分树木/植被偏暗、棱角明显；尚未区分模型材质与模拟器光照差异。还需要 PICO 真机检查地面、建筑、树木、空间尺度、追踪和舒适度。加载时间、内存、帧时间也必须实测，不得根据 GLB 文件大小推断性能。

## 4. 资产准备与保护要求

### 4.1 取得完整测试资产

**先选择并锁定一个模型 release，再准备 QA 资产。不要默认必须使用网页导出的 257 个 GLB。** 优先比较对方可提供的最新 Cike3D 模型与仓库现有 Cike3D V1 runtime；记录选择理由，并保持一次验收只使用一个模型版本。

每个候选模型至少核验：

1. Cike3D release/tag、导出日期、source model SHA-256、所有 runtime GLB 的 SHA-256。
2. 地理参考（优先明确 WGS84/EPSG:4326）、坐标顺序、原点经纬度、轴向/手性、米或其他单位、模型 scale/offset/旋转。
3. 覆盖范围、地面/建筑/植被是否完整、LOD 等级、建筑 ID 对照、是否含内部/重复/空分块。
4. 若分块：tile 原点、尺寸、索引/命名规则、重叠边界、base/ground 与 tile 的职责、runtime manifest 和 hash。
5. Cike3D 原始版本及转换工具/参数；按 `docs/3D-ASSETS.md`、`LICENSE-SCOPE.md`、`THIRD_PARTY_NOTICES.md` 确认该**具体版本和衍生文件**的使用/再分发范围。V1 的授权不能自动覆盖对方提供的新版本。

模型接入分两种路径：

- **单体模型：** 使用现有 `MemoryCampusEnvironment` 路径或在 QA 中增加明确的 debug override。先验证整模可加载、米制变换和 GPS/建筑对齐。单体模式不验收动态分块。
- **分块模型：** 只有在同一 release 提供 base + tiles + manifest，且所有 tile 使用共同的模型坐标框架时，才接入 `MemoryWebYanyuan` 或等价流式加载器。可采用 Cike3D 更新模型重新切块；不要把 257 作为预期数量，也不要复用 80 m/100 m/5 tiles/60 MiB 参数，除非新 manifest 和设备测量支持这些值。

本次网页导出的 257 个 GLB 只作为可选历史 QA 样本。若本轮仍选择该版本：

1. 从获准的源发布目录/资产交接位置取得完整导出。
2. 按该版本导出脚本和 `current.json`、runtime manifest、chunk hash 校验流程重新导出，或使用已核验的导出包。
3. 确认 base、tile、provenance/manifest 数量及 SHA-256。
4. 将完整 GLB 放入目标模拟器/设备的应用外部目录：

   `/sdcard/Android/data/com.cike.space.geometryqa/files/yanyuan-web-test/`

5. 逐个核对设备端文件数、大小及 SHA-256；记录缺失、多余和哈希不一致文件。

示例 PowerShell（仅适用于本次 `yanyuan-web-test` tile 目录；将 `$exportDir` 替换为已核验的本地导出目录）：

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$package = "com.cike.space.geometryqa"
$exportDir = "<verified-export-directory>"
$deviceDir = "/sdcard/Android/data/$package/files/yanyuan-web-test"

& $adb shell "mkdir -p $deviceDir"
Get-ChildItem $exportDir -File -Filter "*.glb" | ForEach-Object {
    & $adb push $_.FullName "$deviceDir/$($_.Name)"
    if ($LASTEXITCODE -ne 0) { throw "adb push failed: $($_.Name)" }
}
```

如导出目录包含 provenance/manifest，也应一并保留到本地证据目录，并以它作为哈希比对基准。不要只核对总文件数。

### 4.2 不得提交的内容

遵守 `AGENTS.md` 与 `qa-artifacts/README.md`：

- 不提交原始用户照片、EXIF、个人 GPS/时间/设备元数据、个人记忆记录。
- 不提交 QA 截图、录屏、Logcat、临时报告、APK、签名材料或机器专属路径。
- 不把完整网页导出的 257 个 GLB、未审核的 Cike3D 新版模型或大型 QA 资产塞进普通 Git commit；按仓库 LFS/资产许可规范处理已批准的 runtime derivatives。
- 校园模型的来源、衍生关系、许可和分发范围须按 `docs/3D-ASSETS.md` 及 `LICENSE-SCOPE.md` 核对；不得因本机可用就推定所有导出资产均可公开分发。
- 只将经过脱敏、许可核验且确有必要的最终示意图放入 `docs/`。

## 5. 必须执行的验证

### 5.1 静态代码与构建

- [ ] 检查当前分支、HEAD、远端基线和所有未提交改动。
- [ ] 修复并测试 P0 漫游坐标转换。
- [ ] 检查 `MemoryWebYanyuan` 的加载、卸载、取消、失败和重入生命周期。
- [ ] 确认加载器只在 debug/QA 构建可用，不进入 release/stable。
- [ ] 锁定本轮 Cike3D/网页模型 release，增加模型坐标变换、原点、建筑锚点和 bounds 的回归测试。
- [ ] 若使用 tile 模式，增加分块命名、边界筛选、数量限制、字节预算、加载失败和取消测试；若使用单体 GLB，增加整模加载/卸载与资源释放测试。
- [ ] 运行 `git diff --check`。
- [ ] 运行 `.\gradlew.bat :app:testDebugUnitTest --no-daemon`。
- [ ] 运行 `.\gradlew.bat :app:assembleDebug --no-daemon`。
- [ ] 检查 APK applicationId、versionCode、签名和 SHA-256；确认安装的是本轮构建产物。

### 5.2 正常入口端到端测试

不要直接调用内部 `MemoryStage` 测试入口来代替用户流程。

注意：`app/src/debug/assets/demo-memory/sample-1.jpg` 属于示例照片；当前详情页对 `sample=true` 禁用了「进入回忆空间」。它不能作为正常入口验收的唯一测试照片。

在设备本地准备合成 JPEG，至少包含：

- **GPS 照片：** 使用合成 EXIF 坐标，建议先使用代码定义的校园原点 `latitude=39.992, longitude=116.304` 做坐标原点测试，再使用一个有明确来源的燕园内测试点。
- **无 GPS 照片：** 不包含 GPS 标签。
- **范围外照片：** 可选，用于验证校园范围判断。

这些照片只用于本地 QA，不进入 Git。通过系统文件选择器和正常导入流程导入，确认照片进入同一个 MemoryRepository，再从图库详情点击「进入回忆空间」。

### 5.3 端到端场景矩阵

| ID | 场景 | 操作 | 通过标准 |
|---|---|---|---|
| E2E-01 | 燕园原点 GPS | 导入原点 GPS 合成照片并进入 | WGS84 → CampusLocal → StageWorld 一致；校园原点、地形和照片位置正确 |
| E2E-02 | 燕园内其他 GPS | 导入另一已知坐标照片 | 模型围绕正确拍摄点显示；与地图及建筑位置相符 |
| E2E-03 | 无 GPS | 导入无 GPS 照片并进入 | 不伪造拍摄地点；保留原片，按当前设计显示中性天空/通用背景；手动选择燕园环境不修改照片 GPS |
| E2E-04 | 范围外 GPS | 导入校园范围外坐标 | 不错误标记为燕园拍摄点；定位/漫游按产品规则禁用 |
| E2E-05 | 漫游坐标 | 选择博雅塔、百周年纪念讲堂等地点 | 目标位置与真实米制坐标一致，无平面缩放坐标混用 |
| E2E-06 | 分块边界（tile 模式） | 沿 X、Z 方向跨越所选模型 manifest 定义的分块边界 | 新分块按需附着，旧分块正确回收；无持续空洞、错位或重复模型；若单体 GLB 则标记 N/A，不宣称 streaming PASS |
| E2E-11 | Cike3D 版本兼容 | 使用本轮锁定的 Cike3D release，验证原点和至少两个已知建筑点 | 模型版本、坐标变换、比例、轴向、地理位置一致；不能仅以“模型能显示”判定通过 |
| E2E-07 | 加载失败 | 本地 QA 副本中缺失/损坏一个非核心 tile | 有日志和可恢复状态，不崩溃；核心照片/退出能力仍可用 |
| E2E-08 | 重复进入退出 | 正常进入、退出至少 5 轮 | 无重复实体、残留 Stage、崩溃或 ANR；图库和选中照片状态正确恢复 |
| E2E-09 | 冷启动 | 结束应用后重新启动并进入 | 能重新读取本地资产和记忆记录；无依赖上一次进程内缓存 |
| E2E-10 | 真机体验 | 在目标 PICO 头显重复核心场景 | 地面、建筑、植被、比例、头部追踪、视点移动和舒适度可接受 |

### 5.4 视觉验收

每个关键场景至少保存一张清晰截图；分块边界和重复进入建议录屏。

检查：

- 地面连续，地形高度与建筑底部关系正确。
- 建筑位置、比例、朝向和相对距离符合燕园实际空间。
- 不出现整体镜像、轴向翻转、比例缩放错误、模型悬空或穿地。
- 树木/植被材质和光照在目标头显上可辨认。
- 照片锚定在合理的世界位置，不随图库窗口布局漂移。
- 视点移动时模型不突然消失，不出现持续黑屏/空白区。
- 退出后 Campus Map、图库和照片选择状态恢复。

模拟器可以作为快速回归环境，但最终视觉、头部追踪、空间舒适度以及设备专属 SpatialML 能力必须在实际 PICO 头显上确认。模拟器不支持或无法证明的项目标为 `NOT_VERIFIED`，不得写成 PASS。

### 5.5 稳定性与性能记录

至少记录：

- 冷启动、首次进入、再次进入、跨分块加载耗时。
- 每次加载的 tile 文件名、字节数、成功/失败、附着/卸载时间。
- 模型 release、源模型与 runtime manifest SHA-256、导出工具版本、坐标参考/原点/轴向/单位、scale/offset、LOD、覆盖范围。
- 同时附着 tile 数量及当前文件字节预算（仅 tile 模式）；单体模型记录完整模型加载/卸载和资源占用。
- 设备内存、CPU/GPU、帧时间或可获得的性能 Trace。
- ANR、FATAL、OOM、资源加载失败和取消日志。
- 测试设备型号、PICO OS、Spatial SDK/BOM、APK commit 和 SHA-256。

不要把 60 MiB 文件预算当成显存预算；不要在没有目标设备和基线的情况下臆造 FPS/耗时阈值。若出现明显卡顿或内存压力，按项目的性能诊断流程继续采集和分析。

## 6. 验收判定

### PASS

必须同时满足：

- P0 坐标问题已修复并有单测、端到端证据。
- 资源清单、设备文件数和 SHA-256 完全一致。
- 正常照片导入入口可用，GPS/无 GPS/范围外行为正确。
- 3D 地面、建筑、照片锚定和漫游位置正确。
- 分块切换没有不可接受的空缺、重复或错位。
- 重复进入、退出和冷启动稳定。
- 适用单测、Debug 构建通过。
- PICO 真机关键体验完成；若未进行，则整体结论不能是最终 PASS。
- 证据齐全，未验证项明确列出。

### REWORK

出现以下任一情况：

- 坐标系、尺度、轴向或拍摄点定位错误。
- 核心分块缺失、加载失败未处理、地面/建筑明显错误。
- 正常入口不可用，或无 GPS 被错误赋予拍摄位置。
- 退出/重入导致崩溃、ANR、重复实体或无法恢复。
- debug QA 代码泄漏到 release/stable。

### NOT_VERIFIED

缺少真实运行画面、设备证据、完整资产、哈希清单或真机验证时使用。不能以构建成功或单元测试通过替代缺失证据。

## 7. 证据与交付目录

所有原始 QA 证据放在本机被忽略的目录，例如：

`qa-artifacts/memory-web-yanyuan/`

建议结构：

```text
qa-artifacts/memory-web-yanyuan/
  run-metadata.json
  asset-verification.json
  build-and-tests.txt
  logcat/
  screenshots/
  recordings/
  performance/
  final-report.md
```

`run-metadata.json` 至少记录：

- Git commit SHA、分支名、工作区是否干净。
- APK package/version/SHA-256。
- 设备型号、OS、Spatial SDK/BOM。
- 测试日期和测试执行者。
- 本轮资产 release ID、manifest hash、预期/实际文件数。

证据中不得包含真实用户照片、个人 EXIF、精确私人位置或其他个人记忆数据。对外提交前只提交脱敏后的结论，不提交上述本地证据目录。

最终代码交付：

1. 修复代码与单测。
2. 更新本文的测试结果和未完成项，或另附脱敏 QA 摘要。
3. 保留本地证据路径和测试复现步骤。
4. 提交独立 QA 分支并创建 PR。
5. PR 中列明 PASS / REWORK / NOT_VERIFIED，不能自行合并或发布 stable。

## 8. 接手者执行清单

- [ ] 读取项目规范和本文件，确认分支/基线。
- [ ] 审查并保留已有 Worktree 改动。
- [ ] 选择本轮模型：现有 Cike3D V1、对方提供的更新 Cike3D release，或本次网页导出；记录来源、许可、release ID 和 SHA-256。
- [ ] 验证模型坐标框架与 `MemoryCampusCoordinates` 兼容；新版本不得直接沿用 V1 scale/offset。
- [ ] 若选 tile 模式，将完整资产部署到 QA 包应用外部目录并核验 manifest/hash；若选单体 GLB，按单体路径加载并明确 tile streaming 不在本轮 PASS 范围内。
- [ ] 修复漫游平面坐标与 CampusLocal 米制坐标混用问题。
- [ ] 补充坐标、分块筛选、预算、失败及取消测试。
- [ ] 构建并安装独立 QA APK。
- [ ] 从正常图库导入入口执行 GPS/无 GPS/范围外照片测试。
- [ ] 执行漫游、跨分块、失败恢复、5 轮重入和冷启动测试。
- [ ] 完成模拟器视觉回归。
- [ ] 完成 PICO 真机视觉、空间追踪和舒适度验收。
- [ ] 保存脱敏验收结果和本地原始证据。
- [ ] 创建独立 PR，等待统一验收；不合并、不发布 stable。

---

## 9. 当前推送前提醒

本文档位于 `docs/`，属于可提交的项目文档。`qa-artifacts/` 按仓库规范被 Git 忽略，完整网页导出 GLB、其他 Cike3D 源模型、APK、截图、录屏和原始运行日志不会随文档自动推送。

**本次交接推送只提交本文档及必要的公开文档审计记录，不提交 Lenovo 上尚未审查的 QA 源码原型。** 本地 `app/build.gradle.kts`、`MemoryStage.kt` 修改、`MemoryWebYanyuan.kt` 和 debug fixtures 仍属于本机未提交状态，不会出现在远端交接分支。接手者必须以远端分支实际文件为准，重新检查现有 `MemoryStage` / `MemoryCampusEnvironment`，再移植或重写所需的 debug loader；不得假设本地原型代码已经推送。

不要把完整模型、用户照片、原始 QA 证据或未经许可核验的 Cike3D 新版本资产一并提交。若后续提交实现代码，应单独审查精确 staged tree、测试证据、LFS 对象及模型版本许可。

建议先只检查：

```powershell
git status --short --branch
git diff -- app/build.gradle.kts app/src/main/java/com/cike/space/memory/scene/MemoryStage.kt
```

确认提交范围后，由仓库负责人创建并推送 QA 分支。本文档本身不授权任何人合并主分支或发布 stable。
