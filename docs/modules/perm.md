# 权限组与单人授权

想让协管查记录，又不让他回滚或清空记录，可以给协管建一个组，只给这个组开放查询。每项权限都有一个名字，叫作权限节点。把节点授给组，组里的玩家就能按规则使用对应功能。

权限管理功能 `permissions` 随基础命令包 `voidkit_essentials` 提供，需要安装内核 `voidkit_core`。玩家输入 `/perm` 查看自己的权限信息，用 `/perm nodes` 查看节点列表，用 `/perm check <节点>` 查明允许或拒绝的原因。管理组和其他玩家需要管理员身份。输入 `/perm help` 查看帮助。

## 让协管查询操作记录

先确认 Alex 在本服登录过。用管理员账号逐行执行以下命令，在服务端控制台执行时去掉开头的斜杠。这里把协管组设为附加组，保留 Alex 原来的主组。

```text
/perm create helper
/perm group helper parent default
/perm group helper weight 20
/perm group helper prefix &a[协管]
/perm group helper add voidkit.inspector
/perm user Alex addgroup helper
/perm user Alex
```

安装[操作审计（Inspector）](../audit/) `0.1.0-beta.3` 后，让没有管理员身份的 Alex 分别输入 `/perm check voidkit.inspector` 和 `/perm check voidkit.inspector.contents`。如果没有其他授权，第一次应允许查记录，第二次应拒绝查看库存。

| 节点 | 允许的操作 |
| --- | --- |
| `voidkit.inspector` | 使用检查与查询入口 |
| `voidkit.inspector.contents` | 在支持并已实测的容器上只读查看库存 |
| `voidkit.inspector.rollback` | 回滚相关操作 |
| `voidkit.inspector.purge` | 清理历史记录 |

如果还需要查看库存，保留查询权限，再执行 `/perm group helper add voidkit.inspector.contents`。在已验证支持的容器上确认协管能查看、不能拿走物品。分别检查回滚（`voidkit.inspector.rollback`）和清库（`voidkit.inspector.purge`）仍被拒绝。不要给只读人员授予 `voidkit.inspector.*`。

## 常用管理操作

| 示例 | 效果 |
| --- | --- |
| `/perm group`、`/perm group helper` | 查看组列表或该组的节点和继承链 |
| `/perm group helper suffix &7★` | 设置后缀 |
| `/perm group helper unparent default` | 解除一条继承关系 |
| `/perm group helper del voidkit.inspector.contents` | 移除这条授权 |
| `/perm user Alex group vip` | 更换主组 |
| `/perm user Alex delgroup helper` | 移除附加组 |
| `/perm user Alex grant voidkit.command.fly 30` | 临时授权 30 分钟 |
| `/perm user Alex add -voidkit.command.warp` | 个人拒绝公开地标命令 |
| `/perm user Alex del -voidkit.command.warp` | 按原样删除拒绝记录 |
| `/perm delete helper` | 删除该组，执行前先核对成员和继承 |
| `/perm reload` | 重读权限文件 |

## 为什么检查结果和预期不同

1. 先核对测试账号。默认开启管理员绕过检查（`opBypass`），原版权限等级至少 2 时直接放行。用普通玩家账号复核。
2. 先查个人常驻节点和未过期的临时节点，再查主组、附加组及祖先组。组按权重从高到低，首个命中的组决定结果。个人或单个组内部取最后一条匹配记录。
3. 没有匹配记录时，公开节点放行，其余按 `defaultValue` 处理，默认拒绝。拥有 `voidkit.admin` 可以通过管理员检查，单独检查特定节点的命令仍需对应授权。

主套件 `0.1.0-beta.8` 要求显式授予具体的子节点。例如，给玩家 `voidkit.economy.balance` 只能让他查自己的余额和排行榜，查他人余额还要给 `voidkit.economy.balance.others`。默认开启通配符时，授予 `voidkit.economy.*` 会覆盖全部经济子节点，授予 `*` 会开放全部权限。拒绝规则可以按前缀限制下级节点，排错时也要检查较短的拒绝规则。

## 文件和默认组

调整默认组（`defaultGroup`）、管理员绕过检查（`opBypass`）、默认判定（`defaultValue`）和通配符开关（`wildcardEnabled`）时，编辑 `voidkit/perm/settings.json`。默认优先显示权重最高的组的前后缀（`prefixFromHighestWeight`），因此玩家显示的前后缀可能来自附加组。

日常调整优先用命令。要手动修改 `voidkit/perm/` 下的文件，请先备份。

- 查看组权限（`permissions`）、父组（`parents`）、权重（`weight`）、前缀（`prefix`）和后缀（`suffix`），打开 `groups.json`。初始会员组 `vip` 继承 `default`，拥有 `voidkit.homes.limit.10`，称号权限需要另行配置。管理员组 `admin` 拥有 `*`。
- 查看某个玩家的主组、附加组、个人节点和临时节点，在 `users.json` 中按玩家唯一标识（UUID）查找。
