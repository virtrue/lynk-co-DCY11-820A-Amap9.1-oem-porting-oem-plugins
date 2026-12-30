# 领克 05（DCY11）高德地图车机版 9.1 适配

本项目基于高德官方车机版 **9.1.0.600087**，面向搭载 820A 车机的领克 05（DCY11）。我们把原厂定制版（OEM）中与车辆联动的功能移植到高德 9.1，让车主在使用较新版地图的同时，尽量保留原厂的仪表导航、定位、语音播报和桌面操作体验。

**使用仪表投屏和车机导航联动时，需搭配 [共存版投屏插件 v4.1（APK）](plugins/naviservice-v4.1.apk)。** 地图与插件是两个独立应用，单独构建地图不会安装插件。

**[从 0.9.68 到当前分支的累计更新说明](CHANGELOG.md)** · **[56 个模块的最近更新时间和更新内容](docs/modules/README.md)**

**[APK 签名、证书与权限说明](docs/SIGNING_AND_PERMISSIONS.md)**：包括 25 → 29 项权限变化、已有实车授权结果、v4.1 服务边界和异签名换版限制。

`0.9.69` 已归档，主要改动涉及仪表 3D、路口进度条、冷启动透明栏、音量同步、离线地图目录、点火通知和主屏车速。当前分支另恢复了 13 项官方资源。`0.9.70` 等待音频测试完成后统一合并。

**统一使用 `main`。** 官方资源、模块手册、签名权限说明和 v4.1 配套插件均已并入主线。原 `0.9.69` 状态由 `v0.9.69` 标签保留；主线更新不等于签发新的 APK。

## 主要功能与模块手册

| 适配方向 | 具体内容 | 直接查看 |
|---|---|---|
| 仪表投屏与桥接 | 移植大小仪表地图插件，桥接高德 9.1 的渲染接口，配合导航服务显示地图和转向提示。 | [仪表插件](docs/modules/panel-final.md) · [视角](docs/modules/pitch.md) · [路口进度条](docs/modules/progress.md) |
| DR 惯性导航 | 接入车辆惯导数据，将道路匹配结果反馈给车机。地库、隧道等无卫星信号场景的跟车与引导进度仍需实车验证。 | [前融合](docs/modules/dcy-dr-core.md) · [匹配反馈](docs/modules/dr-feedback.md) · [车速显示](docs/modules/dcy-speed-text.md) |
| 音频控制 | 接入车机导航音量和音频焦点，处理导航播报时的音量调节、媒体压低及播报结束后的恢复。 | [导航音量](docs/modules/volume.md) · [焦点请求](docs/modules/audio-focus.md) · [焦点释放](docs/modules/audio-release.md) |
| 原厂启动器布局 | 为顶部状态栏和底部操作栏预留空间，适配桌面地图小窗。 | [系统栏避让](docs/modules/oem.md) · [桌面小窗](docs/modules/widget.md) · [昼夜切换](docs/modules/dcy-daynight.md) |
| 车型参数与车辆状态 | 适配 DCY11 车型通道，处理上下电通知、限速信息及地图数据目录。 | [车型入口](docs/modules/dcy.md) · [点火通知](docs/modules/dcy-acc-forward.md) · [离线目录](docs/modules/dcy-map-route.md) |

## 配套使用：投屏插件 v4.1

本仓库提供的是 **753 车机共存版**导航服务。地图侧负责绘制仪表地图，服务侧连接共存版高德与原车桌面、仪表和 HUD。v4.1 包含转向箭头映射修正，并改善了地图尚未运行时从语音或桌面发起导航的唤醒流程。

| 组件 | 包名 | 用途 |
|---|---|---|
| 高德 9.1 共存版 · 原厂启动器 A 版 | `com.autonavi.amapautp.yh` | 本项目适配的地图主程序 |
| [投屏插件 v4.1](plugins/naviservice-v4.1.apk) | `ecarx.naviservice` | 单独安装的配套导航服务，绑定上面的共存版包名 |

请先核对车机版本和已安装的导航服务。原厂地图 `com.autonavi.amapauto` 使用不同的绑定目标。此插件在系统中显示为 `.debug`（版本码 `1000`），可用以下文件摘要确认是否为 v4.1：

```text
SHA-256  2a81c25e6a7d81ef1e96eb28475e0f68f820aa5dc32d0a90376cc892d1aa0dfb
```

## 构建与验证

**`main` 当前处于新版发行前的核验阶段。** 以 `0.9.69` 的车型逻辑、共存宿主和仪表为对照，恢复 13 个官方资源成员。音频变更待独立验收。构建清单仍为 `stage=pre-merge`，沿用对照版本字段，只校验未签名地图内容，不签发新版本。

**只需自行提供高德官方车机版 `9.1.0.600087` APK。** 共存宿主、仪表库和车机接口已随仓库提供，通用编译工具可通过下方命令获取。构建地图无需旧版地图 APK、社区包或投屏插件 APK。

| 手头的材料 | 可运行的命令 | 验证范围 |
|---|---|---|
| 仓库、Git、Python 3.12、JDK 17 | `python -B build.py test` | 103 项 JVM 模拟测试，无需 APK、设备或网络 |
| 再提供官方 9.1 原件及 Python 依赖 | `python -B build.py verify-speed --official ../official.apk` | 在内存中重建车速显示库并核对 SHA-256 |
| 再准备两份通用编译 JAR | 见[复现指南](docs/REPRODUCIBILITY.md) | 重编车型 DEX，核验所有 1,692 个成员及整包摘要 |

在仓库根目录运行。`JAVA_HOME` 指向 JDK 17，或使用 `PATH` 中的 `java` 与 `javac`。前两条命令可离线执行。后续步骤在独立 Python 环境下准备依赖，并从官方 APK 重建验证：

```sh
python -B -m unittest discover -s tests
python -B build.py test
python -m pip install -r requirements.txt
python -B tools/fetch_tools.py --inputs ../inputs
python -B build.py build --official ../official.apk --inputs ../inputs
```

## 代码与版本

- [车型源码](src/)与[编译桩](stubs/)：车型入口、音量、点火、位置、速度新鲜度和存储目录。编译桩不打入应用。
- [车速显示库构建](lib/speed_text.py)：仅适用于指定 ARMv7 原件。时间与车速的传参由[桥接测试](tests/bridge/)核对。
- [模块手册](docs/modules/README.md)按功能查阅；[模块清单](modules.json)记录构建顺序、依赖和文件映射。
- [构建清单](release.json)记录官方包、工具、仓库文件和构建结果的校验值。配套插件单列在 `companion`，不打入地图包。
- [贡献与版本管理](CONTRIBUTING.md) · [许可和来源](NOTICE.md) · [构建工具](build.py)

## 许可与使用范围

自有部分采用 [MITNC-1.0 · MIT + No Claude](LICENSE)。该许可含特定主体排除条款，属于源码可用许可。第三方材料和配套导航服务的适用范围见[许可与来源](NOTICE.md)。

仓库仅附带上述配套服务 APK，不提供地图安装包、签名私钥或自动部署。当前资源组合与 v4.1 的联动尚未实车验收。本项目与地图或车辆厂商没有官方隶属关系。
