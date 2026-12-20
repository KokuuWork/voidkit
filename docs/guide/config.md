<div id="配置文件" class="vk-bookmark"></div>

# 修改服务器设置

想换服名、改传送时间，或给物品定价？从下表找到要改的地方。路径从放着 `server.properties` 的服务端文件夹开始，先打开里面的 `voidkit` 文件夹。

| 我想做什么 | 去哪里改 |
|---|---|
| 把消息前的 `[Voidkit]` 换成服名 | [自定义消息前缀](#换掉消息前面的名字) |
| 换服名、改屏幕右侧的文字 | [自定义记分板](./scoreboard.md) |
| 改按键展开的在线名单 | [自定义玩家列表](./tab.md) |
| 调整家的数量和传送冷却 | [家与传送](#设置家的数量和传送冷却) |
| 给玩家分组或开放命令 | [权限与分组](#给玩家分组和授权) |
| 改聊天格式、菜单、公告和称号 | [外观和菜单](#修改聊天与菜单) |
| 改初始金币、转账手续费、物品价格 | [金币与交易](#设置金币和转账手续费) |
| 找回掉落物、排查卡顿 | [清扫与性能](#安排清扫和找回物品) |
| 查询箱子、设置进服检查 | [容器审计](../audit/) · [反作弊](../anticheat/) |

第一次开服可以直接用[中文预设](./starter.md)。已有服务器升级请先看[如何保留原来的配置和存档](./install.md#升级已有服务器)。

<div id="修改配置并确认生效" class="vk-bookmark"></div>

## 第一次改配置

1. **先复制一份原文件。** 例如要改传送冷却，打开 `voidkit/essentials/`，把 `config.json` 复制到备份目录。
2. **只改需要的值。** 用文本编辑器搜索 `teleportCooldownSeconds`，把后面的数字 `0` 改成 `10`。保留英文引号、逗号和括号，用 UTF-8 保存。`true` 表示开启，`false` 表示关闭，数字和开关都不用加引号。
3. **让服务器重新读取。** 管理员在游戏里输入 `/vk reload`。在控制台输入时去掉开头的斜杠。若提示读取失败，按报错中的路径检查文件，或恢复备份后重新执行。
4. **进游戏验证。** 先用 `/sethome base` 设一个家。回家成功后，10 秒内再次执行 `/home base` 应提示等待。恢复原值 `0` 并重载即可取消冷却。

下文的代码块只展示相关设置。**不要用一段示例覆盖整份已有配置**。玩家档案和余额属于运行数据，请用游戏内的命令管理。`/vk save` 只负责核心数据，不能替代完整备份。

<div id="core-config-json" class="vk-bookmark"></div>

## 开关功能和自动保存

打开 `voidkit/core/config.json`。想临时隐藏记分板，也可以在游戏里执行 `/vk features scoreboard off`，重新开启用 `/vk features scoreboard on`。这两个命令会保存设置。`/vk features` 可以查看当前开启了哪些功能。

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

| 新配置默认值与作用 | 字段 |
| --- | --- |
| 默认 `zh_cn`，也可用 `en_us` | `language` |
| 按功能 ID 覆盖默认状态。用 `true` 开启，`false` 关闭 | `features` |
| 默认 `true`。示例关闭 IP 记录，不会删除已有历史 | `recordIps` |
| 上下线日志条数上限，默认 20000 | `maxJoinLogEntries` |
| 自动保存间隔，默认 300 秒 | `autoSaveSeconds` |

需要查每个功能对应的英文名称时，打开[模块对照表](../modules/)。

### 换掉消息前面的名字

从主套件 `0.1.0-beta.8` 开始，你可以给原来带 `[Voidkit]` 的系统提示换上服名。旧服升级后默认保持原样。还在用 beta.7 或更早版本的服主请先[备份并升级](./install.md#升级已有服务器)。

下图是同一条余额提示，从上到下依次使用默认前缀、自定义服名和隐藏前缀。

![三种消息前缀的游戏效果](./message-prefix.png)

在 `voidkit/core/config.json` 里搜索 `messagePrefix`。旧服升级后如果没找到它，在文件最外层的左花括号 `{` 后另起一行，只添加下面示例中的 `messagePrefix` 这一行，保留行末的英文逗号。不要覆盖原来的语言和功能开关。

```json
{
  "language": "zh_cn",
  "messagePrefix": "&6[&e星屿工坊&6] ",
  "features": {}
}
```

把「星屿工坊」换成自己的服名。`&6` 是金色，`&e` 是黄色。引号内最后一个空格用来隔开服名和正文。保存后执行 `/vk reload`，再用 `/balance` 看效果。前缀的颜色不会改变余额文字的颜色。

| 想要的效果 | `messagePrefix` 的值 |
| --- | --- |
| 恢复默认 | `"&3[&bVoidkit&3] "` |
| 显示中文服名 | `"&6[&e星屿工坊&6] "` |
| 只显示正文 | `""` |

这个设置适用于原先带 `[Voidkit]` 的系统提示，包括 Inspector 和 Guard 通过核心发出的提示。填写单行文字，最多 128 个字符。玩家聊天前缀在权限组中单独设置。

<div id="worldnames-给世界起中文名" class="vk-bookmark"></div>

### 给世界起中文名

仍在 `voidkit/core/config.json` 里，搜索 `worldNames`。左边保留游戏识别世界用的名字，右边写给玩家看的名字。

```json
{
  "worldNames": {
    "minecraft:overworld": "&a主世界",
    "minecraft:the_nether": "&c下界",
    "minecraft:the_end": "&5末地"
  }
}
```

保存并重载。记分板中写了 `%world%` 的那一行会随玩家所在世界变化，去一次下界就能核对。添加模组世界时优先填完整维度名称，避免重名。

<div id="essentials-config-json" class="vk-bookmark"></div>

## 设置家的数量和传送冷却

打开 `voidkit/essentials/config.json`。例如要把普通玩家可设置的家从 3 个改到 5 个，搜索 `defaultHomeLimit`，把后面的 `3` 改成 `5`，保存后执行 `/vk reload`。

| 调整效果 | 默认 | 字段 |
| --- | --- | --- |
| 普通玩家可设置的家数 | 3 | `defaultHomeLimit` |
| 权限配额上限，例如给组授予 `voidkit.homes.limit.10` | 32 | `maxHomes` |
| 允许玩家发起互传请求 | true | `tpaEnabled` |
| 请求等待秒数 | 60 | `tpaTimeoutSeconds` |
| 开启返回点功能 | true | `backEnabled` |
| 传送冷却秒数，0 表示关闭 | 0 | `teleportCooldownSeconds` |

### 解决同名命令冲突

在 `voidkit/essentials/commands.json` 里填想让给其他模组的简写。下面的示例停用 Voidkit 的白天和晴天简写，名称前不用写斜杠。

```json
{ "disabled": ["day", "sun"] }
```

可用名称为 `day night noon midnight dawn dusk freeze unfreeze sun rain thunder gr diff gm`。同名冲突时核对实际命令归属。

<div id="perm-权限与分组" class="vk-bookmark"></div>

## 给玩家分组和授权

想让一名玩家能设置 10 个家，管理员输入 `/perm user Alex add voidkit.homes.limit.10`，把 `Alex` 换成玩家名。想授权给整组人，参照[给一组玩家开放飞行](./permissions.md)。文件都在 `voidkit/perm/` 下。

| 关键字段 | 文件 |
| --- | --- |
| `defaultGroup` 默认 `default`，`opBypass` 默认开启，`defaultValue` 默认拒绝，`wildcardEnabled` 默认开启 | `voidkit/perm/settings.json` |
| `groups` 下按组名配置 `prefix`、`suffix`、`weight`、`parents`、`permissions` | `voidkit/perm/groups.json` |
| `users` 下按 UUID 保存主组 `group`、附加组 `groups`、个人 `permissions` 和 `tempPermissions` | `voidkit/perm/users.json` |

`prefixFromHighestWeight` 默认开启，前后缀取最高权重组，关闭后取主组。`/perm group vip prefix &6[VIP]` 可改已有组前缀。节点判定独立于前缀来源，见[权限示例](./permissions.md)。

在线维护优先用 `/perm`。保存和重读用户数据时，系统按玩家、字段合并磁盘与内存变化。若同一字段冲突或写回失败，查看日志和 `voidkit/perm/users-pending-*.json.bak`，对照磁盘文件处理冲突，再执行 `/perm reload` 核对。

<div id="display-展示与交互" class="vk-bookmark"></div>

## 修改聊天与菜单

从 `voidkit/display/` 找到下表中的文件，按玩家看到的位置选择。改服名先看[屏幕右侧记分板](./scoreboard.md)和[玩家列表](./tab.md)，两处可以写不同的内容。

| 配置方法 | 文件 | 验证 |
| --- | --- | --- |
| `variants[].lines` 配置列表文案。`rotation` 可用 `fixed`、`order`、`random`，随机轮换看 `weight`。`writeServerProperties` 默认关闭 | `voidkit/display/motd.json` | 刷新服务器列表 |
| `header` 和 `footer` 为字符串数组，`updateSeconds` 默认 5，`useGroupPrefix` 控制组前缀 | `voidkit/display/tab.json` | 按 TAB 查看，`/tablinks` 使用链接 |
| `boards` 每项配置 `id`、`title`、`lines`、`permission`、`priority`，默认每 2 秒更新 | `voidkit/display/scoreboard.json` | 用不同权限的玩家检查侧边栏 |
| `format` 控制名字和正文，`nameHoverEnabled`、`nameHover`、`nameClick` 控制名字交互，`blockMuted` 控制禁言拦截 | `voidkit/display/chat.json` | 发言后悬停或点击名字 |
| `menus` 按名字定义菜单，`items` 按槽位编号配置图标和动作，`openers` 配置手持物品入口 | `voidkit/display/menu.json` | `/menu reload` 后用 `/menu main` |

聊天颜色和变量的权限配置、交互文本与菜单范例见[文本语法](./text.md)。

### 每十分钟轮播一条提示

将以下字段合入 `voidkit/display/announce.json`。顶层 `channel` 用于手动公告，`auto.channel` 用于轮播。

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

<div id="title-titles-json" class="vk-bookmark"></div>

### 给玩家发称号

打开 `voidkit/title/titles.json`，在 `titles` 里增加一项。已有其他称号时，保留那些条目，注意用英文逗号隔开。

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

<div id="economy-config-json" class="vk-bookmark"></div>

## 设置金币和转账手续费

打开 `voidkit/economy/config.json`。如果想让新人第一次开户就有 100 金币，把 `startingBalance` 改成 `100`。已有账户的余额不会跟着改变。

| 含义 | 默认值 | 字段 |
| --- | --- | --- |
| 货币名称和金额格式 | `金币`、`{amount} {currency}` | `currencyName`、`format` |
| 新账户余额和余额上限 | 0、1000000000 | `startingBalance`、`maxBalance` |
| 允许转账和单次下限 | true、0.01 | `payEnabled`、`payMin` |
| 成功转账后按付款人计时，重连仍有效，停服清除 | 0 | `payCooldownSeconds` |
| 付款人额外承担的手续费百分比 | 0 | `taxPercent` |
| 批量出售跳过快捷栏，单卖主手不受此项保护 | true | `sellAllSkipHotbar` |

余额变动请用 `/eco`，重载不会导入手改账户。手续费设为 2 时，转账 100，付款人扣 102，收款人增加 100。

<div id="economy-values-json" class="vk-bookmark"></div>

### 给物品定价

打开 `voidkit/economy/values.json`。下面的例子给橡木原木单独定价 4 金币，其他原木按标签定价 2 金币。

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

<div id="utility-清扫与性能" class="vk-bookmark"></div>
<div id="utility-clearlag-json" class="vk-bookmark"></div>

## 安排清扫和找回物品

打开 `voidkit/utility/clearlag.json`。先用 `/clearlag test` 测试通知。**单独执行 `/clearlag` 会立即清扫。** 提醒玩家用 `/trash` 查看回收箱，并在下次清扫前领走物品。

| 默认与用途 | 字段 |
| --- | --- |
| 每 300 秒清扫，提前 30 秒在聊天栏提醒 | `intervalSeconds`、`warnSeconds`、`announceChannel` |
| 前三项默认开启，其他投掷物默认关闭 | `removeItems`、`removeXpOrbs`、`removeArrows`、`removeProjectiles` |
| 按物品 ID 保护，默认跳过自定义名称物品 | `protectedItems`、`keepNamedItems` |
| 默认开启回收箱和聊天入口 | `trashEnabled`、`trashLinkInChat` |
| 每箱默认 45 种，公共箱低价值物品每类默认保留 512 件 | `maxTypes`、`trashItems`、`junkKeepLimit` |
| 每轮最多处理 20000 个实体 | `maxPerSweep` |

清扫优先检查 `Owner`，再看 `Thrower`。有归属进个人箱，无归属进公共箱。关闭回收或个人箱无法收纳时，有归属物品留在地面。正常停服把剩余物品写入世界目录的 `voidkit-trash.dat`，下轮清扫会清空两类箱子。用 `/clearlag test` 测播报，避免误触发清扫。

<div id="utility-perf-json" class="vk-bookmark"></div>

### 查找卡顿原因

先执行 `/vperf` 查看服务器运行情况，再用 `/vperf chunks` 找出实体集中的区块。需要调整提醒时，打开 `voidkit/utility/perf.json`。

**建议先保留自动干预关闭。** 启用后可能直接删除掉落物，无法从回收箱取回。

`sampleSeconds` 默认 60。`warnTps` 默认 15，`warnMspt` 默认 45，`warnCooldownSeconds` 默认 300。`warnChannel` 默认 `off`，可选 `chat`、`actionbar` 或 `both`。`warnToAdminsOnly` 默认开启，接收节点为 `voidkit.perf.notify`。

`chunkTopEnabled` 默认开启，`chunkTopSize` 默认 10，`entityWarnPerChunk` 默认 300。先看 `/vperf chunks`。`interveneEnabled` 默认关闭，开启后达到 `interveneThreshold`（默认 800）可直接删除符合条件的无主掉落物，不进入回收箱。`interveneCooldownSeconds` 默认 600，仅清理过期冷却记录。`interveneMaxPerRun` 默认 5000。

<div id="web-config-json" class="vk-bookmark"></div>

## 连接管理面板

只在游戏里管理服务器可以跳过本节。需要接入时，打开 `voidkit/web/config.json`，按[本机连接教程](../modules/web.md)操作。

默认 `bind` 为 `127.0.0.1`，`port` 为 8765，`rateLimitPerSecond` 为 30。修改监听地址或端口后重启，令牌和限流可重载。`token` 首次生成后请妥善保存。用 `/vk api` 核对监听状态，避免公开管理端口、令牌或包含令牌的配置。
