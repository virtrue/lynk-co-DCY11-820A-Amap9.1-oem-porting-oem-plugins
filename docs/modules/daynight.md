# 昼夜回调接口声明 · `daynight`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-12-28 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：将 SDK 昼夜观察者注册和注销的返回类型都改为布尔值。

## 用途

将 SDK 昼夜观察者的注册和注销声明对齐为布尔返回类型。系统模式监听仍由车型实现负责。

## 相关实现

- 编译声明：[`IDayNightMode.java`](../../stubs/com/ecarx/sdk/device/daynightmode/IDayNightMode.java)
- 直接依赖：[`dcy-daynight`](dcy-daynight.md)

## 验收

核对两处调用的参数和返回类型，检查注册与注销对象一致，再测试自动和手动昼夜切换。

## 回退注意事项

按目标车机 SDK 同时还原两处声明并重编；不能只改一侧，也不能从编译成功推断已收到回调。
