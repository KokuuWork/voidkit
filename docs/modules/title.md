# 佩戴和管理称号

想让玩家名字旁显示“萌新”，让玩家输入 `/vtitle set newbie`，再发一句聊天消息看效果。服主也可以给建筑师单独发称号，或允许指定玩家自己写称号。

安装内核 `voidkit_core` 和展示包 `voidkit_display` 即可使用称号功能 `titles`。玩家默认拥有入口权限 `voidkit.command.title`。要用下面的命令按组授权，还要安装基础命令包 `voidkit_essentials` 并开启[权限管理](./perm.md)。

## 玩家换称号

1. 输入 `/vtitle` 打开选择界面，或用 `/vtitle list` 看文字列表。
2. 输入 `/vtitle set newbie` 佩戴初始的“萌新”称号。命令使用配置中的 ID，显示文字可以另行修改。
3. 在聊天中发一句话，检查名字旁的称号。输入 `/vtitle clear` 卸下称号。

优先使用 `/vtitle`。仅当服务器没有占用 `/title` 时，模组才会注册该别名。

## 给个人或整组玩家发称号

默认称号有 `newbie`、`vip`、`builder`、`admin`。后三个分别检查 `voidkit.title.vip`、`voidkit.title.builder`、`voidkit.title.admin`。组名和称号 ID 相同也需要授予相应节点。

管理员可给 Alex 单独授权，或者给已经存在的组授权。

```text
/perm user Alex add voidkit.title.builder
/perm group vip add voidkit.title.vip
```

让 Alex 执行 `/vtitle set builder`，再用 `/perm check voidkit.title.builder` 核实来源。撤销个人授权用 `/perm user Alex del voidkit.title.builder`。如果仍能使用，检查玩家的其他组和 OP 身份。

## 自定义文字

管理员执行 `/perm user Alex add voidkit.title.custom` 后，Alex 可以输入 `/vtitle custom 探险家`。用 `/vtitle custom clear` 清除自定义文字。有效的自定义文字优先显示。

要限制玩家能写什么，打开 `voidkit/title/titles.json`，找到 `custom`。

- 自定义称号默认开启（`enabled`），所需权限填在 `permission` 中。
- 长度上限（`maxLength`）默认 8 格，常见汉字每个占 2 格。输入被拒时先试三个汉字，再检查长度和允许的字符（`allowedPattern`）。
- 默认不允许玩家自行加颜色（`allowColors`），默认颜色代码（`colorCode`）为 `&f`。

## 新增固定称号

要增加“向导”，把下面的 `guide` 条目加入同一文件的 `titles` 对象，保留现有称号。用 `weight` 调整排序，在 `icon` 填物品注册 ID。如果所有玩家都能佩戴，把 `permission` 留空即可。

```json
{
  "guide": {
    "display": "&b[向导]",
    "description": "带领新玩家熟悉主城",
    "permission": "voidkit.title.guide",
    "weight": 20,
    "icon": "minecraft:compass"
  }
}
```

执行 `/vk reload`，授权 `voidkit.title.guide` 后用 `/vtitle set guide` 验证。若界面已选中但聊天看不到，请检查[聊天格式](./display.md)是否包含 `%title%`。
