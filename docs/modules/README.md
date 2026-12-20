# 按玩法选择模块

主套件 `0.1.0-beta.6` 提供五个服务端模组。先按服务器的 Minecraft 版本和加载器选包，再把需要的文件放进服务端 `mods/`。同一台服从同一份压缩包取文件。下面的名字省略了版本和平台后缀。

| 要做什么 | 安装的文件 | 在 `/vk features` 中查找 |
| --- | --- | --- |
| 保存玩家档案、管理功能开关 | [voidkit_core](./core.md) | `core`、`player-tracking` |
| 设置家、地标、传送和管理命令 | [voidkit_essentials](./essentials.md) | `homes`、`warps`、`spawn`、`back`、`tpa`、`teleport`、`admin-tools`、`info`、`command-alias` |
| 分配权限、转账和出售材料 | 同一个 `voidkit_essentials` | [permissions](./perm.md)、[economy](./economy.md) |
| 设置服务器列表、聊天、侧栏、菜单与公告 | [voidkit_display](./display.md) | `motd`、`tab`、`scoreboard`、`chat-format`、`menu`、`announce` |
| 佩戴和自定义称号 | 同一个 `voidkit_display` | [titles](./title.md) |
| 清扫掉落物、查看高负载区块 | [voidkit_utility](./utility.md) | `clearlag`、`perf` |
| 接入管理面板 | [voidkit_web](./web.md) | `remote-api` |

## 选包和依赖

- `voidkit_core` 必装。其余四个包分别依赖 Core，可按需选装。功能 ID 用于服内管理，例如关掉 `economy` 可保留传送和权限。
- 本指南覆盖 NeoForge 1.21.1、Forge 1.20.1 和 Forge 1.21.1。核对文件名中 `+mc` 后的版本和加载器。Fabric 暂停维护。
- 只想开称号和菜单，装 Core 与 Display 即可。需要用 `/perm` 分配称号、限制菜单按钮或显示经济余额时，再装 Essentials。
- [Inspector](../audit/) `0.1.0-beta.3` 和 [Guard](../anticheat/) `0.1.0-beta.2` 单独发布。按各自安装页选择匹配的服务端文件。Inspector 的查记录、查看库存、回滚和清库分别授权，见[权限示例](./perm.md)。

## 开服后核对

在服务端控制台逐行输入，控制台省略斜杠。游戏内管理命令需要 `voidkit.admin` 或相应的 OP 权限。

```text
vk status
vk features
vk placeholders
```

先确认需要的 ID 出现在清单中，再看是否启用。缺少整组功能时核对文件与加载日志。只有某个玩家看不到命令时，换用该玩家执行 `/perm check voidkit.command.home` 等具体检查。

以下页面用 `Alex` 和 `Steve` 代表玩家，使用时换成服内实际名字。尖括号表示必填项，方括号表示可选项，输入时去掉括号。配置路径均从服务端工作目录算起。
