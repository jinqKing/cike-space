# 回忆模块独立实现交付（2026-12-06）

范围：不依赖校园地图，复用现有 EXIF/导入/本地存储；地图原型仍由地图工程维护。

- Gallery：原生图库、时间/定位筛选、系统选择器、导入刷新、缩略图缓存。
- Scene：MemorySession 统一进入/取消/返回/图库开关；照片解码先于切换；原片固定空间锚点、通用中性房间、六项原生控制栏；照片菜单显隐、原片/立体。可用的立体派生图约定为该照片私有记录目录 derived/stereo-sbs.png，走 PICO StereoImage SideBySide。没有派生图时立体入口禁用，不生成伪深度。
- Transition：独立缓动函数，当前仅小幅面板缩放；真正校园模型展开、Full Stage 切换、视角和坐标变换由主场景集成。混合 Stage 的中性房间只是通用环境，不是已验证的 Full Space。
- 当前独立入口：app/src/main/java/com/cike/space/content/HomeStage.kt 调用 MemoryStage。最终主场景由集成者统一装配。
- 未实现：生产地图定位/缩略图锚点、真实校园场景、漫游和定位、真实深度推理及派生图生成、真实头显验证。
- 通用构建环境：JDK 21、Android SDK Platform 35，使用仓库自带 Gradle Wrapper；不要依赖任何开发机的绝对路径或私有 Gradle 缓存。命令见 `docs/DEVELOPMENT.md`。
- 当时模拟器与系统资源状态未达到可验收条件；该记录仅作为历史测试限制，不代表当前设备状态。
