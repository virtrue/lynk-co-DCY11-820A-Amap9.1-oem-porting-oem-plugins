# 车型适配入口 · `dcy`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-10-31 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：增加主进程应用代理，待宿主就绪后接入四层 DCY11 车型实现。

## 用途

应用代理启动 `Dcy91Injector`，待宿主通道可用后接入 DCY11 车型实现。各层分别承担通用车机、Android 车载接口、厂商通道和车型特有行为。

## 相关实现

- 源码：[`BuildFlag.java`](../../src/BuildFlag.java) · [`Dcy91Injector.java`](../../src/Dcy91Injector.java) · [`ECARX_Default_InteractionImpl.java`](../../src/ECARX_Default_InteractionImpl.java) · [`JILI_AndroidO_InteractionImpl.java`](../../src/JILI_AndroidO_InteractionImpl.java) · [`JILI_Gkui_Default_InteractionImpl.java`](../../src/JILI_Gkui_Default_InteractionImpl.java) · [`LG_DCY11_InteractionImpl.java`](../../src/LG_DCY11_InteractionImpl.java) · [`DcyApplicationProxy.java`](../../src/com/autonavi/amapauto/app/DcyApplicationProxy.java)
- 编译声明：[车型编译桩](../../stubs/)
- 直接依赖本模块：[`dcy-daynight`](dcy-daynight.md)

## 验收

核对主进程初始化、通道选择、重复启动和退出。检查编译桩只进入编译路径，车型实现进入 `classes4.dex`。

## 回退注意事项

同步恢复入口、车型类与编译声明，重新检查依赖此入口的音频、定位和系统回调。
