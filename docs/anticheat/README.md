# Guard 进服校验与人工核查

[下载 Guard 0.1.0-beta.2](https://github.com/KokuuWork/voidkit-guard-oss/releases/tag/0.1.0-beta.2) · [授权参考](../guide/permissions.md) · [反馈问题](https://github.com/KokuuWork/voidkit-guard-oss/issues)

Guard 支持 Forge 1.20.1、NeoForge 1.21.1 和 Forge 1.21.1。客户端报告可能缺失或受环境影响。管理员应结合日志和玩家说明复核，保留申诉渠道。

## 安装并验证一次进服

1. 在开服说明中列出启用的检查、采集范围、查阅人员和留存期限。涉及设备标识、扫描或截图时，提前说明并取得授权。
2. 服务端安装对应的 `voidkit_core` 和 `voidkit_guard`。启用校验时，玩家客户端安装同一平台的 `voidkit_guard_client`。使用内置权限时配套主套件 0.1.0-beta.6。
3. 通过 `/guard status` 查运行状态。配置在 `voidkit/guard/config.json`，用 `/guard reload` 重读配置。先用管理员维护的整合包测试进服和重连。
4. 查看 `/guard whitelist pending` 和 `/guard whitelist list`。自动学习产生待审项。对照可信文件核实后，才用 `/guard whitelist approve <modId>` 批准。

Forge 1.20.1 的 Guard 0.1.0-beta.2 已验证设置 `enabled` 为 `false` 并重载后，新连接可省略 Guard 客户端。整合包中其他模组的要求仍有效。

## 处理一次异常

| 目的 | 命令 | 检查重点 |
|---|---|---|
| 查看已有报告 | `/greport Alex` | 版本、会话和异常时间 |
| 发起深度检查 | `/gscan Alex` | 在线状态、采集范围及回执 |
| 手动请求游戏画面 | `/gscreen Alex 核查异常画面` | 已验证会话、截图开关、管理员权限与冷却 |
| 查看截图记录 | `/greports Alex 1` | 结果与操作时间，限制可见范围 |
| 核实封禁状态 | `/gbanlist`、`/gcheck Alex` | 一次封禁可能对应多个身份记录，`/gunban <编号>` 每次解除一条 |

`deepScanGameOnly` 默认启用，深度检查关注游戏目录与指定子目录的直接条目元数据。另行核对 `collectMachine`、`noticeEnabled`、`screenshotEnabled`。手动截图取自游戏渲染目标，可能包含聊天、菜单和叠加内容。不要公开原始报告、截图和设备标识。

跨服交换封禁清单由管理员手动执行 `/guard fence export` 与 `/guard fence import`，导入前核实来源并备份。超时或断连时先核对两端日志、网络和整合包版本。

## 保留现有身份记录

停服备份世界、模组、`voidkit/`、密钥和数据库附属文件。在隔离副本替换服务端和客户端文件，检查白名单、封禁、登录和重启。保留现有盐值与数据路径，避免改变身份匹配结果。
