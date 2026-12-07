# Agent 02 — 燕园沙盘资产与轻量化

## 目标
12月8日前输出一个可以被空间应用集成的小型校园局部资产包。不是精修全校园，也不修改共享模型。

## 必读
根目录 AGENTS.md、README.md、PLAN-12-12.md；只读项目：
- LOCAL_3D_WORKSPACE/AGENTS.md（若存在）
- LOCAL_3D_WORKSPACE/docs/REBUILD-V2.md
- LOCAL_3D_WORKSPACE/.agents/skills/cike-3d-rebuild-v2/SKILL.md
- LOCAL_3D_WORKSPACE/data/candidate/current.json

## 现有资产线索
当前候选 releaseId：3a9ebdb0231f34d13224defc8b489e0443ecd590baa1493777ee138baaace1a7。原始航测在 LOCAL_CIKE-materials/pku-relics/2026-11-15。Blender 安装线索 LOCAL_TOOLS/Blender（开始时确认实际可执行文件与版本）。

## 工作内容
1. 只读解析当前候选 manifest，找出实际场景、建筑、环境资源和坐标系定义。
2. 选择一块面积适中、辨识度高、模型完成度相对好的区域；优先一块地形 + 1–3 栋建筑，不追求全校园。
3. 核实 PICO Spatial 当前支持的三维资源格式与打包方式，再决定导出 GLB/USD/USDZ/官方 AssetBundle；不要假设 GLB 可直接加载。
4. 在 assets/exports/ 输出可复用导出副本、资源清单、单位/原点/朝向、纹理列表、面数和文件大小；必要时提供 Blender 脚本。
5. 对比原始资源与导出结果，检查材质、法线、尺度、轴向、透明度和贴图是否丢失。
6. 给出性能优化建议：纹理尺寸、压缩、LOD、实例化、分区加载和面数预算。
7. 生成 REPORT.md，含多视角截图与复现步骤。

## 不允许
不修改源模型、候选 current.json、releases、runs 或共享工作区；不上传航测与照片；不自行覆盖其他 Agent 的导出目录。

## 完成标准
至少一个真实建筑/场景局部成功导出；资源格式经官方文档/实际加载验证；坐标与尺度说明齐全；有截图和大小/面数数据。
