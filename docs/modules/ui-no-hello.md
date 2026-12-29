# 关闭冷启动问候 · `ui-no-hello`

[模块目录](README.md) · [项目首页](../../README.md)

> **最近更新时间**：2026-10-27 · [日期说明](README.md#更新日期说明)
>
> **最后更新功能**：关闭界面层冷启动时的“主人好”问候。

## 用途

将 `IsOpenSayHelloMode` 从 1 设为 0，用于关闭冷启动时的“主人好”。首次巡航提醒和其他问候偏好需另行核对。

## 相关实现

- 共用补丁：[`UiConfig.dat.patch`](../../patches/UiConfig.dat.patch) → `assets/res/HmiRes/UiConfig.dat`
- 直接依赖：[`ui`](ui.md)
- 联动检查：[`fc-ui-extras`](fc-ui-extras.md)

## 验收

比较彻底冷启动与后台切回，分别记录欢迎语和首次进入巡航的提醒。

## 回退注意事项

恢复该选项时固定功能配置中的问候偏好，逐层判断实际发声来源。
