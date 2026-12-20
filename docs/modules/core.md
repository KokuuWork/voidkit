# 内核与玩家档案

`voidkit_core` 提供管理命令、玩家档案、配置读写和占位符。`core` 始终启用，`player-tracking` 负责玩家进出服记录。其他包向内核登记各自的功能、命令和接口。

## 检查服务器

游戏内使用 `/vk`，也可用 `/voidkit` 进入同一套管理命令。入口检查 `voidkit.admin`。没有启用[权限管理](./perm.md)时，默认由原版权限等级 2 及以上的玩家管理。控制台使用 `vk status` 这样的写法。

| 命令 | 何时使用 |
| --- | --- |
| `/vk status` | 检查内核运行状态 |
| `/vk features` | 对照已加载功能、来源和开关 |
| `/vk features <id> on` 或 `off` | 修改指定功能并保存开关 |
| `/vk placeholders` | 查本服能解析的占位符 |
| `/vk reload` | 修改配置后重读，留意失败的模块名 |
| `/vk save` | 主动保存内核数据，检查是否有文件写入失败 |
| `/vk api` | 查看[管理接口](./web.md)监听状态 |
| `/vk token` | 查看管理令牌，只在受信任环境执行 |

例如暂时关闭传送申请，再恢复服务。每次切换后让普通玩家检查 `/tpa` 是否可用。

```text
/vk features tpa off
/vk features
/vk features tpa on
```

安装或移除模组需要停服操作并重新启动。配置重载只处理已经加载的功能。改变 Web 监听地址或端口后也应重启并重新核对监听状态。

## 给在线玩家分组

启用 Essentials 的 `permissions` 后，可用下列快捷命令。第一条会更换主组。后两条分别添加和移除个人节点，移除后玩家仍可能通过组得到相同权限。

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
| `features` | 以功能 ID 为键的布尔值，未指定时使用该功能默认值 |
| `autoSaveSeconds` | 档案自动保存间隔，默认 300 秒 |
| `recordIps` | 默认记录 IP，可按隐私要求关闭后续记录 |
| `maxJoinLogEntries` | 进服记录条数上限，默认 20000 |

`voidkit/core/data/players/` 按 UUID 保存玩家档案。`global.json` 保存共享数据，`logs/joins.jsonl` 保存进服记录，两者都在 `voidkit/core/data/` 下。关闭 IP 记录后仍应妥善保护已有档案。

做完整备份时先执行 `/vk save`，确认没有写入错误，再正常停服，连同世界目录一起备份整个 `voidkit/`。权限、经济和展示配置分目录保存，单独复制玩家档案无法恢复整套设置。
