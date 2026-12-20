# Voidkit 二次开发指南

本指南以主套件 `0.1.0-beta.8` 为准。准备开服的服主请按[安装指南](../guide/install.md)选择与 Minecraft 和加载器匹配的发布包，解压后把需要的模组放进服务端 `mods/`。只改权限、指令开关或提示文字时，先看[配置说明](../guide/config.md)和[权限节点](../guide/permissions.md)，无需安装开发工具。

修改 Kotlin 源码的开发者可以先构建原样代码，在测试服确认命令可用，再做一次小改动。下文使用 Windows PowerShell，命令在对应源码根目录执行。

## 先找到负责这项功能的项目

根目录 `settings.gradle` 列出了五个子项目。Kotlin 文件从各项目的 `src/main/kotlin/org/voidkit/` 开始找。

| 子项目 | 模组 ID | 常见改动与入口 |
|---|---|---|
| `core` | `voidkit_core` | `core/api/Feature.kt` 定义回调，`core/core/PluginRegistry.kt` 管理注册与重载，`core/feature/CoreFeature.kt` 提供 `/vk` |
| `essentials` | `voidkit_essentials` | `essentials/` 负责家、传送和管理命令，`perm/` 负责权限，`economy/` 负责余额和估价 |
| `display` | `voidkit_display` | `display/` 负责聊天、菜单和记分板，`title/` 负责称号 |
| `utility` | `voidkit_utility` | `utility/VoidkitUtility.kt` 注册清理与性能功能 |
| `web` | `voidkit_web` | `web/VoidkitWeb.kt` 注册远程 API，检查 HTTP 服务时从这里进入 |

安装任一功能模组时保留匹配的 `voidkit_core`。例如开发 `/home` 只需在基础测试服装入 Core 和 Essentials。`homes` 是功能 ID，`voidkit.command.home` 是权限节点，两者分别控制整项功能和具体玩家的使用权。

Inspector `0.1.0-beta.3` 和 Guard `0.1.0-beta.2` 独立发布，主项目的 `bundleZip` 不包含它们。需要检查容器审计时见[跨平台验证](./porting.md)。

## 构建 NeoForge 1.21.1

准备 JDK 21，确认当前目录有 `gradlew.bat` 和 `settings.gradle`。项目关闭了工具链自动下载。若 Gradle 找不到 JDK，先核对 `JAVA_HOME` 与 `gradle.properties` 中的 `org.gradle.java.installations.paths` 是否指向本机实际安装目录。

```powershell
java -version
.\gradlew.bat --version
.\gradlew.bat projects
.\gradlew.bat :core:test :essentials:test
.\gradlew.bat build bundleZip
Get-ChildItem .\build\dist
```

`projects` 应列出表中的五个子项目。第一次运行需要获取 Gradle 和构建依赖。下载失败时先查看报错中的仓库地址及网络设置。Linux 或 macOS 下可用 `./gradlew` 执行同名任务。Forge 两条源码线的工具链和参数见[移植与构建](./porting.md)。

只改了一条 Essentials 命令时，可以先缩小验证范围。

```powershell
.\gradlew.bat :essentials:compileKotlin :essentials:test :essentials:jar
Get-ChildItem .\essentials\build\libs
```

单元测试报告在 `essentials/build/reports/tests/test/index.html`。完整构建的压缩包为 `build/dist/voidkit-0.1.0-beta.8+mc1.21.1-neoforge.zip`。用 JDK 自带的工具检查压缩包内容。

```powershell
jar tf .\build\dist\voidkit-0.1.0-beta.8+mc1.21.1-neoforge.zip
```

## 在测试服确认改动

1. 单独准备同版本测试服和空白世界。停服后放入这次构建的模组，每个模组 ID 只保留一份。代码更新后重启测试服。
2. 用具有 `voidkit.admin` 权限的账号在游戏内执行以下命令。服务端控制台输入时去掉开头的 `/`。

```text
/vk status
/vk features
/vk placeholders
```

3. 核对已启用数量、目标功能 ID 和变量列表。装有 Essentials 且 `info` 开启时，再让普通玩家执行 `/who` 和 `/tps`，检查能否看到在线玩家和服务器性能信息。
4. 修改配置后执行 `/vk reload`，查看返回信息和 `logs/latest.log`。重载只处理运行中的配置与模块状态，替换代码仍需重启。

接下来可以[给 Essentials 添加一条命令](./adding-a-feature.md)，或按[生命周期与故障定位](./core-hardening.md)排查启动、权限和重载问题。
