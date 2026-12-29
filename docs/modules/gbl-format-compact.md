# 全局配置排版 · `gbl-format-compact`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：≤ 2026-10-27 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：全局配置采用紧凑单行格式，保持数组顺序和字段类型。

## 用途

引擎全局配置使用紧凑单行格式，保留嵌套结构、数组顺序和各项数据类型。

## 相关实现

- 共用补丁：[`GblConfig.json.patch`](../../patches/GblConfig.json.patch) → `assets/res/EngineRes/bl_data/GblConfig.json`
- 直接依赖：[`gbl`](gbl.md)

## 验收

分别核对配置语义与输出摘要，特别检查字符串和数值有没有互换。

## 回退注意事项

仅恢复格式时保持业务参数和数组顺序不变，复查车道服务和渲染设置。
