# 点火变化通知引擎 · `dcy-acc-forward`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-12-29 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：同一会话内实际下电、再次上电各通知一次，初始快照不触发通知。

## 用途

同一会话中，活动状态转为 OFF 时通知一次下电，随后首次收到 START 或 DRIVING 时通知一次上电。首次读取和注册快照不发通知。

## 相关实现

- 源码：[`AccPower.java`](../../src/AccPower.java) · [`AccObserve.java`](../../src/AccObserve.java) · [`JILI_Gkui_Default_InteractionImpl.java`](../../src/JILI_Gkui_Default_InteractionImpl.java) · [`JILI_AndroidO_InteractionImpl.java`](../../src/JILI_AndroidO_InteractionImpl.java)
- 主机测试：[`CheckPower.java`](../../tests/vehicle/CheckPower.java)
- 直接依赖：[`dcy-acc-observe`](dcy-acc-observe.md) · [`dcy-map-route`](dcy-map-route.md) · [`audio-release`](audio-release.md)
- 直接依赖本模块：[`dcy-speed-text`](dcy-speed-text.md)
- 联动检查：[`dcy-acc`](dcy-acc.md)

## 验收

检查 `AccPower.accept` 的状态转换及 `deliver` 的实际调用。重复事件、过期会话与未知值需单独测试。跨休眠后是否恢复位置仍要实车确认。

## 回退注意事项

撤回通知时保留只读观察作对照，复核旧观察者的注册选择，防止产生双路通知。
