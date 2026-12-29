# 路口进度条刷新 · `progress`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-12-26 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：进度变化后局部刷新路口控件，修正画面停在首帧的问题。

## 用途

对官方 `libCommon.so` 的局部刷新逻辑应用三段差异，处理距离变化而进度条停滞的情况。路口图尺寸和位置保持不变。

## 相关实现

- 补丁：[`libCommon.so.patch`](../../patches/libCommon.so.patch) → `lib/armeabi-v7a/libCommon.so`
- 直接依赖：[`panel-final`](panel-final.md)

## 验收

连续经过两个路口，核对距离、三角标和进度条同步，第二个路口应重新开始计量，退出后应无残图。

## 回退注意事项

只恢复 `libCommon.so` 对应变更。名称接近的 `libcmb_Common.so` 属于公共资源，继续使用官方文件。
