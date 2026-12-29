# 桌面地图小窗 · `widget`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-11-10 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：补回 DCY11 桌面小窗的显示区域和 610 × 830 布局。

## 用途

在多屏映射上设置桌面小窗的 Surface 和 610 × 830 布局，覆盖巡航、路线预览及引导。

## 相关实现

- 共用补丁：[`MultipleScreen.json.patch`](../../patches/MultipleScreen.json.patch) → `assets/res/HmiRes/MultipleScreen.json`
- 直接依赖：[`screen`](screen.md)

## 验收

从桌面进入地图，再切后台，检查小窗点击、尺寸、更新和关闭后重开。位置文字与地图画面分别核对。

## 回退注意事项

恢复小窗段并保留仪表场景。它与多屏映射共用同一份补丁，整份撤销会同时改变仪表。
