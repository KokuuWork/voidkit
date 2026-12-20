# Voidkit 0.1.0-beta.6 发布说明

本版本完成了一轮跨版本缺陷修复和实际起服验证。当前主要维护目标是 Forge 1.20.1 与 NeoForge 1.21.1，同时保留 Forge 1.21.1 和 NeoForge 1.20.1 的兼容包。

**权限升级提醒**　0.1.0-beta.6 修复了普通授权可能连带开放子节点的问题。使用内置权限的服务器请更新 `voidkit_essentials` 和同版主套件。升级后用非 OP 账号核对 `/perm check voidkit.inspector.rollback` 和 `/perm check voidkit.inspector.purge`。只负责查询的账号应显示无权限。检查组继承、临时权限和显式通配，避免给查询人员授权 `*` 或整个模块。

这是测试版。升级前请停服并备份世界、整个 `voidkit/` 目录、旧模组和配置文件。先在副本中检查玩家余额、权限、位置、物品和审计记录。

## 服务端整包

| 服务端 | Java | 下载 |
|---|---:|---|
| Forge 1.20.1 | 17 | [voidkit-0.1.0-beta.6+mc1.20.1-forge.zip](https://github.com/KokuuWork/voidkit/releases/download/0.1.0-beta.6/voidkit-0.1.0-beta.6%2Bmc1.20.1-forge.zip) |
| NeoForge 1.20.1 | 17 | [voidkit-0.1.0-beta.6+mc1.20.1-neoforge.zip](https://github.com/KokuuWork/voidkit/releases/download/0.1.0-beta.6/voidkit-0.1.0-beta.6%2Bmc1.20.1-neoforge.zip) |
| Forge 1.21.1 | 21 | [voidkit-0.1.0-beta.6+mc1.21.1-forge.zip](https://github.com/KokuuWork/voidkit/releases/download/0.1.0-beta.6/voidkit-0.1.0-beta.6%2Bmc1.21.1-forge.zip) |
| NeoForge 1.21.1 | 21 | [voidkit-0.1.0-beta.6+mc1.21.1-neoforge.zip](https://github.com/KokuuWork/voidkit/releases/download/0.1.0-beta.6/voidkit-0.1.0-beta.6%2Bmc1.21.1-neoforge.zip) |
| Fabric 1.21.1 | 21 | [voidkit-0.1.0-beta.6+mc1.21.1-fabric.zip](https://github.com/KokuuWork/voidkit/releases/download/0.1.0-beta.6/voidkit-0.1.0-beta.6%2Bmc1.21.1-fabric.zip) |

Fabric 1.21.1 已完成最后一次修复同步和构建验证，需要 Fabric API。该版本发布后暂停继续开发。Fabric 1.20.1 暂不维护。

## 本轮修复

- 修复双向传送、TPA-here、补偿令牌和过期请求的目标方向错误。
- 修复权限合并、临时权限边界、经济金额舍入和物品保护逻辑。
- 修复清扫、垃圾桶和恢复数据按玩家隔离的问题。
- Inspector 增加物品状态前后快照，兼容模组物品的 NBT 与数据组件，并保留旧数据库记录。
- Inspector 回滚只处理已验证的普通物品状态，机器、容器和状态不明的物品会跳过并保留原物品。
- Guard 修复白名单审核、随机哈希盐、深扫默认范围、截屏请求和失败处置逻辑。
- Forge 1.20.1 在关闭 Guard 后允许未安装 Guard 客户端的玩家完成连接，Guard 开启时仍会执行客户端校验。
- Hub 修复接口错误处理、鉴权边界、服务器空状态展示和窄屏导航布局。

## 数据兼容

JSON、SQLite 和旧版本目录会按原路径读取。升级不会自动删除或覆盖旧记录。涉及数据库结构的变更会保留未知字段。生产服升级前仍应保留可恢复的完整备份。

Inspector 的回滚是经过预览和安全过滤的操作。它不会强制把未知机器状态写回世界，也不能替代世界备份。

## 组件下载

- [VoidkitInspector](https://github.com/KokuuWork/voidkit-inspector/releases/tag/0.1.0-beta.2)
- [VoidkitGuard](https://github.com/KokuuWork/voidkit-guard-oss/releases/tag/0.1.0-beta.2)

Guard 服务端和客户端包必须使用同一 Minecraft 版本与加载器。关闭 Guard 后执行 `guard reload`，再让新连接进入，才能应用新的会话策略。

## 维护状态

Forge 1.20.1 与 NeoForge 1.21.1 继续作为主要维护线。Forge 1.21.1 与 NeoForge 1.20.1 保持兼容修复。

Fabric 已完成最后维护并暂停开发。Hub 已完成最后一次前端与接口收尾并暂停开发。旧 Hub 说明仍保留，后续开发精力集中在游戏内模块、Inspector 和 Guard。
