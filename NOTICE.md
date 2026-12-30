# 许可和来源

项目自有代码、原创补丁、测试和文档使用 [MIT + NO CLAUDE License (MITNC-1.0)](LICENSE)，标识为 `LicenseRef-MITNC-1.0`。采用[冻结的 1.0 文本](https://github.com/the-shop/mitnc/blob/v1.1/versions/MITNC-1.0/LICENSE)，版权行署名 `lynk-amap91-dcy11 contributors`。该许可包含排除条款和下游传递义务；分发时须保留声明，具体权利以英文全文为准。按 [OSD 第 5 条](https://opensource.org/osd)，本项目属于源码可用项目。

以下材料沿用各自权利人的许可，项目许可证只覆盖维护者有权按该许可授权的部分。向下游分发前须核实适用条款、保留原声明。

| 范围 | 来源和用途 |
|---|---|
| `vendor/host/` | 随仓库提供的 9.1 共存宿主清单、三个 DEX、资源表和运行库。 |
| `vendor/panel/` | 已验证的大小仪表插件与资源、桥接库及外部提供的 3D 生成库。未附原始工程。 |
| `vendor/api/` | DCY11 车型接口 JAR 和 DEX JAR。编译和运行资源均锁定版本。 |
| `plugins/naviservice-v4.1.apk` | 基于亿咖通导航服务适配的共存版投屏插件，单独提供已签名的 v4.1 APK。原服务代码与资源的权利归各自权利人，项目许可证不覆盖整个 APK。 |
| `src/`、`stubs/` | 含旧版车型通道的移植代码、旧版数据类型及面向 9.1 和车机的编译声明。仅项目自有增量适用项目许可证。 |
| `patches/` | 配置与界面变更；上下文、目标配置及资源中的第三方内容归原权利人。 |
| `docs/signing/` | 来自 AOSP `platform/build` 的 platform 公开测试证书与私钥，沿用 AOSP 仓库许可；仅供开发测试，不得用作正式发布身份。 |

地图官方 APK 由使用者自行取得，不随仓库提供。项目不附带社区渲染包、字体包或头像。测试中的同名接口用于模拟输入。产品及商标名称仅用于识别兼容目标。

外部工具包括 Git、Python、JDK、Robolectric Android API 28 编译库、R8/D8、Capstone、Keystone 和 pyelftools。仓库不附带对应二进制发行物。依赖来源见[复现指南](docs/REPRODUCIBILITY.md)。
