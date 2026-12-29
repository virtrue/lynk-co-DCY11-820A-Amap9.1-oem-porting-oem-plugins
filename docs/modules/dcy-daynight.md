# 系统昼夜模式监听 · `dcy-daynight`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-10-31 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：读取并监听车机昼夜模式，同步状态栏图标深浅。

## 用途

冷启动读取系统模式，并监听 `ui_night_mode`。DCY11 通过系统设置变化驱动昼夜联动，同时更新状态栏图标深浅。

## 相关实现

- 源码：[`JILI_Gkui_Default_InteractionImpl.java`](../../src/JILI_Gkui_Default_InteractionImpl.java) · [`LG_DCY11_InteractionImpl.java`](../../src/LG_DCY11_InteractionImpl.java)
- 直接依赖：[`dcy`](dcy.md)
- 直接依赖本模块：[`dcy-acc`](dcy-acc.md) · [`daynight`](daynight.md)
- 联动检查：[`daynight`](daynight.md) · [`fc-display`](fc-display.md)

## 验收

分别测试白天与夜晚冷启动、自动切换和手动锁定。逐项核对主屏、仪表以及状态栏图标。

## 回退注意事项

同步检查系统观察者的注册、注销和初始值读取，保留 SDK 声明与实际接口匹配。
