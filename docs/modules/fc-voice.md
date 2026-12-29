# 音频缓冲与播报默认值 · `fc-voice`

[模块目录](README.md) · [项目首页](../../README.md)

## 用途

维护音频缓冲、音量同步、系统音量读取、最大音量、失焦续播与尾延时的配置。最终自定义同步值还受 `volume` 影响。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc`](fc.md)
- 直接依赖本模块：[`volume`](volume.md)

## 验收

固定同一段试听内容，分别记录应用滑条、车机导航音量、媒体音量和实际听感。

## 回退注意事项

按项恢复默认值，检查后续同步设置。避免把音量变化与焦点切换合在同一次对照中。
