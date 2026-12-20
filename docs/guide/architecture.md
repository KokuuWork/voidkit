# 每个模组负责什么

## 从文件找到功能

`mods/` 决定服务器加载哪些模块，`/vk features` 列出已注册的功能及其开关，`voidkit/` 保存配置和运行数据。一个 JAR 可以登记多项功能，一个功能也可以使用单独的数据目录。

| 要调整的内容 | 所属 JAR | 从哪里入手 |
|---|---|---|
| 全局开关与玩家档案 | `voidkit_core` | [核心](../modules/core.md) |
| 传送、家、权限与余额 | `voidkit_essentials` | [基础命令](../modules/essentials.md) · [授权](../modules/perm.md) · [账目](../modules/economy.md) |
| 菜单、聊天、称号与公告 | `voidkit_display` | [显示](../modules/display.md) · [称号](../modules/title.md) |
| 清扫和性能检查 | `voidkit_utility` | [运维](../modules/utility.md) |
| HTTP 管理接口 | `voidkit_web` | [接口与鉴权](../modules/web.md) |

## 排查一次权限问题

例如「能看记录，却看不到库存」。先在 `/vk features` 确认 `inspector`，用 `/coi here` 指向一个已加载的普通木桶，然后核对 `voidkit.inspector` 和 `voidkit.inspector.contents`。最后检查[容器类型和过滤规则](../audit/containers.md)。无需重装主套件或删除数据库。

## 改完需要重启吗

支持重载的开关和文案可按[配置说明](./config.md)调整。更换 JAR、数据库路径或网络监听设置时安排停服。独立组件的数据库要和世界一起备份。开发入口见[源码结构](../dev/)。
