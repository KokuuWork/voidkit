# 第一次开服就这样配

第一次装 Voidkit，可以先让玩家进服看见中文服名和记分板，再试试设家和回家。**不需要从头写配置文件。** 本页介绍主套件 0.1.0-beta.8 新服的默认设置。

## 先选三个文件

从[版本下载](./versions.md)选择和服务器匹配的压缩包。解压后，把文件名以下列文字开头的三个文件放进服务端 `mods` 文件夹。

| 文件用途 | 找哪个文件 |
|---|---|
| 让整套功能运行，保存玩家资料 | `voidkit_core` |
| 设家、传送、分组、管理金币 | `voidkit_essentials` |
| 显示服名、玩家列表、记分板、聊天和称号 | `voidkit_display` |

先用这三个包就可以开始。想用[清扫和回收箱](../modules/utility.md)再加 `voidkit_utility`。只在游戏里管理服务器，可以跳过网页接口。

## 把服名换成自己的

先正常开服一次。和 `mods` 同一级的 `voidkit` 文件夹里会出现 `display`。打开这个文件夹，分别在下面三个文件中搜索「我的服务器」。例如改成「星河生存服」，保留前面的 `&b&l` 和两边的英文双引号。

| 玩家在哪里看到 | 修改哪个文件 | 怎么检查 |
|---|---|---|
| 加入前的多人游戏服务器列表 | `motd.json` | 刷新服务器列表 |
| 按住 Tab 键的玩家名单 | [tab.json](./tab.md) | 查看上方服名和下方延迟 |
| 游戏画面右侧的记分板 | [scoreboard.json](./scoreboard.md) | 查看玩家名、世界、等级、在线人数和延迟 |

改之前先备份。保存后，管理员在游戏里输入 `/vk reload`。想自己勾选显示内容可以直接用[记分板预览工具](./scoreboard.md#预览并下载)。

想把余额提示前面的 `[Voidkit]` 也换成服名？打开 `voidkit/core/config.json`，按[图文教程](./config.md#换掉消息前面的名字)修改 `messagePrefix`，保存并重载后用 `/balance` 检查。

## 普通玩家可以做什么

新服的普通玩家组叫 `default`，显示前缀为「玩家」。下面十项日常权限已经写在 `voidkit/perm/groups.json` 中。某一功能需要对应的模块已经安装并开启。

| 用途 | 玩家可以试试 | 权限名称 |
|---|---|---|
| 回出生点 | `/spawn` | `voidkit.command.spawn` |
| 设家和回家 | `/sethome base`、`/home base` | `voidkit.command.home` |
| 请求去朋友身边 | `/tpa Alex` | `voidkit.command.tpa` |
| 回到上次记录的位置 | `/back` | `voidkit.command.back` |
| 查看公共传送点 | `/warps` | `voidkit.command.warp` |
| 查看在线玩家 | `/who` | `voidkit.command.info` |
| 打开主菜单 | `/menu` | `voidkit.menu.use` |
| 查看称号 | `/vtitle` | `voidkit.command.title` |
| 查看自己的余额 | `/balance` | `voidkit.economy.balance` |
| 查看回收箱 | `/trash` | `voidkit.clearlag.trash` |

这些日常权限在之前的版本中已默认公开。还有一些命令也默认公开，详见[全部权限说明](./permissions.md)。如果要禁止某项公开权限，需要明确拒绝它，例如 `/perm user Alex add -voidkit.command.tpa`。删掉这条拒绝规则用 `/perm user Alex del -voidkit.command.tpa`。

会员组 `vip` 继承普通组，并配置了 10 个家的额度。管理组 `admin` 拥有全部权限，新玩家不会自动加入管理组。查他人库存、回档、清库和封禁都不在普通组的预设中。

## 已有服务器怎么升级

保留服务器原来的 `voidkit/` 文件夹。**升级只换选中的模组文件**，不要把其他服务器的配置目录复制进来。已经设置过的记分板、玩家列表、组权限和自定义前缀会继续沿用，想用新样式可参考教程单独修改。

先在备份副本里验证。用普通玩家核对余额和家，检查已禁用的命令仍然不能用，再用管理员检查记录。遇到读档报错，先停止写入并检查原文件，详见[升级与恢复](./install.md#升级已有服务器)。
