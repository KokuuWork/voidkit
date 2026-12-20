# 服务器展示、聊天和菜单

`voidkit_display` 依赖 `voidkit_core`。配置在 `voidkit/display/`，称号单独放在 [`voidkit/title/`](./title.md)。用 `/vk placeholders` 核对本服实际支持的变量。菜单按钮调用的传送、经济等命令需要对应功能已安装并启用。

## 按显示位置修改

| 玩家看到的位置 | 文件与功能 ID | 调整方法 |
| --- | --- | --- |
| 多人游戏服务器列表 | `motd.json` · `motd` | 在 `variants` 里编辑每组的 `lines` 和 `weight`。`rotation` 支持固定 `fixed`、顺序 `order` 和随机 `random` |
| 按 Tab 展开的玩家列表 | `tab.json` · `tab` | 编辑 `header`、`footer`，用 `useGroupPrefix` 控制组前缀。玩家可用 `/tablinks` 查看链接 |
| 屏幕侧栏 | `scoreboard.json` · `scoreboard` | 在 `boards` 中配置 `id`、`title`、`lines`、`permission`、`priority` |
| 聊天消息 | `chat.json` · `chat-format` | 编辑 `format`、`nameHover` 和 `nameClick` |
| 自动和手动公告 | `announce.json` · `announce` | 分别调整公告样式和 `auto` 定时设置 |
| 箱子菜单 | `menu.json` · `menu` | `menus` 定义页面，`openers` 定义右键打开菜单的物品 |

修改后执行 `/vk reload`。MOTD 和 TAB 默认每 5 秒更新，侧栏默认每 2 秒更新。检查 MOTD 要回到多人游戏列表刷新。`writeServerProperties` 默认关闭。

### 让不同玩家看不同侧栏

在 `boards` 保留一块 `permission` 为空、`priority` 为 0 的公共看板。再加入下列对象，给需要的玩家授予 `voidkit.board.vip`。玩家满足多块看板时会选优先级最高的一块。

```json
{
  "id": "vip",
  "title": "&6会员信息",
  "permission": "voidkit.board.vip",
  "priority": 10,
  "lines": ["称号 %title%", "余额 %balance%"]
}
```

这里的余额来自 [Economy](./economy.md)。请用两名非 OP 玩家分别验证公共看板和会员看板，避免 OP 绕过权限造成误判。

### 让聊天显示称号

把 `chat.json` 的 `format` 设置为 `%title% &b{name} &8» &f{message}`。`{name}` 和 `{message}` 分别插入发言人和消息。默认 `nameClick` 为 `run:/tpa {name}`，使用它需要启用传送申请。

`colorEnabled` 控制彩色消息，`blockMuted` 控制禁言拦截。默认 `colorPermission` 和 `placeholderPermission` 是公开节点 `voidkit.chat.color` 和 `voidkit.chat.placeholder`。如需限制，先在权限组中添加相应拒绝节点，再用普通账号试发消息。

## 发公告

`voidkit.announce` 控制以下命令。先执行 `/announce 请在主城集合` 确认在线玩家收到消息，再配置自动播报。

- `/announce list` 查看自动公告列表。修改 `auto.messages` 后用 `/announce reload` 重读。
- `/announce auto on` 开启定时播报，`/announce auto off` 关闭。默认关闭，间隔 `auto.intervalSeconds` 为 600 秒，`auto.random` 默认开启。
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

`run:` 按玩家身份执行，`suggest:` 提供命令建议，`menu:` 打开另一页，`back` 返回，`close` 关闭。`console:` 会以控制台身份执行，仅用于服主审核过的固定操作。重载后重新打开菜单，确认按钮显示和实际命令权限都符合预期。
