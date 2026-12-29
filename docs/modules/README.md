# DCY11 模块手册

[项目首页](../../README.md) · [复现指南](../REPRODUCIBILITY.md) · [模块清单](../../modules.json) · [校验值](../../release.json)

按功能整理本分支启用的 **56 个模块**。点击模块名查看用途、实现文件、依赖、验收场景和回退注意事项。

[仪表与多屏（8）](#仪表与多屏) · [定位与车速（6）](#定位与车速) · [音频与播报（5）](#音频与播报) · [启动器与昼夜（9）](#启动器与昼夜) · [车型与电源（8）](#车型与电源) · [离线地图与后台（6）](#离线地图与后台) · [渲染与日志（7）](#渲染与日志) · [配置与渠道（7）](#配置与渠道)

## 如何阅读

- **看现象**：仪表画面先看[仪表插件](panel-final.md)和[场景映射](screen.md)；主屏车速与车标进度分开查；播报音量和媒体恢复分别看[音量同步](volume.md)和[焦点释放](audio-release.md)。
- **看依赖**：直接依赖来自模块清单，表示适配时的先后关系。联动检查列出需要一起验证的行为。配套投屏服务和共存宿主单列在 56 个模块之外。
- **改配置**：同一文件的调整以一份最终补丁保存。例如 `fc-voice` 和 `volume` 共用 `FuncConfig.dat.patch`。删除一个模块的清单条目不会自动撤销相应代码或配置。回退时要同步复核共用文件和依赖。
- **做验证**：各页列出需要检查的场景。主机测试和文件摘要可以离线核对；车机授权、投屏、播报和行车表现仍需独立验收。

## 仪表与多屏

| 模块说明 | 模块 ID |
|---|---|
| [大小仪表插件与桥接](panel-final.md) | `panel-final` |
| [多屏场景映射](screen.md) | `screen` |
| [桌面地图小窗](widget.md) | `widget` |
| [仪表俯仰角与视场](pitch.md) | `pitch` |
| [路口进度条刷新](progress.md) | `progress` |
| [导航红绿灯图层](lights.md) | `lights` |
| [巡航红绿灯](fc-cruise-lights.md) | `fc-cruise-lights` |
| [车道服务与红绿灯预报](gbl-lane-tl.md) | `gbl-lane-tl` |

## 定位与车速

| 模块说明 | 模块 ID |
|---|---|
| [惯导前融合接入](dcy-dr-core.md) | `dcy-dr-core` |
| [定位参数与安装角](fc-position.md) | `fc-position` |
| [前融合监听注册](dr-listen.md) | `dr-listen` |
| [定位模式与匹配反馈开关](fusion.md) | `fusion` |
| [地图匹配结果回传](dr-feedback.md) | `dr-feedback` |
| [主屏导航车速文字](dcy-speed-text.md) | `dcy-speed-text` |

## 音频与播报

| 模块说明 | 模块 ID |
|---|---|
| [车机导航音量通道](dcy-car-audio.md) | `dcy-car-audio` |
| [音频缓冲与播报默认值](fc-voice.md) | `fc-voice` |
| [应用内音量同步](volume.md) | `volume` |
| [导航播报焦点请求](audio-focus.md) | `audio-focus` |
| [播报中断后的焦点释放](audio-release.md) | `audio-release` |

## 启动器与昼夜

| 模块说明 | 模块 ID |
|---|---|
| [原厂启动器系统栏避让](oem.md) | `oem` |
| [沉浸式窗口与边距](dcy-immersive.md) | `dcy-immersive` |
| [地图显示与昼夜偏好](fc-display.md) | `fc-display` |
| [地图内 Home 按钮](fc-home.md) | `fc-home` |
| [系统昼夜模式监听](dcy-daynight.md) | `dcy-daynight` |
| [昼夜回调接口声明](daynight.md) | `daynight` |
| [界面配置文件](ui.md) | `ui` |
| [关闭冷启动问候](ui-no-hello.md) | `ui-no-hello` |
| [车标、静音与行程偏好](fc-ui-extras.md) | `fc-ui-extras` |

## 车型与电源

| 模块说明 | 模块 ID |
|---|---|
| [车型适配入口](dcy.md) | `dcy` |
| [能源信息与智能限速](dcy-energy-isl.md) | `dcy-energy-isl` |
| [车辆状态与导航事件](fc-vehicle-io.md) | `fc-vehicle-io` |
| [车辆电源与仪表提示接口](dcy-acc.md) | `dcy-acc` |
| [XUI 电源回调签名](acc-xui.md) | `acc-xui` |
| [SDK 仪表提示回调签名](acc-sdk.md) | `acc-sdk` |
| [点火状态订阅](dcy-acc-observe.md) | `dcy-acc-observe` |
| [点火变化通知引擎](dcy-acc-forward.md) | `dcy-acc-forward` |

## 离线地图与后台

| 模块说明 | 模块 ID |
|---|---|
| [应用独立地图目录](dcy-map-route.md) | `dcy-map-route` |
| [原厂地图存储卷查询](dcy-map-volume.md) | `dcy-map-volume` |
| [启动与存储提示](fc-startup.md) | `fc-startup` |
| [巡航与后台提醒](fc-cruise.md) | `fc-cruise` |
| [后台与桌面联动](fc-bg.md) | `fc-bg` |
| [常驻通知显示](notification.md) | `notification` |

## 渲染与日志

| 模块说明 | 模块 ID |
|---|---|
| [建筑视口范围](gbl-viewport.md) | `gbl-viewport` |
| [天空与天际线](gbl-nosky.md) | `gbl-nosky` |
| [阴影与天气效果](fc-render-fx.md) | `fc-render-fx` |
| [渲染性能档位](perfconfig.md) | `perfconfig` |
| [日志轮转上限](projconfig.md) | `projconfig` |
| [EHP 性能记录](ehpconfig.md) | `ehpconfig` |
| [自动性能采集](reiff.md) | `reiff` |

## 配置与渠道

| 模块说明 | 模块 ID |
|---|---|
| [功能配置总表](fc.md) | `fc` |
| [功能配置排版](fc-format-legacy.md) | `fc-format-legacy` |
| [车型与渠道标识](fc-oem-id.md) | `fc-oem-id` |
| [账号与授权兼容性](fc-account.md) | `fc-account` |
| [语音、搜索与外设选项](fc-misc-oem.md) | `fc-misc-oem` |
| [引擎全局配置](gbl.md) | `gbl` |
| [全局配置排版](gbl-format-compact.md) | `gbl-format-compact` |
