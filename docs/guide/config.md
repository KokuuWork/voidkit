# 配置文件

首次启动后，`voidkit/` 会出现在**服务端根目录**下：

```
voidkit/
├── core/
│   ├── config.json          内核：语言 / 模块开关 / 世界名 / 追踪 / 落盘间隔
│   └── data/                玩家档案、上下线日志
├── display/
│   ├── motd.json            MOTD（可配多套轮换）
│   ├── tab.json             TAB 顶栏 / 底栏
│   ├── scoreboard.json      记分牌（可按权限切换多套）
│   ├── chat.json            聊天栏格式、悬停浮层、点击动作
│   ├── announce.json        公告框线 / 通道 / 轮播
│   └── menu.json            菜单与物品绑定
├── perm/
│   ├── groups.json          权限组树
│   ├── users.json           玩家级覆盖
│   └── settings.json        全局设置
├── title/
│   └── titles.json          称号定义
├── essentials/
│   ├── config.json          家上限 / TPA / back / 传送冷却
│   └── commands.json        要停用的命令简写
├── economy/
│   ├── config.json          货币名 / 初始余额 / 转账手续费
│   ├── values.json          物品估值表（/sell、/worth）
│   └── accounts.json        账户余额
├── utility/
│   ├── clearlag.json        清扫间隔 / 通道 / 垃圾桶规则
│   └── perf.json            TPS·MSPT 阈值 / 区块热点 / 干预开关
└── web/
    └── config.json          管理 API 监听地址与令牌
```

目录按模块划分，实际文件取决于已安装和启用的模块。修改前先备份，并区分配置文件和运行数据。

> 📌 目录里的 `perm/` `title/` `economy/` 虽然已不再是独立 jar（源码并入 `voidkit_essentials` /
> `voidkit_display`），但**它们的配置与数据目录刻意保持不变** —— 升级到合并版后这些文件原地不动，
> 不需要搬迁。

## 修改与重载

- 修改配置后用 `/vk reload` 重读内核和已启用模块支持热重载的配置。用 `/vk features` 查看状态，`/vk features <id> on|off` 保存并重载开关，`core` 不可切换。仅启动时读取的设置需重启。
- 修改权限文件后用 `/perm reload` 热加载。`perm/users.json` 的磁盘与内存变更按玩家、字段合并。冲突时核对日志和[待合并副本](../modules/perm.md)。
- **玩家余额**保存在 `economy/accounts.json`，重载不会导入手改余额。用有权限的 `/eco give`、`/eco take` 或 `/eco set` 操作在线玩家。Hub 玩家详情没有余额编辑入口。
- 修改 Web 的 `bind` 或 `port` 后重启服务端。令牌和限流设置可重载。
- 从旧版集中配置升级前先备份。仅在对应拆分文件不存在时，系统尝试从旧配置迁移 MOTD、TAB、记分牌和聊天设置。缺失或不兼容的配置可能回退到默认值，请在副本中核对。

---

## core/config.json

| 字段 | 说明 |
|---|---|
| `language` | 界面语言 `zh_cn`（默认）/ `en_us`，词表在 `voidkit/lang/` |
| `features` | 模块开关。键是模块 id，值 `false` 表示停用 |
| `worldNames` | 维度显示名（`%world%` 变量用），支持 `&` 颜色码 —— 见下 |
| `recordIps` | 是否记录玩家 IP 历史 |
| `maxJoinLogEntries` | 上下线日志最多保留多少条 |
| `autoSaveSeconds` | 玩家档案自动落盘的兜底间隔（秒） |

### worldNames：给世界起中文名

```jsonc
"worldNames": {
  // 完整维度 ID 或只写路径都可以；值支持 & 颜色码
  "minecraft:overworld": "&a主世界",
  "minecraft:the_nether": "&c下界",
  "minecraft:the_end": "&5末地",
  // 模组维度照写自己的 ID
  "twilightforest:twilight_forest": "&d暮色森林"
}
```

- 匹配顺序：**完整 ID → 路径简写（`overworld`）→ 维度路径原文**。
- 没配到的维度回退显示路径原文，不会留空或显示 `%world%`。
- 空 `{}` 合法，表示全部按路径原文显示。

---

## essentials/config.json

| 字段 | 默认 | 说明 |
|---|---|---|
| `defaultHomeLimit` | `3` | 默认家的数量上限 |
| `maxHomes` | `32` | 权限能给到的最高上限 |
| `tpaEnabled` | `true` | 是否允许玩家互传 |
| `tpaTimeoutSeconds` | `60` | TPA 请求超时 |
| `backEnabled` | `true` | `/back` 是否可用 |
| `teleportCooldownSeconds` | `0` | 传送冷却（秒） |

家上限的分级：用权限节点 `voidkit.homes.limit.<N>`（例如 `voidkit.homes.limit.10`）
给不同组不同上限。

`commands.json` 用来**停用**某个命令简写（整合包里被别的 mod 抢了名字时）：

```jsonc
{ "disabled": ["day", "sun"] }
```

可用名字：`day night noon midnight dawn dusk freeze unfreeze sun rain thunder gr diff gm`。

---

## display/chat.json

聊天栏的核心是 `format` 一行：

```jsonc
"format": "&8[&6%group%&8]&7[&aLv%level%&7] %title%&b{name} &8» &f{message}"
```

| 字段 | 说明 |
|---|---|
| `format` | 整条消息的模板，见 [文本语法](../guide/text.md) |
| `colorEnabled` / `colorPermission` | 谁能在自己的发言里打 `&` 颜色码 |
| `placeholderPermission` | 允许在聊天里用 `%变量%` 的权限节点 |
| `blockMuted` | 被禁言玩家发言是否直接拦下 |
| `nameHover` | 鼠标悬停玩家名时的浮层（每项一行） |
| `nameClick` | `{message}` 前后的每个 `{name}` 都支持交互，点击动作如 `run:/tpa {name}` |

常用占位符：`{name}` `{message}` `{world}` `%group%` `%prefix%` `%title%`
`%level%` `%playtime%` `%ping%` `%health%` `%x% %y% %z%` `%online%` `%tps%`。

---

## perm/settings.json

| 字段 | 说明 |
|---|---|
| `defaultGroup` | 没有显式分组的玩家归到哪个组 |
| `opBypass` | 原版 OP 是否直接放行所有权限检查 |
| `defaultValue` | 谁都没命中时的默认结果（**一般保持 false**） |
| `wildcardEnabled` | 是否启用通配（`*` 与 `voidkit.home.*`） |
| `prefixFromHighestWeight` | 前缀取权重最高的组 / 始终取主组 |

组的字段：`prefix` `suffix` `weight` `permissions` `parents`。
详见 [权限模块](../modules/perm.md)。

---

## title/titles.json

```jsonc
"titles": {
  "vip": {
    "display": "&6[VIP]",
    "description": "VIP 专属称号",
    "permission": "voidkit.title.vip",   // 留空 = 人人可用
    "weight": 10,
    "icon": "minecraft:gold_ingot"
  }
}
```

「谁佩戴了哪个称号」**不在这里** —— 那存在玩家档案里；「谁有资格用」直接复用权限系统。
让某玩家拿到称号：`/perm user <玩家> add voidkit.title.vip`。

---

## economy/config.json

| 字段 | 默认 | 说明 |
|---|---|---|
| `currencyName` | `金币` | 货币名 |
| `format` | `{amount} {currency}` | 金额显示格式 |
| `startingBalance` | `0.0` | 新玩家初始余额 |
| `maxBalance` | `1e9` | 余额上限 |
| `payEnabled` | `true` | 是否允许转账 |
| `payMin` | `0.01` | 单次转账下限 |
| `payCooldownSeconds` | `0` | 转账冷却秒数，默认关闭，重连保留剩余冷却，停服清除 |
| `sellAllSkipHotbar` | `true` | 批量出售默认排除快捷栏 |
| `taxPercent` | `0.0` | 转账手续费百分比 |

`values.json` 中按精确 ID、物品标签、最长 ID 前缀（如 `minecraft:oak_*`）、可选稀有度回退的顺序估价。特殊物品即使有价也禁止出售。商店仅列出具体商品，详见[经济模块](../modules/economy.md)。

---

## utility/clearlag.json

| 字段 | 默认 | 说明 |
|---|---|---|
| `intervalSeconds` | `300` | 清扫间隔 |
| `warnSeconds` | `30` | 清扫前提前播报 |
| `announceChannel` | `chat` | 播报通道 |
| `removeItems` / `removeXpOrbs` / `removeArrows` | `true` | 各类实体的处理开关 |
| `maxTypes` | `45` | 垃圾桶最多保留多少种物品 |
| `junkKeepLimit` | `512` | 公共箱垃圾物品每类保留上限 |
| `protectedItems` | — | **永不动**的贵重物白名单 |
| `trashItems` | — | 优先淘汰的垃圾物 |
| `maxPerSweep` | `20000` | 单轮处理实体数上限（防卡主线程） |

个人箱仅本人可取，公共箱先到先得。正常停服保存，下一轮清扫开始时清空。保护与淘汰规则见 [清扫与性能](../modules/utility.md)。

---

## web/config.json

| 字段 | 默认 | 说明 |
|---|---|---|
| `bind` | `127.0.0.1` | 监听地址（默认仅本机） |
| `port` | `8765` | 监听端口 |
| `token` | 自动生成 | 访问令牌，用 `/vk token` 查看 |
| `rateLimitPerSecond` | `30` | 每秒请求上限 |

> ⚠️ 不要随便把 `bind` 改成 `0.0.0.0` 暴露到公网 —— 正确做法是让它只听 `127.0.0.1`，
> 仅向可信的本机管理工具提供令牌。[管理平台](../panel/) 暂停维护，保留兼容入口。
