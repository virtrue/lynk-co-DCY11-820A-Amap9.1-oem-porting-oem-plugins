# 启动与存储提示 · `fc-startup`

[模块目录](README.md) · [项目首页](../../README.md)

## 用途

管理地图启动时的路径检查、存储切换和应用内升级提示。范围限于地图自身。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc`](fc.md)

## 验收

分别在有无外置存储、离线数据可用或不可用的条件下冷启动，检查提示和更新入口。

## 回退注意事项

恢复相关配置时保留用户地图数据，检查目录选择仍符合预期。
