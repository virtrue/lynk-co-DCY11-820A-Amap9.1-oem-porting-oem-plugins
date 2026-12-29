# 日志轮转上限 · `projconfig`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-10-27 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：单个日志文件上限从 5 MB 降至 2 MB，最多保留 20 份。

## 用途

将 `LogMaxFileSize` 从 5 调整为 2，将 `LogMaxFiles` 从 80 调整为 20，日志位置和级别保持不变。

## 相关实现

- 补丁：[`ProjConfig.json.patch`](../../patches/ProjConfig.json.patch) → `assets/ProjConfig.json`

## 验收

检查配置加载、轮转数量，以及发生问题前后的记录是否足够。

## 回退注意事项

需要更长观察窗口时恢复原上限。实车日志只在本地保存。
