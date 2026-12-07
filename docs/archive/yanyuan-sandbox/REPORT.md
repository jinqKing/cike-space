# 此课 Space · 燕园沙盘

## 2D 版本

燕园 2D 地图铺在桌面底板上。点按有名称的建筑会高亮其地图轮廓，并在上方显示只含建筑名的卡片。点按地图空白处收起卡片。桌面摆放和北京时间时间轴沿用原型交互。

底图和命中轮廓取自 Cike 仓库提交 `1ad7542de668` 的燕园地图配置和五个压缩地图分块。默认构建从 `app/src/main/flat-assets` 读取 2D 资产。修改底图时，用下列命令一同更新底板和选中轮廓。生成脚本使用 Python、Pillow、NumPy 和 mapbox-earcut。

```powershell
python tools/prepare-yanyuan-flat.py LOCAL_D_DRIVE/cike app/src/main/flat-assets/campus
.\gradlew.bat :app:assembleDebug
```

## 3D 原型记录

以下复现命令对应 3D 原型 v9 的源码和资产。

此课 Space 使用 PICO OS 6 Spatial Stage 加载燕园桌面沙盘。沙盘近侧有原生时间轴，短按建筑会在对应位置打开详情。沙盘使用自带底板和默认桌面高度。系统识别到适合的桌面平面时，可以将同一个沙盘吸附到该平面。

## 资产来源与处理

- CIKE 地图源代码取自 `LOCAL_D_DRIVE/cike-worktrees/full-experience-261206` 的 `perf/subpages-261206`，提交 `1641c59021250fc0c9f21b6f579b5e89e4ec9bdf`。同期远端 `stable` 为 `0cc62f50339b20d26a91a876b2400635bdcf990e`，两者的地图组件、燕园配置和模型加载代码一致，地图入口差异为跨文档过渡样式。
- 燕园资产采用线上指针指向的独立版本 `eda3f00760f7b737012e0f8deeb4d1798755d0f0bdc89c6c4b54e9b2dc780b3d`。转换读取本机留存的同一版本，核对 manifest、metadata、全部 62 个解码后分块以及两份使用到的图集。[燕园当前版本指针](https://data.cikeapp.org/scene3d/pku/yanyuan/current.json)
- 转换保留原资产的坐标关系、建筑网格、地形、水面、基础颜色、标牌和雕塑贴图。按桌面可见尺度选取细节，从既有网格简化植被与小部件，并用 Spatial 原生材质和照明呈现。网页的实时反射、近景材质细节和后处理未进入这版桌面总览。
- 原始文件包括 2,333.6 万个实例化三角面。桌面版包含 88.8 万个三角面、14,123 个保留实例与 329 个有保留网格的建筑标识。GLB 为 62.2 MB，静态包围盒约为 1.09 × 0.052 × 0.93 米。完整哈希和计数见 `app/src/main/assets/campus/yanyuan-provenance.json`。

## 模型操作

- 注视或将手指靠近模型时，使用系统的模型高亮反馈。
- 单手捏住后移动模型。手指直接横扫时绕垂直轴转动。
- 双手捏合后相对移动可缩放、旋转，也能移动整个沙盘。对模型快速连续点按两次恢复默认摆放。
- 平面识别依赖当前场景和空间数据权限。没有可用桌面时，继续使用手动摆放。
- 时间轴按北京时间显示，并提供前一天、后一天、全天拖动和返回现在。手动选择后保持所选时刻，点击「现在」恢复跟随当前时间。
- 点按建筑打开名称、分类及资产提供的层数和高度。点击「关闭」或沙盘空白处收起详情。拖动操作仍移动整个沙盘。

## 复现

运行环境为 PICO Spatial SDK 6.3.4、PICO Emulator 6.3.0、Android SDK 35、JDK 21 和 Gradle 8.14.3。APK 使用独立的测试包名 `com.cike.space.sandbox` 与本机调试签名。

直接用现有资产构建。

```powershell
Set-Location 'LOCAL_D_DRIVE/cike-space/yanyuan-sandbox'
.\gradlew.bat :app:assembleDebug
```

从资产副本重建需要 Node.js、Python 和 Pillow。新版使用它自己的 `publish-root/scene3d/pku/yanyuan` 目录，目录下应有 `current.json`、`releases/` 和 `objects/`。转换脚本读取该目录内的发布指针，并核对清单、模型数据和图集。相同的发布格式可直接复用脚本。

```powershell
npm ci --ignore-scripts
$release = 'LOCAL_D_DRIVE/cike-3d-yanyuan/runs/2026-12-06-online-release-v1/publish-root/scene3d/pku/yanyuan'
$preview = Join-Path ([System.IO.Path]::GetTempPath()) ('cike-yanyuan-' + [guid]::NewGuid().ToString('N'))
node tools/prepare-yanyuan.mjs $release $preview
if ($LASTEXITCODE -ne 0) { throw '燕园资产转换失败' }
Get-Content "$preview/yanyuan-provenance.json"
```

确认 `releaseId` 为这次要测的版本，检查输出的包围盒、三角面及建筑数。确认后将预览目录中的 `yanyuan.glb`、`yanyuan-provenance.json` 和 `yanyuan-buildings.json` 一起复制到 `app/src/main/assets/campus/`，递增 `app/build.gradle.kts` 的 `versionCode`，再构建并覆盖安装。建筑索引记录同一版本的 GLB 哈希，索引和版本记录不一致时，应用保留模型加载并在 Logcat 报告原因。

### 本机打开 PICO 模拟器

| 项目 | 本机位置 |
| --- | --- |
| PICO CLI | `LOCAL_D_DRIVE/tools/npm-global/pico-cli.cmd` |
| 模拟器程序 | `LOCAL_D_DRIVE/cike-space/.emulator/sdk/6.3/emulator/emulator.exe` |
| 虚拟设备配置 | `LOCAL_C_DRIVE/Users/lenovo/.pico/avd/CikeSpace_PICO_6_3.ini` |
| 虚拟设备数据盘 | `LOCAL_D_DRIVE/cike-space/.emulator/avd/CikeSpace_PICO_6_3.avd` |
| 最新沙盘调试 APK | `LOCAL_D_DRIVE/cike-space/yanyuan-sandbox/app/build/outputs/apk/debug/app-debug.apk` |

在 PowerShell 中用 PICO CLI 启动现有虚拟设备。等系统主界面出现，在应用列表点「此课 Space」。

```powershell
$env:PICO_HOME = 'LOCAL_D_DRIVE/cike-space/.emulator/sdk'
$env:ANDROID_HOME = 'LOCAL_D_DRIVE/Tools/Android/Sdk'
$env:ANDROID_AVD_HOME = 'LOCAL_C_DRIVE/Users/lenovo/.pico/avd'
$env:Path = 'LOCAL_D_DRIVE/tools/npm-global;LOCAL_D_DRIVE/Tools/Android/Sdk/platform-tools;' + $env:Path
$pico = 'LOCAL_D_DRIVE/tools/npm-global/pico-cli.cmd'
& $pico emulator start --avd CikeSpace_PICO_6_3 --version 6.3 -y
```

也可以从 PowerShell 直接启动模拟器程序。

```powershell
$env:ANDROID_HOME = 'LOCAL_D_DRIVE/Tools/Android/Sdk'
$env:ANDROID_AVD_HOME = 'LOCAL_C_DRIVE/Users/lenovo/.pico/avd'
Set-Location 'LOCAL_D_DRIVE/cike-space/.emulator/sdk/6.3/emulator'
.\emulator.exe -avd CikeSpace_PICO_6_3
```

需要重新下载 6.3 镜像时，在上面设置过 `PICO_HOME` 和 `$pico` 的窗口运行 `& $pico emulator install --version 6.3 -y`。[PICO 官方下载页](https://developer.picoxr.com/resources/?platform=native) · [PICO CLI 模拟器指南](https://developer.picoxr.com/document/pico-cli/emulator-guide/)

换 APK 时先查状态，确认设备 ID 后再安装。以下为本机验收使用的设备 ID。

```powershell
& $pico emulator status --format json
& $pico app install 'LOCAL_D_DRIVE/cike-space/yanyuan-sandbox/app/build/outputs/apk/debug/app-debug.apk' --device PICO_EMULATOR_DEVICE --replace --grant-permissions
& $pico app launch com.cike.space.sandbox --device PICO_EMULATOR_DEVICE
```

也可以用 Android Studio 打开 `yanyuan-sandbox`，选择 `app` 配置与正在运行的 PICO 模拟器，再点 Run 或 Debug。打开 Logcat 搜索 `CikeYanyuan`，可以看到导入结果、模型命中和拖动后的位姿。也可以在另一个 PowerShell 窗口执行 `LOCAL_D_DRIVE/Tools/Android/Sdk/platform-tools/adb.exe -s PICO_EMULATOR_DEVICE logcat -s CikeYanyuan:I`。用鼠标在 Eye & Hand 模式瞄准沙盘，按下并拖动后松开。摄像头手势在模拟器的 Settings → Labs → Hand Tracking 启用。[PICO 模拟器调试](https://developer.picoxr.com/document/spatial-toolkit/manage-pico-emulator/) · [手势模拟](https://developer.picoxr.com/document/spatial-toolkit/emulator-handtracking/)

如果需要复跑自动化，先让镜头回到默认视角，保持沙盘在屏幕下方。命中回执以应用日志的 `Model tapped` 和 `drag completed` 为准。窗口视角改动后，坐标按可见沙盘位置重新选取。

```powershell
pico-cli emulator input tap --source eye_hand --x 0.56 --y 0.85 --hold-ms 200
pico-cli emulator input drag '@evidence/drag-path.json' --source eye_hand --hold-before-ms 260 --hold-after-ms 200
```

## 验证

当前 APK 的版本、包名、签名证书及 SHA-256 见 `evidence/apk.json`。首轮 ARM64 构建成功导入模型，但 Android 记录了冷启动 ANR。试用 x86_64 后确认这版模拟器的 Spatial 客户端库仍要求 ARM64，随后恢复使用模板的 ARM64 ABI 并保留精简后的模型。

在 PICO Emulator 6.3.0（`PICO_EMULATOR_DEVICE`）上验证了首版可用包 `versionCode 6`。APK 为 96.2 MB。主机配备 Radeon RX 550 4 GB，来宾为 4 GB 内存。

| 检查 | 实测结果 | 证据 |
| --- | --- | --- |
| 构建与安装 | `assembleDebug` 成功，签名校验通过，模拟器启动应用 | [v6 APK 校验](evidence/apk-v6.json)、[安装回执](evidence/emulator-install-v6.json) |
| 原生 Stage | 完整燕园桌面总览可见，默认底座高度为 0.86 米 | [初始视图](evidence/stage-v6.png)、[俯览](evidence/table-overview.png) |
| 注视捏合与拖动 | 来宾记录模型命中。模型从 `(0, 0.86, −1.65)` 移至 `(0.4266, 1.0134, −1.65)`，前后画面一致 | [交互日志](evidence/interaction-v6.log)、[拖动后](evidence/after-drag.png) |
| 重新进入 | 停止并重开应用后，沙盘再次显示在默认位置。最终两个进程均无 ANR 记录 | [重开日志](evidence/reentry-v6.log)、[重开画面](evidence/reentry.png)、[进程事件](evidence/lifecycle-v6.log) |
| 宿主性能记录 | 两次启动的模型导入耗时分别为 6.28 秒和 6.77 秒。拖动完成后应用进程 PSS 约 383 MiB | [首次导入](evidence/model-v6.log)、[内存快照](evidence/meminfo-v6.txt) |

本轮在模拟器验证了桌面高度下的手动摆放。真实桌面识别与吸附、直接触碰、双手缩放与旋转、独立的高亮反馈及双击复位仍待操作验证。当前没有帧率或头显显存测量。桌面平面跟随按当前会话处理。

## 颜色修正

`versionCode 7` 在导出时按原网页着色器的 `pow(rgb, 2.2)` 处理实例颜色，再写入 glTF 的线性 `COLOR_0`。文件比较确认网格、法线、索引和图集字节一致。原生 Stage 始终使用固定布光，本次对照也使用同一模拟器背景和视角。修正后湖面、植被和建筑颜色更容易区分。[GLB 对比](evidence/glb-color-v7.json) · [修正前](evidence/table-overview.png) · [修正后](evidence/table-overview-v7.png) · [glTF 颜色规范](https://registry.khronos.org/glTF/specs/2.0/glTF-2.0.html#metallic-roughness-material)

v7 已在同一模拟器覆盖安装并回归了点按及拖动。沙盘向右移动约 42 厘米，来宾日志记录了点击命中。本次模拟器重启后首次模型导入约 11.3 秒。[安装](evidence/emulator-install-v7.json) · [交互日志](evidence/interaction-v7.log) · [拖动后](evidence/after-drag-v7.png)

## 时间轴和建筑详情验收

最终测试包为 `versionCode 9`。在 PICO Emulator 6.3.0 上完成构建、签名校验、覆盖安装和启动。沙盘 GLB 与校色版逐字节一致。建筑索引包含 329 个唯一的资产 ID，运行时为每栋楼注册独立的包围盒碰撞体。[APK 校验](evidence/apk.json) · [安装](evidence/emulator-install-v9.json) · [启动日志](evidence/model-v9.log)

- 时间轴位于沙盘近侧偏左。原生控件回归通过切换日期、选中 12:00 和返回现在。下一天在 v8 验证，前一天、滑块设值和返回现在在 v9 验证。模拟器注视和控制器射线没有在本轮复现滑块拖动，滑块设值通过原生可访问性操作验证。[交互日志](evidence/ui-interaction-v9.log) · [滑块回执](evidence/timeline-set-v9.json)
- 「30楼」短按命中详情，显示名称、类别、楼层和高度。沙盘向右移动约 28 厘米后，详情和时间轴仍可见，并能关闭详情。相邻或不规则建筑使用包围盒进行基础选中，细部命中仍需后续校准。[沙盘和卡片](evidence/yanyuan-details-timeline-v9.png) · [拖动后](evidence/yanyuan-after-drag-v9.png) · [详情关闭回执](evidence/building-close-v9.json)

## 活动地图的接入点

时间轴用 `CampusTimeline.selected` 提供北京时间的日期和分钟。建筑索引以 `pickId` 响应原生模型选择，并带有资产中的建筑 ID 和墙体包围盒。下一轮用燕园地点表关联活动业务地点和建筑资产 ID，然后按选中的时间投放空间标记及详情入口。建筑名和别名可辅助校对映射。

时间轴和建筑详情都使用 Stage 内的原生 SpatialUI 附着面板。详情根据选中建筑的屋顶位置更新，保留固定的面板尺寸。搜索、图层等全局入口可随后放在沙盘旁的 Planar 窗口。[PICO 3D 对象交互](https://developer.picoxr.com/document/spatial-sdk/basic-interactions-among-3d-entities/) · [附着面板 API](https://developer.picoxr.com/spatial-api/6.3.4/spatialui/foundation/com.pico.spatial.ui.foundation.content/attachment-panel-component.html)
