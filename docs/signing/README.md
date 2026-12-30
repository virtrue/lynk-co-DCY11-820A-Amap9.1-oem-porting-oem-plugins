# AOSP platform 公开测试密钥

[签名、证书与权限说明](../SIGNING_AND_PERMISSIONS.md) · [项目首页](../../README.md)

本目录保存项目 `0.9.69` 地图和 v4.1 导航服务使用的 AOSP platform 测试密钥原始文件。它们来自 Google 官方 Android 源码仓库，是对外公开的开发测试材料，不是本项目生成的私钥，也不是保密凭据。

## 文件与来源

| 文件 | 格式 | 字节数 | SHA-256 |
|---|---|---:|---|
| [aosp-platform.x509.pem](aosp-platform.x509.pem) | PEM 证书 | 1,675 | `9837de028f460c35cc8d3fa45f14eecce30f6fbfe4b93d399aef1acb80c20d14` |
| [aosp-platform.pk8](aosp-platform.pk8) | DER / PKCS#8 私钥 | 1,216 | `1ad8ef556870edb70f69a9d3c112544c07de5162ba440d84d33f8bb0c5962875` |

官方来源为 AOSP `android-9.0.0_r1` 标签：

- [platform.x509.pem](https://android.googlesource.com/platform/build/+/refs/tags/android-9.0.0_r1/target/product/security/platform.x509.pem)
- [platform.pk8](https://android.googlesource.com/platform/build/+/refs/tags/android-9.0.0_r1/target/product/security/platform.pk8)
- [官方密钥目录](https://android.googlesource.com/platform/build/+/refs/tags/android-9.0.0_r1/target/product/security/)
- [AOSP build 仓库许可](https://android.googlesource.com/platform/build/+/refs/tags/android-9.0.0_r1/LICENSE)

2026-12-30 已直接下载官方文件并核对：证书 DER SHA-256 为 `c8a2e9bccf597c2fb6dc66bee293fc13f2fc47ec77bc6b2b0d52c11f51192ab8`，与项目签名证书完全一致；私钥与证书的公钥匹配。公开仓库的索引检查会核对上述两个文件的 SHA-256，防止误替换。

## 用途和限制

**这些密钥仅用于开发和测试。** AOSP 官方说明明确指出，该目录中的测试密钥不得用于签名公开发布的镜像或软件包。任何人都能取得同一把私钥，因此使用它签名不能证明 APK 来自本项目，也不能作为正式发布身份。

仓库收录它们是为了让已有测试环境能够离线核对证书、复现测试签名和检查历史归档。不要将其用于正式发行、商业分发或任何需要可信发布者身份的场景。

如果工具需要 PEM 格式私钥，可在本地从原始 PKCS#8 文件转换；不要提交转换后的额外副本：

```sh
openssl pkcs8 -inform DER -nocrypt -in aosp-platform.pk8 -out local-platform.pem
```
