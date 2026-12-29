# 自动性能采集 · `reiff`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-10-27 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：关闭自动性能采集总开关，保留原有采集类型。

## 用途

在 `reiff.cfg` 中关闭 `autoperf` 总开关，保留内部类型选择。

## 相关实现

- 补丁：[`reiff.cfg.patch`](../../patches/reiff.cfg.patch) → `assets/res/EngineRes/bl_data/reiff.cfg`

## 验收

确认文件可加载，分别检查自动采集、EHP 与常规日志的输出。

## 回退注意事项

只恢复 `autoperf` 总开关，保持采集类型不变。
