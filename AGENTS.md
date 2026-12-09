# CIKE Space 工程执行规范

- 复用此课已有功能、数据、设计与校园资产；优先使用 PICO 原生控件及 SpatialUI，不把网页直接搬入 VR。
- 开始前阅读 [总体架构](docs/ARCHITECTURE-v1.md)、[Stage 前端规范](docs/FRONTEND-SPEC-2D-STAGE.md)；涉及前端时打开 [交互预览](docs/frontend-preview/index.html)。
- 回忆相关任务必须先读 [Memory 设计规范](docs/MEMORY-SPEC.md)、[分阶段任务与已有解析审查](docs/MEMORY-IMPLEMENTATION.md)、[独立交互预览](docs/memory-preview/index.html)。沿用六项沉浸 Bar、同一图库与双入口传送；保留现有 EXIF/导入/存储接口，Mock 定位不得进入生产。先交付 M1/M2，后续能力按阶段启用。
- PICO 官方文档：https://developer.picoxr.com/zh/document/spatial-sdk/llm-resources-for-ai/ 。先核实当前 SDK 的实际组件和示例；项目级 Skills 位于 `.agents/skills/`，按任务加载对应指导（整体开发优先 `spatial-app-dev-workflow`，SDK/API 查阅使用 `spatial-sdk-guideline`，原生 UI 使用 `spatial-design-to-app`）。原生控件优先，必要自定义须说明理由和无障碍/焦点反馈。
- 小切口、按功能分组、高内聚低耦合、单一职责。Stage 只装配；组件使用明确输入与回调，不直接访问数据源，不互相修改内部状态。优先简单 Kotlin/Compose 实现，不提前建框架/事件总线/空壳。
- 已确认设计：建筑气泡混合状态红色、计数中点分隔；详情锚定建筑上方；网页式时间轴及「此时」「此课」；底部 Bar 仅品牌「此」icon、学校、天气及功能入口。不另造样式。
- 统一中英文产品命名，遵循 [空间计算术语表](docs/SPATIAL-GLOSSARY.md)：3D Campus Map / Campus Map / Map（校园地图／校园沙盘）、Memory Album（回忆相册）、Memory Space（回忆空间）。新增文档和用户界面优先使用确认名称；不要仅因命名调整重构现有代码标识。
- 每项 UI 有独立 Mock 预览及总览验收；实际交付必须有编译、适用测试及空间运行验证证据，明确未验证事项。
- 并行开发使用独立分支/工作区，保护其他 Agent 的改动；不同时修改 Stage 根入口、Gradle、Manifest。禁止无关重构、重复坐标系统和擅自变更已批准的视觉/交互。
- 交付说明：修改文件、组件职责、接口、原生控件依据、验证方式、未完成项。
- 账户与设置相关任务先读 [账户规范](docs/ACCOUNT-SPEC.md)。账户 UI 独立于 Stage；复用原有认证体系，未接入网络时不模拟登录，偏好本地持久化。

## Privacy and public-repository hygiene

- Never commit user-imported photos, EXIF originals, GPS/time/device metadata, personal memory records, QA screenshots/recordings, local reports, signing keys, `.env` files or machine-specific `local.properties`.
- Keep local photo samples in `qa-photo/samples/`, QA artifacts in `qa-artifacts/`, and optional/unreviewed large assets under `assets/`; these are local-only and ignored by Git.
- Synthetic demo data may be committed only in the debug source set and must be clearly labelled as synthetic.
- Do not publish campus 3D/map assets or SDK sample resources until source provenance, redistribution rights and attribution are confirmed.
- Before any public push, inspect the exact staged tree, run secret scanning across the full Git history, verify Git LFS objects, and complete `docs/PUBLIC-RELEASE-CHECKLIST.md`.
- License grants must follow `LICENSE-SCOPE.md`; retain OSM attribution and editable ODbL data for produced maps, and do not put NC restrictions on the database. New third-party files need a documented original license. The project owner confirmed on 2026-12-07 that the previously open provenance, redistribution and map-review gates have been resolved and the repository is intentionally PUBLIC. Preserve the existing public history and clone compatibility; do not force-rewrite history or change repository visibility. Continue to follow LICENSE-SCOPE.md and THIRD_PARTY_NOTICES.md for all new files.
