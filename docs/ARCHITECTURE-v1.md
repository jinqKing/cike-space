# CIKE Space — VR 空间应用架构与并行开发说明

**版本：** V1.0
**日期：** 2026-12-06
**技术方向：** PICO Spatial SDK 6.3.4 / Kotlin / Compose / ECS

## 1. 项目目标

将「此课」发展为以校园空间为核心的 VR 应用 此课 Space

核心体验分为三个部分：

1. **校园空间：** 通过 3D 校园模型或平面地图呈现高校。
2. **校园信息：** 将课程、活动、建筑等信息以空间标记、气泡和浮动面板呈现。
3. **个人记忆：** 根据用户照片的 EXIF、GPS 信息定位校园地点，进入照片对应的沉浸式回忆空间。

总体原则：复用现有此课业务数据、校园资产和设计规范，VR 侧主要负责空间呈现、交互和沉浸体验。

## 2. 工程与模块架构

正式 PICO 应用统一放在 `cike-space-app`，`cike-3d` 作为校园模型和资产来源。

采用同一工程、独立 Feature 的架构：

```text
cike-space-app/
├── app/                 # 应用入口、Stage、主场景
├── core/
│   ├── scene/           # 空间场景管理
│   ├── coordinate/      # 坐标转换
│   ├── asset/           # 资源管理
│   ├── interaction/     # 空间交互
│   └── navigation/      # 场景导航
├── campus/
│   ├── loader/          # GLB、平面地图加载
│   ├── factory/         # 校园场景工厂
│   ├── coordinate/      # 校园坐标系统
│   ├── building/        # 建筑索引
│   └── marker/          # 课程、活动等标记
├── memory/
│   ├── import/          # 照片导入
│   ├── exif/            # EXIF 解析
│   ├── repository/      # 记忆数据管理
│   ├── location/        # GPS 与校园位置匹配
│   ├── scene/           # 沉浸式回忆场景
│   └── ui/              # 记忆界面
├── ui/
│   ├── panels/          # 空间面板
│   └── components/      # 通用 UI
└── assets/
    └── campuses/        # 校园资源
```

初期不必拆成大量 Gradle Module，先通过独立 package 和清晰接口保持模块独立，稳定后再决定是否拆分。

## 3. Campus：统一校园地图工厂

### 3.1 核心目标

建立 `CampusSceneFactory`，让所有高校通过统一接口创建校园场景。

支持两种校园资产：

**A. 3D 校园**

- 从 `cike-3d` 导出 GLB。
- 加载模型、材质和纹理。
- 统一模型比例、原点、方向和位置。
- 建立建筑 ID 与模型对象的映射。

**B. 平面校园地图**

- 将已有地图图片作为纹理。
- 创建空间中的 Plane Mesh。
- 建立地理范围与平面坐标的映射。
- 支持旋转、缩放、选择和标记。

两者使用相同的校园场景接口。课程、活动、建筑和照片数据不因底图形式不同而改变。

### 3.2 资产规范

建议建立统一的 Campus Manifest，描述：

- campusId
- representation：glb / flat_map
- 资产文件位置
- 地理坐标原点
- 模型单位、方向、比例
- 地图地理边界或控制点
- 建筑索引文件

建议同时提供：

- campus.glb
- map.png
- manifest.json
- buildings.json

具体格式以现有 `cike-3d` 数据结构为基础设计，不重复建立已有数据。

### 3.3 坐标系统

统一三套坐标：

1. WGS84：GPS、原有地图和地理数据。
2. Campus Local：校园局部坐标。
3. Stage World：PICO 空间世界坐标。

统一转换：

`GPS → Campus Local → Stage World`

所有业务数据尽可能保存原始地理位置或建筑 ID，渲染时转换坐标。禁止课程、活动、照片各自建立不同的坐标体系。

## 4. Memory：独立记忆功能

详细交互、六项沉浸 Bar、双入口传送与阶段任务以 [MEMORY-SPEC.md](MEMORY-SPEC.md) 和 [MEMORY-IMPLEMENTATION.md](MEMORY-IMPLEMENTATION.md) 为准；[独立预览](memory-preview/index.html) 用于设计验收。本节为总架构概要。

记忆模块与 Campus 同级，不依赖 GLB 完成，可以使用 Mock 校园数据独立开发。

### 4.1 第一阶段功能

照片导入：

- 支持设备本地照片选择。
- 解析 EXIF。
- 获取拍摄时间、GPS、图片方向等信息。
- 将照片与记忆 ID 关联。

记忆数据：

- memoryId
- campusId
- buildingId（可选）
- GPS 坐标（可选）
- localPosition（解析成功后生成）
- 拍摄时间
- 照片资源引用
- 用户备注

GPS 不存在或不准确时，允许用户手动选择校园和地点。

### 4.2 场景呈现分级

按难度逐步实现：

1. 普通照片：空间相框展示。
2. 全景照片：球面纹理展示。
3. 景深照片：通过深度估计实现 2.5D 视差。
4. 多照片或视频：Mesh / 3DGS 场景重建。

不假设一张普通照片就能完整还原三维场景。不同重建方式采用独立的 SceneProvider。

第一版优先完成照片导入、GPS 定位、照片浏览和空间展示。

### 4.3 隐私原则

- 默认本地保存照片。
- 不未经授权上传原始照片或精确 GPS。
- 用户明确选择后才进行分享或云端同步。
- 允许无 GPS 照片手动定位。

## 5. 模块接口与依赖关系

Campus 与 Memory 不直接依赖对方内部实现。

建议先约定以下接口：

```kotlin
interface CampusLocationResolver {
    fun resolve(
        latitude: Double,
        longitude: Double
    ): CampusLocation?
}

interface MemorySceneNavigator {
    suspend fun enterMemory(memoryId: String)
    suspend fun returnToCampus()
}
```

`CampusLocation` 至少包含：

- campusId
- buildingId（可选）
- localPosition

Memory 可以通过 Mock CampusLocationResolver 完成独立开发。

正式集成时，接入 Campus 提供的真实坐标解析服务。

以上是接口设计示意，具体类型和生命周期需要结合当前 SDK 工程确认。

## 6. 空间技术选型

基于 PICO Spatial SDK：

- Stage：校园主空间。
- SpatialView：空间场景入口。
- ECS：管理校园、建筑、标记等实体。
- Entity / Component / System：场景对象和行为。
- Planar WindowContainer：课程、活动、设置等 2D 面板。
- Volumetric WindowContainer：独立 3D 展示空间。
- AttachmentPanel：挂载在 3D 对象上的 Compose 信息卡。
- Spatial Interaction：捏合、拖动、缩放、旋转和注视交互。

校园底图作为空间实体，不应简单作为普通网页窗口。

大型模型采用异步加载，按需加载资源，关注设备内存和 GPU 显存。

具体 API 以当前 PICO SDK 版本和官方文档为准。

## 7. 并行开发安排

三条工作线可以独立推进。

### A. Campus / PICO 主线

负责人：主开发者。

- 学习 Stage、ECS、Spatial UI。
- 验证 GLB 导入。
- 验证模型位置、旋转、缩放。
- 实现平面地图底图。
- 接入 `cike-3d` 的真实资产。

### B. Campus Asset Pipeline

独立开发：

- 盘点 `cike-3d` 当前资产和导出方式。
- 制定 GLB 与平面地图统一 Manifest。
- 生成建筑索引。
- 解决模型与地理坐标的对应关系。
- 不修改 PICO Stage 主入口。

### C. Memory Feature

独立开发：

- 照片选择和导入。
- EXIF 解析。
- GPS 定位。
- 本地记忆数据库。
- Mock 校园地点匹配。
- 空间照片展示。
- 沉浸式场景 Provider 的基础接口。

### 并行开发约束

1. 不同开发线使用独立分支或工作区。
2. 不同时修改 Stage 主入口、MainActivity、Gradle 配置和 Manifest。
3. Shared Core 接口先约定再集成。
4. Memory 不复制 Campus 数据或坐标系统。
5. 不直接修改共享模型资产。
6. 各模块先完成独立验收，再统一集成。

## 8. 实施里程碑

| 阶段 | Campus | Memory |
|---|---|---|
| 1 | GLB / FlatMap 统一加载接口 | 照片导入、EXIF |
| 2 | 校园坐标转换 | GPS 定位、记忆数据库 |
| 3 | 建筑、课程、活动标记 | 校园照片标记 |
| 4 | 沙盘交互和空间 UI | 沉浸式照片浏览 |
| 5 | 完整校园体验 | 3DGS / Mesh 回忆重建 |

两个模块在第三阶段开始融合，但前两阶段完全可以独立推进。

## 9. 第一轮验收标准

**Campus：**

- 能够在 Stage 中成功加载北大 GLB。
- 能调整模型位置、旋转和比例。
- 能通过同一套场景接口加载平面地图。
- 两种底图都能正确显示校园位置标记。
- 建立可验证的 GPS 与校园局部坐标转换。

**Memory：**

- 能选择照片并读取 EXIF。
- 能正确识别有 GPS 和无 GPS 两种情况。
- 能保存和读取本地记忆档案。
- 能在 Mock 校园地图上显示照片位置。
- 能通过空间相框查看照片。
- 不依赖完整校园 GLB。

## 10. 长期产品方向

最终形成三个相互连接的空间层次：

- **校园沙盘：** 建筑、道路、地形和校园空间。
- **校园活地图：** 课程、活动、建筑档案和实时信息。
- **个人记忆空间：** 用户照片、历史场景和共同回忆。

产品目标不是单纯将网页放进 VR，而是把此课已有的校园公共信息与个人记忆统一到同一个空间体验中。

**当前最高优先级：先打通 GLB / FlatMap 统一加载，同时启动 Memory 的独立基础功能开发。**

## 11. 当前主线入口更新（2026-12-08）
Campus Map 使用 DefaultWindowContainer / Volumetric，HomeVolume 挂载现有 CampusStage（仅内部实现类名）。Memory Album 的 M1 图库、原片详情与 GPS 标记在该 Volume 内完成；Memory Space 已注册独立 Full Stage。Main 统一控制 CampusStage 显隐，进入 Memory 时隐藏沙盘，关闭 Stage 后恢复并保留图库选择。旧 HomeStage 保留作为实验参考，不是正式启动路径。Full Stage 默认加载燕园 3D，使用照片的燕园 GPS 或燕园默认落点。模型不可用时保留虚拟天空与照片。真实环境透视需选择 Mixed/Progressive。


## Campus data and tuning (2026-12-10)

`CampusStage` owns the selected campus scene and delegates public data work to `CampusDataRepository`. The repository refreshes the campus registry and public event index, fetches the selected campus's GeoJSON parts from the fixed CIKE HTTPS origin, and persists successful campus snapshots under app cache storage. Yanyuan has a bundled offline map/event snapshot; other campuses require a successful first network load and are then cached. The school/campus selection is stored by `CampusSelectionPreferences`, separate from display-only `SpacePreferences`.

`CampusMapParser` converts GeoJSON buildings, roads, water, greenery and sports polygons into lightweight PICO meshes and building hit geometry. The Yanyuan tabletop prefers the packaged nine-region model and loads its buildings after attaching the environment. It falls back to the packaged single runtime GLB or the bundled flat map.

`SpaceTuningStore` stores debug model/panel/activity-bubble scale values, exports a versioned JSON profile and loads an optional profile copied into APK assets by the Gradle `spaceTuningFile` property. The standard APK packages the public PICO runtime models from `assets/campus-runtime/`.
