# 渲染性能档位 · `perfconfig`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-10-27 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：调低高档位的建筑动画、反射、光照和环境光遮蔽设置。

## 用途

按档位配置建筑动画、反射、光照、碰撞和环境光遮蔽。补丁包含空白差异，阅读时以具体参数为准。

## 相关实现

- 补丁：[`PerfConfig.json.patch`](../../patches/PerfConfig.json.patch) → `assets/res/EngineRes/bl_data/PerfConfig.json`
- 联动检查：[`gbl-viewport`](gbl-viewport.md) · [`gbl-nosky`](gbl-nosky.md) · [`fc-render-fx`](fc-render-fx.md)

## 验收

逐档比较 2D 和 3D 建筑、文字遮挡、日夜表现及帧耗。

## 回退注意事项

先恢复性能文件的调整，保持天空、视口和其他渲染配置不变。
