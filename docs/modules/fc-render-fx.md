# 阴影与天气效果 · `fc-render-fx`

[模块目录](README.md) · [项目首页](../../README.md)

## 用途

配置阴影算法、建筑碰撞显示和天气粒子档位，配合引擎档位决定画面效果。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc`](fc.md)

## 验收

固定地图档位，在建筑密集区域检查遮挡、阴影、可读性和天气变化。

## 回退注意事项

分别恢复三项效果，保持性能配置及建筑裁剪设置不变。
