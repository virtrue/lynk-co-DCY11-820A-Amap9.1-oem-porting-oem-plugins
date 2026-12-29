# 主屏导航车速文字 · `dcy-speed-text`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-12-29 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：显示样本年龄小于 2.5 秒的有效 GPS 车速，停车显示 `0`，缺速或过期显示 `--`。

## 用途

使用现有 GPS 回调中的有效速度。样本年龄小于 2,500 毫秒且速度在 0 至 300 km/h 时取整数；有效停车显示 `0`，过期、模拟或缺速时显示 `--`。重复与倒序样本不会刷新有效期。

## 相关实现

- 源码：[`DcySpeed.java`](../../src/DcySpeed.java) · [`JILI_Gkui_Default_InteractionImpl.java`](../../src/JILI_Gkui_Default_InteractionImpl.java) · [`speed_text.py`](../../lib/speed_text.py)
- 本地生成：`lib/armeabi-v7a/libautonavi.so`
- 主机测试：[`CheckSpeed.java`](../../tests/vehicle/CheckSpeed.java) · [`CheckBridge.java`](../../tests/bridge/CheckBridge.java)
- 直接依赖：[`dcy-acc-forward`](dcy-acc-forward.md) · [`fusion`](fusion.md)

## 验收

核对 2,499 和 2,500 毫秒边界、有效停车、断流和恢复。车速文字、定位输入、车标推进、超速判断应分别验证。

## 回退注意事项

同步恢复 Java 采样调用、传参逻辑与原生显示库，并复核点火和定位回调。
