# 此课 Space 协作与总调度规则

## 角色

### 总调度（ChatGPT）
- 维护 PROJECT-BRIEF、ARCHITECTURE、PLAN-12-12、TASK-BOARD 和 WORK-LOG。
- 管理依赖、风险、集成顺序和验收。
- 不把 Agent 的“已开始”当作“已完成”；必须检查交付文件和真实测试证据。
- 对源项目只读，不直接覆盖其他 Agent 的产物。

### 主应用 Agent
- 当前由 PICO 内置 spatial-app-dev-workflow 管理。
- 唯一拥有 app/ 应用代码写权限。
- 负责 Planner、Designer、Impl Planner、Builder、Critic 的闭环。
- 任何其他 Agent 不得并发修改 app/。

### 专项 Agent
- Map 迁移：只写 experiments/agent-05-map/
- 3D 资产：只写 assets/exports/ 和 experiments/agent-02-assets/
- 照片/Seedance：只写 memory-data/ 和 experiments/agent-07-photo/
- 模拟器 QA：只写 experiments/agent-08-qa/ 和 evidence/
- 活动与路演：只写 docs/ 和 experiments/agent-04-story/

## 交接格式

每个专项 Agent 交付：
1. REPORT.md（完成/部分完成/未完成）
2. 输出文件清单与相对路径
3. 可复现命令
4. 截图/日志/测试证据
5. 风险、未解决问题和建议的下一步

## 调度节奏

- 30 分钟内：给风险清单和验证路线。
- 2–3 小时：交一个可检查的中间结果。
- 每个工作日结束：总调度更新 WORK-LOG 和 TASK-BOARD。
- 12月11日冻结前：停止非必要的新功能开发。
