# 权限节点参考

主套件 0.1.0-beta.6 中，给玩家 `voidkit.economy.balance` 只允许查询自己的余额和排行榜。要查别人，还要授予 `voidkit.economy.balance.others`。同样的规则适用于审计和反作弊的子节点。

## 给一组玩家开放飞行

管理员逐行执行，替换玩家名。若 `pilot` 已存在，先用 `/perm group pilot` 核对现有权限，跳过创建。使用附加组可以保留原主组。

```text
/perm create pilot
/perm group pilot prefix &b[飞行员]
/perm group pilot weight 15
/perm group pilot add voidkit.command.fly
/perm user Alex addgroup pilot
/perm user Alex
```

请 Alex 用非 OP 身份执行以下命令。最后一行只切换自己的飞行，再执行一次关闭。

```text
/perm
/perm nodes
/perm check voidkit.command.fly
/fly
```

移除 Alex 的附加组用 `/perm user Alex delgroup pilot`。如果只想开放半小时，可直接用 `/perm user Alex grant voidkit.command.fly 30`。临时授权到期后，玩家仍可能从其他组取得权限。

## 维护权限

| 管理员命令 | 作用 |
|---|---|
| `/perm group`、`/perm group pilot` | 列出组、检查组详情 |
| `/perm create pilot`、`/perm delete pilot` | 创建或删除组，删除前检查成员和继承关系 |
| `/perm group pilot parent default` | 增加父组，用 `unparent` 移除 |
| `/perm group pilot prefix &b[飞行员]` | 设置前缀，也接受 `setprefix`。用 `suffix` 设后缀 |
| `/perm group pilot weight 15` | 调整权重，数值高的组优先 |
| `/perm group pilot add voidkit.command.fly` | 增加节点，用 `del` 删除 |
| `/perm user Alex group pilot` | 更换主组。`addgroup`、`delgroup` 只修改附加组 |
| `/perm user Alex add -voidkit.command.warp` | 明确拒绝使用传送点，用 `/perm user Alex del -voidkit.command.warp` 撤销 |
| `/perm reload` | 重新读取权限文件，检查回执及日志 |

`perm/settings.json` 控制判定，`perm/groups.json` 保存组，`perm/users.json` 以 UUID 保存玩家覆盖。文件位置和并发修改处理见[配置参考](./config.md)。

## 为什么节点检查和命令结果可能不同

1. 默认 `opBypass` 开启，等级至少为 2 的 OP 直接通过。检查普通组时请用非 OP 账号。
2. 先查玩家个人节点和有效临时权限，再按权重从高到低检查主组、附加组和父组。第一个匹配的组决定结果，同一个列表内取最后一个匹配项。
3. 没有匹配时，已注册的公开节点放行，其余使用 `defaultValue`，默认拒绝。关闭权限功能后，内核仍允许公开节点，其他权限由 OP 兜底。
4. `/perm check` 检查当前玩家的单个节点。命令还可能要求玩家身份、启用功能、特定父命令权限或目标在线。

### 通配与否定

| 写法 | 开启 `wildcardEnabled` 时的效果 |
|---|---|
| `voidkit.inspector` | 只授予该节点 |
| `voidkit.inspector.*` | 授予所有下级节点，包含回滚与清理，不包含父节点自身 |
| `-voidkit.inspector` | 拒绝本节点及下级节点 |
| `*` | 匹配全部节点，包含敏感管理权限 |

关闭通配后仅作精确匹配。请避免为只读岗位授予 `*`。`voidkit.admin` 允许使用 `/vk`、`/perm` 管理操作和下表明确列出的管理工具。直接检查专用节点的命令仍需单独授权。

## 玩家默认权限

| 默认公开节点 | 用途 |
|---|---|
| `voidkit.command.home` | `/sethome`、`/home`、`/homes`、`/delhome` |
| `voidkit.command.warp`、`voidkit.command.spawn` | `/warp`、`/warps` 和 `/spawn` |
| `voidkit.command.back`、`voidkit.command.tpa` | `/back` 和互传请求、接受、拒绝、撤回 |
| `voidkit.command.info` | `/who`、`/seen`、`/playtime`、`/tps` |
| `voidkit.command.hat`、`voidkit.command.enderchest`、`voidkit.command.workbench` | 帽子、自己的末影箱、工作台 |
| `voidkit.command.title` | `/vtitle`。佩戴还要满足具体称号的 `permission` |
| `voidkit.menu.use` | 自己打开菜单，物品绑定和菜单项可另设权限 |
| `voidkit.chat.color`、`voidkit.chat.placeholder` | 默认聊天颜色和变量节点，可在聊天配置中修改 |
| `voidkit.economy.balance`、`voidkit.economy.pay` | 本人余额、排行和转账 |
| `voidkit.economy.value`、`voidkit.economy.sell`、`voidkit.economy.shop` | 查价、出售、商店 |
| `voidkit.clearlag.trash` | `/trash` 和 `/trash public`，个人箱仅本人领取 |

`/tablinks` 只限玩家，无专用节点。家的数量可单独授予 `voidkit.homes.limit.10` 等节点，受 `maxHomes` 限制。

## 管理工具

以下入口接受所列节点或 `voidkit.admin`。给自己开放工具时，优先使用单项节点。

| 节点 | 对应命令 |
|---|---|
| `voidkit.command.setwarp`、`voidkit.command.setspawn` | `/setwarp`、`/delwarp` 和 `/setspawn` |
| `voidkit.command.teleport` | `/tpo`、`/tphere`、`/tpall` |
| `voidkit.command.fly`、`voidkit.command.god` | `/fly`、`/god` |
| `voidkit.command.heal`、`voidkit.command.feed` | `/heal`、`/feed` |
| `voidkit.command.speed`、`voidkit.command.vanish` | `/speed`、`/vanish`、`/v` |
| `voidkit.command.invsee`、`voidkit.command.whois` | 查看物品栏、查询玩家详情 |
| `voidkit.command.broadcast`、`voidkit.command.mute` | 广播、禁言和解禁 |
| `voidkit.menu` | `/menu list`、`/menu reload`、`/menu open`。管理不要求 `voidkit.menu.use` |

给别人执行飞行、无敌、治疗、喂食、调速还要通过管理员检查。打开他人末影箱需要自身使用权限和管理员权限。

### 单独检查的节点

| 节点 | 权限范围 |
|---|---|
| `voidkit.command.day` 等 | 时间和天气简写按命令名逐条授权，如 `voidkit.command.sun` |
| `voidkit.command.gamerule`、`voidkit.command.difficulty`、`voidkit.command.gamemode` | `/gr`、`/diff`、`/gm`。替他人改模式还需管理员权限 |
| `voidkit.announce` | 发布和管理公告 |
| `voidkit.title.custom` | 自定义称号的默认权限，还需 `voidkit.command.title` 和配置开关 |
| `voidkit.economy.balance.others`、`voidkit.economy.admin` | 指定玩家查余额、使用 `/eco` |
| `voidkit.clearlag`、`voidkit.clearlag.clear` | 手动清扫与状态、清空公共箱 |
| `voidkit.perf`、`voidkit.perf.notify` | 查看性能和热点、接收性能告警 |

## 独立组件的最小授权

### Inspector 0.1.0-beta.3

只让 Alex 查历史并查看已验证容器的当前库存，可按以下方式授权。请先检查 Alex 所在组是否已有通配、回滚或清理权限。

```text
/perm user Alex add voidkit.inspector
/perm user Alex add voidkit.inspector.contents
```

| 节点 | 用途 |
|---|---|
| `voidkit.inspector` | 进入 `/inspect`，检查方块、查询历史、翻页、查看因果链和状态 |
| `voidkit.inspector.contents` | 额外开放「当前库存」只读页，不允许取放物品 |
| `voidkit.inspector.rollback` | 额外开放预览和回滚，执行回滚会改动世界 |
| `voidkit.inspector.purge` | 额外开放历史清理，删除前先备份 |

让 Alex 运行 `/perm check voidkit.inspector.rollback` 和 `/perm check voidkit.inspector.purge`，只读岗位两项都应拒绝。再用 `/inspect on` 检查附近已验证的容器。看不到库存页时检查距离、授权和容器支持情况，不能据此判断容器为空。详见[审计指南](../audit/)。

### Guard 0.1.0-beta.2

| 节点 | 用途 |
|---|---|
| `voidkit.guard` | `/guard` 管理入口、状态、模式、重载、白名单、封禁清单导出及 `/gscan`、`/greport` |
| `voidkit.guard.ban` | `/gban`、`/guardban`、`/gunban`、`/gbanlist`、`/gcheck` |
| `voidkit.guard.screen` | `/gscreen`、`/greports` |
| `voidkit.guard.key` | `/guard key` 的导出和轮换，另需根节点 |
| `voidkit.guard.fence` | `/guard fence import`，另需根节点 |

截图、扫描和密钥管理涉及敏感信息，请按岗位授权。操作说明见[反作弊指南](../anticheat/)。
