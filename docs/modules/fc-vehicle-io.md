# 车辆状态与导航事件 · `fc-vehicle-io`

[模块目录](README.md) · [项目首页](../../README.md)

## 用途

管理隧道通知、限速信息、退图位置、模拟速度和车机状态选项。主屏即时车速另走显示逻辑。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc`](fc.md)

## 验收

逐项检查进出隧道、限速变化、模拟导航、退出再进入时的回调和屏幕表现。

## 回退注意事项

单项恢复相关配置，固定定位模式和速度显示路径。
