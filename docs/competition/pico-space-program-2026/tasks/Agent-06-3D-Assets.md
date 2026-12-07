# Agent 06 — 燕园 3D 建筑资产导出与轻量化

## 目标
12月8日前交付一份可以集成到 PICO Spatial 的真实燕园建筑资产；首版以 1 栋为硬目标，第 2–3 栋为可选。

## 必读
- 根目录 AGENTS.md、PROJECT-BRIEF.md、ARCHITECTURE.md、PLAN-12-12.md
- LOCAL_3D_WORKSPACE/AGENTS.md（如存在）
- LOCAL_3D_WORKSPACE/docs/REBUILD-V2.md
- LOCAL_3D_WORKSPACE/.agents/skills/cike-3d-rebuild-v2/SKILL.md
- LOCAL_3D_WORKSPACE/data/candidate/current.json

## 工作内容
1. 只读解析当前候选 manifest，选出完成度高、辨识度强的 1–3 栋建筑。
2. 核实 PICO Spatial 6.3.4 实际支持的资产导入/打包格式，不凭扩展名猜测。重点验证 Mesh 格式与 PLY/SPZ 3DGS（GaussianSplattingComponent）。
3. 导出到 LOCAL_D_DRIVE/memory-castle-pico/assets/exports/，不得覆盖源模型。
4. 记录坐标、单位、北向、原点、building_id、面数、纹理、体积和导入方式。
5. 对同一栋建筑尽可能输出 Mesh 与 3DGS 两种表示，比较画质、文件体积、加载耗时、帧率和交互能力。
6. 优化面数、贴图尺寸、LOD 和材质，优先保证头显加载稳定。
7. 尝试 Spatial Editor / SDK 实际导入；如果暂时不能加载，提供可复现失败证据和降级方案。
8. 输出 REPORT.md、模型预览截图、资源清单与脚本。

## 禁止
- 不修改 LOCAL_3D_WORKSPACE、LOCAL_CIKE-materials、LOCAL_CIKE-demos。
- 不上传航测、个人照片或私有校园资产到云生成服务。
- 不修改 app/。

## 完成标准
至少一个真实建筑导出副本完成；格式、坐标和体积清楚；有 Spatial 导入证据或明确阻塞。优先保证单栋模型轻量、可加载和可交互。
