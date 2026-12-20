# Voidkit Inspector · 操作审计

在模组服中按玩家、时间和位置查找破坏与容器变化。管理员可以预览符合保护条件的方块回滚，并在有效期内申请撤销。

[下载 0.1.0-beta.2](https://github.com/KokuuWork/voidkit-inspector/releases/tag/0.1.0-beta.2) · [主项目](https://github.com/KokuuWork/voidkit) · [问题反馈](https://github.com/KokuuWork/voidkit-inspector/issues)

## 安装与升级

仅安装到服务端，配套同一 Minecraft 版本、加载器的 `voidkit_core`。本次提供 Forge 1.20.1、NeoForge 1.21.1、Forge 1.21.1 三个包。保留旧配置和数据库路径，同目录只能存在一份 Inspector。

1. 让玩家退出，正常停服。备份世界、配置、模组、`voidkit/` 和自定义数据库目录，包括 SQLite 的 WAL 和 SHM 文件。备份含玩家信息，限制访问。
2. 在隔离副本上换包，先查升级前的历史记录和测试玩家，再验证新记录及停服重启。默认数据库为 `voidkit/inspector/inspector.db`。首次打开会补充缺失的字段和回滚日志表。原有事件保留，老记录缺少的物品和槽位信息无法推导。
3. 出现数据库异常或回档中断时，先停止写入。保留现状，核查 `vk_steps` 和世界备份。需要退版时恢复同一时间点的世界、插件与数据库，避免混用不同时间的账目和物品。

## 查一次开箱记录

默认查询从玩家当前位置开始。将下列示例的玩家名和坐标换成自己的。控制台需要明确世界和中心。

```text
/inspect lookup u:Alex t:1h r:12 a:open --text
/inspect lookup u:Alex t:1h r:12 a:take --text
/inspect lookup world:minecraft:overworld x:0 y:64 z:0 r:10 --text
```

过滤器包括 `a:place`、`a:break`、`a:put`、`a:take`、`a:before` 和 `a:after`。物品和方块使用注册 ID。未知参数会报错。权限分为 `voidkit.inspector`、`voidkit.inspector.rollback` 和 `voidkit.inspector.purge`，所有子命令都需要基础节点 `voidkit.inspector`。预览和回滚另需 `voidkit.inspector.rollback`，清理另需 `voidkit.inspector.purge`。使用内置权限时请升级至主套件 0.1.0-beta.6，逐项复核授权。

## 模组物品如何记录

- 打开和关闭可定位到单个方块实体的容器时，保存槽位的持久化快照。支持直接暴露方块实体的槽和能解出实际方块实体的部分物品处理器。远程仓库、双箱、多方块、虚拟菜单和自定义网络存储不能一概定位。
- Forge 1.20.1 使用物品 NBT，保留由模组写出的能力数据。1.21.1 使用当前注册表序列化物品组件。相同 ID 和数量下的状态变化会留下变化前、变化后两条记录。模组未持久化的运行状态和外部数据库内容无法凭物品复原。
- 开关箱差异是这段时间内的净变化。多人操作、机器进出料和管道传输都有可能改变结果。记录中的玩家是打开界面的人，不能单凭差异处罚。掉落与拾取默认关闭。日志受黑名单、队列、速率、快照上限及保留天数限制。
- 默认不跟踪每一次自然流动、树叶腐烂和火势蔓延。假玩家归因取决于模组触发的事件。序列化和部分过滤在服务器线程执行，SQLite 写入与查询使用后台线程。

## 安全回滚

先在副本上试跑。站在原位，先预览，再用相同参数确认。未知参数、权限变化、过期或状态冲突会阻止执行或跳过对应位置。

```text
/inspect preview u:Alex t:15m r:8 a:break
/inspect rollback u:Alex t:15m r:8 a:break
/inspect rollback --undo
```

- 默认仅处理能确认原状态的简单方块，保护方块实体、机器、邻接危险结构和未加载区块。禁止强制覆盖机器。配置 `rollbackBlocksPerSecond` 默认每秒最多 512 个候选位置，实际写入会少于候选数。
- 普通回滚不补物。确需补偿时，先核实原物品去向，再在预览和确认中同时使用 `a:take --restore-items`。**补物不会从取走者背包扣除物品**。若原物仍在，补偿会造成复制。
- 补偿只对独占、单槽、可验证的普通单箱或木桶开放。拒绝附带额外状态的物品，模组材料默认也拒绝。只可把已在副本确认无绑定、无库存、无外部状态的普通材料完整 ID 放进 `restorePlainModItems`。机器命名空间保护仍然优先。旧记录缺少可靠证据时只供查询。
- 撤销需未超过配置时限，并且当前状态仍然匹配。崩溃时世界保存与 SQLite 无法跨文件原子提交，结果不明时禁止自动重放。审计不能替代定期离线备份。

[反馈问题](https://github.com/KokuuWork/voidkit-inspector/issues)时请提供加载器、版本、复现步骤和脱敏日志。维护交流群 498700382。
