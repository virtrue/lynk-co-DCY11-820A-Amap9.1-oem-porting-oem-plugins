# 地图内 Home 按钮 · `fc-home`

[模块目录](README.md) · [项目首页](../../README.md)

## 用途

控制地图首页和导航页中的 Home 按钮可见性，配合车机自身的返回桌面操作。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc`](fc.md)

## 验收

分别从首页和导航页返回原厂桌面，检查导航继续、返回地图和安全退出路径。

## 回退注意事项

恢复两处按钮配置并复查布局，保持启动器的快捷入口与主题不变。
