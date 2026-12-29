# 定位模式与匹配反馈开关 · `fusion`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-11-11 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：将定位方式切到前融合模式 2，开启地图匹配反馈。

## 用途

在车型定位配置上选择前融合并开启地图匹配反馈。它依赖车型监听；经纬度的类型和单位由反馈代码处理。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc-position`](fc-position.md) · [`dr-listen`](dr-listen.md)
- 直接依赖本模块：[`dcy-speed-text`](dcy-speed-text.md)

## 验收

分别核对模式、回调、反馈与引导进度。首次偏离、久停唤醒和无星跟车需要各自的场景验证。

## 回退注意事项

同时检查定位方式和反馈开关的前值，保持车端输入与地图所选模式配套。
