# 界面配置文件 · `ui`

[模块目录](README.md) · [项目首页](../../README.md)

## 用途

`UiConfig.dat` 包含 429 个界面配置键。此文件承载界面层的冷启动问候选项，与功能配置分开管理。

## 相关实现

- 共用补丁：[`UiConfig.dat.patch`](../../patches/UiConfig.dat.patch) → `assets/res/HmiRes/UiConfig.dat`
- 直接依赖本模块：[`ui-no-hello`](ui-no-hello.md)

## 验收

检查补丁输入、输出摘要和应用启动，复核问候以外的界面偏好是否保持。

## 回退注意事项

先确认问候选项变化的范围，再恢复对应版本的完整界面配置补丁。
