# 当前发布版本

| 组件 | 下载 | 适用范围 |
|---|---|---|
| [Voidkit](../guide/versions.md) | [0.1.0-beta.8](https://github.com/KokuuWork/voidkit/releases/tag/0.1.0-beta.8) | 四个 Forge 与 NeoForge 平台的主套件压缩包 |
| [Inspector](../audit/) | [0.1.0-beta.3](https://github.com/KokuuWork/voidkit-inspector/releases/tag/0.1.0-beta.3) | 三个服务端 JAR，按平台选一个 |
| [Guard](../anticheat/) | [0.1.0-beta.2](https://github.com/KokuuWork/voidkit-guard-oss/releases/tag/0.1.0-beta.2) | 三个平台各有服务端与客户端 |

## beta.8 更新了什么

- 可以把系统提示里的 `[Voidkit]` 换成自己的服名，也可以隐藏。旧服默认保持原样。按[图文教程](../guide/config.md#换掉消息前面的名字)改好 `messagePrefix`，执行 `/vk reload`，再用 `/balance` 看效果。聊天中玩家的组名前缀仍由权限组管理。
- 修复传送请求中玩家名、正文和按钮被划线的问题。传送方向保持不变。对方接受后，`/tpa Alex` 是你去找 Alex，`/tpahere Alex` 是让 Alex 来找你。
- [上一版 beta.7](https://github.com/KokuuWork/voidkit/releases/tag/0.1.0-beta.7) 的四个安装包仍可下载。升级时保留原来的 `voidkit/` 文件夹，一起替换已安装的主套件模块。不要混装两个版本。

## 新服中文预设与旧服升级

主套件 0.1.0-beta.8 为新服生成中文玩家列表、记分板、服务器列表介绍和聊天样式。默认玩家组明确列出十项常用权限。直接查看[新服预设](../guide/starter.md)、[记分板生成器](../guide/scoreboard.md)和[玩家列表教程](../guide/tab.md)。

已有服务器保留自己的显示、权限和配置。读取出错时保留原文件，请按日志修复后再继续运行，避免临时数据丢失。升级前做好离线备份。Fabric 和网页面板保留在 [0.1.0-beta.6](https://github.com/KokuuWork/voidkit/releases/tag/0.1.0-beta.6)。

## 这次测试了哪些升级场景

- Forge 和 NeoForge 的 1.20.1、1.21.1 四种组合都在隔离目录中加载了在 beta.7 上运行过的自定义配置。经过重载、保存和两次启动，每种组合核对的 18 份原文件内容一致。故意写坏的记分板文件也没有被默认配置替换。
- Forge 1.20.1、Forge 1.21.1 和 NeoForge 1.21.1 还一起加载了 Inspector beta.3 和 Guard beta.2。使用 Inspector beta.2 的测试数据库副本，启动和重载后，三份数据库共 49 条历史事件与升级前一致。联测期间 Guard 校验保持关闭。另检查了中文前缀、隐藏前缀、通过管理接口修改和恢复默认值。
- 这些结果只覆盖测试样本。正式升级时仍需[备份并在副本上核对](../guide/install.md#升级已有服务器)。

## Inspector beta.3 的容器查询与物品名称

- 用 `/coi here` 查准星指向的方块。首排分开查看开箱、取出、放入和当前库存，底部支持刷新、翻页和发送到聊天栏。
- 物品、方块和实体名称使用客户端翻译。聊天栏可悬停查看详情、点击名称复制注册 ID。
- 修复精妙存储钻石桶缺少开箱与存取记录的问题。新增两种 Mekanism 机器的物品槽适配。另验证农夫乐事橱柜和 Iron Chests，详见[容器实测清单](../audit/containers.md)。
- `voidkit.inspector.contents` 控制只读库存。现有审计数据继续使用，升级前缺失的存取操作无法补录。模组容器不开放自动补物。

## 部署检查

主套件各模块取自同一平台的 ZIP。优先维护 Forge 1.20.1 和 NeoForge 1.21.1。Fabric 和 Hub 已暂停维护。使用内置权限时，按[权限节点说明](../guide/permissions.md)测试普通账号和管理员账号。升级与退回均按[安装指南](../guide/install.md)保护原有玩家数据。
