# 0.9.69 构建复现

## 版本边界

| 项目 | 值 |
|---|---|
| 车型 | DCY11，原厂启动器 A |
| 版本名 | `9.1.0.600087.0.9.69.原厂启动器` |
| Android 版本码 | `25000001` |
| 官方输入 SHA-256 | `2418635818cd3e3294cfaa66a1fcb2d94d3a903dee81956e399a960e67f07d9f` |
| 未签名 APK | 136,022,260 字节，SHA-256 `d4514700ab8d759131ba00583eeb523d8b10a00e0405d72759ce598275f208e2` |

目标是逐字节还原未签名归档。1,687 个成员中，1,652 个直接读取自官方包，33 个来自本地组件，2 个现场生成。封装时使用锁定的 ZIP 成员顺序、时间、属性和压缩方式。结果必须与[版本清单](../release.json)相符，已有输出文件不会被覆盖。

## 只使用官方 APK

使用单独的 Python 环境，按 [requirements.txt](../requirements.txt) 准备依赖。完整构建也使用这组依赖。以下例子把所有输入和输出放在仓库外。工具只读本地文件。

```sh
python -m pip install -r requirements.txt
python -B build.py verify-speed --official ../official.apk
```

期望 `libautonavi.so` 的 SHA-256 为 `9eacbc6bd2c5761ec8d16ed2f08150fe2796e55fb3a96ac7793cbe080526bee1`。该操作不写出原生库或 APK。

## 使用授权组件复现整包

基准环境为 Windows x64，CPython 3.12.10、zlib 1.3.1、Temurin JDK 17.0.20.1、D8 9.5.28。不同 JDK、压缩库或工具构建可能改变字节。先检查输入摘要，不能用同名的其他版本替换。

| 依赖目录中的文件 | 用途 |
|---|---|
| `android-28.jar` | 固定的 Android API 28 编译库，构建标识 `PKR1.180725.002` |
| `r8.jar` | D8 编译器，目标最低 API 24 |
| `vehicle.zip` | 10 份外部车型 Java 源码、43 份仅编译接口桩；与仓库内 7 份 Java 文件一起编译 |
| `components.zip` | `layout.json` 和 33 个外部成品。包括已适配的宿主、配置、仪表及渲染资源、轮次库和两个车型接口 JAR |

后两个压缩包由维护者在授权环境中单独准备。它们不随仓库提供，官方 9.1 原件也不包含这些完整材料。没有合法来源时请只运行前面的独立测试和车速库核验。编译输入和接口 JAR 必须来自可信来源。

```sh
python -B build.py check --official ../official.apk --inputs ../inputs
python -B build.py build --official ../official.apk --inputs ../inputs --out ../out/0.9.69-unsigned.apk
```

`check` 核对五份文件的 SHA-256。`build` 再次核对输入并编译 17 份车型源码，在主机上运行 103 项测试，生成 `classes4.dex` 和车速显示库；校验每个外部组件、成员集合、CRC、顺序和整包 SHA-256。完整构建运行的测试使用实际编译结果及 SDK 接口，公开测试使用最小模拟接口。模拟代码不会被打入 APK。

构建过程不请求密钥。使用另一证书重新签名会改变整包摘要、更新兼容性和部分平台权限。此版本的实际授权和实车行为不能从文件一致性推断。
