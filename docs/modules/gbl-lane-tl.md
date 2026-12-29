# 车道服务与红绿灯预报 · `gbl-lane-tl`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：≤ 2026-10-27 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：启用数字导航、巡航车道预测及红绿灯倒计时预报。

## 用途

通过全局配置中的六个字符串设置启用数字导航、车道服务、巡航车道预测和红绿灯预报。能否显示还取决于道路数据。

## 相关实现

- 共用补丁：[`GblConfig.json.patch`](../../patches/GblConfig.json.patch) → `assets/res/EngineRes/bl_data/GblConfig.json`
- 直接依赖：[`gbl`](gbl.md)
- 联动检查：[`lights`](lights.md) · [`fc-cruise-lights`](fc-cruise-lights.md)

## 验收

对比有车道数据和普通道路的显示与回退，独立检查倒计时及声音。

## 回退注意事项

恢复六处原值，保留各场景的灯态显示设置作对照。
