# 余额、转账与物品交易

第一次试卖时，只在主手放少量已定价的普通材料。先用 `/balance` 看余额，再用 `/worth` 看这组材料值多少钱。确认价格后输入 `/sell hand`，再查一次余额，核对实际收入。

安装内核 `voidkit_core` 和基础命令包 `voidkit_essentials` 后，用 `/vk features` 确认经济功能 `economy` 已开启。要在[记分板](./display.md)上显示余额，可在文字中插入 `%balance%`。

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

以上个人操作默认公开，查他人余额要单独授权。管理员给在线玩家调账需要 `voidkit.economy.admin`。给 Alex 增加 100 用 `/eco give Alex 100`，扣除 10 用 `/eco take Alex 10`。**输入 `/eco set Alex 0` 会直接把余额改成零**，操作前先核对玩家和原余额。

## 配置转账

编辑 `voidkit/economy/config.json` 后执行 `/vk reload`。账户保存在同目录的 `accounts.json`，改价格时不需要编辑账户文件。

- 货币名称（`currencyName`）默认是“金币”，显示格式（`format`）默认是 `{amount} {currency}`。
- 初始余额（`startingBalance`）默认 0，余额上限（`maxBalance`）默认 1000000000。
- 默认允许转账（`payEnabled`），最低转账金额（`payMin`）默认 0.01，冷却时间（`payCooldownSeconds`）默认 0 秒。命令金额至少 0.01。
- 手续费比例（`taxPercent`）默认 0，由付款人额外承担。设为 5 后转账 100，付款人需有 105，收款人收到 100。

让两名玩家分别记下余额，再转账一次并核对两边变动。失败时先检查余额是否够付手续费、收款后是否超过上限，以及冷却时间。

## 给材料定价

给钻石和原木定价时，打开 `voidkit/economy/values.json`，把下面两条单价加入现有的 `values` 表，保留其他物品的价格。

```json
{
  "values": {
    "minecraft:diamond": 100,
    "#minecraft:logs": 1.5
  },
  "fallback": "none"
}
```

估价时依次查找精确物品 ID、物品标签、最长通配前缀，最后才用默认价格。未定价物品默认没有回收价（`fallback` 为 `none`）。将它改为 `rarity` 后，普通、罕见、稀有、史诗物品分别估价 1、5、20、100。要验证标签价格，拿一根原木输入 `/worth`。

**能查到价格的物品也可能无法出售。** 回收时还会检查物品类型、堆叠数量、耐久、名称、附加数据，以及能否存放物品、流体或能量。批量出售前请先检查背包。默认开启跳过快捷栏的设置（`sellAllSkipHotbar`），使用 `/sell all` 仍会卖掉背包其他位置符合条件的材料。
