<div align="center">

<img src=".github/assets/banner.png" alt="Voidkit 无界套件" width="100%">

# Voidkit · 无界套件

**在 Forge 和 NeoForge 整合包里管理玩家、权限、经济与世界。**

[下载 0.1.0-beta.8 预发布版](https://github.com/KokuuWork/voidkit/releases/tag/0.1.0-beta.8) · [安装与升级](https://kokuuwork.github.io/voidkit/guide/install.html) · [命令速查](https://kokuuwork.github.io/voidkit/guide/commands.html) · [权限节点](https://kokuuwork.github.io/voidkit/guide/permissions.html) · [报告问题](https://github.com/KokuuWork/voidkit/issues)

</div>

## 选择服务器版本

| 服务端 | Java | 主套件下载 | 源码 |
|---|---|---|---|
| **Forge 1.20.1** | 17 | [下载 Forge 版](https://github.com/KokuuWork/voidkit/releases/download/0.1.0-beta.8/voidkit-0.1.0-beta.8%2Bmc1.20.1-forge.zip) | `mc/1.20.1` |
| **NeoForge 1.21.1** | 21 | [下载 NeoForge 版](https://github.com/KokuuWork/voidkit/releases/download/0.1.0-beta.8/voidkit-0.1.0-beta.8%2Bmc1.21.1-neoforge.zip) | `main` |
| Forge 1.21.1 | 21 | [下载 Forge 版](https://github.com/KokuuWork/voidkit/releases/download/0.1.0-beta.8/voidkit-0.1.0-beta.8%2Bmc1.21.1-forge.zip) | `mc/1.21.1-forge` |
| NeoForge 1.20.1 | 17 | [下载 NeoForge 版](https://github.com/KokuuWork/voidkit/releases/download/0.1.0-beta.8/voidkit-0.1.0-beta.8%2Bmc1.20.1-neoforge.zip) | `mc/1.20.1` |
| Fabric 1.21.1 | 21 | [Fabric beta.6 · 暂停维护](https://github.com/KokuuWork/voidkit/releases/download/0.1.0-beta.6/voidkit-0.1.0-beta.6%2Bmc1.21.1-fabric.zip) | `feat/fabric` |

**升级前先停服**，备份世界、整个 `voidkit/`、旧模组和配置。先在副本上检查余额、权限、位置与审计历史。回退时恢复同一时间点的完整备份。

从 [beta.7](https://github.com/KokuuWork/voidkit/releases/tag/0.1.0-beta.7) 升级时，请保留服务器原来的 `voidkit/` 文件夹，把已安装的主套件模块一起换成同一份 beta.8 压缩包里的文件。

**权限升级提醒**　0.1.0-beta.6 修复了普通授权可能连带开放子节点的问题。使用内置权限的服务器请更新 `voidkit_essentials` 和同版主套件。升级后用非 OP 账号核对 `/perm check voidkit.inspector.rollback` 和 `/perm check voidkit.inspector.purge`。只负责查询的账号应显示无权限。检查组继承、临时权限和显式通配，避免给查询人员授权 `*` 或整个模块。

**Hub 与 Fabric 暂停开发。** 需要这两个项目的用户请使用 [0.1.0-beta.6](https://github.com/KokuuWork/voidkit/releases/tag/0.1.0-beta.6)。

## beta.8 可以把 [Voidkit] 换成自己的服名

在 `voidkit/core/config.json` 最外层把 `messagePrefix` 设为 `"&6[&e星屿工坊&6] "`，保存后执行 `/vk reload`，再用 `/balance` 看效果。设为 `""` 可以隐藏前缀。旧服没有这个字段时继续显示 `[Voidkit]`，无需重建配置。[查看图文教程](https://kokuuwork.github.io/voidkit/guide/config.html#换掉消息前面的名字)

![同一条余额提示依次使用默认前缀、中文服名和隐藏前缀](docs/guide/message-prefix.png)

这次还修复了传送请求中玩家名和正文被划线的问题。对方接受后，`/tpa Alex` 是你去找 Alex，`/tpahere Alex` 是让 Alex 来找你。

## 让玩家进服就看到中文信息

新服首次加载展示包时，会生成中文服务器介绍、玩家列表、侧边记分板和聊天格式。基础命令包的默认组列出 10 项日常权限。已有配置继续沿用。升级前请停服备份，切勿用新服文件覆盖现有数据。

[新服中文预设](https://kokuuwork.github.io/voidkit/guide/starter.html) · [预览和下载记分板配置](https://kokuuwork.github.io/voidkit/guide/scoreboard.html) · [自定义玩家列表](https://kokuuwork.github.io/voidkit/guide/tab.html)

## 三步开服

1. 解压一份整包。将 `voidkit_core` 与需要的模块放到服务端 `mods/`。同一模块只保留一个版本。
2. 首次启动后检查服务端日志，进入游戏用 `/vk features` 查看模块。主套件无需专用客户端。玩家仍须满足整合包和可选 Guard 的客户端要求。
3. 在 `voidkit/` 配置功能。用测试玩家验证 `/sethome`、`/home` 和双向传送请求，再给玩家组开放权限。涉及数据库路径和监听地址的改动请停服进行。

| 想做什么 | 安装 |
|---|---|
| 加载模块、保存玩家档案、统一命令与权限服务 | `voidkit_core`，必需 |
| 家、返回点、传送、权限组、余额、转账和基础商店 | `voidkit_essentials` |
| TAB、聊天、菜单、记分板、公告与称号 | `voidkit_display` |
| 清扫、回收和性能工具 | `voidkit_utility` |
| 接入已有管理工具 | 可选 `voidkit_web`，请限制监听范围并妥善保存令牌 |

## 独立组件

- [Inspector 0.1.0-beta.3 · 操作审计](https://github.com/KokuuWork/voidkit-inspector/releases/tag/0.1.0-beta.3) 仅服务端安装。对准容器用 `/coi here` 查历史和只读库存，名称跟随客户端语言。参阅[容器实测清单](https://kokuuwork.github.io/voidkit/audit/containers.html)及[回滚与撤销说明](https://kokuuwork.github.io/voidkit/audit/)。
- [Guard 0.1.0-beta.2 · 反作弊](https://github.com/KokuuWork/voidkit-guard-oss/releases/tag/0.1.0-beta.2) 服务端和客户端分别下载。部署前阅读[采集边界与配置](https://kokuuwork.github.io/voidkit/anticheat/)，向玩家说明启用的检查、访问权限和保存期限。

## 参与维护

[开发指南](https://kokuuwork.github.io/voidkit/dev/) · [贡献指南](./CONTRIBUTING.md) · [维护计划](./ROADMAP.md) · [许可证](./LICENSE)

报告问题时请附 Minecraft、加载器、模块版本、复现步骤和脱敏日志。不要公开上传存档、账户、数据库、截图或令牌。[维护交流群 498700382](https://qm.qq.com/q/ueYTU8T3xK)
