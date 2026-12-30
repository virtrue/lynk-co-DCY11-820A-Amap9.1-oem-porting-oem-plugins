# 官方资源组合：主线发行前复现

## 版本边界

| 项目 | 值 |
|---|---|
| 车型 | DCY11，原厂启动器 A |
| 对照清单中的版本名 | `9.1.0.600087.0.9.69.原厂启动器` |
| Android 版本码 | `25000001` |
| 官方输入 SHA-256 | `2418635818cd3e3294cfaa66a1fcb2d94d3a903dee81956e399a960e67f07d9f` |
| 合并前未签名验证文件 | 141,791,194 字节，SHA-256 `18bdface194168d8e8b95480622452328680cbba23f11fa2934dd19b7bb5fbab` |

`main` 已包含原官方资源准备分支，构建阶段仍为 `stage=pre-merge`，指音频整合与新版发行前的内容核验。主线保留对照版本的应用清单，核验资源切换。原 `v0.9.69` 包含旧资源，摘要与本表不同。主线没有纳入待验的音频改动，也没有生成新版本号。

**用户只需提供上表指定的官方 APK。** 编译工具可独立下载，`build.py` 全程离线运行。无需旧版地图 APK、社区包或投屏服务 APK。

验证文件共 1,692 个成员，来源如下：

| 来源 | 数量 | 构建方式 |
|---|---:|---|
| 官方 APK | 1,665 | 直接沿用，包括 13 个恢复的官方资源。 |
| 随仓库提供的文件 | 14 | [共存宿主](../vendor/host/) 6 件、[仪表插件和资源](../vendor/panel/) 6 件、[车机接口](../vendor/api/) 2 件。脚本校验后直接使用。 |
| [配置与界面补丁](../patches/) | 11 | 对指定的官方成员逐个应用补丁。多个功能会共同影响同一文件，详见[模块手册](modules/README.md)。 |
| 本次构建生成 | 2 | 编译车型代码生成 `classes4.dex`，基于官方原生库生成 `libautonavi.so`。 |

## 环境

核验环境：Windows x64、CPython 3.12.10、zlib 1.3.1、Temurin JDK 17.0.20.1、Git 2.29 或以上。`JAVA_HOME` 或 `PATH` 提供 JDK。不同编译器和压缩库版本可能影响字节一致性。请在独立 Python 环境的仓库根目录运行：

```sh
python -m pip install -r requirements.txt
python -B tools/fetch_tools.py --inputs ../inputs
python -B build.py check --official ../official.apk --inputs ../inputs
python -B build.py verify-speed --official ../official.apk
```

前两步需要联网，已有依赖时可跳过。`fetch_tools.py` 只读取下列两个 Maven 地址，按[版本清单](../release.json)核对 SHA-256，遇到同名异版文件即停止。离线时可将同一构件按表中名称放入 `../inputs`。`check` 验证官方包、编译库、仓库内组件及补丁；`verify-speed` 仅需官方 APK 和 [Python 依赖](../requirements.txt)，在内存中核验车速显示库。

| 文件 | 构件来源 |
|---|---|
| `android-28.jar` | [Maven Central：org.robolectric:android-all:9-robolectric-4913185-2](https://repo.maven.apache.org/maven2/org/robolectric/android-all/9-robolectric-4913185-2/android-all-9-robolectric-4913185-2.jar) |
| `r8.jar` | [Google Maven：com.android.tools:r8:9.5.28](https://dl.google.com/dl/android/maven2/com/android/tools/r8/9.5.28/r8-9.5.28.jar)，使用 D8，最低 API 24 |

## 完整核验

```sh
python -B build.py build --official ../official.apk --inputs ../inputs
```

构建时重新校验输入，在临时目录中用 Git 应用 11 份补丁并核对输出。`javac` 分开编译 43 份桩和 17 份应用源码；测试使用编译后的类及车机 SDK，单独的 `test` 命令使用最小模拟接口。103 项主机测试通过后生成 `classes4.dex`，再从官方原件生成 `libautonavi.so`。编译桩和测试代码均不进入应用。

封装使用锁定的 ZIP 顺序、时间、属性和压缩方式。逐项检查输入、编译成员、CRC、顺序和整包 SHA-256。默认只在临时目录核验。需要独立检查时，可以明确保留未签名的 ZIP；已有文件不会被覆盖：

```sh
python -B build.py build --official ../official.apk --inputs ../inputs --out ../out/stock.unsigned.zip
python -B build.py verify-stock ../out/stock.unsigned.zip
```

## 后续合并检查

`verify-stock` 可单独检查本地 ZIP 或 APK，要求下列 13 项各出现一次，且与指定官方原件逐字节相符。它只检查这组资源，不能代替整包验证。

| 资源组 | 具体成员与回归场景 |
|---|---|
| 渲染与提示 | `libGFrame.so`、`libhsl.so`、`libcmb_Common.so`、`libcmb_MainPackage.so`。检查仪表加载、红色边框、超速提示分级、播报。 |
| 字体 | `libcmb_font_cn.so` 及 `AmapNumber-Bold.ttf`、`Oswald-Regular.ttf`、`Roboto-Bold.ttf`、`Roboto-Regular.ttf`、`icomoon.ttf`。检查中文、数字、图标。 |
| 图片 | `nvzhongyin.png` 及小窗关闭按钮 `normal`、`pressed` 两态。检查头像、触控区和按压反馈。 |

`libCommon.so` 对应[路口进度补丁](modules/progress.md)，与 `libcmb_Common.so` 的公共资源用途不同。保留前者的适配。组件与补丁的来源见 [NOTICE](../NOTICE.md)。维护单个已授权补丁时，在仓库外生成并复核，再更新对应摘要：

```sh
python -B tools/make_patch.py ../official.apk assets/ProjConfig.json ../updated.json ../new.patch
```

## 签名边界

完整的历史证书对照、权限声明与实车授权边界见[APK 签名、证书与权限](SIGNING_AND_PERMISSIONS.md)。本分支核验的是未签名地图内容，不复现 APK 签名或车机授予权限的过程。

归档对照包的证书 DER SHA-256 为 `c8a2e9bccf597c2fb6dc66bee293fc13f2fc47ec77bc6b2b0d52c11f51192ab8`，与 [AOSP platform 测试证书](https://android.googlesource.com/platform/build/+/refs/tags/android-9.0.0_r1/target/product/security/platform.x509.pem)一致。可用 Android SDK 的 `apksigner verify --verbose --print-certs` 检查本地归档。公开测试证书无法证明发布者身份，详见 [Android 签名说明](https://source.android.com/docs/core/ota/sign_builds)。此分支不读取签名私钥、不签名、不安装。正式合并后还需分别核验签名、对齐、平台授权和实际车机行为。
