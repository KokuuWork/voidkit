# 清扫、回收箱和性能排查

想知道清扫前玩家会看到什么，先输入 `/clearlag test`，这只会发送测试播报。**直接输入 `/clearlag` 会立即清扫。** 如果玩家刚丢了东西，先让他用 `/trash` 看看回收箱。

安装内核 `voidkit_core` 和清扫与性能包 `voidkit_utility` 后，可以分别开关掉落物清扫与回收箱（`clearlag`）和性能采样（`perf`）。

## 玩家找回掉落物

清扫后输入 `/trash`，个人箱有物品时会优先打开个人箱，否则会看到公共箱。想直接打开公共箱，输入 `/trash public`。两条命令都需要默认公开的 `voidkit.clearlag.trash`。

- 能识别出归属的掉落物进入对应玩家的个人箱，仅本人能取。无主物品进入公共箱，其他玩家也能领取。
- 在界面中点击物品领取，或用批量领取按钮。背包装不下的部分留在箱中。找不到物品时先核对当前打开的箱子和原掉落位置。
- 经验球、箭和其他被清除的投射物无法从回收箱取回。公共箱受容量与保留规则限制，重要物品请及时收好。

## 服主先测试播报

| 命令 | 节点 | 影响 |
| --- | --- | --- |
| `/clearlag status` | `voidkit.clearlag` | 查看清扫配置和运行状态 |
| `/clearlag test` | `voidkit.clearlag` | 发送测试播报，不清除实体 |
| `/clearlag` | `voidkit.clearlag` | **立即清扫**，执行前通知玩家 |
| `/vperf` | `voidkit.perf` | 查看性能报告 |
| `/vperf chunks` | `voidkit.perf` | 查看区块排行 |

清空公共箱会丢弃箱里所有物品。使用清空按钮还需要 `voidkit.clearlag.clear`，只给负责清理公共箱的人授权。查看性能时建议直接输入 `/vperf`，只有命令名未被占用时才能用简写 `/perf`。

## 调整清扫范围

编辑 `voidkit/utility/clearlag.json`，执行 `/vk reload` 后用 `/clearlag status` 核对。先用低价值普通物品验证一次完整周期。

| 字段 | 默认行为 |
| --- | --- |
| `enabled`、`intervalSeconds` | 开启定时清扫，每 300 秒一次 |
| `warnSeconds`、`countdownSeconds` | 提前 30 秒预告，逐秒倒数默认关闭 |
| `announceChannel`、`trashLinkInChat` | 默认聊天播报，附回收箱入口 |
| `removeItems`、`removeXpOrbs`、`removeArrows` | 默认清理掉落物、经验球和箭 |
| `removeProjectiles` | 默认关闭其他投射物清理 |
| `keepNamedItems`、`protectedItems` | 默认保留命名物品，可添加需要保护的物品 ID |
| `maxPerSweep` | 每轮最多处理 20000 个实体 |
| `trashEnabled`、`maxTypes` | 默认开启回收箱，种类上限配置为 45 |
| `trashItems`、`junkKeepLimit` | 公共箱按低价值物品规则限量保留，默认每类 512 个 |

个人箱达到种类限制且无法接收新种类时，相关掉落物会留在地上。关闭回收箱后有归属的物品受保护，无主物品仍可能被清扫。若只想暂停定时清扫，调整 `enabled`。

## 查找卡顿原因

玩家反映卡顿时，先用 `/vperf` 查看服务器每秒运行多少个游戏刻（TPS）、处理一刻平均花多少毫秒（MSPT）。再用 `/vperf chunks` 找出实体集中的区块。连续观察几次，看看实体是短暂聚集还是持续增加。按报告中的维度和区块位置，检查刷怪设施、运输和收集装置。

在 `voidkit/utility/perf.json` 中调整性能监测。默认每 60 秒采样一次。

- 预警阈值默认为每秒 15 刻（`warnTps`）和每刻 45 毫秒（`warnMspt`），两次提醒至少间隔 300 秒（`warnCooldownSeconds`）。
- 默认关闭提醒（`warnChannel` 为 `off`）。要在聊天里通知管理员，将其改为 `chat`，保持 `warnToAdminsOnly` 开启，并给接收者授予 `voidkit.perf.notify`。

- 默认开启区块排行（`chunkTopEnabled`），显示前 10 个区块（`chunkTopSize`）。单区块实体数预警阈值（`entityWarnPerChunk`）默认 300。

**自动干预可能直接移除掉落物。** 这项功能（`interveneEnabled`）默认关闭，开启前请先核对保护清单。默认干预阈值（`interveneThreshold`）为 800，冷却时间（`interveneCooldownSeconds`）为 600 秒，每次最多处理 5000 个（`interveneMaxPerRun`）。
