# 腕部时间轴实验（feature/wrist-timeline）

本实验现位于唯一正式工程 `cike-space-app` 的独立 Git 分支，不再维护第二套 Android/Gradle 工程。腕表界面复用主应用的 `CampusTimeline`、`TimeAxis` 与 `CampusDesign`，避免复制和分叉时间轴实现。

## 构建与运行

普通应用构建仍进入 `HomeStage`，腕表实验通过 Gradle 属性显式启用：

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug -PwristTimelineLab=true
```

不传 `-PwristTimelineLab=true` 时，应用入口不变。该实验构建只用于开发验证，不是正式产品入口。

## 当前实现

- PICO Spatial SDK 6.3.4 原生 `HandTrackingProvider`。
- 请求 `com.picovr.permission.HAND_TRACKING`，追踪左手 `WRIST` 关节。
- 将关节姿态转换到场景根坐标系，腕部时间轴面板随腕部姿态更新。
- 最近一帧数据超过 350 ms 未更新时隐藏真实腕部面板。
- 独立相机锚点显示明确标记为“模拟腕部 · 非实测”的预览面板；真实左腕追踪有效时模拟面板自动隐藏。
- 模拟姿态按钮仅用于检查空间布局，不代表真实手部追踪能力。

## 验证状态（继承 2026-12-07 独立实验记录）

- 独立原型 `:app:assembleDebug :app:testDebugUnitTest` 成功，2 项单元测试通过。
- PICO 模拟器中 Provider 启动返回 `SUCCESS`、能力状态 `SUPPORTED`，但有效左腕样本数为 0；模拟器手输入仅验证了右手，未验证真实左腕追踪。
- 初始腕部局部偏移 3.5 cm、手背方向和旋转贴合仍需 PICO 真机校准。
- 本分支迁移后必须重新执行当前主工程的编译和单元测试；通过模拟预览不能标记真实腕表体验验收通过。

## 证据

- `evidence/wristlab-preview.png`：模拟腕部时间轴预览，非真实追踪。
- `evidence/wristlab-qa.png`：实验模拟器 QA 截图。

## 合并原则

本功能保持在 `feature/wrist-timeline`，不自动并入 `main`。合并前至少完成主工程构建、单元测试、PICO 真机左腕追踪、面板贴合/丢失隐藏、手势拖动与“此时”复位验收。
