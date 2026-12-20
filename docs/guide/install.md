# 安装与部署

## 选择安装包

1.20.1 使用 Java 17，1.21.1 使用 Java 21。主套件无需额外客户端，整合包与 Guard 可能要求玩家安装对应模组。请从 [Releases](https://github.com/KokuuWork/voidkit/releases) 获取一份对应整包，解压后取用需要的 jar。

| 服务端 | 发布附件 |
|---|---|
| Forge 1.20.1 | `voidkit-0.1.0-beta.6+mc1.20.1-forge.zip` |
| NeoForge 1.21.1 | `voidkit-0.1.0-beta.6+mc1.21.1-neoforge.zip` |
| Forge 1.21.1 | `voidkit-0.1.0-beta.6+mc1.21.1-forge.zip` |
| NeoForge 1.20.1 | `voidkit-0.1.0-beta.6+mc1.20.1-neoforge.zip` |
| Fabric 1.21.1 | `voidkit-0.1.0-beta.6+mc1.21.1-fabric.zip` |

Fabric 1.21.1 已完成最后维护并随 beta.6 发布。Hub 已完成最后一次接口与前端收尾，随后暂停开发。

## 模块与 modId

Voidkit 由 **1 个内核 + 4 个插件 jar（共 5 个 jar）**组成，每个都有独立的 modId，
可单独安装、卸载、发布。

| 目录（jar 名 `voidkit_<目录名>`） | 声明的 modId | 职责 | 是否必需 |
|---|---|---|---|
| `core/` | `voidkit_core` | 内核：插件契约、服务注册表、数据存储、文本/变量、多语言 | **必需** |
| `essentials/` | `voidkit_essentials` | 家 / 传送点 / TPA / 出生点 / 管理工具 / 命令简写 **+ 权限 + 经济** | 可选 |
| `display/` | `voidkit_display` | MOTD / TAB / 记分牌 / 聊天栏 / 公告 / 菜单 **+ 称号** | 可选 |
| `utility/` | `voidkit_utility` | 清扫 + 垃圾桶 + 性能监测 | 可选 |
| `web/` | `voidkit_web` | 管理 API 桥（**唯一会监听端口的**） | 可选 |

> **`perm` / `title` / `economy` 已并入上面的 jar，不再是独立下载项。**
> 2026-10-13 起把原来的 8 个 jar 做了「一 jar 一 modId」的**真源码合并**：`perm` + `economy`
> 的源码并入 `voidkit_essentials`，`title` 的源码并入 `voidkit_display`。因此
> **`voidkit_perm` / `voidkit_economy` / `voidkit_title` 这三个 modId 不复存在**，
> 也没有单独的 jar 可下载 —— 需要这些功能就装 `voidkit_essentials` / `voidkit_display`。
> 功能、权限节点与数据目录（运行时仍读写 `voidkit/perm/`、`voidkit/economy/`、
> `voidkit/title/`）全部不变，仍可逐个 `features` 开关。

还有两个**独立仓库、独立发布**的组件：

| 仓库 | modId | 职责 |
|---|---|---|
| [`KokuuWork/voidkit-inspector`](https://github.com/KokuuWork/voidkit-inspector) | `voidkit_inspector` | 操作审计（COI 风格） |
| [`KokuuWork/voidkit-guard-oss`](https://github.com/KokuuWork/voidkit-guard-oss) | `voidkit_guard` | 反作弊（客户端 Agent + 服务端校验） |

两者都依赖 `voidkit_core` 作为前置。

## jar 粒度 ≠ 功能粒度

**每个功能都是一个独立的 `Feature`**，可以在 `config.json` 的 `features` 段、
游戏内用 `/vk features <id> on|off` 修改可切换的功能。

所以把「公告」和「菜单」放进 `display`、把「命令简写」放进 `essentials`，
**不损失任何灵活性** —— jar 粒度只决定"发布与安装的打包单位"，不决定"功能能不能单独关"。

## 少装一个会不会崩？

**不会。** 内核只认接口，并给每个服务准备了保守的兜底实现：

| 不装 / 关掉 | 后果 |
|---|---|
| `voidkit_essentials` 里的**权限模块**（`permissions` 开关） | 权限判定退化成「只认原版 OP」，其余功能照常 |
| `voidkit_essentials` 里的**经济模块**（`economy` 开关） | 扣款恒返回失败，表现为「暂时不能购买」而不是报错 |
| `voidkit_web` | 服务器不监听任何端口，一行 HTTP 都不跑 |
| `voidkit_essentials` | 家上限退化成保守默认值（3 / 32） |
| `voidkit_display` 的某个功能（`motd` / `tab` / … 开关） | 对应的展示功能不生效，其它功能不受影响 |

## 升级与数据目录

**权限升级提醒**　0.1.0-beta.6 修复了普通授权可能连带开放子节点的问题。使用内置权限的服务器请更新 `voidkit_essentials` 和同版主套件。升级后用非 OP 账号核对 `/perm check voidkit.inspector.rollback` 和 `/perm check voidkit.inspector.purge`。只负责查询的账号应显示无权限。检查组继承、临时权限和显式通配，避免给查询人员授权 `*` 或整个模块。

- 先停服备份世界、模组、整个 `voidkit/`、密钥和自定义数据目录。用隔离副本验证余额、权限、传送、审计和正常停服，再升级正式服。
- 对于旧集中配置，只迁移可识别且缺少目标分文件的字段，保留未知项。请对照备份核实实际效果。
- 同名模块只保留一份。不要用空数据库覆盖旧库。退版时恢复同一备份集。

> ⚠️ **别把 `voidkit/` 放进 `world/` 里**。默认就是放根目录，这是刻意的：
> 删存档重开时，玩家档案、IP 记录、审计数据不该跟着一起没。

### 升级到合并版后首次进老存档的告警说明

如果你是从**合并前的 8-jar 旧版**升级上来的，第一次进**升级前就在用的老存档**时，
控制台会类似打印：

```
The following mods have version differences that were not resolved:
voidkit_economy (version 1.0.0 -> MISSING)
voidkit_perm (version 1.0.0 -> MISSING)
voidkit_title (version 1.0.0 -> MISSING)
```

仅这三个旧 modId 出现上述提示时，先确认 `voidkit_essentials` 和 `voidkit_display` 已加载，再核对权限、余额、称号和历史记录。合并后这三个模块使用原有的独立数据目录。如有其他缺失项或数据异常，停止升级并核对备份。

> 更技术性的说明（`ModMismatchEvent` 的成因）见仓库根 `MIGRATION.md`。

## 下一步

- [配置文件](./config.md)
- [命令速查](./commands.md)
- [架构](./architecture.md)
