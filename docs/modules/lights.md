# 导航红绿灯图层 · `lights`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-10-30 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：开启副屏导航场景的原生红绿灯图层，沿用原起步音设置。

## 用途

调整 `Device_5` 导航图层的灯态显示及资源目录校验。巡航灯态和倒计时由另外两处配置控制。

## 相关实现

- 补丁：[`libLayerAsset.so.patch`](../../patches/libLayerAsset.so.patch) → `assets/res/EngineRes/bl_data/DefaultTheme/libLayerAsset.so`
- 联动检查：[`fc-cruise-lights`](fc-cruise-lights.md) · [`gbl-lane-tl`](gbl-lane-tl.md)

## 验收

在同一路口分别观察巡航、导航、倒计时和起步提醒。看见灯态不能证明声音或倒计时正常。

## 回退注意事项

同时还原图层与目录校验信息，保持巡航和车道服务设置不变。
