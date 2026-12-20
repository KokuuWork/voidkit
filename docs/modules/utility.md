# utility（清扫 / 性能）

```
mods/voidkit_utility-0.1.0-beta.6+mc1.21.1-neoforge.jar
```

服务器维护工具：**掉落物清扫 + 垃圾桶**，以及 **TPS / MSPT / 区块热点**性能监测。

## 功能模块

| Feature id | 说明 | 默认 |
|---|---|---|
| `clearlag` | 清扫 + 垃圾桶 | 开 |
| `perf` | 性能监测 | 开 |

---

## 清扫与垃圾桶

`/trash` 优先打开非空的个人回收箱，仅本人可领取。个人箱为空时打开公共箱。用 `/trash public` 可直接进入公共箱，先到先得。清扫按掉落物的 `Owner`、`Thrower` 顺序判断归属，两者都没有才进公共箱。读取归属出错时保留地面物品。

**下一轮清扫开始时会清空两类回收箱，包括手动清扫。** 正常停服时将剩余物品写入世界目录的 `voidkit-trash.dat`，下次启动恢复。异常退出可能丢失本轮内容。

默认开启 `trashEnabled`，关闭后保留有归属的掉落物，符合清扫条件的无主物品直接删除。启用 `trashLinkInChat` 且本轮有物品入桶时，聊天播报可附打开入口。

### 哪些物品可以领取

| 类别 | 处理 |
|---|---|
| `protectedItems` 列出的物品 | 跳过清扫，贵重物品建议先加入此表 |
| 有自定义名称的物品 | `keepNamedItems` 开启时跳过 |
| 其他符合条件的掉落物 | 启用垃圾桶时按物品键聚合数量，只有保留下来的部分可领取 |
| 经验球、符合条件的箭和其他投掷物 | 按各自开关移除，不进桶 |

个人箱达到 `maxTypes` 后，无法收纳的新种类留在地面。公共箱中，`trashItems` 中的物品优先淘汰，每类默认最多保留 512 件。物品种类超过 `maxTypes` 后按价值评分淘汰低分项。聚合和限量能减少占用，单轮处理上限 `maxPerSweep` 也有助于控制负载，实际耗时仍取决于实体数量和物品数据。

### 配置 `voidkit/utility/clearlag.json`

| 字段 | 默认 | 说明 |
|---|---|---|
| `intervalSeconds` | `300` | 清扫间隔 |
| `warnSeconds` | `30` | 清扫前提前播报 |
| `announceChannel` | `chat` | 播报通道 |
| `removeItems` / `removeXpOrbs` / `removeArrows` / `removeProjectiles` | `true`/`true`/`true`/`false` | 各类实体处理开关 |
| `keepNamedItems` | `true` | 有自定义名称的物品不清理 |
| `trashEnabled` | `true` | 是否启用垃圾桶 |
| `maxTypes` | `45` | 垃圾桶最多保留的种类 |
| `junkKeepLimit` | `512` | 公共箱垃圾物品每类保留上限 |
| `protectedItems` | — | **永不动**的贵重物白名单 |
| `trashItems` | — | 优先淘汰的垃圾物 |
| `maxPerSweep` | `20000` | 单轮处理实体数上限 |

### 命令

| 命令 | 说明 | 节点 | 默认 |
|---|---|---|---|
| `/trash` | 优先打开个人箱，空时打开公共箱 | `voidkit.clearlag.trash` | 🟢 |
| `/trash public` | 直接打开公共箱 | `voidkit.clearlag.trash` | 🟢 |
| `/clearlag` | 手动触发一次清扫 | `voidkit.clearlag` | 🔴 |
| `/clearlag status` | 查看状态 | `voidkit.clearlag` | 🔴 |
| `/clearlag test` | 发一条测试播报（确认通道配置） | `voidkit.clearlag` | 🔴 |

> `voidkit.clearlag.trash` 默认公开。限制领取权限时请单独配置该节点。

---

## 性能监测

请使用 `/vperf`。兼容名 `/perf` 仅在未被占用时注册。

`/vperf` 与 `GET /api/perf`：

- **TPS / MSPT** —— MSPT 直接读原版自己维护的滑动平均，TPS 由它反推
  （数 tick 得到的「过去一分钟平均」对突发卡顿反应太慢）。
- **实体分布** —— 总数 + 掉落物 / 经验球 / 投掷物 / 生物分类计数。
- **区块热点排名** —— 找产线、刷怪塔造成的热点区块（含区块坐标与世界坐标）。
- **超阈值提醒** —— 默认只写控制台（`warnChannel` 默认 `off`），免得刷屏。

### 温和干预（默认关闭）

开启后，区块实体数达到阈值时可能直接删除掉落物，**不会送入垃圾桶**。

1. 只处理已加载区块中无归属且已过拾取延迟的掉落物，跳过 `protectedItems` 和启用 `keepNamedItems` 时的命名物品。
2. 单次处理量受 `interveneMaxPerRun` 限制。
3. 冷却按维度和区块记录在内存中。仅清理已到期的冷却记录。

### 配置 `voidkit/utility/perf.json`

| 字段 | 默认 | 说明 |
|---|---|---|
| `sampleSeconds` | `60` | 采样间隔 |
| `warnTps` | `15.0` | TPS 低于此值提醒 |
| `warnMspt` | `45.0` | MSPT 高于此值提醒 |
| `warnCooldownSeconds` | `300` | 两次提醒最短间隔（防刷屏） |
| `warnChannel` | `off` | `chat` / `actionbar` / `both` / `off` |
| `warnToAdminsOnly` | `true` | 提醒只发给有 `voidkit.perf.notify` 的玩家 |
| `chunkTopEnabled` / `chunkTopSize` | `true` / `10` | 区块热点排名 |
| `entityWarnPerChunk` | `300` | 单区块实体数超过此值列为热点 |
| `interveneEnabled` | `false` | 温和干预总开关 |
| `interveneThreshold` | `800` | 触发干预的单区块实体数 |
| `interveneCooldownSeconds` | `600` | 同区块干预冷却秒数 |
| `interveneMaxPerRun` | `5000` | 单次干预最多处理的掉落物数 |

### 命令与权限

| 命令 / 用途 | 节点 | 默认 |
|---|---|---|
| `/vperf` / `/vperf chunks` | `voidkit.perf` | 🔴 |
| 接收 TPS / MSPT 超阈值提醒 | `voidkit.perf.notify` | 🔴 |
