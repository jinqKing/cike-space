# Agent 01 — PICO Spatial 环境与最小运行闭环

## 目标
在 12月7日前证明：PICO Spatial SDK 项目能创建、构建，并在 PICO Emulator 或明确替代路径上运行。此任务不开发完整校园应用。

## 必读
根目录 AGENTS.md、README.md、PLAN-12-12.md；官方文档：
- https://developer.picoxr.com/document/pico-cli/quickstart-spatial/
- https://developer.picoxr.com/document/pico-cli/
- https://developer.picoxr.com/document/spatial-toolkit/install-spatial-plugin/

## 环境现状（开始前重新核验）
主机 LOCAL_DEV_HOST；Node 24.22.1；PICO CLI 1.0.0 npm 包正在安装/验证；未发现 Android Studio、系统 PATH 中的 Java/adb；D盘空间充足；16GB级内存；GPU 为 Radeon RX550 4GB，低于官方参考 GPU 门槛。检查 LOCAL_TOOLS/cike-jdk21、DevEcoStudio 是否含可用 JDK，禁止假设路径有效。

## 工作内容
1. 验证 pico-cli 版本、setup/doctor、knowledge list/use；使用当前 CLI 1.0.x 和官方最新 Spatial SDK 知识。
2. 检查/安装必需工具。安装目录优先 LOCAL_TOOLS；避免占用 C 盘（仅约7GB可用）。安装前报告预计下载量；必要时先只完成构建链，不装模拟器。
3. 创建独立项目 experiments/agent-01-spatial/，先试 planar 最小模板，再验证 stage 或 volumetric 模板；记录各模板差异。
4. 验证至少两个空间窗口、一个三维内容容器/Stage 的官方实现方式。以当前知识库和 Sample 为准，不凭记忆编 API。
5. 生成 debug APK，保存 build log、APK hash、CLI/SDK/Gradle/JDK 版本。
6. 若 Emulator 因 GPU/内存不兼容失败，给出具体日志和替代策略（仅构建、云/另一台机器模拟、12日真机验证）；不要把模拟器未跑通误报为应用失败。
7. 形成 REPORT.md 和可复现命令。

## 不允许
- 不写主项目 app/。
- 不安装/维护第二条 Unity 正式应用。
- 不要为了通过环境检查而清理其它 Cike 项目或修改全局系统策略。
- 不擅自连接/安装到用户未指定的 PICO 真机。

## 完成标准
至少一个官方模板构建成功；多窗口与3D容器能力有官方 API/示例证据；Emulator 结果或失败日志明确；完整复现说明。
