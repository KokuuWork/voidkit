# 常见问题

## 控制台显示已启动，为什么没有命令？

先在服务端控制台输入 `vk features`。找不到 `vk` 时检查 Core 的版本、加载器和启动日志中的首个加载失败原因。能看到功能但玩家无法使用，检查功能开关与[玩家权限](./permissions.md)。游戏内命令带斜杠，控制台省略斜杠。

## Forge 1.20.1 提示找不到数据包怎么办？

如果日志中只有 `Missing metadata in pack mod:voidkit_` 或 `Missing data pack mod:voidkit_` 开头的提示，先等控制台出现 `Done`，再用 `vk features` 核对需要的功能。部分模组没有附带数据包说明文件，本次测试中出现这些提示后，命令和旧记录仍能正常读取。不要为消除提示删除世界或数据库。

如果没有启动完成、命令无法使用，或报错涉及其他数据包，先保留日志和备份，检查第一条加载错误及对应的模组版本。

## 我想去对方那里，怎么把对方传过来了？

`/tpa Alex` 请求去 Alex 身边，`/tpahere Alex` 邀请 Alex 来你身边。管理员直接传送分别用 `/tpo Alex`、`/tphere Alex`。有其他传送模组时，先核对实际响应该命令的模块。见[命令速查](./commands.md)。

## 右键钻石桶只显示放置和破坏怎么办？

`/coi off` 后开桶，放入测试物品，关桶再对准它执行 `/coi here`。第 2 格查看当前库存，第 3、4 格查取出与放入。检查 [Inspector 版本和容器类型](../audit/containers.md)。升级前缺失的存取记录无法事后重建。

## 为什么物品还有英文？

检查查看者客户端的语言、资源包和对应模组是否提供翻译。查询结果按客户端翻译显示，原始 ID 用于过滤和区分同名物品。控制台保留 ID，便于排障和复制命令。

## 登录超时或提示模组不匹配怎么办？

核对服务端和客户端的 Minecraft、加载器及依赖版本。启用 Guard 时检查双方文件和 `/guard status`。记录同一时间段的客户端与服务端日志，区分进服校验失败、网络超时和客户端渲染崩溃。仅凭超时或 GLFW 报错无法判断责任模组。

## 升级后找不到余额或记录怎么办？

暂停写入，确认启动工作目录、数据库路径、玩家 UUID 和认证模式。切勿把新生成的空文件覆盖到备份。先按[升级检查表](./install.md#升级已有服务器)在副本验证。

反馈时提供加载器完整版本、文件名、复现步骤和脱敏日志。请勿上传完整数据库、玩家截图、访问令牌或设备标识。[主项目反馈](https://github.com/KokuuWork/voidkit/issues) · [Inspector 反馈](https://github.com/KokuuWork/voidkit-inspector/issues) · [Guard 反馈](https://github.com/KokuuWork/voidkit-guard-oss/issues)
