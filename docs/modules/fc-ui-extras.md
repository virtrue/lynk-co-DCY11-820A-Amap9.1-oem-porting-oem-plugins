# 车标、静音与行程偏好 · `fc-ui-extras`

[模块目录](README.md) · [项目首页](../../README.md)

## 用途

管理车标、静音提示、问候、自动行程、加油服务和本地帮助选项。界面层另有冷启动问候设置。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc`](fc.md)
- 联动检查：[`ui-no-hello`](ui-no-hello.md)

## 验收

逐项核实车标、静音反馈、启动提示、行程记录及帮助入口，保留既有用户偏好。

## 回退注意事项

只恢复所查选项；核对问候语时同时对照界面层开关。
