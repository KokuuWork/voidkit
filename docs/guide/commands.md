# 命令速查

优先使用 `/back`、`/vtitle`、`/vperf`。对应兼容名 `/return`、`/title`、`/perf` 仅在注册时未被占用才可用，脚本请使用主命令。

## 权限怎么看

命令分两类，**「用」和「管」分开**：

| 类型 | 说明 | 默认 |
|---|---|---|
| 🟢 **玩家命令** | 日常功能（回城、传送、查余额…） | **所有玩家可用**，可用 `-节点` 关闭 |
| 🔴 **管理命令** | 修改服务器 / 操作别人 | 默认不公开，具体授权见各命令节点 |

> 下表每行的「默认」列就是这个含义。完整节点说明见
> **[权限节点参考](./permissions.md)**。

没装[权限模块](../modules/perm.md)（在 `voidkit_essentials` 里）时，🔴 管理命令只认**原版 OP**（`/op`）；
🟢 玩家命令不受影响，普通玩家照常能用。

---

## 内核（`voidkit_core`）

| 命令 | 说明 | 默认 |
|---|---|---|
| `/vk` | 管理主命令（见下） | 🔴 |
| `/vk status` | 服务器与内核概况 | 🔴 |
| `/vk reload` | 重载配置并热切换模块 | 🔴 |
| `/vk save` | 保存玩家档案与全局数据，失败时显示数量和文件示例 | 🔴 |
| `/vk token` | 查看管理 API 令牌 | 🔴 |
| `/vk features` | 查看功能 ID 和状态 | 🔴 |
| `/vk features <id> on\|off` | 保存并重载功能开关，`core` 不可切换 | 🔴 |
| `/vk api` | 管理 API 监听状态 | 🔴 |
| `/vk placeholders` | 可用变量清单 | 🔴 |
| `/vk group <玩家> <组>` | 设置玩家权限组 | 🔴 |
| `/vk perm add\|del <玩家> <节点>` | 增删玩家权限节点 | 🔴 |

> 主命令是**简写 `/vk`**，全名 **`/voidkit`** 等价（同一棵命令树），
> 脚本 / 控制台里想写清楚就用全名。

## essentials（传送 / 家 / 管理工具）

### 家 · 传送 · 回城

| 命令 | 说明 | 节点 | 默认 |
|---|---|---|---|
| `/sethome [名字]` | 设置家 | `voidkit.command.home` | 🟢 |
| `/home [名字]` | 回家 | 同上 | 🟢 |
| `/delhome <名字>` | 删除家 | 同上 | 🟢 |
| `/homes` | 列出我的家 | 同上 | 🟢 |
| `/warps` `/warp <名字>` | 查看 / 前往传送点 | `voidkit.command.warp` | 🟢 |
| `/spawn` | 回到出生点 | `voidkit.command.spawn` | 🟢 |
| `/back` | 返回最近记录的位置，死亡和传送共用一个返回点 | `voidkit.command.back` | 🟢 |
| `/tpa <玩家>` `/tpahere <玩家>` | 请求传送到对方 / 让对方过来 | `voidkit.command.tpa` | 🟢 |
| `/tpaccept` `/tpdeny` `/tpacancel` | 接受 / 拒绝 / 取消请求 | 同上 | 🟢 |

> **家的数量上限**用 `voidkit.homes.limit.<N>` 分级，例如给 VIP 组
> `voidkit.homes.limit.10`。

### 传送点与出生点的管理

| 命令 | 说明 | 节点 | 默认 |
|---|---|---|---|
| `/setwarp <名字>` | 在当前位置建传送点 | `voidkit.command.setwarp` | 🔴 |
| `/delwarp <名字>` | 删除传送点 | 同上 | 🔴 |
| `/setspawn` | 把全服出生点设到当前位置 | `voidkit.command.setspawn` | 🔴 |

> ⚠️ 这两组是**刻意分开**的：`/warp` 是玩家日常操作，`/setwarp` 是管理操作。
> 合成一个节点就会出现「要么人人能删传送点，要么人人不能用传送点」的两难。

### 管理工具

| 命令 | 说明 | 节点 | 默认 |
|---|---|---|---|
| `/fly` `/god` `/heal` `/feed` | 开关飞行 / 无敌 / 治疗 / 喂食（对自己） | `voidkit.command.fly` 等 | 🔴 |
| `/fly <玩家>` 等 | **对别人**动手 | 必须 `voidkit.admin` | 🔴 |
| `/speed <值> [玩家]` | 移动速度，对他人另需 `voidkit.admin` | `voidkit.command.speed` | 🔴 |
| `/vanish`(`/v`) | 隐身 | `voidkit.command.vanish` | 🔴 |
| `/tphere <玩家>` `/tpo <玩家>` `/tpall` | 把人拉过来 / 传送到某人 / 全服拉人 | `voidkit.command.teleport` | 🔴 |
| `/invsee <玩家>` | 查看物品栏 | `voidkit.command.invsee` | 🔴 |
| `/broadcast <内容>` | 全服公告 | `voidkit.command.broadcast` | 🔴 |
| `/mute <玩家> [分钟] [原因]` `/unmute <玩家>` | 禁言 / 解除 | `voidkit.command.mute` | 🔴 |

### 玩家自助工具

| 命令 | 说明 | 节点 | 默认 |
|---|---|---|---|
| `/hat` | 把手上的物品戴到头上 | `voidkit.command.hat` | 🟢 |
| `/enderchest` | 打开自己的末影箱 | `voidkit.command.enderchest` | 🟢 |
| `/enderchest <玩家>` | 打开**别人**的末影箱 | `voidkit.command.enderchest` + `voidkit.admin` | 🔴 |
| `/workbench` | 打开工作台 | `voidkit.command.workbench` | 🟢 |

### 信息查询

| 命令 | 说明 | 节点 | 默认 |
|---|---|---|---|
| `/who` | 在线列表 | `voidkit.command.info` | 🟢 |
| `/seen <玩家>` | 最后在线时间 | 同上 | 🟢 |
| `/playtime [玩家]` | 游戏时长 | 同上 | 🟢 |
| `/tps` | 服务器 TPS | 同上 | 🟢 |
| `/whois <玩家>` | 玩家详情 | `voidkit.command.whois` | 🔴 |

> ⚠️ `/whois` 会打印该玩家的 **IP 记录**，所以是管理命令。
> `/list` 用的是**原版**的（本套件不重定义它）。

### 原版命令简写（`command-alias`）

| 命令 | 节点 | 默认 |
|---|---|---|
| `/day` `/night` `/noon` `/midnight` `/dawn` `/dusk` `/freeze` `/unfreeze` | `voidkit.command.<名字>` | 🔴 |
| `/sun` `/rain` `/thunder` | `voidkit.command.<名字>` | 🔴 |
| `/gr <规则> [值]` | `voidkit.command.gamerule` | 🔴 |
| `/diff <级别>` | `voidkit.command.difficulty` | 🔴 |
| `/gm <模式> [玩家]` | `voidkit.command.gamemode` | 🔴 |

> 简写是**转发**给原版执行而不是重写 —— 行为、消息本地化、边界处理都与 Mojang 写的一致。
> 每条单独做冲突保护：名字被别的 mod 占了只跳过这一条。
> 想主动让出某条，见 [`essentials/commands.json`](./config.md#essentials-config-json)。

## display（展示 / 公告 / 菜单）

自行打开菜单需要 `voidkit.menu.use`。管理子命令接受 `voidkit.menu` 或 `voidkit.admin`，即使使用节点被拒绝也能管理。

| 命令 | 说明 | 节点 | 默认 |
|---|---|---|---|
| `/tablinks` | 在聊天栏查看 TAB 顶栏、底栏并使用链接 | 仅玩家，无独立节点 | 🟢 |
| `/menu` `/menu <名字>` | 打开菜单（绑定物品可另配权限） | `voidkit.menu.use` | 🟢 |
| `/menu list` | 列出全部菜单 | `voidkit.menu` 或 `voidkit.admin` | 🔴 |
| `/menu reload` | 重载菜单配置 | `voidkit.menu` 或 `voidkit.admin` | 🔴 |
| `/menu open <玩家> <菜单>` | 给指定玩家打开菜单 | `voidkit.menu` 或 `voidkit.admin` | 🔴 |
| `/announce <内容>` | 立即发一条公告 | `voidkit.announce` | 🔴 |
| `/announce auto on\|off` | 开关定时轮播 | `voidkit.announce` | 🔴 |
| `/announce list` | 查看公告开关、手动通道、轮播状态、间隔、方式、通道和消息列表 | `voidkit.announce` | 🔴 |

## perm（权限）

| 命令 | 说明 | 默认 |
|---|---|---|
| `/perm` | 查看自己的权限信息 | 🟢 |
| `/perm reload` | 热加载权限配置和用户数据 | 🔴 |
| `/perm group <组> prefix <前缀>` | 设置组前缀，兼容 `setprefix` | 🔴 |
| `/perm group`、`/perm user` | 管理组、玩家和节点 | 🔴 |

常见用法：

```
/perm group vip add voidkit.command.fly      # 给组加节点
/perm user <玩家> group vip                  # 设主组
/perm user <玩家> add voidkit.title.vip      # 玩家级节点
/perm user <玩家> add -voidkit.command.back  # 否定节点
```

## vtitle（称号）

| 命令 | 说明 | 节点 | 默认 |
|---|---|---|---|
| `/vtitle` | 打开称号 GUI | `voidkit.command.title` | 🟢 |
| `/vtitle list` | 列出全部称号 | 同上 | 🟢 |
| `/vtitle set <id>` | 佩戴称号 | 同上（还需拥有该称号） | 🟢 |
| `/vtitle clear` | 清空称号 | 同上 | 🟢 |
| `/vtitle custom <文本>` | 自定义称号（需启用） | `voidkit.command.title` + `custom.permission`（默认 `voidkit.title.custom`） | 🔴 |

## economy（经济）

| 命令 | 说明 | 节点 | 默认 |
|---|---|---|---|
| `/balance`(`/bal`) [玩家] | 查余额，指定目标另需 `voidkit.economy.balance.others` | `voidkit.economy.balance` | 🟢 |
| `/baltop` | 财富排行 | 同上 | 🟢 |
| `/pay <玩家> <金额>` | 转账 | `voidkit.economy.pay` | 🟢 |
| `/worth [数量]` `/value <ID>` | 主手估价 / 按 ID 查表，含命名空间时用 `/value "minecraft:diamond"` | `voidkit.economy.value` | 🟢 |
| `/sell`（`/sell hand` `/sell all`） | 特殊物品禁售，批量出售默认跳过快捷栏 | `voidkit.economy.sell` | 🟢 |
| `/shop` | 打开商店 | `voidkit.economy.shop` | 🟢 |
| `/eco give\|take\|set <玩家> <金额>` | 管理端增减 | `voidkit.economy.admin` | 🔴 |

## utility（清扫 / 性能）

| 命令 | 说明 | 节点 | 默认 |
|---|---|---|---|
| `/trash` | 优先打开个人箱，空时打开公共箱 | `voidkit.clearlag.trash` | 🟢 |
| `/trash public` | 打开公共箱，先到先得 | `voidkit.clearlag.trash` | 🟢 |
| `/clearlag` | 立刻清扫一次 | `voidkit.clearlag` | 🔴 |
| `/clearlag status` | 查看清扫与垃圾桶状态 | 同上 | 🔴 |
| `/clearlag test` | 发一条测试播报 | 同上 | 🔴 |
| `/vperf` | 性能报告 | `voidkit.perf` | 🔴 |
| `/vperf chunks` | 区块实体热点排名 | 同上 | 🔴 |

## web（管理 API）

不注册游戏内命令，默认在 `127.0.0.1:8765` 起 HTTP 服务。
令牌用 `/vk token` 查看。[管理平台](../panel/) 暂停维护，保留兼容入口。

## 独立模块

| 命令 | 模块 | 文档 |
|---|---|---|
| `/guard` `/gban` `/gscreen` `/gscan` `/greport` … | 反作弊 | [VoidkitGuard](../anticheat/) |
| `/inspect`（`/coi` `/ins`） | 审计 | [VoidkitInspector](../audit/) |
