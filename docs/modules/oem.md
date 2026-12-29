# 原厂启动器系统栏避让 · `oem`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-11-03 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：A 版启用透明系统栏，设置顶部 64、底部 152 的避让区域。

## 用途

原厂启动器 A 版通过 `BuildFlag.STATUS_BAR_IMMERSIVE` 和功能配置启用透明状态栏与上下避让。顶部预留 64，底部预留 152。

2026-12-28 的[首屏透明栏修正](../../CHANGELOG.md#12-月-28-日自动-3d首屏窗口与车机接口)调整了主地图创建和恢复时设置窗口的时机，沿用本模块的开关和边距。

## 相关实现

- 源码：[`BuildFlag.java`](../../src/BuildFlag.java)
- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`dcy-immersive`](dcy-immersive.md) · [`fc`](fc.md)
- 直接依赖本模块：[`dcy-map-route`](dcy-map-route.md)
- 联动检查：[`screen`](screen.md) · [`widget`](widget.md)

## 验收

检查拖图、继续导航、底部按钮点击、系统栏收放及返回后的可见区域。编译常量与配置应一致。

## 回退注意事项

成对恢复构建开关和相应配置，重编车型 DEX，并复核宿主窗口行为。
