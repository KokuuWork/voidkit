# 怎样给玩家授权

**权限节点**是服务器用来判断能否执行某项操作的名称。例如，`voidkit.command.fly` 控制玩家能否给自己开关飞行。复制节点时要保留完整的英文和英文句点。

- **普通账号**可以查看自己的权限。打开聊天栏，输入 `/perm check voidkit.command.fly`，就能看到飞行权限的判定结果。
- **管理员**可以给玩家或组分配权限。组是一批共用同一套权限的玩家。多人需要同一项权限时，给组授权更方便。
- **原版管理员（OP）**由服务器授予管理等级。默认配置下，等级至少为 2 的 OP 会跳过节点检查。验证普通玩家能做什么时，请用没有 OP 身份的账号。

主套件 0.1.0-beta.8 中，给玩家 `voidkit.economy.balance` 只允许查询自己的余额和排行榜。要查别人，还要授予 `voidkit.economy.balance.others`。同样的规则适用于审计和反作弊的子节点。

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

## 查看、调整和撤销授权

| 要做的事 | 管理员命令 |
|---|---|
| 列出组、查看组详情 | `/perm group`、`/perm group pilot` |
| 创建或删除组，删除前检查成员和继承关系 | `/perm create pilot`、`/perm delete pilot` |
| 增加父组，用 `unparent` 移除 | `/perm group pilot parent default` |
| 设置前缀，也接受 `setprefix`。用 `suffix` 设置后缀 | `/perm group pilot prefix &b[飞行员]` |
| 调整权重，数值高的组优先 | `/perm group pilot weight 15` |
| 增加节点，用 `del` 删除 | `/perm group pilot add voidkit.command.fly` |
| 更换主组。`addgroup`、`delgroup` 只修改附加组 | `/perm user Alex group pilot` |
| 拒绝使用传送点，用 `/perm user Alex del -voidkit.command.warp` 撤销 | `/perm user Alex add -voidkit.command.warp` |
| 重读权限文件，检查回执和日志 | `/perm reload` |

`perm/settings.json` 控制判定，`perm/groups.json` 保存组，`perm/users.json` 按玩家唯一标识（UUID）保存个人权限和组归属。文件位置和并发修改处理见[配置参考](./config.md)。

## 为什么给了权限还是用不了

1. 默认 `opBypass` 开启，等级至少为 2 的 OP 直接通过。检查普通组时请用非 OP 账号。
2. 先查玩家个人节点和有效临时权限，再按权重从高到低检查主组、附加组和父组。第一个匹配的组决定结果，同一个列表内取最后一个匹配项。
3. 没有匹配时，已注册的公开节点放行，其余使用 `defaultValue`，默认拒绝。关闭权限功能后，内核仍允许公开节点，其他权限由 OP 兜底。
4. `/perm check` 检查当前玩家的单个节点。命令还可能要求玩家身份、启用功能、特定父命令权限或目标在线。

### 用通配符批量授权或明确拒绝

通配符 `*` 表示一次匹配多个名称。例如 `voidkit.command.*` 匹配 `voidkit.command.fly`，也匹配 `voidkit.command.mute`。只想开放飞行时，直接授予完整的飞行节点。节点最前面的减号表示拒绝。

| 开启通配时的效果 | 节点写法 |
|---|---|
| 只授予审计查看节点 | `voidkit.inspector` |
| 授予所有审计子节点，包括库存、回滚和清理，不包含父节点自身 | `voidkit.inspector.*` |
| 拒绝本节点及下级节点 | `-voidkit.inspector` |
| 匹配全部节点，包含敏感管理权限 | `*` |

在 `perm/settings.json` 中把 `wildcardEnabled` 设为 `false` 后仅作精确匹配。请避免为只读岗位授予 `*`。`voidkit.admin` 允许使用 `/vk`、`/perm` 管理操作和下表明确列出的管理工具。直接检查专用节点的命令仍需单独授权。

## 查询普通玩家能用的功能

| 用途 | 默认公开的权限节点 |
|---|---|
| 设置家、回家、列出和删除家（`/sethome`、`/home`、`/homes`、`/delhome`） | `voidkit.command.home` |
| 查看和使用传送点（`/warps`、`/warp`） | `voidkit.command.warp` |
| 返回出生点（`/spawn`） | `voidkit.command.spawn` |
| 返回最近记录的位置（`/back`） | `voidkit.command.back` |
| 发起、接受、拒绝或撤回玩家互传请求 | `voidkit.command.tpa` |
| 查询在线名单、登录记录、在线时长和服务器性能（`/who`、`/seen`、`/playtime`、`/tps`） | `voidkit.command.info` |
| 把手中物品戴到头上 | `voidkit.command.hat` |
| 打开自己的末影箱 | `voidkit.command.enderchest` |
| 打开工作台 | `voidkit.command.workbench` |
| 打开称号界面（`/vtitle`），佩戴时另查称号的 `permission` | `voidkit.command.title` |
| 自己打开菜单，物品绑定和菜单项可另设权限 | `voidkit.menu.use` |
| 在聊天中使用颜色，节点可在聊天配置中修改 | `voidkit.chat.color` |
| 在聊天中使用变量，节点可在聊天配置中修改 | `voidkit.chat.placeholder` |
| 查询本人余额和财富排行 | `voidkit.economy.balance` |
| 向其他玩家转账 | `voidkit.economy.pay` |
| 查询物品价格 | `voidkit.economy.value` |
| 出售物品 | `voidkit.economy.sell` |
| 打开商店 | `voidkit.economy.shop` |
| 领取回收物品（`/trash` 和 `/trash public`），个人箱仅本人可取 | `voidkit.clearlag.trash` |

`/tablinks` 只限玩家，无专用节点。家的数量可单独授予 `voidkit.homes.limit.10` 等节点，受 `maxHomes` 限制。

## 只开放指定的管理工具

以下入口接受所列节点或 `voidkit.admin`。给自己开放工具时，优先使用单项节点。

| 用途 | 权限节点 | 命令 |
|---|---|---|
| 管理传送点、设置出生点 | `voidkit.command.setwarp`、`voidkit.command.setspawn` | `/setwarp`、`/delwarp` 和 `/setspawn` |
| 传送玩家 | `voidkit.command.teleport` | `/tpo`、`/tphere`、`/tpall` |
| 飞行和无敌 | `voidkit.command.fly`、`voidkit.command.god` | `/fly`、`/god` |
| 治疗和补充饱食度 | `voidkit.command.heal`、`voidkit.command.feed` | `/heal`、`/feed` |
| 调速和隐身 | `voidkit.command.speed`、`voidkit.command.vanish` | `/speed`、`/vanish`、`/v` |
| 查看物品栏、查询玩家详情 | `voidkit.command.invsee`、`voidkit.command.whois` | `/invsee`、`/whois` |
| 广播、禁言和解禁 | `voidkit.command.broadcast`、`voidkit.command.mute` | `/broadcast`、`/mute`、`/unmute` |
| 管理菜单 | `voidkit.menu` | `/menu list`、`/menu reload`、`/menu open`。管理不要求 `voidkit.menu.use` |

给别人执行飞行、无敌、治疗、喂食、调速还要通过管理员检查。打开他人末影箱需要自身使用权限和管理员权限。

### 哪些功能要另外授权

| 用途 | 权限节点 |
|---|---|
| 切换白天、正午、夜晚、午夜 | `voidkit.command.day`、`voidkit.command.noon`、`voidkit.command.night`、`voidkit.command.midnight` |
| 切换黎明、黄昏 | `voidkit.command.dawn`、`voidkit.command.dusk` |
| 暂停、恢复昼夜更替 | `voidkit.command.freeze`、`voidkit.command.unfreeze` |
| 切换晴天、降雨、雷暴 | `voidkit.command.sun`、`voidkit.command.rain`、`voidkit.command.thunder` |
| 修改规则、难度和游戏模式。`/gr`、`/diff`、`/gm`。替他人改模式还需管理员权限 | `voidkit.command.gamerule`、`voidkit.command.difficulty`、`voidkit.command.gamemode` |
| 发布和管理公告 | `voidkit.announce` |
| 自定义称号的默认权限，还需 `voidkit.command.title` 和配置开关 | `voidkit.title.custom` |
| 指定玩家查余额、使用 `/eco` | `voidkit.economy.balance.others`、`voidkit.economy.admin` |
| 手动清扫与状态、清空公共箱 | `voidkit.clearlag`、`voidkit.clearlag.clear` |
| 查看性能和热点、接收性能告警 | `voidkit.perf`、`voidkit.perf.notify` |

## 给审计和反作弊人员分配权限

### 让审计人员只查记录和库存

下表适用于 Inspector 0.1.0-beta.3。进入审计命令需要 `voidkit.inspector`，库存、回滚和清理操作还会分别检查对应的子节点。

只让 Alex 查历史并查看已验证容器的当前库存，可按以下方式授权。请先检查 Alex 所在组是否已有通配、回滚或清理权限。

```text
/perm user Alex add voidkit.inspector
/perm user Alex add voidkit.inspector.contents
```

| 用途 | 权限节点 |
|---|---|
| 进入 `/inspect`，检查方块、查询历史、翻页、查看因果链和状态 | `voidkit.inspector` |
| 额外开放「当前库存」只读页，不允许取放物品 | `voidkit.inspector.contents` |
| 额外开放预览和回滚，执行回滚会改动世界 | `voidkit.inspector.rollback` |
| 额外开放历史清理，删除前先备份 | `voidkit.inspector.purge` |

让 Alex 运行 `/perm check voidkit.inspector.rollback` 和 `/perm check voidkit.inspector.purge`，只读岗位两项都应拒绝。再用 `/inspect on` 检查附近已验证的容器。看不到库存页时检查距离、授权和容器支持情况，不能据此判断容器为空。详见[审计指南](../audit/)。

### 分开授予反作弊管理权限

下表适用于 Guard 0.1.0-beta.2。

| 用途 | 权限节点 |
|---|---|
| 管理反作弊。`/guard` 管理入口、状态、模式、重载、白名单、封禁清单导出及 `/gscan`、`/greport` | `voidkit.guard` |
| 管理封禁。`/gban`、`/guardban`、`/gunban`、`/gbanlist`、`/gcheck` | `voidkit.guard.ban` |
| 请求截图、查看报告。`/gscreen`、`/greports` | `voidkit.guard.screen` |
| 导出和轮换密钥（`/guard key`），另需 `voidkit.guard` | `voidkit.guard.key` |
| 导入封禁清单（`/guard fence import`），另需 `voidkit.guard` | `voidkit.guard.fence` |

截图、扫描和密钥管理涉及敏感信息，请按岗位授权。操作说明见[反作弊指南](../anticheat/)。
