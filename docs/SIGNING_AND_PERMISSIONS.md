# APK 签名、证书与权限

[项目首页](../README.md) · [累计更新](../CHANGELOG.md) · [模块手册](modules/README.md) · [构建边界](REPRODUCIBILITY.md#签名边界)

功能变更日期：**2026-12-29**。文档补全与文件复核：**2026-12-30**。范围为 DCY11 原厂启动器 A 版及配套 v4.1 导航服务，仅说明 APK 签名、安装兼容性、权限声明和已有授权结果。

## 版本和签名证书

| 对象 | 签名证书 | 清单权限数 | 核验状态 |
|---|---|---:|---|
| 0.9.68 A · 12-22 基础版 | 旧测试证书 A | 25 | 归档签名包 v1/v2/v3 和对齐检查通过。 |
| 0.9.69 A · 12-29 归档版 | AOSP platform 测试证书 B | 29 | 归档签名包 v1/v2/v3 和对齐检查通过；归档包本身未装车。 |
| 当前 `main` 官方资源组合 | **未签名** | 29 | 宿主清单与归档版一致；资源恢复未改变权限。没有新版签名证书。 |
| 投屏服务 v4.1 | AOSP platform 测试证书 B | 26 | 仓库内已签名 APK；与地图分开安装、分开核对。 |

以下为 **X.509 证书 DER 的 SHA-256**，不是 APK 文件摘要：

| 证书 | DER SHA-256 |
|---|---|
| A · 旧测试证书 | `a40da80a59d170caa950cf15c18c454d47a39b26989d8b640ecd745ba71bf5dc` |
| B · AOSP platform 测试证书 | `c8a2e9bccf597c2fb6dc66bee293fc13f2fc47ec77bc6b2b0d52c11f51192ab8` |

证书 B 与 AOSP 公开测试证书一致，不能用来证明发布者身份，也不能推定任意车机都会信任它。核对下载件时还应比较[APK 文件 SHA-256](../CHANGELOG.md#文件对照)和 [v4.1 文件摘要](../README.md#配套使用投屏插件-v41)。对应的 AOSP 公开测试证书和私钥已存入[签名资料目录](signing/README.md)。

## AOSP 公开测试密钥

`0.9.69` 地图和 v4.1 服务使用的证书 B，来自 AOSP 的 platform 公开测试密钥。原始文件已随仓库提供：

- [aosp-platform.x509.pem](signing/aosp-platform.x509.pem) · PEM 格式签名证书
- [aosp-platform.pk8](signing/aosp-platform.pk8) · DER 格式 PKCS#8 私钥
- [签名资料目录说明](signing/README.md) · 来源、用途限制和文件摘要

也可从 Google 官方 Android 源码仓库获取：

- [platform.x509.pem · 官方证书](https://android.googlesource.com/platform/build/+/refs/tags/android-9.0.0_r1/target/product/security/platform.x509.pem)
- [platform.pk8 · 官方私钥](https://android.googlesource.com/platform/build/+/refs/tags/android-9.0.0_r1/target/product/security/platform.pk8)
- [AOSP 密钥目录及官方警告](https://android.googlesource.com/platform/build/+/refs/tags/android-9.0.0_r1/target/product/security/)

2026-12-30 已从上述官方地址只读下载并核对：证书 DER SHA-256 为 `c8a2e9bccf597c2fb6dc66bee293fc13f2fc47ec77bc6b2b0d52c11f51192ab8`，与项目证书完全一致；该私钥与证书的公钥匹配。Gitiles 页面提供原文文件，使用页面中的 `TXT` 链接可取得 Base64 内容，解码后即为 PEM 证书或 DER 格式的 PKCS#8 私钥。

**这是公开测试密钥，不是保密凭据，也不是正式发行证书。** 任何人都可以用它签名，因此签名成功不能证明 APK 来自本项目，更不能证明发布者身份。它仅用于与既有测试环境保持签名一致；正式分发应另行规划密钥管理与发布身份。

## 12 月 29 日的变更

1. 当日地图对照包切换到证书 B，并将权限声明从 25 项补到 29 项。后续目录、点火和车速组合以及归档 `0.9.69` 均沿用这组证书与权限。
2. 四项新增权限如下。其余 25 项保持，零删除。两项车载权限与车机音量和车辆接口接入有关；相机、录音声明不代表对应功能已启用或获准使用。

| 新增权限 | 用途范围 | 当日对照包的授权回读 |
|---|---|---|
| `android.car.permission.CAR_CONTROL_AUDIO_VOLUME` | 车机音量组访问与控制 | 已授予。 |
| `android.car.permission.CAR_VENDOR_EXTENSION` | 厂商车辆扩展接口 | 已授予；具体 SDK 仍可能独立拒绝访问。 |
| `android.permission.CAMERA` | 相机访问 | 未出现在已授予列表。 |
| `android.permission.RECORD_AUDIO` | 麦克风录音 | 未出现在已授予列表。 |

### 沿用的 25 项权限

下表分组共 25 项，与新增 4 项合计 29 项。这里列的是 `uses-permission`，各权限的可用性取决于目标系统版本、实际授权和服务条件。

| 范围 | 基础版沿用的完整权限名 |
|---|---|
| 定位 · 4 项 | `android.permission.ACCESS_FINE_LOCATION`、`android.permission.ACCESS_COARSE_LOCATION`、`android.permission.ACCESS_BACKGROUND_LOCATION`、`android.permission.ACCESS_LOCATION_EXTRA_COMMANDS` |
| 存储 · 3 项 | `android.permission.READ_EXTERNAL_STORAGE`、`android.permission.WRITE_EXTERNAL_STORAGE`、`android.permission.WRITE_MEDIA_STORAGE` |
| 网络与 Wi-Fi · 4 项 | `android.permission.INTERNET`、`android.permission.ACCESS_NETWORK_STATE`、`android.permission.ACCESS_WIFI_STATE`、`android.permission.CHANGE_WIFI_STATE` |
| 蓝牙 · 2 项 | `android.permission.BLUETOOTH`、`android.permission.BLUETOOTH_ADMIN` |
| 生命周期与任务 · 4 项 | `android.permission.RECEIVE_BOOT_COMPLETED`、`android.permission.WAKE_LOCK`、`android.permission.FOREGROUND_SERVICE`、`android.permission.GET_TASKS` |
| 设备与系统交互 · 6 项 | `android.permission.MANAGE_USB`、`android.permission.READ_PHONE_STATE`、`android.permission.SYSTEM_ALERT_WINDOW`、`android.permission.WRITE_SETTINGS`、`android.permission.REQUEST_INSTALL_PACKAGES`、`android.permission.POST_NOTIFICATIONS` |
| 应用自有与兼容声明 · 2 项 | `com.autonavi.amapautp.yh.permission.WRITE_CONTENTPROVIDER`、`com.autonavi.amapautp_com.hihonor.security.permission.ACCESS_THREAT_DETECTION` |

共存地图保留自己的 `com.autonavi.amapautp.yh.permission.WRITE_CONTENTPROVIDER`，没有改用原厂地图的同名权限前缀。它也作为应用自定义权限出现在清单中；不要把该定义再加一次，计成第 30 项请求权限。

## 实际授权与功能边界

下面仅汇总 **2026-12-29 的 map5 地图对照包**权限审计，不代表归档 `0.9.69` 或当前主线组合已经实车验收。原始设备记录只留本地。

- **安装后、首次启动前**：19 项安装时权限显示已授予，运行时权限已授予数为 0。
- **首次启动授权后**：新增 5 项运行时授权，即精确定位、粗略定位、读外部存储、写外部存储和读取电话状态。定位权限是在授权后取得，不能记作签名自动授予。
- **已声明但未出现在已授予列表的 5 项**：相机、录音、后台定位、通知和 HONOR 威胁检测权限。其中较新 Android 版本或特定厂商的声明，不能直接据此判断在本车系统上的功能支持情况。
- **音量服务**：两项车载权限已授予，车机音频服务连接成功并读到音量组；该次复测未出现这两项权限相关的 `SecurityException`。这不等于滑条、调档和媒体恢复都已验收。
- **定位服务**：取得定位权限并重启应用后，惯导前融合监听和位置回调持续到达。无星跟车、偏航及时性和久停恢复另验。
- **旧电源接口**：Android 权限通过后，仍存在类缺失和 OpenAPI 授权拒绝。后来新增的[点火订阅](modules/dcy-acc-observe.md)与[通知](modules/dcy-acc-forward.md)是独立改动，不能归因于签名本身。

**权限声明、系统已授权、厂商 SDK 已授权、服务连接成功、实际功能通过，是五个不同层次。** 地图对照包在该次回读中也没有系统应用标志；使用平台测试证书不等于成为系统应用、系统 UID 或 root。已核对的地图与 v4.1 清单均未声明 `sharedUserId`，两个应用同证书不表示共享应用数据。

## v4.1 服务的权限独立计算

v4.1 包名为 `ecarx.naviservice`，显示版本 `.debug`、版本码 `1000`，声明 26 项请求权限，并定义 `ecarx.oem.permission.OPENAPI_NAVI_PERMISSION`。定义自有权限不等于系统已给调用者授予该权限。

服务清单包含车载扩展、音量、定位、网络、窗口、设置和仪表消息等权限。**地图的 29 项授权不能套用到服务的 26 项上**，服务权限也不会自动传给地图。本文没有新增 v4.1 逐项实车授权结论。

## 安装兼容性与核验

- `0.9.68` A 和 `0.9.69` A 的包名、版本码相同，但签名证书不同。不能按普通同签名更新假定可直接覆盖。数据迁移、备份和回退必须另行安排，不要直接卸载来尝试；卸载可能清除应用私有数据与离线内容。
- 同证书仅是同包更新的必要条件之一，还需核对版本、系统策略和数据兼容性。地图与导航服务包名不同，不能互相替代。
- 本分支只生成或核验 `.unsigned.zip`。ZIP 的内容摘要验证不等于 APK 已签名，也不能靠改扩展名使其成为可安装发行版。
- `acc-xui`、`acc-sdk`、`daynight` 中的“接口签名”指 Java 方法的参数和返回类型，与 APK 签名证书无关。

检查已有签名 APK 时，可用 Android SDK 提供的只读命令：

```sh
apksigner verify --verbose --print-certs existing.apk
zipalign -c -v 4 existing.apk
```

分别检查签名验证结果、证书指纹、文件摘要和对齐。未签名核验 ZIP 不适用第一条命令。本文不涉及生成签名、授予权限、安装或修改车机。
