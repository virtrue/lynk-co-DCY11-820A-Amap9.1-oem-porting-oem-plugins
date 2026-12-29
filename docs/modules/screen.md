# 多屏场景映射 · `screen`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：≤ 2026-10-27 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：将仪表巡航、路线预览和引导映射到 DCY11 专用显示配置。

## 用途

在 `MultipleScreen.json` 中为巡航、路线预览和导航指定 DCY11 使用的地图、界面及渲染配置。桌面小窗与分档视角在此基础上工作。

## 相关实现

- 共用补丁：[`MultipleScreen.json.patch`](../../patches/MultipleScreen.json.patch) → `assets/res/HmiRes/MultipleScreen.json`
- 直接依赖本模块：[`widget`](widget.md) · [`pitch`](pitch.md)

## 验收

从主屏进入预览、开始导航再退出，逐项核对仪表画面、显示区域和残图。

## 回退注意事项

检查小窗映射和视角依赖后再还原场景；保留其他已确认的小窗调整。
