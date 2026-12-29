# 地图显示与昼夜偏好 · `fc-display`

[模块目录](README.md) · [项目首页](../../README.md)

## 用途

配置道路宽度、动画、车速可见性、角度、时间及昼夜默认策略。车速输入和系统栏边距各有独立实现。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc`](fc.md)

## 验收

对比日间和夜间的路线配色、缩放、车速及系统栏信息，区分控件被隐藏与速度样本不可用。

## 回退注意事项

固定窗口边距和系统昼夜监听，按显示项恢复并逐项复测。
