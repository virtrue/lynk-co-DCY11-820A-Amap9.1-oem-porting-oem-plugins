# 巡航与后台提醒 · `fc-cruise`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-10-27 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：关闭后台巡航、后台巡航显示以及进入巡航时的语音提醒。

## 用途

管理后台巡航、后台显示及进入巡航时的提示设置。当前组合沿用关闭这些选项的设置，巡航灯态有独立配置。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc`](fc.md)
- 联动检查：[`fc-cruise-lights`](fc-cruise-lights.md) · [`notification`](notification.md)

## 验收

分别记录首次进入巡航、行驶中提醒及退到后台后的状态和声音，避免将提示关闭误判为定位停止。

## 回退注意事项

仅恢复巡航相关选项，保留灯态和通知设置作对照。
