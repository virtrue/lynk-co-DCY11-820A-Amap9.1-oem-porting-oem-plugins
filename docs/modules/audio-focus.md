# 导航播报焦点请求 · `audio-focus`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-11-29 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：共存播报改为请求允许媒体短暂压低的瞬时焦点。

## 用途

`requestFocus` 将共存模式的内部提示值映射为 Android 短时焦点 `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`，允许媒体在导航播报期间压低。

## 相关实现

- 源码：[`JILI_AndroidO_InteractionImpl.java`](../../src/JILI_AndroidO_InteractionImpl.java)
- 直接依赖：[`dcy-car-audio`](dcy-car-audio.md)
- 直接依赖本模块：[`audio-release`](audio-release.md)
- 联动检查：[`volume`](volume.md) · [`fc-voice`](fc-voice.md)

## 验收

检查无音乐冷启动时的首句，再分别测试共存、压低、暂停和连续播报。记录导航是否有声及媒体是否按设置恢复。

## 回退注意事项

联查焦点释放逻辑，保持音量同步设置不变，单独比较请求策略对导航声道的影响。
