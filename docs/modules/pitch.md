# 仪表俯仰角与视场 · `pitch`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：≤ 2026-12-24 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：按地图缩放档位恢复俯仰角与视场曲线，改善透视偏平。

## 用途

对官方 `libMapAsset.so` 应用九段视角差异，按缩放级别调整仪表 3D 画面。此处决定视角参数，进入 3D 的时机由显示逻辑控制。

## 相关实现

- 补丁：[`libMapAsset.so.patch`](../../patches/libMapAsset.so.patch) → `assets/res/EngineRes/bl_data/DefaultTheme/libMapAsset.so`
- 直接依赖：[`screen`](screen.md)

## 验收

固定路线比较低缩放级别、16/17 级、动态缩放和重进导航，检查手动 2D 能否保持。

## 回退注意事项

保留多屏布局和仪表插件，单独恢复官方视角作对照，区分跳角与模式切换。
