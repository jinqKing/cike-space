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

- [x] 2D 校园地图（默认燕园）
- [x] 沙盘拖动、旋转、缩放与建筑交互
- [x] 课程与活动气泡、建筑详情（虚构演示数据）
- [x] 校园时间轴与底部控制栏
- [x] 3D 校园沙盘实验入口（需另行准备获授权的本地模型）
- [ ] 完整 3D 校园运行与性能验收
- [ ] 实时课程、活动、食堂人流及更多校园服务
- [ ] 更多高校适配

**记忆相册重现**

- [x] 本地照片导入、EXIF 与 GPS 信息解析
- [x] 空间照片图库
- [x] 校园范围内的照片点位与聚合
- [x] 基础照片回忆空间、切换与返回沙盘
- [x] 可选左右眼立体照片渲染接口（需要现成的 SBS 派生图）
- [ ] Full Stage 沉浸切换与真机完整交互验收
- [ ] 自动照片深度估计与立体化
- [ ] 真实尺度校园漫游及历史场景重建

账户目前为本地设置面板，未接入线上认证。调试版课程和活动为明确标注的虚构演示数据，不应作为实时校园信息使用。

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

生成的安装包位于 `app/build/outputs/apk/debug/app-debug.apk`。默认构建不依赖私有照片或大型 3D 模型，仅使用轻量平面地图和 Debug 演示数据。

完整环境配置、可选 3D 模型及照片解析测试见 [开发指南](docs/DEVELOPMENT.md)。

## 项目结构 · Project Structure

```text
cike-space/
├── .agents/skills/       # 项目级 PICO Spatial Skills
├── app/src/
│   ├── main/
│   │   ├── java/com/cike/space/
│   │   │   ├── campus/    # 校园沙盘、气泡、时间轴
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

进一步阅读：[总体架构](docs/ARCHITECTURE-v1.md) · [数据与资产规范](docs/DATA-LAYOUT.md) · [回忆设计](docs/MEMORY-SPEC.md) · [PICO Space Program 2026 项目档案](docs/competition/pico-space-program-2026/README.md) · [历史项目档案](docs/archive/README.md) · [旧燕园沙盘原型记录](docs/archive/yanyuan-sandbox/README.md)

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
- 经确认可独立授权且明确列出的原创地图视觉作品及 3D 模型：[CC BY-NC-SA 4.0](LICENSES/CC-BY-NC-SA-4.0.txt)。该授权不限制底层 ODbL 数据；当前完整 3D 模型和 PICO 预览模型不在默认分发范围内。
- 此课品牌标识保留权利；第三方资产遵循原许可。

具体文件级范围见 [授权范围](LICENSE-SCOPE.md)、[NOTICE](NOTICE) 与 [第三方声明](THIRD_PARTY_NOTICES.md)。仓库当前为公开仓库；项目负责人已确认此前的来源授权、第三方素材与地图合规审查完成。后续变更仍须遵守[发布检查](docs/PUBLIC-RELEASE-CHECKLIST.md)和文件级授权范围。

此课 Space 是独立开发项目，并非北京大学、PICO 或其他机构的官方应用。
