# P07：DCY11 原厂启动器 A 候选成员复核

[项目首页](../README.md) · [功能、验证与回退](P07.md) · [候选模块](modules/README.md#p07-候选模块单独试用)

仅适用 0.9.69 A、ARMv7、HSL 系数 1.1、模式 2、反馈 1。默认构建不调用此工具。官方 1.2、B 线和其他 HSL 改版不适用。版本标签不能代替[成员摘要与长度](../patches/p07/modules.json)校验。

使用 Python 3.12 和仓库 `requirements.txt` 中的 Capstone、Keystone、pyelftools。在仓库根目录运行，输入均由使用者合法提供并留在仓外：

```sh
python -B tools/p07.py --trial fix3b --config ../members/fix2/FuncConfig.dat --hsl ../members/69A/libhsl.so
python -B -X utf8 -m unittest discover -s tests -p test_p07.py -v
```

| `--trial` | 自动执行范围 |
|---|---|
| `config` | `fc-dcy11-pos-func`：核对已批准的完整 DAT，省略 `--hsl`。可加 `--original-config ../members/69A/FuncConfig.dat` 另核原件。 |
| `fix2` | 先核批准配置，再以 69A 的 `lib/armeabi-v7a/libhsl.so` 生成 `dcy-recovery-point`，修正 GPS 恢复时旧速度误触发提醒。 |
| `fix3b` | 先生成 fix2，再执行 `dcy-tunnel-point`，处理隧道同点再超提醒及全屏请求。仍须提供原始 69A HSL。 |

配置取自 `assets/res/HmiRes/FuncConfig.dat`。`tools.p07.edit_key(values, reverse=False)` 仅用于明文字典对照：字符串 `Pos_Func` 从 `"997818"` 到 `"484886"`，`reverse=True` 可逆向对照。工具不编解码 DAT；只有明文时无法复建 HSL。

`tools.p07.replay(target, config, hsl)` 接收成员字节，在内存返回核验后的结果。CLI 仅打印模块 ID、长度及 SHA-256。回退至 fix2 时改选 `fix2` 从 69A 重算；整个撤回时恢复 69A 原配置和原库。不要重复应用生成器或用局部编辑列表逆推原件。

**本地测试**：默认跳过真实成员测试。将环境变量 `P07_MEMBERS` 指向仓外目录，内含 `69A/`、`fix2/`、`fix3b/`，各放对应的 `FuncConfig.dat` 和 `libhsl.so`，再运行上述测试。已实测 6 项通过，两版生成库分别与交付成员逐字节一致，两版 DAT 相同。未生成或签发 APK；实车屏显、语音及道路效果待验。
