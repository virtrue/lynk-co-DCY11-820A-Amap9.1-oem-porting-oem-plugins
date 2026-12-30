# 车辆电源与仪表提示接口 · `dcy-acc`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-12-29 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：DCY11 使用点火直连后跳过两路旧观察者的注册和注销。

## 用途

保留 XUI 车辆电源与 SDK 仪表提示两路观察者。DCY11 当前通过 `AccPower.direct()` 选择点火直连，两路旧观察者在该机型上跳过注册和注销。

## 相关实现

- 源码：[`JILI_Gkui_Default_InteractionImpl.java`](../../src/JILI_Gkui_Default_InteractionImpl.java) · [`JILI_AndroidO_InteractionImpl.java`](../../src/JILI_AndroidO_InteractionImpl.java)
- 直接依赖：[`dcy-daynight`](dcy-daynight.md)
- 直接依赖本模块：[`dcy-energy-isl`](dcy-energy-isl.md) · [`acc-xui`](acc-xui.md) · [`acc-sdk`](acc-sdk.md)
- 联动检查：[`dcy-acc-forward`](dcy-acc-forward.md)

## 验收

Android 权限授予不能代替厂商 OpenAPI 授权。12 月 29 日对照包的已知结果和签名边界见[权限说明](../SIGNING_AND_PERMISSIONS.md#实际授权与功能边界)。

检查设备分支、重复注册和退出清理。在 DCY11 上核对直连订阅和真实变化，避免将旧通道当成当前通知来源。

## 回退注意事项

变更通道选择时同时核对两路 SDK 声明和直连路径，防止同一变化重复通知。
