# 当前发布版本

| 组件 | 下载 | 适用范围 |
|---|---|---|
| [Voidkit](../guide/versions.md) | [0.1.0-beta.6](https://github.com/KokuuWork/voidkit/releases/tag/0.1.0-beta.6) | 五个平台的主套件 ZIP，另有 Hub 程序 |
| [Inspector](../audit/) | [0.1.0-beta.3](https://github.com/KokuuWork/voidkit-inspector/releases/tag/0.1.0-beta.3) | 三个服务端 JAR，按平台选一个 |
| [Guard](../anticheat/) | [0.1.0-beta.2](https://github.com/KokuuWork/voidkit-guard-oss/releases/tag/0.1.0-beta.2) | 三个平台各有服务端与客户端 |

## Inspector 0.1.0-beta.3

- 用 `/coi here` 查准星指向的方块。首排分开查看开箱、取出、放入和当前库存，底部支持刷新、翻页和发送到聊天栏。
- 物品、方块和实体名称使用客户端翻译。聊天栏可悬停查看详情、点击名称复制注册 ID。
- 修复精妙存储钻石桶缺少开箱与存取记录的问题。新增两种 Mekanism 机器的物品槽适配。另验证农夫乐事橱柜和 Iron Chests，详见[容器实测清单](../audit/containers.md)。
- `voidkit.inspector.contents` 控制只读库存。现有审计数据继续使用，升级前缺失的存取操作无法补录。模组容器不开放自动补物。

## 部署检查

主套件各模块取自同一平台的 ZIP。优先维护 Forge 1.20.1 和 NeoForge 1.21.1。Fabric 和 Hub 已暂停维护。使用内置权限时，按[权限节点说明](../guide/permissions.md)测试普通账号和管理员账号。升级与退回均按[安装指南](../guide/install.md)保护原有玩家数据。
