# 引擎全局配置 · `gbl`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：≤ 2026-10-27 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：以官方引擎配置为基准，分路径维护车道服务、建筑与天空设置。

## 用途

`GblConfig.json` 的官方基线包含 14 个顶层节及 1,956 个标量值，涉及车道服务、建筑裁剪和天空效果。

## 相关实现

- 共用补丁：[`GblConfig.json.patch`](../../patches/GblConfig.json.patch) → `assets/res/EngineRes/bl_data/GblConfig.json`
- 直接依赖本模块：[`gbl-lane-tl`](gbl-lane-tl.md) · [`gbl-viewport`](gbl-viewport.md) · [`gbl-nosky`](gbl-nosky.md) · [`gbl-format-compact`](gbl-format-compact.md)

## 验收

核对完整配置路径、数组下标及类型。相同键名可能出现在多个档位，核查时要包含父路径。

## 回退注意事项

恢复某一档或服务时保留其他路径的调整，再核对完整补丁输出。
