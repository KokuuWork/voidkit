# 自定义侧边记分板

想让玩家在屏幕右侧随时看到自己的名字、所在世界和在线人数，改这里就够了。只在按住 Tab 键时出现的名单请看[设置玩家列表](./tab.md)。

先安装核心包 `voidkit_core` 和展示包 `voidkit_display`。新服已经有一套中文记分板，**只想改服名时，打开 `voidkit/display/scoreboard.json`，搜索「我的服务器」，换成自己的服名即可。** 保存后在游戏里输入 `/vk reload`。

## 预览并下载

改服名、选颜色、勾选想显示的行。下方工具在你的浏览器中生成一套所有玩家都能看的记分板，无需连接服务器。

<script setup>
import BoardPreview from '../.vuepress/BoardPreview.vue'
</script>

<BoardPreview />

**已有服务器请先备份原文件。** 下载的文件只包含一套记分板。已有多套记分板时，建议只把想要的标题和行复制到对应位置，保留原权限和优先级。

## 换成自己喜欢的内容

1. 进入服务端文件夹，依次打开 `voidkit`、`display`。把 `scoreboard.json` 复制到备份目录。
2. 新服可把下载的文件放在这里，或参考下方完整示例。Windows 隐藏扩展名时，注意文件结尾只能有一个 `.json`。
3. 用管理员账号执行 `/vk reload`，等两秒，再让一位普通玩家看看屏幕右侧。

```json
{
  "enabled": true,
  "updateSeconds": 2,
  "boards": [
    {
      "id": "default",
      "title": "&b&l星河生存服",
      "lines": [
        "&7玩家  &f%player%",
        "&7世界  &a%world%",
        "&7等级  &e%level%",
        "&7在线  &f%online% &7/ &f%max%",
        "&7延迟  &f%ping% 毫秒"
      ],
      "permission": "",
      "priority": 0
    }
  ]
}
```

| 想改什么 | 怎么改 |
|---|---|
| 改名字和颜色 | 找到 `title`。`&b` 是天蓝色，`&l` 是粗体，换成 `&6&l` 就是金色粗体 |
| 增加一行 | 在 `lines` 中添加一行带英文双引号的文字，相邻两行之间有英文逗号，最后一行末尾没有逗号 |
| 删掉延迟 | 删除延迟这一行，再删掉上一行末尾多出来的逗号 |
| 调整顺序 | 把想优先看到的一行移到前面。标题单独计算，正文建议控制在 15 行内 |
| 降低刷新频率 | `updateSeconds` 是两次更新之间的秒数，把 `2` 改成 `5` 就是每五秒更新一次 |

## 添加余额和游玩时长

已安装基础命令包 `voidkit_essentials` 并开启经济功能时，先执行 `/balance` 看自己的余额。把上例中 `lines` 的方括号和里面的文字换成下面这段，保留原来方括号后面的逗号。

```json
[
  "&7玩家  &f%player%",
  "&7余额  &6%balance%",
  "&7游玩时长  &f%playtime%"
]
```

两个百分号之间的名字告诉服务器要填入什么数据。每名玩家看到自己的信息。用 `/vk placeholders` 查看本服支持的写法，还可以[给世界起中文名](./config.md#给世界起中文名)或[查颜色对照表](./text.md)。

## 让不同玩家看到不同内容

例如普通玩家看在线人数，建筑组多看一行所在世界。这里准备两套，服务器会在玩家有权查看的记分板中，选 `priority` 数字最大的那套。保留 `permission` 为空的普通版，避免其他玩家没有内容可看。

```json
{
  "enabled": true,
  "updateSeconds": 2,
  "boards": [
    {
      "id": "default",
      "title": "&b星河生存服",
      "lines": ["&f在线人数 &a%online%"],
      "permission": "",
      "priority": 0
    },
    {
      "id": "builders",
      "title": "&6建筑组",
      "lines": ["&f在线人数 &a%online%", "&f当前世界 &b%world%"],
      "permission": "example.board.build",
      "priority": 10
    }
  ]
}
```

先保存并重载。已启用内置权限时，管理员执行 `/perm user Alex add example.board.build`，把 `Alex` 换成实际玩家名。让这名玩家和另一名普通玩家对照标题。撤销本次测试授权用 `/perm user Alex del example.board.build`。管理员可能直接通过权限检查，请用非管理员账号测试。

## 没有显示怎么办

- 用 `/vk features` 找 `scoreboard`。找不到时检查展示包，已关闭时可用 `/vk features scoreboard on` 开启。想隐藏它用 `/vk features scoreboard off`。
- 只有个别玩家看不到时，检查是否至少有一套允许该玩家查看。显示英文变量时，核对拼写和对应功能是否已加载。
- 其他模组也在控制右侧栏时，先在测试服单独启用一套确认。记分板只显示文字，点击操作请用[菜单](../modules/display.md)。
- 提示配置错误时，检查英文引号、括号和逗号。仍无法恢复就把备份放回原路径，再执行 `/vk reload`。
