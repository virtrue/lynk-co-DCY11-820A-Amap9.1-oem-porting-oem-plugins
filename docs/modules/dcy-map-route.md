# 应用独立地图目录 · `dcy-map-route`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-12-29 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：40004 优先选择应用专属地图目录，失败时回到原路径，40005 不变。

## 用途

在 DCY11 上，目录请求 40004 优先使用应用专属的 `map5-volume` 子目录，失败时沿用原路径。40005 保持原返回值，磁盘列表保持原顺序。

## 相关实现

- 源码：[`Map5Route.java`](../../src/Map5Route.java) · [`JILI_Gkui_Default_InteractionImpl.java`](../../src/JILI_Gkui_Default_InteractionImpl.java)
- 编译声明：[`ee.java`](../../stubs/ee.java) · [`nu.java`](../../stubs/nu.java) · [`GAdaAndroid.java`](../../stubs/com/autonavi/amapauto/jni/GAdaAndroid.java) · [`StorageInfo.java`](../../stubs/com/autonavi/amapauto/offline/model/StorageInfo.java) · [`uo.java`](../../stubs/uo.java)
- 主地图调用入口在[随仓库提供的共存宿主](../../vendor/host/)中。
- 主机测试：[`CheckMap5.java`](../../tests/storage/CheckMap5.java)
- 直接依赖：[`oem`](oem.md) · [`dr-feedback`](dr-feedback.md)
- 直接依赖本模块：[`dcy-map-volume`](dcy-map-volume.md) · [`dcy-acc-forward`](dcy-acc-forward.md)

## 验收

检查专属目录创建失败、空目录、磁盘列表和其他机型的回退。下载、重启读取和断网算路需要分别验收。

## 回退注意事项

同时核对主地图入口与车型调用，保留应用离线数据；不清理或迁移原厂地图目录。
