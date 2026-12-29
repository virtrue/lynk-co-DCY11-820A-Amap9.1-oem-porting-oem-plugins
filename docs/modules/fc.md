# 功能配置总表 · `fc`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：≤ 2026-10-27 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：以官方 723 个功能键为基准，分别维护各项车型配置。

## 用途

`FuncConfig.dat` 的官方基线含 723 个键，覆盖定位、巡航、音量、显示及车型参数。仓库用一份最终补丁承载各项结果。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖本模块：[`fc-position`](fc-position.md) · [`fc-voice`](fc-voice.md) · [`fc-cruise`](fc-cruise.md) · [`fc-display`](fc-display.md) · [`fc-bg`](fc-bg.md) · [`fc-cruise-lights`](fc-cruise-lights.md) · [`fc-startup`](fc-startup.md) · [`fc-home`](fc-home.md) · [`fc-oem-id`](fc-oem-id.md) · [`fc-account`](fc-account.md) · [`fc-vehicle-io`](fc-vehicle-io.md) · [`fc-render-fx`](fc-render-fx.md) · [`fc-ui-extras`](fc-ui-extras.md) · [`fc-misc-oem`](fc-misc-oem.md) · [`fc-format-legacy`](fc-format-legacy.md) · [`notification`](notification.md) · [`oem`](oem.md)

## 验收

检查官方包版本与补丁输出摘要。改动音量、前融合或系统栏时，需同时核对后续覆盖项和运行时行为。

## 回退注意事项

从同一版官方文件重新生成目标差异，保留其余功能设置。整份还原会影响多个子系统。
