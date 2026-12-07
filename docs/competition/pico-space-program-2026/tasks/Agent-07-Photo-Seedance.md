# Agent 07 — 照片记忆与 Seedance / PICO SGS 对照实验

## 目标
12月10日前判断静态照片动态化和 3D 化各自是否值得集成，并输出一个可展示的本地实验。

## 必读
- 根目录 AGENTS.md、PROJECT-BRIEF.md、ARCHITECTURE.md、docs/SEEDANCE-AND-3D-EXPERIMENT.md
- LOCAL_CIKE-demos/yanyuan-photo-review/AGENTS.md、WORKFLOW.md、README.md（只读）

## 工作内容
1. 先用合成校园照片或明确许可素材，不使用真实私人照片。
2. 核实 Seedance 当前应用/API 能力、账号访问方式、价格、生成时延、数据存储和隐私条款。
3. Seedance 图生视频只测试静态照片动态化，输出 MP4，明确它不是自由视角 3D。
4. 单独评估 PICO Spatial Generation Service image_to_3d，先估算 credits，不未经授权发起收费任务。
5. 如果需要付费/余额消耗或上传任何真实照片，先停下并向项目负责人报告，不要自行批准。
6. 设计本地照片记忆 schema：photo_ref、timestamp、building_id、location、heading、confidence、asset_type、privacy_scope。
7. 输出原图/视频/3D 的质量对比、提示词、耗时、积分/成本、文件体积、隐私风险和推荐。
8. 只写 experiments/agent-07-photo/ 与 memory-data/。

## 禁止
不得上传原始航测、真实个人照片、GPS、相机位姿或校园私有影像；不得修改照片工作台和 app/。

## 完成标准
一份明确的技术结论：Seedance 动态化是否值得作为体验；3D 化应该用哪条路线；真实照片如何安全接入。
