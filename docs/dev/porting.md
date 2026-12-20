# 跨平台构建与验证

先确定目标服务器的 Minecraft 版本和加载器，再选对应源码。主套件 `0.1.0-beta.8` 的三套构建使用不同的加载器依赖。Fabric 暂停维护。只安装发布包的服主可直接查看[版本选择](../guide/versions.md)和[安装指南](../guide/install.md)。

## 选择构建环境

下表列出各源码根目录 `build.gradle` 使用的开发依赖版本。构建时使用对应目录自带的 Gradle Wrapper。

| 目标 | 加载器开发依赖 | Java 目标 | Kotlin | Gradle Wrapper |
|---|---|---|---|---|
| NeoForge 1.21.1 | `21.1.209` | 21 | `2.1.0` | `8.12.1` |
| Forge 1.20.1 | `47.4.20` | 17 | `2.1.0` | `8.12.1` |
| Forge 1.21.1 | `52.1.19` | 21 | `2.4.21` | `9.3.1` |

下面三组命令分别在各自源码根目录运行。`-PmcVersion` 选择该项目配置的目标，无法把 NeoForge 的平台代码自动转换成 Forge。

### NeoForge 1.21.1

```powershell
.\gradlew.bat build bundleZip
jar tf .\build\dist\voidkit-0.1.0-beta.8+mc1.21.1-neoforge.zip
```

检查子项目 `src/main/resources/META-INF/neoforge.mods.toml`。例如 Essentials 在这里声明对 `voidkit_core` 的必需依赖。入口使用 `net.neoforged.fml.common.Mod`。

### Forge 1.20.1

```powershell
.\gradlew.bat -PmcVersion=1.20.1 javaToolchains
.\gradlew.bat -PmcVersion=1.20.1 build bundleZip
jar tf .\build\dist\voidkit-0.1.0-beta.8+mc1.20.1-forge.zip
```

先确认工具链列表中有 JDK 17。该源码的默认目标为 1.21.1，单独跑测试也要带上 `-PmcVersion=1.20.1`。正式服使用 `bundleZip` 选取的 `reobfJar` 产物。若手工取包，选择子项目 `build/libs/` 下的发布文件。`build/devlibs/` 中的开发文件使用不同映射，装进正式服可能出现 `NoSuchMethodError`。

### Forge 1.21.1

```powershell
.\gradlew.bat build bundleZip
jar tf .\build\dist\voidkit-0.1.0-beta.8+mc1.21.1-forge.zip
```

该项目使用 ForgeGradle 7 和官方映射。`bundleZip` 为 Core 选择包含 Kotlin 运行时的产物，其余项目使用各自的 `jar` 任务。两个 Forge 项目的模组元数据都位于 `src/main/resources/META-INF/mods.toml`，入口使用 `net.minecraftforge.fml.common.Mod`。

## 移植功能时从哪些文件开始

先读目标平台的 `VoidkitCore.kt`，跟踪它安装的物品访问器、生命周期桥接和玩家事件监听器。以下路径相对于 `core/src/main/kotlin/org/voidkit/core/`。

| 要解决的问题 | 先查看 | 实现时注意 |
|---|---|---|
| 玩家进出、死亡、聊天、右键物品 | `api/events/VEvents.kt`、`api/Feature.kt` | 使用相应的 `onPlayerJoin`、`onPlayerQuit`、`onPlayerDeath`、`onChat` 或 `onRightClickItem` |
| 调整物品名称和说明 | `api/VItem.kt` | 通过 `VItems.setCustomName`、`VItems.setLore` 写入，避免在业务代码直接操作平台数据格式 |
| 配置目录、模拟玩家和原生监听器 | `platform/Platform.kt` | 通过 `Platforms.current` 获取当前实现，核对目标加载器的事件类型 |
| 查询权限、经济和家的数量限制 | `api/VoidkitServices.kt` | 分别调用 `permission()`、`economy()` 和 `homes()`，使用经济功能前检查服务可用性 |

NeoForge 的事件桥是 `platform/neoforge/NeoForgeEventBridge.kt`。Forge 1.21.1 对应 `platform/forge/ForgeEventBridge.kt`。Forge 1.20.1 源码中的桥接文件也叫 `NeoForgeEventBridge.kt`，定位时检查文件顶部的 `net.minecraftforge` 导入。

例如处理玩家主手右键时，可以在自己的 `Feature` 内覆盖下面的方法。导入 `org.voidkit.core.api.events.VRightClickItem`、`net.minecraft.world.InteractionHand` 和 `org.voidkit.core.util.Msg`。

```kotlin
override fun onRightClickItem(e: VRightClickItem) {
    if (e.canceled || e.hand != InteractionHand.MAIN_HAND || e.stack.isEmpty) return
    Msg.info(e.player, e.stack.hoverName.string)
}
```

在测试服主手持物品对空气右键，检查是否收到一次物品名。这个示例保留原版交互。若功能需要接管物品动作，应先确认物品和权限，再设置 `e.canceled = true`。右键方块可能由方块先处理，排查时把这两种操作分开。

## 验证容器审计与只读权限

这项验证需要另装 Inspector `0.1.0-beta.3`。先用原版木桶做对照，再在装有精妙存储的测试服验证钻石桶。以下步骤只覆盖这两种容器，其他模组的菜单与槽位需要逐项验证。

1. 让有 `voidkit.inspector` 查询权限的测试玩家执行 `/coi off`，打开空桶，在第一格放入 7 个相同物品后关箱。装有 Mekanism 时可用锇锭 `mekanism:ingot_osmium`。
2. 执行 `/coi on`，近距离点击刚才的桶。只有基础查询权限的普通玩家可以查历史。额外授予 `voidkit.inspector.contents` 后重新点击，检查“当前库存”页能看到第一格的 7 个物品，且无法通过查询界面取走。
3. 执行 `/coi off` 恢复正常交互，重新开桶取走物品并关闭。对准容器执行 `/coi here`，核对两次开箱、一次放入和一次取出，确认物品、数量与位置一致。
4. 换另一种桶重复操作。历史记录反映过去的存取，当前库存反映查询时容器中的物品。取空后历史仍应保留。

“当前库存”可用 `/coi here` 或检查模式下的单点点击打开，玩家须与目标同维度、距离小于 22 格，目标区块已加载，并符合黑名单设置。普通范围查询不提供这个入口。测试只读权限时使用没有管理员或通配权限的账号，保留 `voidkit.inspector.rollback` 和 `voidkit.inspector.purge` 为未授权状态，分别隔离世界回滚与历史清理。
