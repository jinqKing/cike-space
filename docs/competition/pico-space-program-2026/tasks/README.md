# Agent 工作包分配

## 总体规则
- 每个 Agent 开始前阅读项目根目录 AGENTS.md、PROJECT-BRIEF.md、ARCHITECTURE.md、PLAN-12-12.md 和自己对应的工作包。
- 所有源项目只读；只写自己工作包指定的目录。
- PICO 主应用 app/ 当前由一个 PICO 内置 spatial-app-dev-workflow Run 管理，其他 Agent 不得修改 app/。
- Agent 自己写 REPORT.md；根目录 TASK-BOARD.md 与 WORK-LOG.md 只由总调度更新。
- 不得上传真实私人照片、航测、GPS、相机位姿或校园私有数据到第三方云服务。

## 当前推荐分工
1. 主应用：PICO 内置 spatial-app-dev-workflow，负责 app/ 规划、设计、实现、评审和构建。
2. Agent 05：Map 迁移盘点与 WebView PoC，只写 experiments/agent-05-map/。
3. Agent 06：燕园建筑资产导出与轻量化，只写 assets/exports/ 和 experiments/agent-02-assets/。
4. Agent 07：照片记忆、Seedance 与 PICO SGS 对照实验，只写 memory-data/ 和 experiments/agent-07-photo/。
5. Agent 08：模拟器和构建 QA，只写 experiments/agent-08-qa/ 和 evidence/。
6. Agent 04（可选）：活动数据和演示叙事，只写 docs/ 与 experiments/agent-04-story/。

## 旧工作包说明
- Agent-01-Spatial-Runtime.md 与主应用环境/运行时工作有重叠，默认不再单独启动，除非总调度重新分配。
- Agent-02-Campus-Assets.md 是旧版资产工作包，优先使用更具体的 Agent-06-3D-Assets.md。
- Agent-03-Photo-Memory.md 是旧版照片工作包，优先使用更具体的 Agent-07-Photo-Seedance.md。

## 汇报节奏
- 开始后 30 分钟内提交风险报告。
- 之后每 2–3 小时交付一个可审阅里程碑；遇到阻塞立即报告。
- 每项交付包含路径、复现步骤、真实测试证据、已知限制、下一步。
