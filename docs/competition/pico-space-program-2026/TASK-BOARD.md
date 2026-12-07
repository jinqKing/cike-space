# 此课 Space 任务看板

最后更新：2026-12-06（北京时间）

## 总目标
12月11日晚冻结一个可演示版本；12月12日进行线下真机调试。主线是“网页 Map 迁移 → 2D 校园底图 → 真实 3D 建筑 → 照片记忆”。作品提交截止 12月19日 09:00。

## 当前状态

| 工作流 | 状态 | 负责人 | 输出位置 | 备注 |
|---|---|---|---|---|
| 总体规划与产品架构 | 已完成初稿 | ChatGPT 总调度 | 根目录文档 | 后续根据实测更新 |
| PICO Spatial 主应用 | 进行中 | 总调度（直接集成） | app/ | 初始 APK 与 WebView + 照片层占位已编译成功（34.17 MB）；尚未在 Spatial Runtime 运行。内置 Run 仍停在 Designer waiting，无活动 app writer。 |
| Map 页面迁移盘点 | 进行中 | 总调度；Agent 05 可补独立审查 | experiments/agent-05-map/ | 已完成模块盘点；app 内 WebView 远程地图 + 本地 fallback PoC 编译成功，尚无 PICO Runtime 运行证据。 |
| 3D 建筑资产导出 | 待分配 | 外部分工 Agent | assets/exports/、experiments/agent-02-assets/ | 1 栋真实燕园建筑为必需；第 2–3 栋可选，优先 Mesh；3DGS 只做单体对照 |
| Seedance / SGS 实验 | 待分配 | 外部分工 Agent | experiments/agent-07-photo/、memory-data/ | 仅合成/许可素材；费用与隐私先审 |
| 模拟器与构建 QA | 构建通过；模拟器暂缓 | ChatGPT 总调度 | evidence/2026-12-06/main/、experiments/agent-08-qa/ | API 35 / Build Tools / Sources 已安装；APK 34.17 MB 构建成功。PICO Emulator 未安装；RX550 4GB、C 盘仅约 4.15 GB，暂不下载大型模拟器。 |
| 产品交互设计/用户验收 | 标准已具体化 | 用户主验收；总调度记录 | docs/INTERACTION-ACCEPTANCE.md | P0 主线 UAT-01 至 UAT-06；只以真机验证作为最终交互通过 |
| 内容/演示叙事 | 待分配 | 外部分工 Agent | docs/、experiments/agent-04-story/ | 建筑、活动、空间记忆叙事 |

## PICO 主应用 Run

- Workflow：spatial-app-dev-workflow 4.0.0
- Run ID：run-c09f8cb9-e022-40af-b678-6ec6cd61a029
- Project：LOCAL_D_DRIVE/memory-castle-pico/app
- 角色：Planner / Designer / Impl Planner / Builder / Critic；Asset collaborator 单独写 app/assets-production/。
- 当前观察：Run revision 120，status=waiting；Planner 完成，Designer 因 Figma 占位路径 [PATH] 两次恢复仍未完成，Builder 未开始；无活动 app writer。主集成已直接实现 WebView PoC 并构建成功，APK 34,169,652 bytes。PICO Emulator 未安装，尚无 PICO Runtime/真机运行证据。
- 不能让其他 Agent 同时修改 app/；若切换执行模式，先确认当前 Run 与 app writer 已停止。

## 关键依赖

1. Map 迁移决策依赖 WebView 嵌入验证。
2. 3D 建筑加载依赖 PICO Spatial 支持的模型格式与坐标变换验证。
3. Seedance 依赖合成测试素材、账号/接口可用性及费用确认。
4. 12月12日真机调试依赖 APK 可安装、主沙盘可交互、至少一个建筑模型可见。
5. 任何真实照片上传或付费生成调用都需要用户明确批准。PICO SGS CLI 已安装但当前未登录（authenticated=false）；Seedance 尚未登录/生成。

## 近期证据

- 构建与 WebView PoC 记录：evidence/2026-12-06/main/BUILD-AND-WEBVIEW-POC.md。
- 浏览器交互 Preview：本机私有预览地址已省略（仅交互草案，不是 PICO Runtime）。

## 外部分工建议

- Agent A（优先）：独立完成 Map P0/P1/P2 功能矩阵，并在可用 PICO Runtime 中验证 WebView 的射线/控制器输入、缩放和页面状态；只写 experiments/agent-05-map/，不改 app/。
- Agent B：优先导出 1 栋燕园真实建筑 Mesh（必需），第 2–3 栋可选；记录坐标/面数/体积，3DGS 只做单体对照。
- Agent C（主线稳定后）：用合成/许可样片做 Seedance 图生视频和 SGS image-to-3D 对照，不上传个人照片或原始航测。
- Agent D（可选）：活动内容和 60–90 秒演示叙事。
- 总调度：应用主线、构建/模拟器、集成、验收、日志与风险。

## 更新约定

每个 Agent 只更新自己的工作目录和 REPORT.md。总调度在每个实质性里程碑后更新 TASK-BOARD.md 和 WORK-LOG.md；只有日期/里程碑变化才修改 PLAN-12-12.md。
