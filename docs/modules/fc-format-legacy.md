# 功能配置排版 · `fc-format-legacy`

[模块目录](README.md) · [项目首页](../../README.md)

## 用途

功能配置采用两空格缩进。序列化形式会影响文件摘要，具体功能值由各业务模块决定。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc`](fc.md)

## 验收

对照相同键值下的解析结果、数据类型与字节摘要，区分排版变更和实际参数变化。

## 回退注意事项

恢复排版时保持键值不变，重新核对完整配置补丁。
