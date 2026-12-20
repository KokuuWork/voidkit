# 给聊天和界面加颜色、变量和按钮

想让玩家看见自己的名字和在线人数，可以在显示文字中写 `&a欢迎 %player%&r，当前在线 %online% 人`。当 Alex 登录、全服有 8 人时，Alex 会看到「欢迎 Alex，当前在线 8 人」。`&a` 把欢迎语变成绿色，`&r` 恢复默认样式。

第一次设置服务器可以先看[新手入门](./starter.md)。要把文字放到屏幕右侧，见[设置记分板](./scoreboard.md)。要在按下 Tab 键时显示，见[设置玩家列表](./tab.md)。

主套件 0.1.0-beta.8 的展示配置位于 `voidkit/display/`。以下示例采用 JSON 格式。先备份文件，把示例中需要的字段合入原有配置，保留其他设置。管理员在游戏里执行 `/vk reload` 后检查效果。

## 给聊天名字加悬停和传送请求

将以下字段写入 `chat.json`。玩家发言时显示权限组前缀、称号和名字。点击名字会向发言者发送传送请求，对方仍要接受。

```json
{
  "enabled": true,
  "format": "%prefix% %title%&b{name}&r &8» &f{message}",
  "nameHoverEnabled": true,
  "nameHover": ["&f%player%", "&7世界 %world%", "&7等级 %level%"],
  "nameClick": "run:/tpa {name}",
  "colorEnabled": true,
  "colorPermission": "voidkit.chat.color",
  "placeholderPermission": "voidkit.chat.placeholder",
  "blockMuted": true
}
```

请两名玩家验证。一人发言，另一人打开聊天栏，悬停查看名字，再单击并确认对方收到请求。只想让命令进入输入框时，把 `nameClick` 改为 `suggest:/tpa {name}`。关闭点击可设为空字符串。

| 聊天模板记号 | 含义 |
|---|---|
| `{message}` | 插入发言正文，建议只写一次 |
| `{name}` | 发言者名字。在正文前后或多次出现时，每一处均应用名字交互 |
| `{prefix}`、`{suffix}`、`{group}` | 权限前缀、后缀、主组名 |
| `{world}` | 维度路径。需要配置中的中文名时用 `%world%` |

模板中的变量由服务器解析。玩家在正文中使用颜色需要 `colorEnabled` 和对应权限，使用变量需要 `placeholderPermission` 指定的权限。普通玩家输入的点击标记不会自动变成命令按钮。

## 改变文字颜色和样式

```text
&0黑  &1深蓝  &2深绿  &3深青  &4深红  &5深紫  &6金  &7灰
&8深灰  &9蓝  &a绿  &b青  &c红  &d粉  &e黄  &f白
&l粗体  &o斜体  &n下划线  &m删除线  &k随机字符  &r重置
```

例如 `&6&l集市&r &7输入 &f/warp market` 会突出「集市」。称号或前缀带颜色时，在后面加 `&r` 可以避免样式延续到正文。

## 用变量显示玩家和服务器信息

**变量**是显示时会换成实际内容的标记。例如 `%player%` 会换成当前玩家名，`%online%` 会换成在线人数。两边的百分号都要保留。

管理员用 `/vk placeholders` 查看当前服务器已注册的变量。服务器列表的介绍文字没有对应的玩家，建议只使用第一组变量。

| 可用于服务器信息 | 输出 |
|---|---|
| `%online%`、`%max%` | 当前在线人数、人数上限 |
| `%tps%`、`%uptime%` | TPS、开服时长 |
| `%date%`、`%time%` | 服务器日期和时间 |

| 需要玩家信息 | 输出 |
|---|---|
| `%player%`、`%uuid%` | 玩家名、UUID |
| `%world%` | 显示 `worldNames` 配置的世界名，详见[给世界起中文名](./config.md#给世界起中文名) |
| `%x%`、`%y%`、`%z%` | 方块坐标，公开模板中使用会透露位置 |
| `%group%`、`%prefix%` | 主组名、显示前缀。最高权重组可能与主组不同 |
| `%title%` | 当前显示的称号，需要称号功能 |
| `%level%`、`%food%` | 经验等级、饱食度 |
| `%health%`、`%max_health%` | 当前生命值、最大生命值 |
| `%ping%`、`%playtime%`、`%homes%` | 网络延迟（毫秒）、累计在线时间、家的数量 |

若变量原样出现，检查两边的百分号、拼写、变量是否已注册，以及当前位置能否取得玩家信息。

## 在聊天栏使用可点击文本

支持交互的消息可写 `[文字](动作 "悬停说明")`。悬停说明可省略。以下是直接写在文本里的形式。

```text
[回城](run:/spawn "回到出生点")
[填写传送请求](suggest:/tpa Alex)
[打开网站](url:https://example.org/)
[复制地址](copy:play.example.org)
```

`run` 以点击者身份执行，仍需命令权限。`suggest` 等待玩家确认发送，适合需要修改参数的操作。`url` 打开网页，`copy` 复制文本。JSON 字符串里的双引号要转义。

### 给玩家列表加上回城按钮

将以下字段合入 `tab.json`。按 Tab 键查看人数与延迟，执行 `/tablinks` 在聊天栏使用链接。

```json
{
  "header": ["&b在线 %online%/%max%", "&7延迟 %ping% ms"],
  "footer": ["[&a回城](run:/spawn \"返回出生点\")  [&b菜单](run:/menu)"],
  "updateSeconds": 5,
  "useGroupPrefix": true
}
```

服务器列表里的介绍文字（MOTD）、记分板行和动作栏用于展示，请直接写命令提示。公告需要点击时使用聊天通道。菜单图标要在菜单配置中设置动作。

### 给菜单加一个回城按钮

将 `travel` 加入 `menu.json` 的 `menus` 对象，保留已有菜单。槽位就是菜单里的格子，编号从 0 开始，一行有 9 格，`4` 是第一行中央。

```json
{
  "menus": {
    "travel": {
      "title": "&8旅行",
      "rows": 1,
      "items": {
        "4": {
          "icon": "minecraft:compass",
          "name": "&a回城",
          "lore": ["&7当前位置 %world%", "&7点击回到出生点"],
          "action": "run:/spawn",
          "permission": "voidkit.command.spawn"
        }
      }
    }
  }
}
```

管理员执行 `/menu reload` 和 `/menu list`，再请有 `voidkit.menu.use` 的玩家执行 `/menu travel`。如果能打开但无法回城，检查按钮的 `permission`、出生点和传送冷却。更多操作见[命令速查](./commands.md)与[权限参考](./permissions.md)。
