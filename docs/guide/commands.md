# 在游戏里使用命令

主套件 0.1.0-beta.8。刚进服可以先看[新手入门](./starter.md)，也可以打开聊天栏，复制下面这行并按回车，查看谁在线。

```text
/who
```

**普通账号**可以使用服务器开放的玩家命令，例如设家、传送和查余额。**管理员**可以按授权范围修改设置或操作其他玩家。后半页的管理命令需要相应权限。

## 看懂命令里的参数

- `<参数>` 表示必须填写。例如 `/warp <名字>` 要换成 `/warp market`，前提是 `/warps` 里有 `market`。
- `[参数]` 表示可以省略。例如 `/home` 回默认家，`/home base` 回名为 `base` 的家。
- 输入时去掉括号，把 `Alex` 换成实际玩家名。代码块每行是一条命令，逐行执行。

如果提示没有权限，先查[权限表](./permissions.md)。例如查询自己能否使用家的命令，用 `/perm check voidkit.command.home`。如果命令找不到，请管理员用 `/vk features` 确认对应功能是否开启。

## 设置家和返回基地

站在基地里先执行前两行，确认列表有 `base` 后再出发。回程执行最后一行。家和传送点建议用英文、数字和下划线命名，避免空格。

```text
/sethome base
/homes
/home base
```

| 命令 | 用途 |
|---|---|
| `/sethome [名字]`、`/home [名字]` | 设置或返回指定的家，省略名字使用默认家 |
| `/homes`、`/delhome <名字>` | 查看列表、删除一个家 |
| `/warps`、`/warp <名字>` | 查看公共传送点、前往指定地点 |
| `/spawn` | 回到服务器出生点 |
| `/back` | 回到最近记录的位置。死亡和传送共用一个返回点 |
| `/tpa Alex` | 对方接受后，你去 Alex 身边 |
| `/tpahere Alex` | 对方接受后，Alex 来你身边 |
| `/tpaccept`、`/tpdeny` | 接受或拒绝收到的请求，也可点聊天按钮 |
| `/tpacancel` | 撤回自己发出的请求 |

### 建立公共传送点

管理员站在目的地执行 `/setwarp market`，用 `/warps` 确认，再请玩家执行 `/warp market`。撤销用 `/delwarp market`。`/setspawn` 会改变全服出生点。

## 查看在线时间、打开工具和领取物品

| 命令 | 用途 |
|---|---|
| `/who`、`/tps` | 查看在线名单、服务器每秒处理的游戏刻数（TPS） |
| `/seen Alex` | 按名称查最近在线记录 |
| `/playtime [玩家]` | 查看自己或指定在线玩家的累计在线时间 |
| `/hat`、`/enderchest`、`/workbench` | 佩戴手中物品、打开自己的末影箱、打开工作台 |
| `/menu [名字]` | 打开指定菜单，省略名字打开 `main` |
| `/tablinks` | 把玩家列表（按 Tab 查看）的顶栏和底栏发到聊天栏，在那里点击链接 |
| `/vtitle`、`/vtitle list` | 打开称号界面、查看称号列表 |
| `/vtitle set <id>`、`/vtitle clear` | 佩戴有资格使用的称号、取消佩戴 |
| `/vtitle custom <文本>`、`/vtitle custom clear` | 设置或清除自定义称号，需开启并授权 |
| `/trash` | 优先打开个人回收箱，空时进入公共箱 |
| `/trash public` | 直接领取公共箱剩余物品，先到先得 |

个人箱仅本人可取。两类箱子在下轮清扫开始时清空，手动清扫也会清空。正常停服保存剩余物品，异常退出不保证恢复。

## 先查价格，再出售或转账

先把待售材料拿在主手。以下命令只查询，不会出售。物品 ID 是游戏识别物品的名称。例如铁锭的 ID 是 `minecraft:iron_ingot`，在 `/value` 中请保留英文双引号。

```text
/balance
/worth
/worth 16
/value "minecraft:iron_ingot"
/baltop 1
```

| 命令 | 实际操作 |
|---|---|
| `/balance`、`/bal` | 查询自己的余额。`/balance Alex` 还要有查询他人权限 |
| `/baltop [页码]` | 从第 1 页开始查看财富排行 |
| `/worth [数量]` | 按主手实物估价，指定数量只改变试算总价 |
| `/value <ID>` | 查估值表中的物品或标签键 |
| `/sell`、`/sell hand` | 出售主手整叠，先确认数量 |
| `/sell all` | 批量出售背包内符合条件的物品，默认跳过快捷栏 |
| `/shop` | 打开商品界面，购买会扣款 |
| `/pay Alex 10` | 向在线玩家转账，执行前核对名字、金额和手续费 |

有估价的装备、容器或带额外数据的物品也可能禁售。见[估值与出售规则](../modules/economy.md)。

## 管理员怎样检查服务器和修改设置

`/vk` 和 `/voidkit` 使用相同的管理命令。下面三行只查看状态。要改设置，先查[配置参考](./config.md)并备份对应文件。

```text
/vk status
/vk features
/vk api
```

| 命令 | 作用与验证 |
|---|---|
| `/vk features chat-format off` | 保存开关并重载，再查 `/vk features`。恢复用 `/vk features chat-format on`，`core` 不可切换 |
| `/vk reload` | 重读配置，检查反馈、日志和对应功能状态 |
| `/vk save` | 保存内核玩家档案和全局数据。失败时显示数量及最多五个文件名 |
| `/vk placeholders` | 查看当前注册的文本变量 |
| `/vk api`、`/vk token` | 检查 Web 监听状态、查看令牌。令牌相当于管理接口的密码，不要公开或截图 |
| `/vk group Alex vip` | 给在线玩家设置主组，先确认组已存在 |
| `/vk perm add Alex voidkit.command.fly` | 添加个人节点，换用 `del` 移除 |
| `/perm`、`/perm nodes`、`/perm check <节点>` | 查看自己所属组、节点和判定结果 |
| `/perm user Alex`、`/perm group vip`、`/perm reload` | 管理员查看权限记录和组，或重读权限文件。详见[授权示例](./permissions.md) |

### 传送玩家、管理账号和调整余额

| 命令 | 操作 |
|---|---|
| `/tpo Alex`、`/tphere Alex` | 管理员去 Alex 身边、把 Alex 拉到管理员身边 |
| `/tpall` | 把其他在线玩家传送到自己身边 |
| `/fly`、`/god`、`/heal`、`/feed` | 切换飞行、切换无敌、治疗、补充饱食度。末尾可加玩家名，操作别人另查管理权限 |
| `/speed <数值> [玩家]` | 设置移动速度，接受 0 到 5 |
| `/vanish`、`/v` | 切换自身隐身 |
| `/invsee Alex`、`/enderchest Alex` | 查看在线玩家物品栏、打开对方末影箱 |
| `/whois Alex` | 查看在线玩家详情，可能包含 IP 记录，注意保密 |
| `/mute Alex 10 刷屏`、`/unmute Alex` | 禁言 10 分钟、解除禁言。语法为 `/mute <玩家> [分钟] [原因]` |
| `/eco give Alex 10`、`/eco take Alex 10` | 增加或扣除余额，操作前后查 `/balance Alex` |
| `/eco set Alex 100` | 将余额直接设为 100，重复执行前先核对余额 |

### 发布公告和打开菜单

| 命令 | 操作 |
|---|---|
| `/broadcast 五分钟后维护` | 通过管理工具发送全服消息 |
| `/announce 五分钟后维护` | 使用展示模块的公告样式和通道 |
| `/announce list` | 查看总开关、手动通道、轮播开关、间隔、顺序或随机、通道及各条内容 |
| `/announce auto`、`/announce auto on`、`/announce auto off` | 查看、开启、关闭轮播 |
| `/announce reload` | 重载公告文件 |
| `/menu list`、`/menu reload` | 列出菜单、重读菜单文件 |
| `/menu open Alex main` | 给 Alex 打开 `main` 菜单 |

### 调整时间、天气和游戏规则

| 命令 | 用途 |
|---|---|
| `/day`、`/noon`、`/night`、`/midnight` | 切换白天、正午、夜晚、午夜 |
| `/dawn`、`/dusk` | 时间设为 0 或 12000 |
| `/freeze`、`/unfreeze` | 暂停或恢复昼夜更替 |
| `/sun`、`/rain`、`/thunder` | 晴天、下雨、雷暴 |
| `/gr doDaylightCycle` | 查游戏规则，末尾添加 `true` 或 `false` 可修改这条规则 |
| `/diff normal` | 设置难度，接受原版名称或 0 到 3 |
| `/gm survival`、`/gm creative Alex` | 设置自己或目标的游戏模式，指定他人另需管理权限 |

### 排查卡顿和清扫掉落物

先用 `/vperf` 查看每秒游戏刻数（TPS）、每个游戏刻的平均耗时（MSPT，单位为毫秒）和实体统计。再用 `/vperf chunks` 找出实体集中的区块。`/clearlag status` 可查清扫与回收箱状态，`/clearlag test` 可测试播报。`/clearlag` 会立即清扫，请提前通知玩家领取上一轮物品。

命令冲突时优先使用 `/back`、`/vtitle`、`/vperf`。对应的 `/return`、`/title`、`/perf` 只在注册时没有同名命令才可用。

## 检查审计和反作弊状态

- [操作审计（Inspector 0.1.0-beta.3）](../audit/) 可用 `/inspect status` 检查状态。`/inspect on` 进入检查模式，靠近已验证的容器检查，在审计界面选择「当前库存」。只读库存需独立授权，完成后用 `/inspect off`。`/coi`、`/ins` 为别名。
- [反作弊（Guard 0.1.0-beta.2）](../anticheat/) 可用 `/guard status` 查校验状态。扫描、报告、截图和封禁分别使用 `/gscan`、`/greport`、`/gscreen`、`/gban` 等命令，执行前核对[专用权限](./permissions.md)。
