# 巡航红绿灯 · `fc-cruise-lights`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-10-27 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：开启无路线巡航时的红绿灯显示。

## 用途

开启巡航场景的灯态显示。进入路线引导后还需导航图层支持。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc`](fc.md)
- 联动检查：[`lights`](lights.md) · [`gbl-lane-tl`](gbl-lane-tl.md)

## 验收

在有灯态数据的同一路口对比巡航与导航，分别记录图标、倒计时、声音。

## 回退注意事项

只还原巡航显示项，保持导航图层与全局预报设置不变。
