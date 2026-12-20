package org.voidkit.core.core

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.tree.LiteralCommandNode
import net.minecraft.commands.CommandSourceStack
import net.minecraft.server.MinecraftServer
import org.voidkit.core.VoidkitCore
import org.voidkit.core.api.ApiRouter
import org.voidkit.core.api.Feature
import org.voidkit.core.config.VoidkitConfig

/**
 * 功能模块注册表 —— 插件系统的唯一入口。
 *
 * ## 与旧版的关键区别
 *
 * 内核**不再硬编码**模块清单。每个插件在自己的 `@Mod` 构造里调 [register]，
 * 把自己的模块交进来。内核完全不知道有哪些插件存在，也不知道它们装了几个模块。
 *
 * 这让「装满所有模块」和「只装核心」跑的是同一条代码路径 —— 没有 if 判断某个来源
 * 在不在，只有「注册表里有几个模块」这一个事实。
 *
 * ## 注册时机
 *
 * [register] 是纯内存操作，可以在任何插件的构造期随时调用，**不需要等内核先初始化**。
 * 真正的启动动作（读配置、挂事件、注册命令）统一定在服务端启动阶段，见 [boot].
 *
 * 线程安全：构造期注册加锁，事件分发读取不可变快照。
 */
object PluginRegistry {

    /** 没标明来源时的默认归属。 */
    const val CORE_OWNER = "voidkit_core"

    private val all = LinkedHashMap<String, Feature>()
    private val owners = HashMap<String, String>()
    // 构造器可并行注册。事件与 API 只遍历一次发布的快照。
    @Volatile private var active = emptyList<Feature>()
    @Volatile private var booted = false
    private var pendingCommands: CommandDispatcher<CommandSourceStack>? = null
    private val bootHooks = ArrayList<Pair<String, () -> Unit>>()
    private val reloadHooks = ArrayList<Pair<String, () -> Unit>>()
    private val failedOwners = mutableSetOf<String>()
    private val failures = java.util.concurrent.ConcurrentHashMap<String, String>()

    @Synchronized
    fun onBoot(owner: String, block: () -> Unit) {
        bootHooks += owner to block
    }

    @Synchronized
    fun onReloadConfig(owner: String, block: () -> Unit) {
        reloadHooks += owner to block
    }

    private fun hooks(list: List<Pair<String, () -> Unit>>) {
        for ((owner, block) in list) {
            try {
                block()
            } catch (e: Exception) {
                failedOwners += owner
                LOG.error("{} 的配置加载失败，该插件暂时停用", owner, e)
            }
        }
    }

    fun runReloadHooks() {
        val retry = failedOwners.toSet()
        failedOwners.clear()
        hooks(bootHooks.filter { it.first in retry })
        hooks(reloadHooks.filterNot { it.first in retry })
    }

    fun isBooted(): Boolean = booted
    fun failure(id: String): String? = failures[id]

    fun reportReloadFailure(id: String, error: Exception) {
        failures[id] = "重载失败，保留原状态"
        LOG.error("模块 {} 重载失败", id, error)
    }

    @Synchronized
    fun register(feature: Feature, owner: String = CORE_OWNER) {
        if (all.containsKey(feature.id)) {
            LOG.error("重复的功能模块 id: {}（来自 {}），已忽略后者", feature.id, owner)
            return
        }
        all[feature.id] = feature
        owners[feature.id] = owner
    }

    @Synchronized
    fun boot(config: VoidkitConfig, server: MinecraftServer) {
        if (booted) return
        failedOwners.clear()
        hooks(bootHooks)
        // defaultEnabled 可能来自插件文件，必须在读取之后求值。
        applyConfig(config)
        aboutToStart(server)
        booted = true
        pendingCommands?.let { doRegisterCommands(it) }
        pendingCommands = null
        LOG.info("Voidkit 模块 {} / {} 已启用，按来源分组：{}", active.size, all.size, pluginSummary())
    }

    fun applyConfig(config: VoidkitConfig) {
        failures.clear()
        active = all().filter { feature ->
            val failed = ownerOf(feature.id) in failedOwners
            if (failed) failures[feature.id] = "配置加载失败"
            feature.enabled = !failed && config.featureEnabled(feature.id, feature.defaultEnabled)
            feature.enabled
        }.sortedBy { it.id == "remote-api" } // 最后启动 HTTP，最先停止
    }

    fun attachEventHandlers() = Unit

    private fun lifecycle(feature: Feature, server: MinecraftServer, action: String, block: () -> Unit) {
        try {
            block()
        } catch (e: Exception) {
            LOG.error("模块 {} {}失败", feature.id, action, e)
            failures[feature.id] = "${action}失败"
            feature.enabled = false
            active = active - feature
            stop(feature, server)
        }
    }

    private fun stop(feature: Feature, server: MinecraftServer) {
        try {
            feature.onServerStop(server)
        } catch (e: Exception) {
            LOG.error("模块 {} 停止失败", feature.id, e)
            failures[feature.id] = "停止失败"
        }
    }

    fun aboutToStart(server: MinecraftServer) = active.forEach { f ->
        lifecycle(f, server, "启动准备") { f.onServerAboutToStart(server) }
    }

    @Synchronized
    fun registerCommands(dispatcher: CommandDispatcher<CommandSourceStack>) {
        if (!booted) pendingCommands = dispatcher else doRegisterCommands(dispatcher)
    }

    private fun doRegisterCommands(dispatcher: CommandDispatcher<CommandSourceStack>) {
        LOG.info("[CMD] 注册命令，active 模块 = {}", active.map { it.id })
        // Brigadier 会合并同名根节点，沿用旧权限。先查重，再将开关与原权限同时纳入判断。
        // 一次注册让启动时禁用的模块也能在热启用后立即使用。
        all().forEach { feature ->
            val guarded = object : CommandDispatcher<CommandSourceStack>(dispatcher.root) {
                override fun register(command: LiteralArgumentBuilder<CommandSourceStack>): LiteralCommandNode<CommandSourceStack> {
                    if (root.getChild(command.literal) != null) {
                        LOG.warn("[CMD] /{} 已存在，跳过 {} 的同名命令", command.literal, feature.id)
                        return command.build()
                    }
                    val original = command.requirement
                    return super.register(command.requires { feature.enabled && original.test(it) })
                }
            }
            runCatching { feature.registerCommands(guarded) }
                .onFailure { LOG.error("模块 {} 注册命令失败", feature.id, it) }
        }
    }

    fun registerApi(router: ApiRouter) {
        active.forEach { feature ->
            runCatching { feature.registerApi(router) }
                .onFailure { LOG.error("模块 {} 注册 API 失败", feature.id, it) }
        }
    }

    fun startAll(server: MinecraftServer) = active.forEach { f ->
        lifecycle(f, server, "启动") { f.onServerStart(server) }
    }

    @Synchronized
    fun stopAll(server: MinecraftServer) {
        val old = active
        active = emptyList()
        old.asReversed().forEach {
            it.enabled = false
            stop(it, server)
        }
        booted = false
        pendingCommands = null
    }

    fun tickSecond(server: MinecraftServer) = dispatch { it.onSecond(server) }

    fun reload(server: MinecraftServer) {
        val previous = active
        runReloadHooks()
        applyConfig(VoidkitCore.config)
        (previous - active.toSet()).asReversed().forEach { stop(it, server) }
        val added = active - previous.toSet()
        added.forEach { f -> lifecycle(f, server, "启动准备") { f.onServerAboutToStart(server) } }
        active.forEach { f ->
            if (f in added) lifecycle(f, server, "启动") { f.onServerStart(server) }
            else lifecycle(f, server, "重载") { f.onReload(server) }
        }
        server.playerList.players.forEach { server.commands.sendCommands(it) }
    }

    fun dispatch(block: (Feature) -> Unit) {
        active.forEach { feature ->
            if (feature.enabled) runCatching { block(feature) }
                .onFailure { LOG.error("模块 {} 事件处理失败", feature.id, it) }
        }
    }

    @Synchronized fun all(): List<Feature> = all.values.toList()
    fun active(): List<Feature> = active.toList()
    @Synchronized fun byId(id: String): Feature? = all[id]
    @Synchronized fun ownerOf(featureId: String): String = owners[featureId] ?: CORE_OWNER
    @Synchronized fun pluginSummary(): Map<String, Int> = owners.values.groupingBy { it }.eachCount()
    private val LOG get() = VoidkitCore.LOG
}
