# 常驻通知显示 · `notification`

[模块目录](README.md) · [项目首页](../../README.md)

## 用途

关闭当前地图组合的后台常驻通知。进程存活、后台播报和导航服务连接需要分别检查。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc`](fc.md)

## 验收

核对首次启动、切后台、返回和进程重建后的通知栏与导航状态。

## 回退注意事项

若系统提示异常或后台导航中断，先恢复官方通知选项并复测相同路径。
