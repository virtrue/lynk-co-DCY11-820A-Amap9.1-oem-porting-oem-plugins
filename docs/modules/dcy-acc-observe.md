# 点火状态订阅 · `dcy-acc-observe`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-12-29 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：异步订阅点火状态，区分初值、注册快照、重复事件和实时变化。

## 用途

车型回调就绪后异步读取点火传感器 `2097408`，区分首次快照、注册时回调、重复变化和未定义状态。会话结束后注销原监听对象。

## 相关实现

- 源码：[`LG_DCY11_InteractionImpl.java`](../../src/LG_DCY11_InteractionImpl.java) · [`AccObserve.java`](../../src/AccObserve.java)
- 主机测试：[`CheckAcc.java`](../../tests/vehicle/CheckAcc.java)
- 直接依赖：[`dcy-immersive`](dcy-immersive.md) · [`acc-xui`](acc-xui.md) · [`acc-sdk`](acc-sdk.md)
- 直接依赖本模块：[`dcy-acc-forward`](dcy-acc-forward.md)

## 验收

检查初值、注册被拒、服务缺失、同步回调和会话替换。仅取得初值不能证明发生了下电。

## 回退注意事项

先处理依赖该订阅的引擎通知，再移除监听及清理逻辑，检查是否残留线程。
