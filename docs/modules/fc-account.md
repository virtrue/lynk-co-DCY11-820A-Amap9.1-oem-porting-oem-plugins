# 账号与授权兼容性 · `fc-account`

[模块目录](README.md) · [项目首页](../../README.md)

## 用途

记录车型账号交互、激活状态和信任策略涉及的配置范围。账号授权由对应服务管理。

## 相关实现

- 共用补丁：[`FuncConfig.dat.patch`](../../patches/FuncConfig.dat.patch) → `assets/res/HmiRes/FuncConfig.dat`
- 直接依赖：[`fc`](fc.md)

## 验收

检查官方信任校验和正常账号交互；只记录脱敏结论。若信任策略出现退化，应停止交付。

## 回退注意事项

恢复官方安全配置并重新核验，不保存账号凭据或登录会话。
