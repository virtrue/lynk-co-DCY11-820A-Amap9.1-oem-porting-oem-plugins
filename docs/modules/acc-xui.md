# XUI 电源回调签名 · `acc-xui`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-12-28（合入） · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：将 XUI 电源观察者的注册返回类型改为布尔值，注销声明不变。

## 用途

将 XUI `IDashboard` 的 `attachVehicleACCStatusObserver` 声明为布尔返回值。此处只维护编译接口。

## 相关实现

- 编译声明：[`IDashboard.java`](../../stubs/com/ecarx/xui/adaptapi/vehicle/dashboard/IDashboard.java)
- 直接依赖：[`dcy-acc`](dcy-acc.md)
- 直接依赖本模块：[`dcy-acc-observe`](dcy-acc-observe.md)

## 验收

检查调用描述符，区分注册成功、注册被拒和实际事件到达。DCY11 当前的直连路径不依赖旧观察者的实时回调。

## 回退注意事项

按车机实际接口恢复 XUI 声明并重编，再单独检查同名 SDK 接口。
