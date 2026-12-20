# 余额、转账与物品交易

`economy` 内置于 `voidkit_essentials`，需要 `voidkit_core`。用 `/vk features` 确认已启用。展示页面可用 `%balance%` 显示玩家余额。

## 查账和付款

| 命令 | 权限 | 说明 |
| --- | --- | --- |
| `/balance`、`/bal` | `voidkit.economy.balance` | 查自己余额 |
| `/baltop 1` | `voidkit.economy.balance` | 看排行榜，页码从 1 开始 |
| `/balance Alex` | 另需 `voidkit.economy.balance.others` | 查在线玩家余额 |
| `/pay Alex 12.50` | `voidkit.economy.pay` | 给在线玩家付款 |
| `/value "minecraft:diamond"` | `voidkit.economy.value` | 按物品 ID 查单价，带命名空间时保留双引号 |
| `/worth`、`/worth 16` | `voidkit.economy.value` | 估算主手物品整组或指定数量的价值 |
| `/sell`、`/sell hand`、`/sell all` | `voidkit.economy.sell` | 出售主手物品或批量出售 |
| `/shop` | `voidkit.economy.shop` | 打开商店，点击商品购买 |

以上个人操作默认公开。查他人余额单独授权。`/eco give Alex 100`、`/eco take Alex 10`、`/eco set Alex 0` 都需要 `voidkit.economy.admin`，目标必须在线。`set` 直接覆盖余额，调账前先核对玩家和原余额。

## 配置转账

编辑 `voidkit/economy/config.json` 后执行 `/vk reload`。账户保存在同目录的 `accounts.json`，改价格时不需要编辑账户文件。

- `currencyName` 默认“金币”，`format` 默认 `{amount} {currency}`。
- `startingBalance` 默认 0，`maxBalance` 默认 1000000000。
- `payEnabled` 默认开启，`payMin` 默认 0.01，`payCooldownSeconds` 默认 0。命令金额至少 0.01。
- `taxPercent` 默认 0。手续费由付款人额外承担。例如设置为 5 后转账 100，付款人需有 105，收款人收到 100。

让两名玩家分别记下余额，再转账一次并核对两边变动。失败时先检查余额是否够付手续费、收款后是否超过上限，以及冷却时间。

## 给材料定价

`voidkit/economy/values.json` 的 `values` 是单价表。下面是局部示例，把需要的键合入现有表，保留其他条目。

```json
{
  "values": {
    "minecraft:diamond": 100,
    "#minecraft:logs": 1.5
  },
  "fallback": "none"
}
```

手持物品估值依次匹配精确 ID、物品标签、最长通配前缀和兜底值。`fallback` 默认 `none`，未定价物品没有回收价。选 `rarity` 时按普通、罕见、稀有、史诗分别估价 1、5、20、100。验证标签价格时手持实际原木用 `/worth`。

**估值成功仍可能无法出售。** 回收会检查物品类型、堆叠数量、耐久、名称、附加数据和物品、流体、能量能力。先用普通材料小额试卖。`sellAllSkipHotbar` 默认开启，`/sell all` 跳过快捷栏，仍会出售背包中其他符合条件的材料。
