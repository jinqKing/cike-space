# 燕园 2D Stage · 原生 UI 实现

依据正式工程 docs/FRONTEND-SPEC-2D-STAGE.md 和 docs/frontend-preview/index.html。此轮在沙盘实验工程验证，不修改正式工程 Memory。

- CampusDesign：品牌红、功能蓝、面板和时间刻度 token。
- CampusTimeline：北京时间和选择状态；不查询课程数据库。
- TimeAxis：中央时间竖条和刻度；原生 Slider 输入层；此时恢复当前时间。
- CampusPanels：独立时间轴面板。此课按钮保留但在没有课程数据时禁用。
- CampusToolbar：正式「此」SVG 转 Android vector；学校、天气空态、全局入口、2D/3D、复位。未接入的入口及 3D 禁用。
- BuildingDetailCard：只展示实际建筑名称和关闭按钮，其他内容留空。
- HomeStage：只新增时间轴/Bar/详情面板接线、锚点与位置；保留既有地图命中、模型摆放和手势。
- CampusBuildings：复用已有燕园 2D 地图 160 个建筑轮廓及名称，不增加伪造课程、活动或天气。

验证命令：设置现有 JDK 21 JAVA_HOME，执行 gradlew.bat :app:assembleDebug --offline；仅在已有 emulator-5554 安装测试。禁止覆盖物理手机或修改正式工程入口。

后续整合时将 UI 组件移入正式工程对应 feature package；共享数据与空间变换应沿用正式架构接口。未接入业务、真机眼动和 3D 切换不是本轮验收范围。

## 2026-12-06 空间 UI 精修

- 平面资产 BOARD_HEIGHT 从 0.033 m 改为 0.005 m。生成后核对 PNG 纹理字节及 160 个建筑轮廓完全相同，碰撞与建筑锚点根据新的 surface 自动更新。
- ViewerFacingPanel.kt 使用原生 HMDTrackingProvider 取得头部位置，并计算面板的 pitch/yaw，保持世界锚点和文字直立。原生 LookAtComponent 在本模拟器试验中存在可见性异常，已撤掉。每 80ms 检查，头部移动不足 1cm 不更新。默认悬浮位置调整为 1.05m 高、1.85m 远，实际桌面吸附逻辑保留。
- TimeAxis.kt 移除透明全天 Slider 输入层；相对拖动的 120 分钟窗口与刻度一致，TimelineDrag.kt 为纯数值逻辑，保留无障碍设值。
- Mixed Stage 原始 ADB 截图四角非黑色，暂未复现应用渲染黑边；不要修改 Stage 以掩盖模拟器外层问题。
- 此轮仍不接入业务数据，课程与活动导入需要单独验收。

## 2026-12-07 · 严格 Head-locked HUD

- CampusControlDock.kt 通过 SDK 6.3.4 原生 AnchorEntity / createCameraTarget / CONTINUOUS 跟踪统一锚定时间轴与 Bar，坐标是相机局部米制坐标。两组件维持原来的独立 Compose 实现，底部上下排列。HUD 位置、朝向、尺度与沙盘世界坐标完全解耦；沙盘移动、旋转、缩放、复位不得修改 HUD。用户转头、移动头部时 HUD 固定在视野下方，不使用 Lazy Follow。
- 建筑详情继续锚定建筑；账户逻辑及偏好保留。不得将地图或建筑详情加入 HUD。验收需要检查头部转动及沙盘拖动时 HUD 屏幕位置不变。
