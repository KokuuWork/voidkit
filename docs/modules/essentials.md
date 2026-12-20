# 家、传送与日常命令

开服后，先站在安全的地方输入 `/setspawn`，再请普通玩家从别处用 `/spawn` 回来，看看落点是否合适。玩家想保存自己的住处，可以在家门口输入 `/sethome`，以后用 `/home` 回家。

需要安装内核 `voidkit_core` 和基础命令包 `voidkit_essentials`。基础命令包还提供[权限管理](./perm.md)和[经济功能](./economy.md)。表中列出完整权限节点。命令里的方括号表示可以省略的参数，输入时去掉括号。

## 第一次安家

在家门口站好，输入 `/sethome base`。走到别处执行 `/homes`，确认列表里有 `base`，再用 `/home base` 返回。名称建议使用英文、数字和下划线。

| 默认公开的命令 | 节点 | 实际用途 |
| --- | --- | --- |
| `/sethome [名称]`、`/home [名称]` | `voidkit.command.home` | 记录位置或回家，省略名称时用 `home` |
| `/homes`、`/delhome base` | `voidkit.command.home` | 列出家或删除指定记录 |
| `/spawn` | `voidkit.command.spawn` | 前往全服出生点 |
| `/warps`、`/warp market` | `voidkit.command.warp` | 列出公共地标或前往市场 |
| `/back` | `voidkit.command.back` | 返回已记录的位置，包括死亡点 |
| `/hat`、`/enderchest`、`/workbench` | `voidkit.command.hat`、`voidkit.command.enderchest`、`voidkit.command.workbench` | 使用手持物作帽子、打开末影箱或工作台 |
| `/who`、`/seen Alex` | `voidkit.command.info` | 查看在线名单或上次出现时间 |
| `/playtime [玩家]`、`/tps` | `voidkit.command.info` | 查询游玩时间或服务器运行情况 |

## 两人互相传送

这组命令共用公开节点 `voidkit.command.tpa`。Steve 输入 `/tpa Alex` 是想去 Alex 身边。输入 `/tpahere Alex` 则是邀请 Alex 来自己身边。

Alex 可点击请求中的接受或拒绝，也可以输入 `/tpaccept` 或 `/tpdeny`。有多条消息时优先点击对应消息里的按钮，按钮会带上请求标识。发起人可用 `/tpacancel` 撤回。超时后需重新发送。

## 建地标和管理玩家

下列管理入口接受管理员身份或表中对应节点。带可选目标的自用工具，对其他玩家使用时还会检查管理员身份。

| 示例 | 节点 | 效果 |
| --- | --- | --- |
| `/setspawn` | `voidkit.command.setspawn` | 在当前位置设置公共出生点 |
| `/setwarp market`、`/delwarp market` | `voidkit.command.setwarp` | 设置或删除公共地标 |
| `/tphere Alex`、`/tpo Alex`、`/tpall` | `voidkit.command.teleport` | 把 Alex 拉来、前往 Alex、把全体拉来 |
| `/fly [玩家]`、`/god [玩家]` | `voidkit.command.fly`、`voidkit.command.god` | 切换飞行或无敌 |
| `/heal [玩家]`、`/feed [玩家]` | `voidkit.command.heal`、`voidkit.command.feed` | 恢复生命或饥饿值 |
| `/speed 1` | `voidkit.command.speed` | 数值范围 0 到 5，数值后可加在线玩家名 |
| `/vanish`、`/v` | `voidkit.command.vanish` | 切换自己的隐身状态 |
| `/invsee Alex`、`/whois Alex` | `voidkit.command.invsee`、`voidkit.command.whois` | 查看背包或玩家详细资料，谨慎授权 |
| `/broadcast 请在主城集合` | `voidkit.command.broadcast` | 向全服发送消息 |
| `/mute Alex 10 刷屏`、`/unmute Alex` | `voidkit.command.mute` | 禁言 10 分钟或解除禁言 |

查看 Alex 的末影箱时，执行者必须在游戏内输入 `/enderchest Alex`，同时拥有末影箱权限和管理员身份。设置市场地标后，请普通玩家用 `/warps` 查找市场，再用 `/warp market` 确认落点安全。

## 原版命令简写

开启命令简写功能 `command-alias` 后，可以分别授权。

- 切换游戏模式需要 `voidkit.command.gamemode`。输入 `/gm c` 切换创造，输入 `/gm s` 切回生存。指定他人还需要管理员身份。
- 调整难度需要 `voidkit.command.difficulty`。例如输入 `/diff normal` 设为普通难度。
- 修改游戏规则需要 `voidkit.command.gamerule`。例如输入 `/gr keepInventory true` 开启死亡不掉落。

时间简写有 `/day`、`/night`、`/noon`、`/midnight`、`/dawn`、`/dusk`，`/freeze` 和 `/unfreeze` 控制昼夜循环。天气使用 `/sun`、`/rain`、`/thunder`。这些简写按命令名检查节点，例如 `voidkit.command.day`。

## 调整限额和开关

要让 Alex 能设置十个家，输入 `/perm user Alex add voidkit.homes.limit.10`。如果玩家同时拥有多个限额，取不超过全服上限的最高值。

在 `voidkit/essentials/config.json` 中可以调整以下设置。

- 每人默认能设 3 个家（`defaultHomeLimit`），全服每人最多能设 32 个（`maxHomes`）。
- 默认允许玩家互发传送请求（`tpaEnabled`）和返回上个位置（`backEnabled`）。
- 传送请求默认 60 秒后失效（`tpaTimeoutSeconds`），传送冷却默认 0 秒（`teleportCooldownSeconds`）。

要停用部分简写，在 `voidkit/essentials/commands.json` 的 `disabled` 数组里填写命令名，例如 `["gm","gr"]`。修改后执行 `/vk reload`，检查 `/vk features` 和对应玩家的命令补全。
