# economy（经济）

> 📦 **已包含在 `voidkit_essentials` 里** —— 装
> `mods/voidkit_essentials-0.1.0-beta.6+mc1.21.1-neoforge.jar` 即获得本模块，
> **不需要**（也没有）单独的 `voidkit_economy` jar。本页保留，因为经济的 feature、
> 权限节点与配置都没变；数据目录也仍是 `voidkit/economy/`（见下）。

货币系统：余额、转账、排行，外加物品**估值表**（`/worth` `/sell`）与一个
**商店 GUI**（`/shop`）。

> 扩展可通过 `EconomyProvider` 访问经济服务。没有可用的经济服务时，默认实现会拒绝扣款。

## 功能模块

| Feature id | 说明 | 默认 |
|---|---|---|
| `economy` | 经济本体（余额 / 转账 / 排行 / 估值 / 商店） | 开 |

## 命令

| 命令 | 说明 | 节点 | 默认 |
|---|---|---|---|
| `/balance`(`/bal`) [玩家] | 查余额（查他人另需 `.balance.others`） | `voidkit.economy.balance` | 🟢 |
| `/baltop` | 财富排行 | `voidkit.economy.balance` | 🟢 |
| `/pay <玩家> <金额>` | 转账 | `voidkit.economy.pay` | 🟢 |
| `/worth [数量]` / `/value <ID>` | 主手物品估价 / 按 ID 查表，例如 `/value "minecraft:diamond"` | `voidkit.economy.value` | 🟢 |
| `/sell`（`/sell hand` `/sell all`） | 出售主手物品 / 批量出售主背包中有价的物品，默认跳过快捷栏 | `voidkit.economy.sell` | 🟢 |
| `/shop` | 打开商店 GUI | `voidkit.economy.shop` | 🟢 |
| `/eco give\|take\|set <玩家> <金额>` | 管理端增减余额 | `voidkit.economy.admin` | 🔴 |

## 配置

`voidkit/economy/config.json`：

| 字段 | 默认 | 说明 |
|---|---|---|
| `currencyName` | `金币` | 货币名 |
| `format` | `{amount} {currency}` | 金额显示格式 |
| `startingBalance` | `0.0` | 新玩家初始余额 |
| `maxBalance` | `1000000000.0` | 余额上限 |
| `payEnabled` | `true` | 是否允许转账 |
| `payMin` | `0.01` | 单次转账下限 |
| `payCooldownSeconds` | `0` | 设为正数时限制连续转账。成功转账后按付款人 UUID 计时，重连仍有效，停服清除 |
| `sellAllSkipHotbar` | `true` | `/sell all` 跳过快捷栏，设为 `false` 才包含前九格。单独出售主手不受影响 |
| `taxPercent` | `0.0` | 转账手续费百分比 |

## 估值表

`voidkit/economy/values.json` —— 物品 id → 单价。`/worth`、`/sell`、`/shop` 都读它。

```jsonc
{
  "values": {
    "minecraft:diamond": 100.0,
    "minecraft:iron_ingot": 5.0,
    "minecraft:cobblestone": 0.1,
    "#minecraft:logs": 2.0,
    "minecraft:oak_*": 1.5
  }
}
```

- `/worth` 和 `/sell` 先查精确物品 ID，再匹配 `#` 开头的物品标签。然后匹配带命名空间、末尾为 `*` 的最长 ID 前缀，如 `minecraft:oak_*`。橡木原木同时命中示例标签和前缀时，按标签价 2.0 计算。
- 未命中时，顶层 `fallback` 默认 `none`（不可卖），设为 `rarity` 可按稀有度估价。
- `/shop` 只从有效且价格为正的具体物品 ID 生成商品，标签和稀有度规则不会自动铺货。

**有估价也可能禁售。** `/sell hand` 拒绝、`/sell all` 跳过不符合条件的物品。只允许普通可堆叠材料和普通方块物品。装备、耐久物品、容器、带自定义名称或额外组件、提供物品存储、流体或能量能力的物品，以及无法安全检查的物品均不出售。

## 账户数据

`voidkit/economy/accounts.json` —— 按玩家 UUID 记录余额。

## 权限节点

| 节点 | 说明 | 默认 |
|---|---|---|
| `voidkit.economy.balance` | 查余额 / 排行 | 🟢 公开 |
| `voidkit.economy.pay` | 转账 | 🟢 公开 |
| `voidkit.economy.value` | 查看估价 | 🟢 公开 |
| `voidkit.economy.sell` | 回收 | 🟢 公开 |
| `voidkit.economy.shop` | 使用商店 | 🟢 公开 |
| `voidkit.economy.balance.others` | 查**他人**余额 | 🔴 |
| `voidkit.economy.admin` | 管理端增减余额 | 🔴 |

> 玩家日常经济操作都是公开节点 —— 零配置下装完就能用，想限制某组再加 `-节点`。
