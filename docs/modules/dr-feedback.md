# 地图匹配结果回传 · `dr-feedback`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-12-22 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：对齐 9.1 坐标类型，去掉重复的微度换算并透传反馈类型。

## 用途

将高德 9.1 的匹配位置、道路信息和反馈类型传回车端。按回调约定传递经纬度，避免重复缩放。

## 相关实现

- 源码：[`JILI_Gkui_Default_InteractionImpl.java`](../../src/JILI_Gkui_Default_InteractionImpl.java)
- 直接依赖：[`dr-listen`](dr-listen.md)
- 直接依赖本模块：[`dcy-map-route`](dcy-map-route.md)
- 联动检查：[`fusion`](fusion.md) · [`dcy-speed-text`](dcy-speed-text.md)

## 验收

比较输入和反馈节点配对，检查经纬度单位、空节点、道路等级及反馈类型。仅用合成坐标做公开测试。

## 回退注意事项

回到已验证的整组接口和数据对象，重新编译车型 DEX，避免单独恢复不匹配的坐标类型。
