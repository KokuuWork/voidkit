# 清扫、回收箱和性能排查

`voidkit_utility` 依赖 `voidkit_core`。`clearlag` 管理掉落物和回收箱，`perf` 负责性能采样。两个功能可以分别开关。

## 玩家找回掉落物

清扫完成后输入 `/trash`。个人箱有物品时优先打开个人箱，否则显示公共箱。`/trash public` 直接打开公共箱。两个命令都需要默认公开的 `voidkit.clearlag.trash`。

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

公共箱清空按钮另查 `voidkit.clearlag.clear`，操作会丢弃公共箱内容。只给需要处理公共库存的人授权。`/perf` 仅在命令名空闲时可用，建议直接使用 `/vperf`。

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

先用 `/vperf` 看 TPS 和每刻耗时 MSPT，再用 `/vperf chunks` 检查实体集中的区块。连续观察多次，区分临时堆积和持续增长。按报告中的维度和区块定位后，先检查刷怪设施、运输和收集装置。

`voidkit/utility/perf.json` 默认每 60 秒采样。`warnTps` 为 15，`warnMspt` 为 45，`warnCooldownSeconds` 为 300。`warnChannel` 默认 `off`。需要聊天告警时改成 `chat`，保留 `warnToAdminsOnly` 开启，并给接收者授予 `voidkit.perf.notify`。

`chunkTopEnabled` 默认开启，`chunkTopSize` 默认 10，`entityWarnPerChunk` 默认 300。`interveneEnabled` 默认关闭。开启后可能直接移除掉落物，先确认保护清单。默认 `interveneThreshold` 为 800，`interveneCooldownSeconds` 为 600，`interveneMaxPerRun` 为 5000。
