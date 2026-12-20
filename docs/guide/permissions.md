# 权限节点参考

授权时先看命令检查哪些节点。下表按未触发 OP 放行的玩家说明。

| 类型 | 判定 | 默认 | 典型 |
|---|---|---|---|
| **玩家命令** | 直接查节点；节点若被登记为「公开」则**默认放行** | 开放 | `/warp` `/spawn` `/home` `/tpa` |
| **部分管理命令** | `voidkit.admin` 或命令自己的节点，任一命中即放行 | 关闭 | `/setwarp` `/setspawn` `/tphere` |
| **专用权限** | 直接检查指定节点，仍要满足父命令要求 | 关闭 | `/eco` `/announce` `/vperf` |

**权限升级提醒**　0.1.0-beta.6 修复了普通授权可能连带开放子节点的问题。使用内置权限的服务器请更新 `voidkit_essentials` 和同版主套件。升级后用非 OP 账号核对 `/perm check voidkit.inspector.rollback` 和 `/perm check voidkit.inspector.purge`。只负责查询的账号应显示无权限。检查组继承、临时权限和显式通配，避免给查询人员授权 `*` 或整个模块。

从 0.1.0-beta.6 开始，内置权限系统对 `voidkit` 和 `voidkit.` 开头的普通授权只匹配完整节点。旧配置依赖父节点授权时，请逐项补齐实际需要的子节点。开启通配时，`*` 匹配全部权限，`voidkit.home.*` 匹配该前缀的子节点，不包含父节点本身。为防止升级意外放行，旧否定前缀仍拦截其子节点。其他命名空间保留原有前缀规则。关闭通配时只匹配完整节点。

## 公开节点：默认开、可关闭

「公开节点」是为「装上就能用」准备的：像 `/warp` `/spawn` 这种玩家日常命令，
如果默认值也是拒绝，服主装完套件还得先把权限配一遍，普通玩家才能回城 —— 这不合理。

所以这些节点被登记为**公开**：

- **零配置下对所有玩家生效**（不装/关掉权限模块也一样，见下）；
- 服主想关掉某个组，在该组加一条**否定节点**即可：

```jsonc
// 例：禁止 vip 组使用 /warp
{ "groups": { "vip": { "permissions": ["-voidkit.command.warp"] } } }
```

> ⚠️ 否定（`-节点`）**优先于**公开默认值 —— 判定顺序是
> 「OP 放行（如启用）→ 玩家节点 → 各组按权重 → **公开节点** → 默认值」。同一玩家或同一组内有多条匹配时，最后一条生效。
> 所以公开节点只是「没配置时的默认值」，不是「绕过权限」。

### 没装权限模块时怎么算？

没装/关掉权限模块（在 `voidkit_essentials` 里）时，内核用「只认原版 OP」的兜底实现，
但**公开节点依然放行**。也就是说：

| 场景 | `/warp`（公开） | `/setwarp`（管理） |
|---|---|---|
| 没装权限模块，普通玩家 | ✅ 可用 | ❌ 拒绝 |
| 没装权限模块，OP | ✅ | ✅ |
| 装了权限模块，默认组 | ✅（可用 `-节点` 关） | ❌ 除非给节点 |
| 装了权限模块，带 `voidkit.admin` | ✅ | ✅ |

## 公开节点一览

`/tablinks` 仅限游戏内玩家使用，无独立权限节点。

| 节点 | 命令 | 模块 |
|---|---|---|
| `voidkit.command.home` | `/sethome` `/home` `/delhome` `/homes` | essentials |
| `voidkit.command.warp` | `/warp` `/warps` | essentials |
| `voidkit.command.spawn` | `/spawn` | essentials |
| `voidkit.command.back` | `/back` | essentials |
| `voidkit.command.tpa` | `/tpa` `/tpahere` `/tpaccept` `/tpdeny` `/tpacancel` | essentials |
| `voidkit.command.info` | `/who` `/seen` `/playtime` `/tps` | essentials |
| `voidkit.command.hat` | `/hat` | essentials |
| `voidkit.command.enderchest` | `/enderchest`（打开自己的） | essentials |
| `voidkit.command.workbench` | `/workbench` | essentials |
| `voidkit.command.title` | `/vtitle` `/vtitle list` `/vtitle set` `/vtitle clear` | title |
| `voidkit.menu.use` | `/menu [名字]`、右键绑定物品（可另配节点） | display |
| `voidkit.economy.balance` | `/balance` `/bal` `/baltop` | economy |
| `voidkit.economy.pay` | `/pay` | economy |
| `voidkit.economy.value` | `/worth` `/value <ID>` | economy |
| `voidkit.economy.sell` | `/sell` | economy |
| `voidkit.economy.shop` | `/shop` | economy |
| `voidkit.clearlag.trash` | `/trash` 和 `/trash public`，个人箱仅本人可取 | utility |
| `voidkit.chat.color` | 在聊天里使用 `&` 颜色码 | display |
| `voidkit.chat.placeholder` | 在聊天里使用 `%变量%` | display |

## 管理节点一览

默认不公开。`voidkit.admin` 不会自动授予全部专用权限。启用权限模块且 `opBypass` 开启时，等级 ≥ 2 的 OP 可直接通过节点检查。

### 总节点

| 节点 | 说明 |
|---|---|
| `voidkit.admin` | `/vk`、`/perm` 管理操作及明确接受该节点的管理工具 |

### essentials

| 节点 | 命令 |
|---|---|
| `voidkit.command.setwarp` | `/setwarp` `/delwarp` |
| `voidkit.command.setspawn` | `/setspawn` |
| `voidkit.command.teleport` | `/tphere` `/tpo` `/tpall` |
| `voidkit.command.fly` | `/fly`（对自己；对他人另需 `voidkit.admin`） |
| `voidkit.command.god` | `/god` |
| `voidkit.command.heal` | `/heal` |
| `voidkit.command.feed` | `/feed` |
| `voidkit.command.speed` | `/speed` |
| `voidkit.command.vanish` | `/vanish` `/v` |
| `voidkit.command.enderchest` | `/enderchest <玩家>`（看别人还需 `voidkit.admin`） |
| `voidkit.command.invsee` | `/invsee <玩家>` |
| `voidkit.command.broadcast` | `/broadcast` |
| `voidkit.command.mute` | `/mute` `/unmute` |
| `voidkit.command.whois` | `/whois <玩家>`（**会打印 IP 记录**） |
| `voidkit.command.<简写名>` | `/day` `/night` `/sun` `/rain` … |
| `voidkit.command.gamerule` | `/gr` |
| `voidkit.command.difficulty` | `/diff` |
| `voidkit.command.gamemode` | `/gm` |
| `voidkit.homes.limit.<N>` | 家的数量上限，如 `voidkit.homes.limit.10` |

### 其它模块

| 节点 | 命令 / 用途 | 模块 |
|---|---|---|
| `voidkit.announce` | `/announce` | display |
| `voidkit.menu` | `/menu list` `/menu reload` `/menu open <玩家> <菜单>`。也可用 `voidkit.admin` 管理，无需另授 `voidkit.menu.use` | display |
| `voidkit.title.custom` | `/vtitle custom <文本>` 默认专用节点，还需 `voidkit.command.title` 并启用自定义称号 | title |
| `voidkit.title.vip` / `.builder` / `.admin` | 示例：称号的**拥有条件** | title |
| `voidkit.economy.balance.others` | `/balance <玩家>`（查**他人**余额） | economy |
| `voidkit.economy.admin` | `/eco give\|take\|set` | economy |
| `voidkit.clearlag` | `/clearlag` `/clearlag status` `/clearlag test` | utility |
| `voidkit.clearlag.clear` | 清空公共箱，不适用于个人箱 | utility |
| `voidkit.perf` | `/vperf` `/vperf chunks` | utility |
| `voidkit.perf.notify` | 接收 TPS/MSPT 超阈值提醒 | utility |

### 独立模块

使用 `/inspect` 下的回滚和清理命令还需 `voidkit.inspector`。使用 `/guard key` 和 `/guard fence import` 还需 `voidkit.guard`。

反作弊与审计的命令**全部是管理命令**（没有面向玩家的命令），且**刻意不并入
`voidkit.admin`** —— 这类权限敏感，应该单独授予，而不是「给了管理总权限就顺带拿到
封禁 / 密钥轮换 / 回滚世界」。

| 节点 | 覆盖 | 模块 |
|---|---|---|
| `voidkit.guard` | `/guard status\|mode\|reload\|whitelist`、`/guard fence export`、`/gscan` `/greport` | [反作弊](../anticheat/) |
| `voidkit.guard.ban` | `/gban` `/gunban` `/gbanlist` `/gcheck` | 反作弊 |
| `voidkit.guard.screen` | `/gscreen <玩家> [原因]` `/greports <玩家> [页码]` | 反作弊 |
| `voidkit.guard.key` | `/guard key rotate\|export`。仅 `rotate` 轮换密钥，可能导致旧客户端无法通过验证。`export` 导出公钥 | 反作弊 |
| `voidkit.guard.fence` | `/guard fence import` | 反作弊 |
| `voidkit.inspector` | `/inspect` `/inspect here\|lookup\|page\|chain\|status`（**只读**） | [审计](../audit/) |
| `voidkit.inspector.rollback` | `/inspect preview` 预览，`/inspect rollback` 执行时修改世界 | 审计 |
| `voidkit.inspector.purge` | `/inspect purge <天>`（会**删历史**） | 审计 |

## 常见配置

**只让 VIP 用 `/fly`：**

```jsonc
{ "groups": { "vip": { "permissions": ["voidkit.command.fly"] } } }
```

**禁止默认组使用传送点：**

```jsonc
{ "groups": { "default": { "permissions": ["-voidkit.command.warp"] } } }
```

**全权限组示例**（`*` 会匹配敏感节点，请谨慎授予）

```jsonc
{ "groups": { "admin": { "permissions": ["*"] } } }
```

更多权限语法（通配、权重、临时权限）见 [权限模块](../modules/perm.md)。
