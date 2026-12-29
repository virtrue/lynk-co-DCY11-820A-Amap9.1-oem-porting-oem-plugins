# 播报中断后的焦点释放 · `audio-release`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-11-29 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：增加 12 秒超时释放保护，后续请求会重置计时。

## 用途

正常播报结束时主动释放焦点。针对异常中断，成功请求后重新计时，`FOCUS_WATCHDOG_MS` 为 12,000 毫秒；超时仅处理仍有效的请求。

## 相关实现

- 源码：[`JILI_AndroidO_InteractionImpl.java`](../../src/JILI_AndroidO_InteractionImpl.java)
- 直接依赖：[`audio-focus`](audio-focus.md)
- 直接依赖本模块：[`dcy-acc-forward`](dcy-acc-forward.md)

## 验收

分别测试正常收尾、长句、连续播报和异常中断，检查尾音、媒体恢复时间及旧定时任务是否误释放新请求。

## 回退注意事项

先单独恢复超时处理，保留短时焦点请求作对照；复测正常释放与清理路径。
