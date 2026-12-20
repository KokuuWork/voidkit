# 家、传送与日常命令

安装 `voidkit_core` 和 `voidkit_essentials`。同一包还提供[权限管理](./perm.md)与[经济](./economy.md)。本页表格的节点都省略前缀 `voidkit.command.`，例如 `home` 的完整写法是 `voidkit.command.home`。

## 第一次安家

在家门口站好，输入 `/sethome base`。走到别处执行 `/homes`，确认列表里有 `base`，再用 `/home base` 返回。名称建议使用英文、数字和下划线。

| 默认公开的命令 | 节点 | 实际用途 |
| --- | --- | --- |
| `/sethome [名称]`、`/home [名称]` | `home` | 记录位置或回家，省略名称时用 `home` |
| `/homes`、`/delhome base` | `home` | 列出家或删除指定记录 |
| `/spawn` | `spawn` | 前往全服出生点 |
| `/warps`、`/warp market` | `warp` | 列出公共地标或前往市场 |
| `/back` | `back` | 返回已记录的位置，包括死亡点 |
| `/hat`、`/enderchest`、`/workbench` | `hat`、`enderchest`、`workbench` | 使用手持物作帽子、打开末影箱或工作台 |
| `/who`、`/seen Alex` | `info` | 查看在线名单或上次出现时间 |
| `/playtime [玩家]`、`/tps` | `info` | 查询游玩时间或服务器运行情况 |

## 两人互相传送

这组命令共用公开节点 `voidkit.command.tpa`。Steve 输入 `/tpa Alex` 是想去 Alex 身边。输入 `/tpahere Alex` 则是邀请 Alex 来自己身边。

Alex 可点击请求中的接受或拒绝，也可以输入 `/tpaccept` 或 `/tpdeny`。有多条消息时优先点击对应消息里的按钮，按钮会带上请求标识。发起人可用 `/tpacancel` 撤回。超时后需重新发送。

## 建地标和管理玩家

下列管理入口接受管理员身份或表中对应节点。带可选目标的自用工具，对其他玩家使用时还会检查管理员身份。

| 示例 | 节点 | 效果 |
| --- | --- | --- |
| `/setspawn` | `setspawn` | 在当前位置设置公共出生点 |
| `/setwarp market`、`/delwarp market` | `setwarp` | 设置或删除公共地标 |
| `/tphere Alex`、`/tpo Alex`、`/tpall` | `teleport` | 把 Alex 拉来、前往 Alex、把全体拉来 |
| `/fly [玩家]`、`/god [玩家]` | `fly`、`god` | 切换飞行或无敌 |
| `/heal [玩家]`、`/feed [玩家]` | `heal`、`feed` | 恢复生命或饥饿值 |
| `/speed 1` | `speed` | 数值范围 0 到 5，数值后可加在线玩家名 |
| `/vanish`、`/v` | `vanish` | 切换自己的隐身状态 |
| `/invsee Alex`、`/whois Alex` | `invsee`、`whois` | 查看背包或玩家详细资料，谨慎授权 |
| `/broadcast 请在主城集合` | `broadcast` | 向全服发送消息 |
| `/mute Alex 10 刷屏`、`/unmute Alex` | `mute` | 禁言 10 分钟或解除禁言 |

`/enderchest Alex` 需要玩家本人执行，并同时具备末影箱入口权限和管理员身份。设置地标后请让普通玩家用 `/warps` 和 `/warp market` 验证，确认落点安全。

## 原版命令简写

`command-alias` 按具体节点授权。`/gm c` 切换创造，`/gm s` 切回生存，使用 `gamemode`，指定他人另需管理员身份。`/diff normal` 使用 `difficulty`，`/gr keepInventory true` 使用 `gamerule`。

时间简写有 `/day`、`/night`、`/noon`、`/midnight`、`/dawn`、`/dusk`，`/freeze` 和 `/unfreeze` 控制昼夜循环。天气使用 `/sun`、`/rain`、`/thunder`。这些简写按命令名检查节点，例如 `voidkit.command.day`。

## 调整限额和开关

`voidkit/essentials/config.json` 中 `defaultHomeLimit` 默认 3，`maxHomes` 默认 32。要给 Alex 十个家，执行 `/perm user Alex add voidkit.homes.limit.10`。多个限额取不超过上限的最高值。

`tpaEnabled` 和 `backEnabled` 默认开启。`tpaTimeoutSeconds` 默认 60，`teleportCooldownSeconds` 默认 0。`voidkit/essentials/commands.json` 的 `disabled` 数组可填写要停用的简写，例如 `["gm","gr"]`。修改后执行 `/vk reload`，检查 `/vk features` 和对应玩家的命令补全。
