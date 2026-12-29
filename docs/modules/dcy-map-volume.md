# 原厂地图存储卷查询 · `dcy-map-volume`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-12-29 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：启动后单次查询卷 4 并比较目录路径，不打开原厂地图文件。

## 用途

车型启动后通过 AdaptAPI 单次查询存储卷 4，将路径与应用目录作字符串比较，不打开卷内文件。两个接口 JAR 在仓库中提供，实际服务由车机提供。

## 相关实现

- 源码：[`Map6Volume.java`](../../src/Map6Volume.java) · [`Dcy91Injector.java`](../../src/Dcy91Injector.java)
- 仓库文件：[`ecarx.adapterapi-dex.jar`](../../vendor/api/ecarx.adapterapi-dex.jar)
- 仓库文件：[`ecarx.adapterapi.jar`](../../vendor/api/ecarx.adapterapi.jar)
- 直接依赖：[`dcy-map-route`](dcy-map-route.md)

## 验收

验证服务不可用、空路径、相同路径与不同路径。路径相同只能说明返回值匹配，仍需单独确认数据可用性。

## 回退注意事项

同时撤回查询调用和关联资源前，先检查其他模块对编译接口的使用，保持应用独立选盘逻辑不变。
