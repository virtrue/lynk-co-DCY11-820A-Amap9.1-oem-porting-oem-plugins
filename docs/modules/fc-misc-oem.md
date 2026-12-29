# 语音、搜索与外设选项 · `fc-misc-oem`

[模块目录](README.md) · [项目首页](../../README.md)

## 用途

管理麦克风增益、语音服务初始化、关键词、搜索词库、蓝牙遥控及网络连接方式。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc`](fc.md)

## 验收

分别检查语音输入、关键词搜索、蓝牙遥控与网络可达性。导航音量及焦点另行验证。

## 回退注意事项

按问题恢复相关选项，保持其余外设和音量策略不变。
