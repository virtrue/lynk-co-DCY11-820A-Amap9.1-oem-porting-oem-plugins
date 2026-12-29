# 能源信息与智能限速 · `dcy-energy-isl`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-10-31 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：接入能源类型、电量及道路限速接口，实际可用性取决于车机服务。

## 用途

读取车辆能源类型和可用的电量信息，接入智能限速服务。道路、路口、电子限速及速度限制通过对应数据对象传递。

## 相关实现

- 源码：[`EleLimit.java`](../../src/com/autonavi/amapauto/business/factory/preassemble/geely/bean/EleLimit.java) · [`JctWay.java`](../../src/com/autonavi/amapauto/business/factory/preassemble/geely/bean/JctWay.java) · [`RoadInfo.java`](../../src/com/autonavi/amapauto/business/factory/preassemble/geely/bean/RoadInfo.java) · [`SpeedLimit.java`](../../src/com/autonavi/amapauto/business/factory/preassemble/geely/bean/SpeedLimit.java) · [`JILI_Gkui_Default_InteractionImpl.java`](../../src/JILI_Gkui_Default_InteractionImpl.java) · [`JILI_AndroidO_InteractionImpl.java`](../../src/JILI_AndroidO_InteractionImpl.java)
- 直接依赖：[`dcy-acc`](dcy-acc.md)
- 直接依赖本模块：[`dcy-car-audio`](dcy-car-audio.md) · [`dcy-dr-core`](dcy-dr-core.md)

## 验收

检查服务缺失、电量不可用、道路切换和限速更新。将仪表显示与车辆接口回调分开核实。

## 回退注意事项

成组恢复接口和数据类型，重新编译音频与惯导的共用车型层。
