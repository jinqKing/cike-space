# Agent 03 — 照片空间定位与记忆入口

## 目标
12月9日前做出一个本地照片记忆数据样例：照片与建筑/地点/拍摄时间/方向关联，并能在沙盘中生成入口。AI 生成服务是可选研究，不是首版依赖。

## 必读
根目录 AGENTS.md、README.md、PLAN-12-12.md；只读：
- LOCAL_CIKE-demos/yanyuan-photo-review/AGENTS.md
- LOCAL_CIKE-demos/yanyuan-photo-review/WORKFLOW.md
- LOCAL_CIKE-demos/yanyuan-photo-review/README.md

## 工作内容
1. 检查本地照片索引与 EXIF 元数据结构，确认 GPS、时间、方向、焦距等字段实际覆盖率；不要凭空假定所有照片都有 GPS/朝向。
2. 只挑选已明确可用于本地演示的照片；原图和 GPS 留在原目录，只在本项目生成引用或脱敏副本。没有明确授权的素材使用合成/示例图。
3. 设计 memory-data/schema.json 与 memory-data/demo-memories.json：字段至少包括 photo_ref、timestamp、gps、heading、building_id、campus_local_position、camera_pose、confidence、source、privacy_scope。
4. 写一个离线解析/校准原型：GPS 找附近候选建筑，朝向估算拍摄方向；无朝向时标为 unknown 并允许人工校准。GPS/朝向只作初始化，不能把坐标近似误报为精确相机位姿。
5. 设计沙盘中的记忆入口与点击后的场景状态：原图/深度图/动态视频三种资源类型必须区分；照片动起来不等于可自由视角的3D场景。
6. 评估 PICO Spatial Generation / 图生3D / Seedance 图生视频 API 的真实开放性、文档、认证、费用、调用限制、数据隐私和输出格式。只做文档/合成数据测试；未经项目负责人同意，不上传个人照片或校内私有素材。
7. 生成 REPORT.md、样例 JSON、离线脚本、测试输出与限制说明。

## 不允许
不得改照片工作台、原始照片、EXIF 原文件和任务状态；不得上传私人照片、GPS 或校内数据到云服务。

## 完成标准
一个本地照片记录能关联到明确建筑/地点，方向不确定性有记录；样例可由主应用读取；API 调研给出“可接/不可接/需申请”及依据。
