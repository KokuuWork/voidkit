# 版本与下载

按服务端启动日志选择对应行。Forge 与 NeoForge 使用 [Voidkit 0.1.0-beta.8](https://github.com/KokuuWork/voidkit/releases/tag/0.1.0-beta.8) 预发布版。下载 ZIP 解压，按需取用五个服务端 JAR。独立组件需另行下载。

| 服务器 | Java | 主套件 | Inspector 与 Guard | 维护状态 |
|---|---|---|---|---|
| Forge 1.20.1 | 17 | [Forge 1.20.1 ZIP](https://github.com/KokuuWork/voidkit/releases/download/0.1.0-beta.8/voidkit-0.1.0-beta.8%2Bmc1.20.1-forge.zip) | 有对应版本 | 优先维护 |
| NeoForge 1.21.1 | 21 | [NeoForge 1.21.1 ZIP](https://github.com/KokuuWork/voidkit/releases/download/0.1.0-beta.8/voidkit-0.1.0-beta.8%2Bmc1.21.1-neoforge.zip) | 有对应版本 | 优先维护 |
| Forge 1.21.1 | 21 | [Forge 1.21.1 ZIP](https://github.com/KokuuWork/voidkit/releases/download/0.1.0-beta.8/voidkit-0.1.0-beta.8%2Bmc1.21.1-forge.zip) | 有对应版本 | 兼容维护 |
| NeoForge 1.20.1 | 17 | [NeoForge 1.20.1 ZIP](https://github.com/KokuuWork/voidkit/releases/download/0.1.0-beta.8/voidkit-0.1.0-beta.8%2Bmc1.20.1-neoforge.zip) | 未提供 | 兼容维护 |
| Fabric 1.21.1 | 21 | [Fabric 1.21.1 · beta.6](https://github.com/KokuuWork/voidkit/releases/download/0.1.0-beta.6/voidkit-0.1.0-beta.6%2Bmc1.21.1-fabric.zip) | 未提供 | 暂停维护 |

**从 beta.7 升级**　这一版可以[把提示前缀换成服名](./config.md#换掉消息前面的名字)，还修复了传送请求中玩家名和提示文字被划线的问题。[上一版 beta.7](https://github.com/KokuuWork/voidkit/releases/tag/0.1.0-beta.7)保留了四个平台的原始安装包。

新服请看[中文预设](./starter.md)，升级请看[如何保留原配置](./install.md#升级已有服务器)。Fabric 与网页面板暂停维护，保留在 [0.1.0-beta.6 发布页](https://github.com/KokuuWork/voidkit/releases/tag/0.1.0-beta.6)。

## 独立组件

| 发布页 | 服务端 | 玩家客户端 |
|---|---|---|
| [Inspector 0.1.0-beta.3](https://github.com/KokuuWork/voidkit-inspector/releases/tag/0.1.0-beta.3) | Core 加 `voidkit_inspector` | 无需安装 Inspector |
| [Guard 0.1.0-beta.2](https://github.com/KokuuWork/voidkit-guard-oss/releases/tag/0.1.0-beta.2) | Core 加 `voidkit_guard` | 启用校验时装匹配的 `voidkit_guard_client` |

两项独立组件均按文件名中的 `+mc版本-加载器` 选择。模组容器兼容范围以[实测清单](../audit/containers.md)为准。已有管理平台可查阅 [Hub 部署说明](../panel/)，Hub 暂停维护。

先阅读[安装与升级](./install.md)。本轮变化和验证范围见[发布说明](../release/mcmod-publish.md)。
