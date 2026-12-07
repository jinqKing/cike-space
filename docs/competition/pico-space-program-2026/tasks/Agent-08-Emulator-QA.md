# Agent 08 — PICO Spatial 构建链与模拟器 QA

## 目标
12月7日前尽早判断能否在 Lenovo 上构建 APK 和运行 PICO Emulator，避免12月12日才暴露环境问题。

## 必读
根目录 AGENTS.md、PROJECT-BRIEF.md、PLAN-12-12.md；PICO 官方 CLI 与 Spatial SDK 6.3.4 文档。

## 环境线索
- LOCAL_DEV_HOST
- Node 24.22.1
- PICO CLI 1.0.0
- Spatial SDK 6.3.4
- JDK 21（PICO CLI bundled JDK）
- Android command-line tools 22.0
- 16GB 级 RAM，AMD Radeon RX550 4GB
- Android SDK Platform 35 / Build Tools / Platform Tools 是否安装尚未核实
- C 盘空间较少，优先把 Android SDK 放 LOCAL_TOOLS/Android/Sdk

## 工作内容
1. 核实 pico-cli doctor、Android SDK Platform 35、Build Tools、Platform Tools、Gradle/JDK 版本。
2. 先用 :app:assembleDebug 尝试构建；如缺平台组件，明确记录。
3. 需要接受 Android SDK license 时先报告具体许可，不得替用户自动接受。
4. 使用 pico-cli emulator doctor/setup 检查 PICO Emulator 是否可安装、是否满足 GPU/驱动要求；不因 RX550 低于参考配置就直接判失败，需实测。
5. 如模拟器不可用，准备替代方案：静态构建 + 本地预览/视频验证 + 12月12日真机安装。
6. 不安装到未指定的 PICO 真机，不修改 app/代码。
7. 只写 experiments/agent-08-qa/ 和 evidence/。

## 完成标准
APK 构建结果、模拟器运行结果或失败日志、具体阻塞、替代测试路径和复现步骤。
