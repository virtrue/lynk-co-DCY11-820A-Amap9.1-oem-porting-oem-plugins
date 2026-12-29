# 应用内音量同步 · `volume`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-12-28（合入） · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：将应用音量自定义同步从 1 改回 0，保留车机音量组与焦点策略。

## 用途

将应用音量自定义同步值从 1 恢复为官方值 0，用于核对滑条回弹及实际响度。焦点、最大音量、缓冲和尾延时保持当前组合。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc-voice`](fc-voice.md)
- 联动检查：[`audio-focus`](audio-focus.md) · [`audio-release`](audio-release.md)

## 验收

驻车时先固定较低的导航音量，用同一句试听比较不同档位，重启后核对滑条。再调整车机音量并观察应用与媒体的变化。

## 回退注意事项

只恢复同步选项的前值，保留焦点设置，并记录车机已经保存的音量，避免旧偏好干扰对照。
