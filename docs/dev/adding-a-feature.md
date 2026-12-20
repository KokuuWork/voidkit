# 给 Essentials 添加一条命令

先在测试服执行 `/who`。这条命令由 `InfoFeature.kt` 注册，检查 `voidkit.command.info` 后显示在线玩家。下面沿用它的注册方式，写一个只回显配置文字的本地练习。`/vkhello`、`demo-hello` 和 `example.hello` 都由示例创建，发布包没有这些名称。

只想调整已发布命令的服主可以直接查[命令速查](../guide/commands.md)和[权限设置](../guide/permissions.md)。

## 1. 选定代码位置

在 `essentials/src/main/kotlin/org/voidkit/essentials/` 下新增 `HelloFeature.kt`，与 `InfoFeature.kt` 同级。`essentials/build.gradle` 已经依赖 `project(':core')`，本例复用现有加载器入口。

```kotlin
package org.voidkit.essentials

import com.mojang.brigadier.CommandDispatcher
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import org.voidkit.core.api.Feature
import org.voidkit.core.api.PublicNodes
import org.voidkit.core.api.VoidkitServices
import org.voidkit.core.util.ConfigFiles
import org.voidkit.core.util.Msg

class HelloFeature : Feature() {
    override val id = "demo-hello"
    override val displayName = "问候示例"
    private val node = "example.hello"
    private val file = "essentials/demo-hello.json"
    private var greeting = "欢迎来到测试服"

    class Settings {
        var message: String? = "欢迎来到测试服"
    }

    fun readSettings() {
        val next = ConfigFiles.readExisting(file, Settings::class.java)
            ?: Settings().also {
                check(ConfigFiles.saveChecked(file, it, emptyMap()))
            }
        val text = next.message?.trim().orEmpty()
        require(text.isNotEmpty()) { "问候文字不能为空" }
        greeting = text
    }

    override fun registerCommands(dispatcher: CommandDispatcher<CommandSourceStack>) {
        PublicNodes.register(node)
        dispatcher.register(
            Commands.literal("vkhello")
                .requires { VoidkitServices.permission().has(it, node) }
                .executes {
                    Msg.info(it.source, greeting)
                    1
                }
        )
    }
}
```

`Commands.literal` 只写命令名。`Msg.info` 的 `CommandSourceStack` 重载可向玩家和控制台回复。若命令依赖玩家位置，照 `InfoFeature` 的 `/playtime` 写法，在 `requires` 里先检查 `it.player != null`，再在执行体使用 `it.source.playerOrException`。

## 2. 注册功能和配置

打开同目录的 `VoidkitEssentials.kt`。在现有 `init` 内，紧接 `PluginRegistry.register(InfoFeature(), MODID)` 后插入以下四行。沿用文件已有的 `PluginRegistry` 导入。

```kotlin
val hello = HelloFeature()
PluginRegistry.register(hello, MODID)
PluginRegistry.onBoot(MODID) { hello.readSettings() }
PluginRegistry.onReloadConfig(MODID) { hello.readSettings() }
```

三个注册点使用同一个实例，命令才能读到更新后的文字。`MODID` 是 `voidkit_essentials`，用于跟踪配置来源。`demo-hello` 则是全局唯一的功能 ID，供 `/vk features` 使用。

示例将配置错误交给内核处理。同一来源的配置钩子失败会影响这个来源下的其他功能，因此请在隔离测试服练习。若问候语属于可选设置，可在读取处单独处理错误，记录文件名并保留上一次有效文字。

## 3. 编译并检查首次启动

在 NeoForge 1.21.1 源码根目录执行以下 PowerShell 命令。

```powershell
.\gradlew.bat :essentials:compileKotlin :essentials:test :essentials:jar
jar tf .\essentials\build\libs\voidkit_essentials-0.1.0-beta.6+mc1.21.1-neoforge.jar |
    Select-String 'HelloFeature'
```

确认能找到 `HelloFeature.class`。停服后在测试服替换 Essentials，保留同版本 Core，启动后用管理员账号执行 `/vk features`。列表中应出现 `demo-hello`。普通玩家输入 `/vkhello` 应收到默认问候。

## 4. 修改配置并验证权限

打开服务端根目录下的 `voidkit/essentials/demo-hello.json`，写入以下内容。

```json
{
  "message": "今晚八点在出生点集合"
}
```

管理员执行 `/vk reload`，普通玩家重新执行 `/vkhello`，应看到新文字。随后让管理员依次执行以下命令，在每次切换后让普通玩家重试。

```text
/vk features demo-hello off
/vk features demo-hello on
```

关闭后命令应不可用，重新开启后应返回刚才设置的文字。`PublicNodes.register` 将节点登记为默认公开。要验证显式拒绝，可在测试组配置 `-example.hello`，让没有管理员权限的组员重试。权限配置位置见[权限模块](../modules/perm.md)。

## 换成管理命令时要改什么

普通查询与敏感信息应分别授权。`InfoFeature.kt` 为 `/whois <玩家>` 单独检查 `voidkit.command.whois`，因为结果包含 IP 记录。照此设计管理命令时，移除示例的公开登记，引入 `org.voidkit.core.api.CommandPerms`，并把权限判断改成下面这一行。

```kotlin
.requires { CommandPerms.admin(it, "example.hello.manage") }
```

这个判断允许管理员或具有专属节点的来源执行。验证时分别用普通玩家、只授予专属节点的玩家和管理员测试。若命令一直没有出现，按[命令注册与重载排错](./core-hardening.md)检查重名、配置和启用状态。
