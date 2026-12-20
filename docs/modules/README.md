# 开服要装哪些模块

想让玩家设家、传送，先装内核和基础命令包。想让玩家进服后看到记分板，再加展示包。下面按玩家能做的事列出所需文件，服主可以按需选择。

**新手教程**　[第一次开服](../guide/starter.md) · [设置记分板](../guide/scoreboard.md) · [设置玩家列表](../guide/tab.md)

## 按功能找安装文件

主套件 `0.1.0-beta.8` 提供五个服务端模组。先选与服务器的游戏版本和加载器匹配的压缩包，再从同一份压缩包里取出需要的文件，放进服务端 `mods/` 目录。表中省略了文件名的版本和平台后缀。

| 想实现的功能 | 所需文件 | 在 `/vk features` 中查找的功能名 |
| --- | --- | --- |
| [保存玩家档案、管理功能开关](./core.md) | 内核 `voidkit_core` | `core`、`player-tracking` |
| [设家、设置地标、传送和管理玩家](./essentials.md) | 基础命令包 `voidkit_essentials` | `homes`、`warps`、`spawn`、`back`、`tpa`、`teleport`、`admin-tools`、`info`、`command-alias` |
| [分配权限](./perm.md)、[转账和出售材料](./economy.md) | 基础命令包 `voidkit_essentials` | `permissions`、`economy` |
| [设置服务器列表、玩家列表、记分板、聊天、菜单与公告](./display.md) | 展示包 `voidkit_display` | `motd`、`tab`、`scoreboard`、`chat-format`、`menu`、`announce` |
| [佩戴和自定义称号](./title.md) | 展示包 `voidkit_display` | `titles` |
| [清扫掉落物、查看高负载区块](./utility.md) | 清扫与性能包 `voidkit_utility` | `clearlag`、`perf` |
| [接入管理面板](./web.md) | 管理接口包 `voidkit_web` | `remote-api` |

## 哪些包需要一起装

- **所有组合都要装内核。** 其余四个包各自依赖内核，可以单独选装。一个包里的功能可以分别开关。例如在控制台输入 `vk features economy off`，就能关闭经济功能，同时保留传送和权限管理。
- 本指南覆盖 NeoForge 1.21.1、Forge 1.20.1 和 Forge 1.21.1。核对文件名中 `+mc` 后的版本和加载器。Fabric 暂停维护。
- 只需要称号和菜单时，装内核和展示包即可。想用 `/perm` 按组发称号、限制菜单按钮或在记分板上显示余额，再装基础命令包。
- [操作审计（Inspector）](../audit/) `0.1.0-beta.3` 和 [反作弊（Guard）](../anticheat/) `0.1.0-beta.2` 单独发布。请按各自安装页选文件。给版主开查记录、查看库存、回滚或清库权限时，见[分开授权的示例](./perm.md)。

## 开服后核对

在服务端控制台逐行输入，控制台省略斜杠。游戏内管理命令需要 `voidkit.admin` 或相应的 OP 权限。

```text
vk status
vk features
vk placeholders
```

先看第二条命令的输出。比如要开放设家，找 `homes` 并确认已启用。整组功能都没出现时，核对安装文件和启动日志。只有个别玩家看不到命令时，在启用权限管理的服里，让本人执行 `/perm check voidkit.command.home`，查看是哪条规则生效。

以下页面用 `Alex` 和 `Steve` 代表玩家，使用时换成服内实际名字。尖括号表示必填项，方括号表示可选项，输入时去掉括号。配置路径均从服务端工作目录算起。
