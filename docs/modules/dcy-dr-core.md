# 惯导前融合接入 · `dcy-dr-core`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-10-31 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：接入安装角与车端惯导位置，组装地图所需的前融合数据。

## 用途

车型层读取安装角，接收车端惯导位置，拼装定位参数并向地图传递数据。地图匹配结果通过同一车型适配层回传。

## 相关实现

- 源码：[`DrFrontFusionParam.java`](../../src/com/autonavi/amapauto/business/dr/DrFrontFusionParam.java) · [`JILI_Gkui_Default_InteractionImpl.java`](../../src/JILI_Gkui_Default_InteractionImpl.java) · [`LG_DCY11_InteractionImpl.java`](../../src/LG_DCY11_InteractionImpl.java)
- 直接依赖：[`dcy-energy-isl`](dcy-energy-isl.md)
- 直接依赖本模块：[`dcy-immersive`](dcy-immersive.md)
- 联动检查：[`dr-listen`](dr-listen.md) · [`fusion`](fusion.md) · [`dr-feedback`](dr-feedback.md)

## 验收

沿 `getMountAngleInfo`、`onDrPosChanged`、`parseFrontdata` 和 `getMapMatchFeedbackInfo` 检查数据流。收到回调后仍需核对车标与导航进度。

## 回退注意事项

连同监听和匹配反馈一起复核。恢复时使用完整、能通过编译的车型代码，避免留下不匹配的坐标类型。
