# CIKE Space · 账户与设置

## 入口与布局
沙盘底部 Bar 最右侧（复位旁）为「账户」，不另设齿轮入口。打开独立 AttachmentPanel，面向头部观察者，不跟随沙盘旋转；关闭回沙盘。保留原有地图、时间轴及功能栏。账户页为原生 SpatialUI ListItem/Button/Switch，优先 PicoTheme，非 WebView。品牌使用已有「此」图标。

Volumetric 窗口使用 PICO 原生 LookAtComponent（POSITIVE_Z、世界 Up 对齐、Viewer 目标）；仅旧 Stage 路径保留手动 Viewer Facing。

## 页面与状态
- 账户首页：未登录、当前校园、校园数据、空间显示、关于。登录入口使用既有此课账户，未接认证时清楚显示不可用，不收集密码或模拟登录。
- 校园：仅展示已安装校园；接入其他校园资源后再允许切换。
- 数据：本轮离线模式实际可用；自动、联网模式未接数据服务，暂不可用。后续对接 CampusDataSource/Repository，不在 UI 中发 HTTP 请求。
- 显示：时间轴、天气显示开关，实际控制沙盘对应 UI，保存到设备；面板朝向跟随观察者。
- 关于：版本、数据来源，发布前核验隐私与许可页面。
- 登录后的账户信息、退出、学校认证、注册、密码重置须接现有此课 AuthSession，不能用 Mock 认证冒充。测试账号通过正常授权创建，不硬编码。

## 模块与接口
- account/AccountPanel.kt：页面内导航与原生控件；输入 preferences、campusName、version、onClose、可选 onLogin、brandMark。无网络请求、无校园几何逻辑。
- core/preferences/SpacePreferences.kt：仅显示偏好，使用设备 SharedPreferences。未来网络、认证和业务数据分别进入 core/network、core/auth、campus/content。
- 宿主 Stage：提供账户入口、面板 Entity 生命周期和朝向；消费 showTimeline/showWeather。禁止账户访问地图内部。
- 正式工程保存组件；燕园 sandbox 可用于原生集成验证，合并时复用正式模块，禁止长期维护双份。

## 验收
打开账户、返回各子页、关闭回沙盘；修改时间轴和天气后立即反映并重启持久；无认证不提交密码、不伪造身份、联网入口不可用；面板不遮挡主要控件时关闭即可。实际 SDK 编译和模拟器截图/交互证据必须另行记录。


## 2026-12-10 implementation update

- Campus selection is persisted by `CampusSelectionPreferences`; `SpacePreferences` remains limited to display-only switches (timeline/weather).
- The bottom-bar campus label opens the school selector. Schools with multiple mapped campuses expand to show campus choices; a school with one mapped campus switches directly.
- `CampusDataRepository` handles the public HTTPS campus registry, map geometry and event feed. Account → Campus Data reports the network/cache/bundled fallback policy.
- Developer tuning appears only in debuggable builds. It adjusts model, panel and activity-bubble scale, persists locally and exports a versioned JSON profile. Release builds can consume the exported profile at build time but do not expose the debug controls.
- No online login or credential flow was added.
