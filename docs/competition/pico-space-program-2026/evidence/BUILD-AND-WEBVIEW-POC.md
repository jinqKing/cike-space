# 2026-12-06 — APK 构建与 WebView PoC 证据

主机：LOCAL_DEV_HOST
项目：LOCAL_D_DRIVE/memory-castle-pico/app
PICO Spatial SDK：6.3.4
PICO CLI：1.0.0
JDK：21.0.12.1（LOCAL_TOOLS/cike-jdk21/jdk-21.0.12.1+1）
Gradle：8.14.3（复用本机缓存）
Android SDK：LOCAL_TOOLS/Android/Sdk（API 35、Build Tools 35.0.0、Sources 35、Platform Tools）

## 构建结果

- 命令：Gradle 8.14.3 :app:assembleDebug --no-daemon
- 结果：BUILD SUCCESSFUL
- 最近一次 WebView PoC 构建：36 actionable tasks，4 executed、32 up-to-date，约 29 秒
- APK：app/app/build/outputs/apk/debug/app-debug.apk
- 大小：34,169,652 bytes（约 34.17 MB）
- Package：com.cike.space
- compileSdk / targetSdk：35
- INTERNET 权限：已写入 APK manifest
- APK assets：确认包含 assets/map-fallback.html（17,210 bytes）

## 本轮 WebView PoC 代码

- app/src/main/java/com/cike/space/content/HomeVolume.kt
  - 加载现有公开地图 https://cikeapp.org/map
  - JavaScript / DOM Storage 已启用
  - 主文档加载失败时切换到本地 map-fallback.html
  - 原生 SpatialUI 顶部模式入口：校园沙盘 / 照片记忆
  - 照片记忆为占位界面，明确标记照片和元数据尚未接入
  - WebView 生命周期在 Composable dispose 时释放
- app/src/main/assets/map-fallback.html
  - 本地交互样例，不是真实燕园地图
- 当前状态：代码编译成功；尚未在 PICO Spatial Runtime 中运行，不能标记 WebView 运行通过。

## 项目配置与环境检查

- pico-cli project configure --platform spatial --agent-tool codex：SUCCESS
- pico-cli doctor：PARTIAL（Spatial project checks = ok；非阻断警告为 Perf 诊断依赖、Unity CLI 缺失、PICO Emulator 尚未安装）
- Android API 35、Build Tools 35.0.0、Sources 35 已安装到 D 盘 SDK。
- PICO Emulator setup：Emulator bundle 未安装；虚拟化报告 ready；Android Studio 未安装。
- 当前显卡 AMD RX550 4GB；C 盘剩余约 4.15GB，D 盘空间充足。
- 因 RX550 低于 PICO Emulator 官方建议显存，且 Emulator/AVD 默认数据路径位于 C 盘，本轮不下载大型模拟器包，避免低收益占用系统盘。首选后续真机验证。
- adb devices 仅发现 ANDROID_TEST_DEVICE（Android 13 手机），不是 PICO 头显；未向该手机安装 Spatial APK。

## 浏览器交互 Preview

- 地址：本机私有预览地址已省略
- 绑定：仅 Tailscale 地址 本机私有预览地址已省略
- 本机 HTTP GET：200
- 内容：双模式、建筑选择、时间切换、返回沙盘等静态交互稿。
- 限制：仅用于提前检查信息层级和页面交互，不证明 PICO 空间输入、WebView 运行或真机舒适度。

## 下一步

1. 确认 WebView 在 PICO Spatial Runtime 的实际呈现、射线/控制器输入和地图缩放。
2. 只导入一栋轻量真实建筑 Mesh，验证坐标和交互。
3. 连接照片记忆入口与建筑 ID；Seedance 暂时只保留预生成演示素材。
4. 12月12日 PICO 真机验收 UAT-01 至 UAT-06。

APK SHA-256: C555D4953F8BCEDA1B9C62E1187CB2D6923CE7CE2D2ACB8E5261D55A0D70B32B
