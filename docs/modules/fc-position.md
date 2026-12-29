# 定位参数与安装角 · `fc-position`

[模块目录](README.md) · [项目首页](../../README.md)

## 用途

定义定位模式、初始位置、安装角和反馈设置。最终前融合模式由后续融合设置决定。初始位置参数不能作为车辆真实位置的证据。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc`](fc.md)
- 直接依赖本模块：[`fusion`](fusion.md)

## 验收

分别验证地面转弯、静止唤醒、弱信号起步和重新搜星，区分初始值与实时输出。

## 回退注意事项

恢复原有定位参数时一并核对融合模式、监听注册和反馈状态，避免配置和代码分离。
