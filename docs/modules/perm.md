# 权限组与单人授权

`permissions` 内置于 `voidkit_essentials`，依赖 `voidkit_core`。玩家用 `/perm` 查看自己，`/perm nodes` 查看节点，`/perm check <节点>` 追查判定。管理组和他人的权限需要管理员身份。用 `/perm help` 查看帮助。

## 给版主开放查询

用控制台或管理员账号执行。先确认 Alex 已在本服登录过。这里用附加组保留玩家原主组。

```text
/perm create helper
/perm group helper parent default
/perm group helper weight 20
/perm group helper prefix &a[协管]
/perm group helper add voidkit.inspector
/perm user Alex addgroup helper
/perm user Alex
```

安装 [Inspector](../audit/) `0.1.0-beta.3` 后，让非 OP 的 Alex 执行 `/perm check voidkit.inspector` 和 `/perm check voidkit.inspector.contents`。只授予上面的查询节点时，后者应拒绝，除非玩家另有授权。

| 节点 | 允许的操作 |
| --- | --- |
| `voidkit.inspector` | 使用检查与查询入口 |
| `voidkit.inspector.contents` | 在支持并已实测的容器上只读查看库存 |
| `voidkit.inspector.rollback` | 回滚相关操作 |
| `voidkit.inspector.purge` | 清理历史记录 |

需要只读库存时，保留查询节点，再执行 `/perm group helper add voidkit.inspector.contents`。用受支持的容器验证能查看、不能拿走物品，同时检查回滚和清库节点仍被拒绝。不要把 `voidkit.inspector.*` 给只读人员。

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

1. `opBypass` 默认开启，原版权限等级至少 2 时直接放行。用非 OP 账号复核。
2. 先查个人常驻节点和未过期的临时节点，再查主组、附加组及祖先组。组按权重从高到低，首个命中的组决定结果。个人或单个组内部取最后一条匹配记录。
3. 没有命中时，公开节点放行，其余使用 `defaultValue`，默认拒绝。`voidkit.admin` 可通过管理员检查，单独检查特定节点的命令仍需对应授权。

主套件 `0.1.0-beta.6` 要求显式授予 Voidkit 子节点。例如 `voidkit.economy.balance` 不授予 `voidkit.economy.balance.others`。默认开启通配时，`voidkit.economy.*` 覆盖其子节点，`*` 覆盖全部。负节点仍可按前缀拒绝下级，排错时也要检查较短的拒绝规则。

## 文件和默认组

`voidkit/perm/settings.json` 控制 `defaultGroup`、`opBypass`、`defaultValue`、`wildcardEnabled` 和 `prefixFromHighestWeight`。最后一项默认开启，显示前后缀可能来自权重更高的附加组。

`groups.json` 保存组的 `permissions`、`parents`、`weight`、`prefix` 和 `suffix`。初始 `vip` 继承 `default` 并有 `voidkit.homes.limit.10`，`admin` 拥有 `*`。称号权限需要另行配置。`users.json` 按 UUID 保存主组、附加组、个人节点和临时节点。两个文件都位于 `voidkit/perm/`。日常调整优先用命令，手动编辑前先备份。
