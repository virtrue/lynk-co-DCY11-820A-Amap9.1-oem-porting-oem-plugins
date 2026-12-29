# 建筑视口范围 · `gbl-viewport`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：≤ 2026-10-27 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：将三个渲染档位的九处建筑视口倍率统一为 1.0。

## 用途

高、中、低三个档位各有三个状态，九处建筑视口倍率统一为 1.0，用于控制远景建筑的显示范围。

## 相关实现

- 共用补丁：[`GblConfig.json.patch`](../../patches/GblConfig.json.patch) → `assets/res/EngineRes/bl_data/GblConfig.json`
- 直接依赖：[`gbl`](gbl.md)

## 验收

固定地图角度和缩放，逐档观察边缘建筑出现、消失和遮挡。

## 回退注意事项

按档位和状态分别恢复各自的原始倍率，不能用单一数值覆盖所有旧值。
