# 功能生命周期与故障定位

如果一个命令在首次启动时可用，执行 `/vk reload` 后却消失，先查模块状态，再查权限和命令注册。主套件 `0.1.0-beta.8` 的相关代码位于 `core/src/main/kotlin/org/voidkit/core/`，重点看 `event/ServerLifecycle.kt`、`core/PluginRegistry.kt` 和 `feature/CoreFeature.kt`。

## 在测试服重现一次开关变化

安装 Core 和 Essentials 后，用具有 `voidkit.admin` 权限的账号执行 `/vk status` 和 `/vk features`。记下 `info` 原来的状态。以下示例假设它已开启，测试期间同一功能下的其他命令也会受影响。

| 管理员操作 | 普通玩家验证 | 预期结果 |
|---|---|---|
| `/vk features` | `/who` | `info` 为开启，拥有 `voidkit.command.info` 的玩家看到在线列表 |
| `/vk features info off` | 再试 `/who` | Voidkit 的查询命令不可用 |
| `/vk features info on` | `/tps` | 查询恢复，无需重新登录 |
| `/vk reload` | 再试 `/tps` | 功能保持开启，命令不重复注册 |

`/vk features <id> on` 和 `off` 会保存开关并执行重载。测试结束后恢复原设置。`core` 始终启用，不能用该命令关闭。控制台执行时去掉命令前的 `/`。

## 启动时在哪一步读配置

1. 加载器构造模组入口。此时注册 `Feature` 实例、`onBoot` 和 `onReloadConfig` 回调。重复的功能 ID 会记录错误，后注册的实例被忽略。
2. `ServerLifecycle.onServerAboutToStart` 建立服务端根目录下的 `voidkit/`，初始化 `ConfigFiles` 并附加服务器实例。内核配置文件是 `voidkit/core/config.json`。
3. `PluginRegistry.boot` 先运行配置钩子，再计算启用状态。`features` 中显式指定的值优先于 `defaultEnabled`。启用的功能进入 `onServerAboutToStart`。
4. 命令注册事件如果先到，内核会保存调度器，待初始化完成后再注册。服务端启动完成时，活动功能收到 `onServerStart`。

例如要关闭信息查询，可在现有配置的 `features` 对象中将 `info` 设为 `false`。下面只展示相关字段，编辑时保留文件中的其他设置。

```json
{
  "features": {
    "info": false
  }
}
```

`ConfigFiles` 的相对路径从 `voidkit/` 起算。`readExisting` 遇到缺失文件返回 `null`，解析失败会抛出异常。`load` 在读取失败后可能写入默认值。需要保留错误现场时，使用 `readExisting` 读取，校验成功后再替换内存状态。写入关键配置时检查 `saveChecked` 的布尔返回值。

## 重载期间哪些回调会执行

`/vk reload` 先读取内核配置。读取失败时命令返回失败，不继续处理各功能。成功后，注册表执行插件配置钩子，重新计算活动列表，并按前后状态调用对应方法。

| 重载前 | 重载后 | 功能回调 |
|---|---|---|
| 开 | 开 | `onReload` |
| 开 | 关 | `onServerStop` |
| 关 | 开 | `onServerAboutToStart`，随后 `onServerStart` |
| 关 | 关 | 不调用上述功能回调，来源的配置钩子仍可执行 |

命令调度器注册了所有功能的命令，根节点同时检查 `feature.enabled` 和原有的 `requires`。重载后会向在线玩家同步命令树。不要在 `onReload` 再注册一遍命令。

在 `onServerStop` 中释放定时任务、界面状态和玩家缓存。启动阶段抛出异常也可能触发清理，因此需要允许资源尚未创建。正常停服会逆序停止活动功能，随后关闭数据存储并解除服务器引用。

## 事件、线程和失败范围

- `onSecond` 在数据存储就绪时每 20 个服务端 tick 调用一次。服务器卡顿时，20 tick 可能超过一秒。实际时间到期的操作应记录时间戳。
- `PluginRegistry.dispatch` 只向启用的功能分发事件。事件处理异常会写日志。启动准备、启动或重载回调抛出异常时，注册表会停用并清理出错的功能。
- `onBoot` 或 `onReloadConfig` 抛出异常时，同一来源下的功能会标为配置加载失败。修复配置后再次执行 `/vk reload`，失败来源会重试启动配置钩子。
- 后台接口需要读取玩家或世界时，用 `VoidkitServer.onServer { ... }` 在服务端线程取值。把结果复制为字符串、数字等数据后再交给后台处理。

## 从日志定位问题

在服务端根目录运行以下命令，查看报错前后的模块名和文件路径。

```powershell
Select-String -Path .\logs\latest.log -SimpleMatch -Pattern '[CMD]','重复的功能模块','配置加载失败','重载失败','事件处理失败' -Context 1,3
```

| 现象 | 下一步检查 |
|---|---|
| `/vk features` 找不到 ID | 核对模组是否加载、入口是否调用 `PluginRegistry.register`，以及 ID 是否重复 |
| 模块开启但命令不可用 | 搜索 `[CMD]` 的同名命令警告。已有根命令会被保留，再检查执行来源和权限节点 |
| 管理员能用，普通玩家不能用 | 查看 `PublicNodes` 登记、玩家所属组和显式拒绝，参阅[权限说明](../guide/permissions.md) |
| 修改配置后数值不变 | 检查文件位置、配置钩子和 `features` 覆盖项，再看命令是否读取了启动时缓存的旧值 |

需要一个能逐步调试的例子时，可按[添加命令](./adding-a-feature.md)给读取配置、注册和执行三个位置分别设置断点。
