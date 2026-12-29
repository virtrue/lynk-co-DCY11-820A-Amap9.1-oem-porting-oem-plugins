# 沉浸式窗口与边距 · `dcy-immersive`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-11-03 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：车型层接入沉浸式窗口处理，并向地图返回上下边距。

## 用途

车型通道向地图提供状态栏和底部操作栏的避让值。`getIntValue` 的 30002、30004 分别对应上边距和下边距。

## 相关实现

- 源码：[`JILI_Gkui_Default_InteractionImpl.java`](../../src/JILI_Gkui_Default_InteractionImpl.java) · [`LG_DCY11_InteractionImpl.java`](../../src/LG_DCY11_InteractionImpl.java)
- 直接依赖：[`dcy-dr-core`](dcy-dr-core.md)
- 直接依赖本模块：[`dr-listen`](dr-listen.md) · [`oem`](oem.md) · [`dcy-acc-observe`](dcy-acc-observe.md)

## 验收

分别检查首屏、路线预览、导航页和系统栏切换后的地图边缘及按钮触控区域。

## 回退注意事项

先核对 A 版构建开关与窗口策略，再恢复边距实现，避免只有画面移动而触控区域未更新。
