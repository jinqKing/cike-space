# 此课 Space 工作进度总日志

规则：每次实质性工作后，由总调度追加一条简短记录；各 Agent 不直接编辑本文件，只更新自己的 REPORT.md。时间统一使用北京时间。

## 2026-12-06 — 项目启动与环境准备

### 已完成
- 用户确认已报名 PICO Space Program 2026，目标赛道为 Spatial 空间应用创作。
- 计划 2026-12-12 预约线下真机调试；作品提交截止 2026-12-19 09:00；入围结果 2026-12-24。
- 在 Lenovo LOCAL_DEV_HOST 创建独立项目目录 LOCAL_D_DRIVE/memory-castle-pico。
- 建立项目规则、README、12月12日倒排计划、报名记录、产品定位和两个层级架构。
- 安装 PICO CLI 1.0.0；配置 PICO Spatial 6.3 Knowledge / 6.3.4 SDK。
- 安装 Codex CLI 0.174.0，PICO Spatial 插件配置成功。
- 安装 Android command-line tools 22.0；配置 JDK 21 与 Android SDK 路径。Android 平台组件是否齐全、许可是否需要接受，仍需验证。
- 创建 Kotlin Volumetric 工程：LOCAL_D_DRIVE/memory-castle-pico/app，包名 com.cike.space。
- 启动 PICO 内置 spatial-app-dev-workflow 4.0.0，Run ID：run-c09f8cb9-e022-40af-b678-6ec6cd61a029。Planner 已完成，Designer 正在执行；Builder 尚未开始。
- 只读检查 CIKE /map 页面：HTML 引入 13 个入口脚本和 29 个样式表；使用 Leaflet、自定义校园矢量地图和 Three.js 校园 3D 地图；存在建筑信息、搜索、活动覆盖、时间轴、校区选择等模块。
- 创建 AgentDock 持久化总任务：tsk_9ecfb90eed4ce037。

### 尚未完成 / 风险
- 尚无 APK 构建成功记录。
- 尚无 PICO Emulator 成功启动记录；Lenovo GPU 为 AMD Radeon RX550 4GB，低于 PICO 官方参考 GTX 1060，需实测。
- Android SDK Platform 35 / Build Tools / Platform Tools 尚未确认安装；若安装需接受许可证，先报告用户。
- 当前 PICO workflow 仍在 Designer 阶段，未生成可验收应用。
- WebView 嵌入 Spatial 的具体 Compose 实现尚未跑通。
- 真实建筑资产尚未导入；照片与 Seedance 尚未测试。

### 下一步
1. 完成网页 Map 功能盘点和 WebView 兼容性验证。
2. 完成最小 Spatial 构建；判断 Emulator 是否可用。
3. 选定 1–3 栋燕园建筑并导出轻量资产。
4. 用合成测试图分别跑 Seedance 图生视频与 PICO SGS image-to-3D，比较结果。
5. 每次 Agent 交付后由总调度更新本日志和任务板。

## 2026-12-06 — Map 迁移与 PICO 工作流恢复

- 深入检查 CIKE /map 的入口与模块：确认 13 个入口脚本、29 个样式表；map-app.js 是 composition root，2D 使用 Leaflet + campus-vector-map，3D 使用 campus-3d-map + Three.js。
- 新增 docs/MAP-MIGRATION.md：推荐先在 Spatial Planar 面板中用 WebView 复用现有 Map，再用原生 Spatial 叠加 1–3 栋真实建筑，最后按价值原生化交互。
- 新增 docs/TEAM-OPERATING-MODEL.md，明确总调度、主应用 Agent 和专项 Agent 的目录写入边界。
- PICO Designer 首次运行因设计交接缺少 2D Preview/region index 而暂停。总调度创建 app/design/preview.html 与 design/design-doc.md，使用 PICO Designer 自带 scanner 生成 11 个区域的 preview-regions.json，并成功通过 tree 检查。
- 已通过 pico-cli workflow resume 恢复原 Run（revision 73），当前 Designer 重新执行；尚未进入 Builder。
- PICO doctor 确认 Android SDK 未安装；Emulator doctor 确认 Platform 35 / Sources 35 和 PICO Emulator bundle 缺失，虚拟化检查通过。安装 SDK 需要处理 Android SDK license，未擅自接受。

## 2026-12-06 — Seedance / SGS 与模拟器风险确认

- PICO CLI tool list 显示 pico-sgs-cli-cn 0.1.15 已就绪；image_to_3d 支持 rodin-2.5 系列和 tripo-v3.1，可配置纹理、目标面数，并有只读 estimate_credits 命令。
- PICO Auth 当前 authenticated=false；SGS 积分估算因未登录返回 NOT_LOGGED_IN。没有登录、上传图像或发起生成任务。
- 已确认 Seedance 是图生视频路线；PICO SGS image_to_3d 是独立 3D 路线，二者不能混为一谈。
- PICO 官方 Emulator 要求 Windows GPU 至少 GTX 1060 且显存不低于 8GB，并建议预留 12GB 可用内存；本机 AMD RX550 4GB 不满足官方最低要求，因此不把 Lenovo 模拟器作为12月12日交付前置，仍可在其他高配主机验证，最终以真机为准。
- PICO Emulator / Spatial 构建链仍缺 Android SDK Platform 35、Sources 35 和相关 Build Tools；未接受任何 Android SDK 许可证。

## 2026-12-06 — PICO Spatial 3DGS 能力确认

- 查阅 PICO Spatial SDK 官方 6.3.4 release notes：SDK 自 6.1.9 起支持 PLY / SPZ 与 GaussianSplattingComponent；6.3.4 也提供 AttachmentPanelStyle，可将 2D 信息面板挂载到 3D Entity。
- 因此建筑资产工作包调整为同一建筑优先比较 Mesh 与 3DGS 两种表示：Mesh 负责语义结构/建筑 ID/交互，3DGS 负责高保真视觉；是否混合使用由实际加载和性能测试决定。
- PICO OS 6 WebView 官方文档确认 WebView 可嵌入原生应用，且支持 Web API、Unified Web Rendering、Natural Interaction、控制器交互和 WebXR；只有 Web App Runtime 支持 WebSpatial。该依据支持先 WebView 迁移 CIKE Map，再渐进原生化。
- Seedance 官方 API 页列出 2.5 / 2.0 图生视频 API、合作伙伴申请入口及 token 计费；它是视频生成，不是自由视角 3D。

## 2026-12-06 — 首个 APK 与 WebView PoC

- 修正 JAVA_HOME 实际路径，复用本地 Gradle 8.14.3；补齐 LOCAL_TOOLS/Android/Sdk 的 API 35、Build Tools 35.0.0、Sources 35。
- `pico-cli project configure --platform spatial --agent-tool codex` 成功；`pico-cli doctor` 状态 PARTIAL，Spatial project checks 通过，剩余警告是 Perf 诊断依赖、Unity CLI 缺失、PICO Emulator 尚未安装。
- 首次空白 Spatial APK 构建成功；随后实现 WebView 远程加载 cikeapp.org/map、本地 HTML fallback、校园沙盘/照片记忆原生入口和照片占位信息，第二次构建也成功。
- 最新 APK：LOCAL_D_DRIVE/memory-castle-pico/app/app/build/outputs/apk/debug/app-debug.apk，34,169,652 bytes；aapt 确认 package com.cike.space、compileSdk/targetSdk 35、INTERNET 权限；ZIP 检查确认 map-fallback.html 已打包。
- 运行限制：尚未在 PICO Spatial Runtime 运行。adb 只发现 ANDROID_TEST_DEVICE Android 13 手机，不是 PICO 头显；未向该手机安装 Spatial APK。
- PICO Emulator setup：虚拟化 ready、Android API 35/Sources 35 齐全，但 Emulator bundle 未安装、Android Studio 未安装。RX550 4GB、C盘仅约 4.15GB 可用，决定暂缓大型模拟器下载。
- 提供 Tailscale 浏览器交互 Preview：本机私有预览地址已省略，HTTP 200；仅用于先行验收信息层级与基本页面交互，不冒充 PICO 运行证据。
- 新增用户交互验收标准 docs/INTERACTION-ACCEPTANCE.md 和本轮证据 evidence/2026-12-06/main/BUILD-AND-WEBVIEW-POC.md。

- 最新 APK SHA-256：C555D4953F8BCEDA1B9C62E1187CB2D6923CE7CE2D2ACB8E5261D55A0D70B32B。浏览器 Preview 再次验证 HTTP 200，Tailscale 端口 8766 正在监听。
