# 此课 Space · CIKE Space

**此时此刻的精彩活动，尽收眼底；过去曾经的记忆瞬间，立体重现。**

此课 Space 将校园带入空间计算，让我们以一种全新的方式感知校园、探索校园、重温校园。

### 校园活动沙盘 · 发现此刻

你是否好奇，校园里正在举行什么有趣的活动、开展着怎样丰富的课程？想看看哪家食堂正热闹，寻找那些未曾留意的校园风光？

我们将校园与丰富的信息呈现在一座可交互的空间沙盘中，让校园生活尽收眼底。

### 记忆相册重现 · 重温往昔

你是否也想重新走进那些美好瞬间发生的地方，回到曾经学习、生活了四年的校园？

从一张照片出发，跨越时间与空间，重返熟悉的校园角落。让平面的照片拥有空间的纵深，让曾经的记忆再次浮现在眼前。

> 当前为开发者预览（Alpha），基于 PICO Spatial SDK。以上为产品愿景；当前可用能力和待开发功能见下文。

## 效果展示 · Preview

| 校园活动沙盘 | 记忆相册重现 |
| :--- | :--- |
| 燕园沙盘、建筑气泡、时间轴与详情面板 | 地图照片点位、空间图库与照片回忆场景 |
| [校园沙盘交互预览](docs/frontend-preview/README.md) | [回忆交互预览](docs/memory-preview/README.md) |

克隆仓库后，使用浏览器打开对应目录的 `index.html` 即可体验交互设计原型。两套预览使用示例数据，不是头显运行画面；正式应用使用 Kotlin 与 PICO 原生空间控件。

实际头显/模拟器展示图和操作视频将在素材确认可分发、完成相应验收后补充。

## 功能进度 · Features

已勾选表示已有代码实现或可选实验路径，不代表全部通过真机验收。

**校园活动沙盘**

- [x] 默认燕园沙盘，内置离线地图、建筑索引和活动快照
- [x] 64 所学校 / 188 个校区身份目录，49 个可用校区地图配置
- [x] 点击底栏学校名称切换学校与校区
- [x] 在线地图与活动数据获取、超时回退、本地持久缓存
- [x] 其他校区 GeoJSON 在线加载并生成轻量 2D 沙盘
- [x] 沙盘拖动、旋转、缩放与建筑交互
- [x] 真实校园活动气泡、建筑详情与时间轴（课程数据尚未接入）
- [x] 开发调试参数实时调整、JSON 导出和正式构建注入
- [x] 可选本地 PICO 3D 运行模型接入（尚未获公开再分发许可）
- [ ] 完整 3D 校园真机性能验收
- [ ] 课程、食堂人流及更多校园服务
- [ ] 其他校区的离线预置包与地图质量逐校验收

**记忆相册重现**

- [x] 本地照片导入、EXIF 与 GPS 信息解析
- [x] 空间照片图库
- [x] 校园范围内的照片点位与聚合
- [x] 基础照片回忆空间、切换与返回沙盘
- [x] 可选左右眼立体照片渲染接口（需要现成的 SBS 派生图）
- [ ] Full Stage 沉浸切换与真机完整交互验收
- [ ] 自动照片深度估计与立体化
- [ ] 真实尺度校园漫游及历史场景重建

账户目前为本地设置面板，未接入线上认证。校园活动来自 CIKE 公共活动数据；课程数据尚未接入。开发版提供调试参数导出，正式版可直接采用导入的调试配置。

## 快速开始 · Getting Started

### 体验与测试

当前仓库提供开发者预览源码，暂未发布 GitHub Releases 安装包。具备仓库访问权限的测试者可按下方步骤构建 APK，并在兼容 PICO Spatial 设备或 PICO SpaceOS 模拟器上安装。

详细安装、校园沙盘与回忆测试步骤、已知限制及反馈模板见 [测试指南](TESTING.md)。

### 开发环境

| 组件 | 版本 / 要求 |
| :--- | :--- |
| PICO Spatial SDK BOM | 6.3.4 |
| Kotlin | 2.1.20 |
| Android Gradle Plugin | 8.13.2 |
| Gradle Wrapper | 8.14.3 |
| JDK | 21 |
| Android SDK | API 35（min / target / compile） |
| 目标 ABI | arm64-v8a |
| Git LFS | 校园 GLB 资产 |

安装 JDK 21、Android Studio、Android SDK Platform 35、Platform Tools 和 Git LFS。首次构建需要联网下载依赖，并在 Android Studio 中选择 JDK 21 作为 Gradle JDK。

```bash
git lfs install
git clone https://github.com/jinqKing/cike-space.git
cd cike-space
git lfs pull
```

Windows：

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

macOS / Linux：

```bash
chmod +x gradlew
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

生成的安装包位于 `app/build/outputs/apk/debug/app-debug.apk`。默认构建不依赖私有照片或 54.2 MB PICO 模型，包含燕园离线地图和活动快照。其他校区首次加载需要联网，成功后会缓存。

本地测试 PICO 3D 模型时，需在已取得本地资产的 Lenovo 工作站上显式运行：

```powershell
.\gradlew.bat :app:assembleDebug -PrequireBundledCampusAssets=true
```

该模型仍为内部资产，不得随公开 APK / GitHub Release 分发。调试参数可在头显中导出 JSON，再通过 `-PspaceTuningFile=...` 注入正式构建，见 [调试参数导出](docs/DEBUG-TUNING.md)。

完整环境配置、校园数据策略、可选 3D 模型及照片解析测试见 [开发指南](docs/DEVELOPMENT.md)、[Campus Data](docs/CAMPUS-DATA.md) 和 [测试指南](TESTING.md)。

## 项目结构 · Project Structure

```text
cike-space/
├── .agents/skills/       # 项目级 PICO Spatial Skills
├── app/src/
│   ├── main/
│   │   ├── assets/campus/ # 校园目录、地图配置、燕园离线地图与活动快照
│   │   ├── java/com/cike/space/
│   │   │   ├── campus/    # 校园沙盘、校区切换、在线数据与地图渲染
│   │   │   ├── memory/    # 照片导入、定位、图库与回忆场景
│   │   │   ├── account/   # 账户与本地设置
│   │   │   ├── core/      # 共享坐标与偏好
│   │   │   └── content/   # 主场景装配
│   │   └── assets/        # 运行所需的轻量资产
│   ├── debug/             # 虚构演示数据
│   ├── test/              # JVM 单元测试
│   └── androidTest/       # 设备测试
├── data/odbl/             # 可编辑的地图数据库
├── assets/                # 可选本地资产（大型模型不入 Git）
├── docs/                  # 设计与开发文档
├── scripts/               # 构建与测试辅助脚本
└── tools/                 # 地图和模型处理工具
```

进一步阅读：[总体架构](docs/ARCHITECTURE-v1.md) · [校园数据策略](docs/CAMPUS-DATA.md) · [调试参数导出](docs/DEBUG-TUNING.md) · [数据与资产规范](docs/DATA-LAYOUT.md) · [回忆设计](docs/MEMORY-SPEC.md) · [PICO Space Program 2026 项目档案](docs/competition/pico-space-program-2026/README.md) · [历史项目档案](docs/archive/README.md) · [旧燕园沙盘原型记录](docs/archive/yanyuan-sandbox/README.md)

## 相关项目 · Related Projects

| 项目 | 定位 |
| :--- | :--- |
| 此课 · CIKE | 校园信息与校园生活服务 |
| CIKE 3D | 校园三维数字建模 |
| 此课 Space · CIKE Space | 校园空间计算与沉浸式体验 |

## 参与贡献 · Contributing

欢迎参与校园模型建设、校园数据适配、空间交互开发和设备测试，也欢迎通过 GitHub Issues 提出建议。

提交问题时建议附上设备型号、系统版本、构建版本、复现步骤及经过隐私检查的必要信息。不要上传个人照片、完整 EXIF、精确私人 GPS、原始航测或未经许可的资产。

参与开发请阅读 [贡献指南](CONTRIBUTING.md)、[测试指南](TESTING.md) 和 [隐私说明](PRIVACY.md)。

## 开源协议 · License

- 原创程序代码、技术文档、构建与测试工具、虚构演示数据：[Apache-2.0](LICENSE)。
- OpenStreetMap 衍生地图数据库：[ODbL-1.0](LICENSES/ODbL-1.0.txt)，© [OpenStreetMap contributors](https://www.openstreetmap.org/copyright)；可编辑数据见 [data/odbl/yanyuan](data/odbl/yanyuan/README.md)。
- 经确认可独立授权且明确列出的原创地图视觉作品及 3D 模型：[CC BY-NC-SA 4.0](LICENSES/CC-BY-NC-SA-4.0.txt)。该授权不限制底层 ODbL 数据；当前完整 3D 模型和 PICO 运行模型不在默认分发范围内，54.2 MB PICO 运行模型仍为本地内部资产。
- 此课品牌标识保留权利；第三方资产遵循原许可。

具体文件级范围见 [授权范围](LICENSE-SCOPE.md)、[NOTICE](NOTICE) 与 [第三方声明](THIRD_PARTY_NOTICES.md)。仓库当前为公开仓库；项目负责人已确认此前的来源授权、第三方素材与地图合规审查完成。后续变更仍须遵守[发布检查](docs/PUBLIC-RELEASE-CHECKLIST.md)和文件级授权范围。

此课 Space 是独立开发项目，并非北京大学、PICO 或其他机构的官方应用。
