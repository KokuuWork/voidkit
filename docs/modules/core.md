# 检查开服状态、管理功能和备份档案

开服后先在控制台输入 `vk status`，再输入 `vk features`。第一条帮你确认内核是否正常运行，第二条列出服务器加载了哪些功能、哪些已经开启。玩家说某条命令用不了时，也可以先从这里查起。

**新手教程**　[第一次开服](../guide/starter.md) · [设置记分板](../guide/scoreboard.md) · [设置玩家列表](../guide/tab.md) · [自定义消息前缀](../guide/config.md#换掉消息前面的名字)

每台服都要安装内核 `voidkit_core`。内核负责管理命令、保存玩家档案、读取配置和提供占位符。功能清单中的 `core` 始终开启，`player-tracking` 负责记录玩家进出服。

## 查看状态和切换功能

在游戏内输入 `/vk` 或 `/voidkit` 打开管理命令。玩家需要 `voidkit.admin`。未启用[权限管理](./perm.md)时，默认允许原版权限等级 2 及以上的玩家管理。在服务端控制台输入命令时省略开头的斜杠。

| 命令 | 何时使用 |
| --- | --- |
| `/vk status` | 检查内核运行状态 |
| `/vk features` | 对照已加载功能、来源和开关 |
| `/vk features <id> on` 或 `/vk features <id> off` | 开启或关闭一项功能并保存。把 `<id>` 换成功能清单里的名字 |
| `/vk placeholders` | 查看聊天和记分板能用的占位符，例如用 `%title%` 显示玩家称号 |
| `/vk reload` | 修改配置后重读，留意失败的模块名 |
| `/vk save` | 主动保存内核数据，检查是否有文件写入失败 |
| `/vk api` | 查看[管理接口](./web.md)监听状态 |
| `/vk token` | 查看管理令牌，只在受信任环境执行 |

例如，想暂时停止玩家互发传送申请，可以依次执行下面三条命令。第一条暂停申请，第二条查看状态，最后一条恢复申请。暂停和恢复后分别让普通玩家试一次 `/tpa Alex`。

```text
/vk features tpa off
/vk features
/vk features tpa on
```

调整已加载功能的配置后，可以执行 `/vk reload`。安装或移除模组要先停服，改完再启动。修改管理接口的监听地址或端口后也要重启，用 `/vk api` 核对新地址。

## 给在线玩家分组

安装基础命令包并开启权限管理（`permissions`）后，可以给在线玩家分组。下面第一条把 Alex 的主组换成会员组，第二条单独允许 Alex 使用飞行命令，第三条撤销这份个人授权。如果所在组也允许飞行，Alex 仍能使用该命令。

```text
/vk group Alex vip
/vk perm add Alex voidkit.command.fly
/vk perm del Alex voidkit.command.fly
```

要保留主组并增加附加组、设定期限或明确拒绝权限，请用 [`/perm`](./perm.md)。

## 配置与备份

编辑 `voidkit/core/config.json` 前先保存副本。只改需要的字段，保留其他功能的设置。

| 字段 | 用途 |
| --- | --- |
| `language`、`worldNames` | 设置提示语言和维度显示名 |
| `features` | 每项用功能名对应一个开关，`true` 开启，`false` 关闭，未填写的沿用默认值 |
| `autoSaveSeconds` | 档案自动保存间隔，默认 300 秒 |
| `recordIps` | 默认记录 IP，可按隐私要求关闭后续记录 |
| `maxJoinLogEntries` | 进服记录条数上限，默认 20000 |

在 `voidkit/core/data/` 下，服主可以按用途找文件。

- 玩家档案放在 `players/` 目录，按玩家的唯一标识（UUID）区分。
- 全服共享数据保存在 `global.json`。
- 进服记录保存在 `logs/joins.jsonl`。关闭 IP 记录后，仍应妥善保护已有档案。

做完整备份时先执行 `/vk save`，确认没有写入错误，再正常停服，连同世界目录一起备份整个 `voidkit/`。权限、经济和展示配置分目录保存，单独复制玩家档案无法恢复整套设置。
