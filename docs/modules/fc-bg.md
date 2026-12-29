# 后台与桌面联动 · `fc-bg`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-10-27 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：启用通勤、路线与转向信息广播，调整小窗点击和后台绘制。

## 用途

管理通勤、路线和转向信息广播、小窗点击与渲染、后台位图及模拟导航恢复。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc`](fc.md)
- 联动检查：[`widget`](widget.md) · [`notification`](notification.md)

## 验收

检查进入后台、点击小窗、回前台和恢复模拟导航，分别观察桌面信息更新与实际发声。

## 回退注意事项

保持小窗布局及巡航设置不变，单独恢复后台联动配置。
