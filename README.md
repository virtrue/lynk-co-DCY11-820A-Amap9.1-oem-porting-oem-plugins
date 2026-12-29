# DCY11 车机地图适配

领克 820A / DCY11 · 高德车机版 9.1.0.600087 · 原厂启动器 A 版

**当前分支用于合并前核验。** 以 `0.9.69` 的车型逻辑、共存宿主和仪表为对照，恢复 13 个官方资源成员。音频变更待独立验收。本分支沿用对照清单的版本字段，只校验未签名内容，不签发新版本。

仓库提供车型适配源码、编译桩、车速显示实现、配置与界面补丁、仪表库、共存宿主及车机接口。除通用工具外，只需自行提供指定的官方 APK。构建不读取社区包、历史测试包或车辆数据。

自有部分采用 [MITNC-1.0 · MIT + No Claude](LICENSE)。该许可含特定主体排除条款，属于源码可用许可。第三方材料的适用范围见[许可与来源](NOTICE.md)。

## 从这里开始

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
- [模块清单](modules.json)：56 个模块的顺序、依赖、源码及直接写入的成员。共存宿主单独锁定。涉及同一配置的模块共用最终补丁。
- [构建清单](release.json)：官方输入、工具、[14 个成品](vendor/)、[11 份补丁](patches/)、自编译成员和预期输出的 SHA-256。
- [贡献与版本管理](CONTRIBUTING.md) · [许可和来源](NOTICE.md) · [构建工具](build.py)

默认构建只在临时目录中核验。仓库不提供安装包、签名私钥或自动部署。字体、提示分级、播报、小窗、仪表、上下电恢复及定位表现需要独立验收。本项目与地图或车辆厂商没有官方隶属关系。
