# 车型与渠道标识 · `fc-oem-id`

[模块目录](README.md) · [项目首页](../../README.md)

## 用途

记录车型、厂商、业务线和路况渠道的适配范围。渠道设置可能影响服务选择，车辆能力还取决于实际接口。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc`](fc.md)

## 验收

分别核对车型识别、界面呈现及路况服务，不在公开日志中记录车辆或账号标识。

## 回退注意事项

恢复同一组渠道参数，单独复查账号和能源服务的状态。
