# 照片动态化与 3D 化：实验计划

更新：2026-12-06

## 目标

判断静态校园照片在此课 Space 中最有价值的呈现方式：
1. 原图展示；
2. Seedance 图生视频；
3. PICO Spatial Generation Service 图生 3D；
4. 后续可选的多视角/3DGS 重建。

## 必须区分的能力

| 路线 | 输入/输出 | 用户体验 | 不是 |
|---|---|---|---|
| 原始照片 | 照片 → 照片 | 真实历史材料、可核对 | 不具备空间深度 |
| Seedance | 照片 + prompt → MP4 视频 | 人物/树叶/光影产生动态，适合氛围叙事 | 不是可自由绕看的 3D |
| PICO SGS image-to-3D | 单张图像 → 3D 模型/资产 | 有机会在沙盘/空间中从不同角度观察 | 不等同于完整场景重建，背面/遮挡区域可能由模型推断 |
| 多视角重建/3DGS | 多张照片/相机位姿 → 3DGS 场景 | 更接近真实空间的视角变化 | 依赖足够多视角和高质量相机估计，打包/运行时需单独验证 |

## Seedance 先行测试

官方资料显示 Seedance 2.x 支持 image-to-video（首帧图像，可选 prompt；部分模型支持首尾帧控制）和参考图/视频等多模态输入。当前官方 API 采用异步任务模式并按生成 token 计费，正式 API 访问可能需要开通服务或通过合作伙伴。

测试策略：
- 仅使用程序生成的合成校园建筑/人物剪影样片，或明确获许可的素材。
- 首轮 480p/720p、5–8 秒、固定镜头、无音频，降低费用和变量。
- 设计三个 prompt：轻微环境动效、人物动作（使用虚构人物）、镜头缓慢推进。
- 对照检查：建筑轮廓保持、人物身份一致性、画面漂移、闪烁、局部变形、时间稳定性、生成耗时、输出大小和实际积分/费用。
- 生成结果必须标注 AI 动态化，不覆盖原图。

## PICO SGS 3D 测试

PICO CLI 文档提供 pico-sgs-cli-cn image_to_3d 路径，并可先 estimate_credits 估算积分；本地文件可能自动上传到服务端。必须先确认登录状态、服务区域、积分消耗和数据条款。
- 使用同一张合成测试图。
- 先估算 credits，不直接生成。
- 记录生成的模型格式、面数、贴图、文件大小、结构稳定性、可否导入 Spatial Editor/Spatial SDK。
- 真实照片或校园私有素材不上传，除非用户明确批准。

## 评估指标

- 外观保真：建筑/人物身份是否保持。
- 结构可信度：建筑边缘、窗户、屋顶、地面是否扭曲。
- 可用性：是否适合放在头显中展示，是否有严重闪烁/漂移。
- 空间性：能否从不同角度观察；遮挡区域是否合理。
- 运行成本：生成时间、积分/人民币成本、文件体积、运行时帧率。
- 隐私：上传位置、保存期限、训练用途、删除机制。

## 参考官方文档

- Seedance API: https://seed.bytedance.com/en/seedance-enterprise/api
- BytePlus ModelArk 视频生成 API: https://docs.byteplus.com/zh-CN/docs/modelark/create-video-generation-task-api
- Seedance 2.5 提示词指南: https://docs.byteplus.com/en/docs/modelark/seedance-2-5-prompt-guide
- PICO CLI 命令参考（含 SGS image_to_3d / estimate_credits）: https://developer.picoxr.com/document/pico-cli/command-reference/
- PICO Spatial SDK 6.3.4 release notes: https://developer.picoxr.com/document/spatial-sdk/release-notes/

## 安全门禁

没有用户明确批准，不进行任何真实照片上传、付费生成或使用私人账号余额的操作。可以先完成文档、合成图、离线原型和 API 连接准备。

## 本机 CLI 能力检查（2026-12-06）

- pico-sgs-cli-cn 0.1.15 已安装，当前 CN 3D 模型列表包括 tripo-v3.1、rodin-2.5-extreme-low、rodin-2.5-low、rodin-2.5-medium、rodin-2.5-high、rodin-2.5-extreme-high。
- image_to_3d 默认目标面数 20,000；high quality 默认目标面数 200,000；支持纹理生成和纹理质量选择。
- estimate_credits 是只读估算，不冻结积分、不创建任务；当前账号尚未登录，因此暂时无法估算实际 credits。
- 当前未调用登录、积分估算、上传、生成或下载操作。
