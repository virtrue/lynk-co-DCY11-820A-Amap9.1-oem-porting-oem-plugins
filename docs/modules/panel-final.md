# 大小仪表插件与桥接 · `panel-final`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-12-28 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：大仪表跟随主屏 3D 视角，跳过过期任务，保留 44 处接口适配。

## 用途

大小仪表各有一份插件和配套资源，`libd19x.so` 负责接口桥接。这五个文件需要配套使用。仓库另附 `libauto3dgeneration.so`，用于[自动 3D 视角同步](../../CHANGELOG.md#12-月-28-日自动-3d首屏窗口与车机接口)时识别导航轮次。仪表地图由地图侧绘制，转向提示还需配套导航服务。

## 相关实现

- 仓库文件：[`libInstrumentPannelLarge.so`](../../vendor/panel/libInstrumentPannelLarge.so)
- 仓库文件：[`libInstrumentPannelSmall.so`](../../vendor/panel/libInstrumentPannelSmall.so)
- 仓库文件：[`libcmb_InstrumentPannelLargePackage.so`](../../vendor/panel/libcmb_InstrumentPannelLargePackage.so)
- 仓库文件：[`libcmb_InstrumentPannelSmallPackage.so`](../../vendor/panel/libcmb_InstrumentPannelSmallPackage.so)
- 仓库文件：[`libd19x.so`](../../vendor/panel/libd19x.so)
- 另附 3D 库：[`libauto3dgeneration.so`](../../vendor/panel/libauto3dgeneration.so)
- 配套服务：[v4.1 使用说明](../../README.md#配套使用投屏插件-v41)
- 直接依赖本模块：[`progress`](progress.md)
- 联动检查：[`screen`](screen.md) · [`pitch`](pitch.md) · [`progress`](progress.md)

## 验收

先核对大小仪表的资源配对，再依次检查路线预览、进入引导、偏航、到达、撤屏和重连。若地图正常但箭头不更新，单独检查服务绑定及箭头映射。

## 回退注意事项

整组恢复插件、资源和桥接库，复核 3D 图层与路口进度。不要单独混用不同版本的大小仪表库。
