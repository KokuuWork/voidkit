# 设置记分板、玩家列表、聊天和菜单

想改屏幕右侧的文字，先找记分板。想改按下 Tab 键后看到的欢迎语，先找玩家列表。玩家进服前在多人游戏列表里看到的服务器简介，还有单独的设置。

**新手教程**　[第一次开服](../guide/starter.md) · [设置记分板](../guide/scoreboard.md) · [设置玩家列表](../guide/tab.md)

安装内核 `voidkit_core` 和展示包 `voidkit_display` 后，在 `voidkit/display/` 目录找下表对应的文件。[称号配置](./title.md)单独放在 `voidkit/title/`。在游戏内输入 `/vk placeholders` 可查看本服支持的占位符。菜单里要用传送或交易命令，还要安装并开启对应功能。

## 我想改的文字在哪个文件里

| 玩家看到的位置 | 文件与功能 ID | 调整方法 |
| --- | --- | --- |
| 多人游戏列表里的服务器简介 | `motd.json` · `motd` | 在 `variants` 里设置每组文字 `lines` 和权重 `weight`。用 `rotation` 选择固定 `fixed`、顺序 `order` 或随机 `random` |
| 按 Tab 展开的玩家列表 | `tab.json` · `tab` | 编辑 `header`、`footer`，用 `useGroupPrefix` 控制组前缀。玩家可用 `/tablinks` 查看链接 |
| 屏幕右侧的记分板 | `scoreboard.json` · `scoreboard` | 在 `boards` 中设置名称 `id`、标题 `title`、正文 `lines`、权限 `permission` 和优先级 `priority` |
| 聊天消息 | `chat.json` · `chat-format` | 编辑 `format`、`nameHover` 和 `nameClick` |
| 自动和手动公告 | `announce.json` · `announce` | 分别调整公告样式和 `auto` 定时设置 |
| 箱子菜单 | `menu.json` · `menu` | 在 `menus` 里编辑页面，在 `openers` 里指定右键打开菜单的物品 |

保存后执行 `/vk reload`。记分板默认每 2 秒更新，玩家列表和服务器简介默认每 5 秒更新。要看简介的变化，请回到多人游戏列表刷新。默认不会把简介写入服务器属性文件（`writeServerProperties` 关闭）。

### 给会员显示不同的记分板

先在 `boards` 数组里保留一块公共记分板，把权限 `permission` 留空、优先级 `priority` 设为 0。再把下面的会员记分板加进同一个数组，两项之间用英文逗号隔开。玩家能看到多块记分板时，服务器会选优先级最高的一块。

```json
{
  "id": "vip",
  "title": "&6会员信息",
  "permission": "voidkit.board.vip",
  "priority": 10,
  "lines": ["称号 %title%", "余额 %balance%"]
}
```

示例中的称号来自[称号功能](./title.md)，余额来自[经济功能](./economy.md)。如果没开经济功能，可删去余额这一行。

要试效果，先开启[权限管理](./perm.md)，执行 `/perm user Alex add voidkit.board.vip` 和 `/vk reload`。让 Alex 和另一位没有该权限的普通玩家分别进服。Alex 应看到“会员信息”，另一位应看到公共记分板。测试账号都不要设为管理员，以免绕过权限检查。

### 让聊天显示称号

把 `chat.json` 的 `format` 设置为 `%title% &b{name} &8» &f{message}`。其中，发言人名字用 `{name}` 表示，消息内容用 `{message}` 表示。点击名字默认会发起传送申请（`nameClick` 为 `run:/tpa {name}`），需要开启传送申请功能。

在 `colorEnabled` 中选择是否允许彩色消息，用 `blockMuted` 控制禁言拦截。默认所有玩家都能使用聊天颜色（`colorPermission` 对应 `voidkit.chat.color`）和占位符（`placeholderPermission` 对应 `voidkit.chat.placeholder`）。如需限制，请在对应权限组中添加拒绝规则，再用普通账号试发消息。

## 发公告

发公告和管理自动播报都需要 `voidkit.announce`。先执行 `/announce 请在主城集合`，确认在线玩家收到消息，再配置自动播报。

- 用 `/announce list` 查看自动公告列表。修改 `auto.messages` 后用 `/announce reload` 重读。
- 用 `/announce auto on` 开启定时播报，用 `/announce auto off` 关闭。默认关闭，播报间隔（`auto.intervalSeconds`）为 600 秒，默认随机选取消息（`auto.random`）。
- 手动公告可配置 `prefix`、`header`、`footer`、`sound` 和 `channel`。自动公告另有 `auto.channel`。

## 打开和维护菜单

玩家用 `/menu` 打开 `main`，也能用 `/menu main` 指定页面。默认入口权限 `voidkit.menu.use` 公开。默认配置还将时钟设为主菜单入口。管理员或拥有 `voidkit.menu` 的玩家可用 `/menu list`、`/menu reload` 和 `/menu open Alex main`。

在 `menus.main.items` 里选择一个空槽位，加入按钮。以下片段使用槽位 13。

```json
{
  "13": {
    "icon": "minecraft:compass",
    "name": "&a返回主城",
    "action": "run:/spawn",
    "permission": "voidkit.command.spawn"
  }
}
```

选择按钮动作时，先想清楚谁来执行命令。

- 让玩家自己执行命令用 `run:`，只想把命令填入聊天框供玩家编辑用 `suggest:`。
- 打开另一页用 `menu:`，返回上一页用 `back`，关闭菜单用 `close`。
- **使用 `console:` 会以控制台身份执行命令。** 只用它执行服主审核过的固定操作。

重载后重新打开菜单，用普通玩家账号检查按钮是否可见，点击后能否按预期执行。
