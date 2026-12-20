# 配置文件

主套件 0.1.0-beta.6 的文件位于服务端根目录下的 `voidkit/`。下文路径都从这里算起。先找负责该功能的模块，再修改对应文件。示例只列需要改的字段，按键合并到原文件，保留其他配置和现有数据。

| 服务端模块 | 配置与数据 | 检查入口 |
|---|---|---|
| `voidkit_core` | `core/config.json`、`core/data/` | `/vk status` |
| `voidkit_essentials` | `essentials/`、`perm/`、`economy/` | `/homes`、`/perm`、`/balance` |
| `voidkit_display` | `display/`、`title/` | `/tablinks`、`/menu list`、`/vtitle` |
| `voidkit_utility` | `utility/clearlag.json`、`utility/perf.json` | `/clearlag status`、`/vperf` |
| `voidkit_web` | `web/config.json` | `/vk api` |

Core 是基础依赖。按需安装其他模块，并匹配游戏版本和加载器。本文适用于 NeoForge 1.21.1、Forge 1.20.1 和 Forge 1.21.1，Fabric 暂停维护。独立组件另见 [Inspector 0.1.0-beta.3](../audit/) 和 [Guard 0.1.0-beta.2](../anticheat/)。

## 修改配置并确认生效

1. 备份原文件，使用 UTF-8 编辑。键名和字符串用英文双引号，布尔值和数值不加引号。
2. 只改一类设置，执行 `/vk reload`。权限、菜单、公告也可分别用 `/perm reload`、`/menu reload`、`/announce reload`。
3. 查看回执与日志，再用上表入口确认。功能已启用但效果不对时，核对模块自己的 `enabled`、具体权限和文件解析错误。

`/vk save` 保存的是内核玩家档案和全局数据。备份还要包含相应模块的数据文件。请勿把 `core/data/` 下的档案、上下线日志或 `economy/accounts.json` 当作热加载配置。

## core/config.json

用 `/vk features` 查实际注册的功能 ID。`/vk features scoreboard off` 会保存开关并重载，恢复用 `/vk features scoreboard on`。也可以编辑 `features` 后重载。内核 `core` 不可关闭。

```json
{
  "language": "zh_cn",
  "features": {
    "scoreboard": true,
    "chat-format": true
  },
  "recordIps": false,
  "autoSaveSeconds": 300
}
```

| 字段 | 新配置默认值与作用 |
|---|---|
| `language` | 默认 `zh_cn`，也可用 `en_us` |
| `features` | 按功能 ID 覆盖默认状态。用 `true` 开启，`false` 关闭 |
| `recordIps` | 默认 `true`。示例关闭 IP 记录，不会删除已有历史 |
| `maxJoinLogEntries` | 上下线日志条数上限，默认 20000 |
| `autoSaveSeconds` | 自动保存间隔，默认 300 秒 |

常用功能 ID 包括 `player-tracking`、`homes`、`warps`、`spawn`、`back`、`tpa`、`teleport`、`admin-tools`、`info`、`command-alias`、`permissions`、`economy`、`motd`、`tab`、`scoreboard`、`chat-format`、`announce`、`menu`、`titles`、`clearlag`、`perf` 和 `remote-api`。

### worldNames 给世界起中文名

```json
{
  "worldNames": {
    "minecraft:overworld": "&a主世界",
    "minecraft:the_nether": "&c下界",
    "minecraft:the_end": "&5末地"
  }
}
```

`%world%` 先查完整维度 ID，再查路径简写，未命中显示路径。把 `%world%` 放进 TAB，切换维度后检查。模组维度优先使用完整 ID，避免同名路径混淆。

## essentials/config.json

| 字段 | 默认 | 调整效果 |
|---|---|---|
| `defaultHomeLimit` | 3 | 普通玩家可设置的家数 |
| `maxHomes` | 32 | 权限配额上限，例如给组授予 `voidkit.homes.limit.10` |
| `tpaEnabled` | true | 允许玩家发起互传请求 |
| `tpaTimeoutSeconds` | 60 | 请求等待秒数 |
| `backEnabled` | true | 开启返回点功能 |
| `teleportCooldownSeconds` | 0 | 传送冷却秒数，0 表示关闭 |

要让其他模组使用部分简写，在 `essentials/commands.json` 填写不带斜杠的名称。

```json
{ "disabled": ["day", "sun"] }
```

可用名称为 `day night noon midnight dawn dusk freeze unfreeze sun rain thunder gr diff gm`。同名冲突时核对实际命令归属。

## perm 权限与分组

| 文件 | 关键字段 |
|---|---|
| `perm/settings.json` | `defaultGroup` 默认 `default`，`opBypass` 默认开启，`defaultValue` 默认拒绝，`wildcardEnabled` 默认开启 |
| `perm/groups.json` | `groups` 下按组名配置 `prefix`、`suffix`、`weight`、`parents`、`permissions` |
| `perm/users.json` | `users` 下按 UUID 保存主组 `group`、附加组 `groups`、个人 `permissions` 和 `tempPermissions` |

`prefixFromHighestWeight` 默认开启，前后缀取最高权重组，关闭后取主组。`/perm group vip prefix &6[VIP]` 可改已有组前缀。节点判定独立于前缀来源，见[权限示例](./permissions.md)。

在线维护优先用 `/perm`。保存和重读用户数据时，系统按玩家、字段合并磁盘与内存变化。若同一字段冲突或写回失败，查看日志和 `perm/users-pending-*.json.bak`，对照磁盘文件处理冲突，再执行 `/perm reload` 核对。

## display 展示与交互

| 文件 | 配置方法 | 验证 |
|---|---|---|
| `display/motd.json` | `variants[].lines` 配置列表文案。`rotation` 可用 `fixed`、`order`、`random`，随机轮换看 `weight`。`writeServerProperties` 默认关闭 | 刷新服务器列表 |
| `display/tab.json` | `header` 和 `footer` 为字符串数组，`updateSeconds` 默认 5，`useGroupPrefix` 控制组前缀 | 按 TAB 查看，`/tablinks` 使用链接 |
| `display/scoreboard.json` | `boards` 每项配置 `id`、`title`、`lines`、`permission`、`priority`，默认每 2 秒更新 | 用不同权限的玩家检查侧边栏 |
| `display/chat.json` | `format` 控制名字和正文，`nameHoverEnabled`、`nameHover`、`nameClick` 控制名字交互，`blockMuted` 控制禁言拦截 | 发言后悬停或点击名字 |
| `display/menu.json` | `menus` 按名字定义菜单，`items` 按槽位编号配置图标和动作，`openers` 配置手持物品入口 | `/menu reload` 后用 `/menu main` |

聊天颜色和变量的权限配置、交互文本与菜单范例见[文本语法](./text.md)。

### 每十分钟轮播一条提示

将以下字段合入 `display/announce.json`。顶层 `channel` 用于手动公告，`auto.channel` 用于轮播。

```json
{
  "enabled": true,
  "channel": "chat",
  "auto": {
    "enabled": true,
    "intervalSeconds": 600,
    "random": false,
    "channel": "chat",
    "messages": ["&a输入 /menu 打开菜单", "&e输入 /homes 查看家的列表"]
  }
}
```

执行 `/announce reload` 和 `/announce list`，确认轮播开启、间隔 600 秒、顺序播放、共两条。临时停止用 `/announce auto off`。

### title/titles.json

```json
{
  "titles": {
    "vip": {
      "display": "&6[VIP]",
      "permission": "voidkit.title.vip",
      "description": "会员称号",
      "weight": 10,
      "icon": "minecraft:gold_ingot"
    }
  }
}
```

`permission` 留空表示不限制佩戴资格。重载后用 `/perm user Alex add voidkit.title.vip` 授权，请 Alex 执行 `/vtitle set vip`。聊天模板中加入 `%title%` 才能看到称号。`custom` 中的 `enabled`、`permission`、`maxLength`、`allowColors` 控制自定义称号。

## economy/config.json

| 字段 | 默认值 | 含义 |
|---|---|---|
| `currencyName`、`format` | `金币`、`{amount} {currency}` | 货币名称和金额格式 |
| `startingBalance`、`maxBalance` | 0、1000000000 | 新账户余额和余额上限 |
| `payEnabled`、`payMin` | true、0.01 | 允许转账和单次下限 |
| `payCooldownSeconds` | 0 | 成功转账后按付款人计时，重连仍有效，停服清除 |
| `taxPercent` | 0 | 付款人额外承担的手续费百分比 |
| `sellAllSkipHotbar` | true | 批量出售跳过快捷栏，单卖主手不受此项保护 |

余额变动请用 `/eco`，重载不会导入手改账户。手续费设为 2 时，转账 100，付款人扣 102，收款人增加 100。

### economy/values.json

```json
{
  "values": {
    "minecraft:oak_log": 4,
    "#minecraft:logs": 2,
    "minecraft:oak_*": 1
  },
  "fallback": "none"
}
```

实物估价依次查精确 ID、物品标签、最长 ID 前缀、回退规则。`none` 表示未命中时无价，`rarity` 按稀有度估价。重载后手持普通橡木原木执行 `/worth 2`，示例总价应为 8。`/value "minecraft:oak_log"` 用于查表。

商店按有效的正价具体物品 ID 供货。只回收通过安全检查的普通可堆叠材料。装备、容器、带自定义名称或额外数据的物品即使有价也可能禁售。

## utility 清扫与性能

### utility/clearlag.json

| 字段 | 默认与用途 |
|---|---|
| `intervalSeconds`、`warnSeconds`、`announceChannel` | 每 300 秒清扫，提前 30 秒在聊天栏提醒 |
| `removeItems`、`removeXpOrbs`、`removeArrows`、`removeProjectiles` | 前三项默认开启，其他投掷物默认关闭 |
| `protectedItems`、`keepNamedItems` | 按物品 ID 保护，默认跳过自定义名称物品 |
| `trashEnabled`、`trashLinkInChat` | 默认开启回收箱和聊天入口 |
| `maxTypes`、`trashItems`、`junkKeepLimit` | 每箱默认 45 种，公共箱低价值物品每类默认保留 512 件 |
| `maxPerSweep` | 每轮最多处理 20000 个实体 |

清扫优先检查 `Owner`，再看 `Thrower`。有归属进个人箱，无归属进公共箱。关闭回收或个人箱无法收纳时，有归属物品留在地面。正常停服把剩余物品写入世界目录的 `voidkit-trash.dat`，下轮清扫会清空两类箱子。用 `/clearlag test` 测播报，避免误触发清扫。

### utility/perf.json

`sampleSeconds` 默认 60。`warnTps` 默认 15，`warnMspt` 默认 45，`warnCooldownSeconds` 默认 300。`warnChannel` 默认 `off`，可选 `chat`、`actionbar` 或 `both`。`warnToAdminsOnly` 默认开启，接收节点为 `voidkit.perf.notify`。

`chunkTopEnabled` 默认开启，`chunkTopSize` 默认 10，`entityWarnPerChunk` 默认 300。先看 `/vperf chunks`。`interveneEnabled` 默认关闭，开启后达到 `interveneThreshold`（默认 800）可直接删除符合条件的无主掉落物，不进入回收箱。`interveneCooldownSeconds` 默认 600，仅清理过期冷却记录。`interveneMaxPerRun` 默认 5000。

## web/config.json

默认 `bind` 为 `127.0.0.1`，`port` 为 8765，`rateLimitPerSecond` 为 30。修改监听地址或端口后重启，令牌和限流可重载。`token` 首次生成后请妥善保存。用 `/vk api` 核对监听状态，避免公开管理端口、令牌或包含令牌的配置。
