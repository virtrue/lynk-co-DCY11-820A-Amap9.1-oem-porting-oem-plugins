# EHP 性能记录 · `ehpconfig`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-10-27 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：关闭 EHP 的 KPI 跟踪与性能文件输出。

## 用途

关闭 EHP 通道的 KPI 和文件输出选项。常规项目日志由日志轮转配置独立管理。

## 相关实现

- 补丁：[`EhpConfig.json.patch`](../../patches/EhpConfig.json.patch) → `assets/res/HmiRes/EhpConfig.json`

## 验收

检查启动、导航和退出期间是否生成额外性能文件，确认业务错误仍可追踪。

## 回退注意事项

需要专项采样时单独恢复两个选项，不同时更改日志轮转和自动采集。
