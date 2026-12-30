# 车机导航音量通道 · `dcy-car-audio`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-10-31 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：接入导航音量组、车机音量变化回调和导航播放属性。

## 用途

通过 Android 车机音频服务接入导航音量组、播放属性、音量回调和焦点请求。`ensureCar` 在需要时建立连接。

2026-12-29 的[宿主签名与权限补全](../SIGNING_AND_PERMISSIONS.md#实际授权与功能边界)使当日对照包取得两项车载权限，音量服务连接并读到音量组。该变化不改本模块的接口实现日期；实际调档、滑条和媒体恢复另行验收。

## 相关实现

- 源码：[`JILI_AndroidO_InteractionImpl.java`](../../src/JILI_AndroidO_InteractionImpl.java)
- 直接依赖：[`dcy-energy-isl`](dcy-energy-isl.md)
- 直接依赖本模块：[`audio-focus`](audio-focus.md)

## 验收

先测无音乐时的首次播报，再调节导航音量与媒体音量，确认不会误调另一组。复测车机服务不可用时的兼容路径。

## 回退注意事项

先核对焦点请求和释放，再恢复音量通道。检查注册与注销是否使用同一回调对象。
