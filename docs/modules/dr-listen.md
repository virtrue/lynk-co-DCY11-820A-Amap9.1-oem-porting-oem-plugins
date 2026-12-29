# 前融合监听注册 · `dr-listen`

[模块目录](README.md) · [项目首页](../../README.md)

## 用途

初始化时可能已经拿到惯导服务句柄。`registerFrontFusionListener` 在句柄可用时执行注册，防止预先取得句柄后漏掉注册。

## 相关实现

- 源码：[`JILI_Gkui_Default_InteractionImpl.java`](../../src/JILI_Gkui_Default_InteractionImpl.java)
- 直接依赖：[`dcy-immersive`](dcy-immersive.md)
- 直接依赖本模块：[`fusion`](fusion.md) · [`dr-feedback`](dr-feedback.md)

## 验收

覆盖预先取得、延迟取得和服务不可用三种情况。核对注册次数、位置回调和退出时的清理。

## 回退注意事项

调整注册时机前先查融合开关及反馈路径，避免保留已启用却收不到输入的组合。
