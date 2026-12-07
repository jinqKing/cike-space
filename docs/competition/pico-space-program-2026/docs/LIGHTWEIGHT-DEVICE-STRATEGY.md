# Lenovo 当前机器的轻量化验证策略

更新时间：2026-12-06
主机：LOCAL_DEV_HOST

## 硬件实测

- Windows 11
- 可见内存约 15.8 GB
- AMD Radeon RX550 / 550 Series，显存约 4 GB
- Intel UHD Graphics 630，报告显存约 1 GB
- JDK 21.0.12.1 实际位于 LOCAL_TOOLS/cike-jdk21/jdk-21.0.12.1+1
- PICO Spatial SDK 6.3.4
- Gradle 8.14.3 已有本地缓存
- Android SDK 原先只有 API 36 / Build Tools 36.0.0；项目需要 API 35

## 已做环境修复

- 找到 JAVA_HOME 真实路径：LOCAL_TOOLS/cike-jdk21/jdk-21.0.12.1+1（之前少了一层目录）。
- 复用本地 Gradle 8.14.3，不下载 Gradle 8.13 wrapper distribution。
- Android SDK 许可文件已存在；通过 sdkmanager 安装 platforms;android-35 和 build-tools;35.0.0。安装完成，未自动接受新的许可证。
- Gradle 离线构建因 AGP 8.13.2 插件不在缓存而失败；随后在线解析成功，使用本地 Gradle 8.14.3 完成两次 APK 构建。
- 直接请求 Google Maven、Gradle distribution 和 cikeapp.org 均返回 HTTP 200，说明基础网络可达。

## 资源与运行策略

1. 不运行 3DGS 训练，不运行大型 Blender 渲染。
2. 首版地图先使用现有网页 Map WebView；若性能/输入不合格，再降级到本地简化矢量地图。
3. 原生空间场景只放一个真实建筑 Mesh，默认不常驻 3DGS。
4. 纹理优先 1K，最高 2K；模型按需加载；首轮总资产目标 ≤25 MB。
5. 照片记忆先用一张合成/许可图片；Seedance 只作为预生成视频样例，不接实时生成。
6. 本机先做 APK 构建和低负载场景验证；PICO Emulator 单独检查兼容性，不把 RX550 的模拟器性能作为真机性能结论。
7. 最终交互和舒适度由 12月12日 PICO 真机验收决定。

## 当前限制

- RX550 4 GB 显存低于 PICO Emulator 官方建议的 8 GB 级别；可能无法运行或帧率很差。先以官方 doctor 结果和实际启动结果为准。
- 本机 16 GB RAM，适合轻量 UI、单建筑 Mesh、WebView 和普通构建，不适合高负载 3DGS 训练。
- Android SDK API 35、Build Tools 35.0.0、Sources 35 已补齐；最新 Spatial APK 与 WebView PoC 均已构建成功。


## 2026-12-06 更新
- 最小 Spatial APK 已构建成功，WebView + 本地 fallback + 照片记忆占位代码也已编译成功。最近 APK 34,169,652 bytes（约 34.17 MB）。
- Android SDK API 35、Build Tools 35.0.0、Sources 35 已补齐；PICO CLI doctor 为 PARTIAL，Spatial project checks 通过，剩余警告不阻断 APK 构建。
- PICO Emulator 未下载；当前 RX550 4GB，C 盘约 4.15GB 可用。为避免下载大型模拟器后仍无法流畅运行，暂缓安装；不把它作为 12月12日门禁。
- adb 发现 ANDROID_TEST_DEVICE Android 13 手机，不是 PICO 头显；未向其安装 Spatial APK。