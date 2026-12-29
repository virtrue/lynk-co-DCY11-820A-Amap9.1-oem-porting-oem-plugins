# SDK 仪表提示回调签名 · `acc-sdk`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-12-28（合入） · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：将 SDK 仪表提示观察者的注册返回类型改为布尔值。

## 用途

将 SDK `IDashboard` 的 `attachDashboardHintChangeObserver` 对齐为布尔返回值，保持注销声明。注意与 XUI 同名接口的包路径。

## 相关实现

- 编译声明：[`IDashboard.java`](../../stubs/com/ecarx/sdk/vehicle/dashboard/IDashboard.java)
- 直接依赖：[`dcy-acc`](dcy-acc.md)
- 直接依赖本模块：[`dcy-acc-observe`](dcy-acc-observe.md)

## 验收

核实调用描述符、无关事件过滤、重复注册和注销对象身份。SDK 注册结果与点火传感器状态单独记录。

## 回退注意事项

仅恢复 SDK 对应声明并重编，检查 XUI 的接口文件保持不变。
