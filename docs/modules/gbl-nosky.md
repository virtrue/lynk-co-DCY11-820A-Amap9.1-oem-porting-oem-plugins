# 天空与天际线 · `gbl-nosky`

[模块目录](README.md) · [项目首页](../../README.md)

## 用途

关闭 3D 天空盒和三档卷轴天空，减少额外绘制。性能收益需要在同一设备和场景下测量。

## 相关实现

- 共用补丁：[`GblConfig.json.patch`](../../patches/GblConfig.json.patch) → `assets/res/EngineRes/bl_data/GblConfig.json`
- 直接依赖：[`gbl`](gbl.md)

## 验收

比较不同俯角和昼夜切换时的天际线、远景边界与帧耗。

## 回退注意事项

恢复四处设置时保留各自的数据类型，保持建筑视口不变。
