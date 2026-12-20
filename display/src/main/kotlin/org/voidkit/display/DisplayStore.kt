package org.voidkit.display

import org.voidkit.core.VoidkitCore
import org.voidkit.core.util.ConfigFiles

/**
 * 展示层的四份配置（MOTD / TAB / 记分牌 / 聊天栏）。
 *
 * 它们原先挂在 `VoidkitCore` 的静态字段上，属于内核。现在整块搬到 display 插件 ——
 * 不装这个插件，内核里就没有 `MotdConfig` 这些类型，也不会有对应的读写逻辑。
 *
 * 文件都落在 `voidkit/display/` 下（由内核的 [ConfigFiles] 解析相对路径）。
 */
object DisplayStore {

    const val MOTD_FILE = "display/motd.json"
    const val TAB_FILE = "display/tab.json"
    const val SCOREBOARD_FILE = "display/scoreboard.json"
    const val CHAT_FILE = "display/chat.json"

    var motd: MotdConfig = MotdConfig()
        private set

    var tab: TabConfig = TabConfig()
        private set

    var scoreboard: ScoreboardConfig = ScoreboardConfig()
        private set

    var chat: ChatConfig = ChatConfig()
        private set

    /** 由 [VoidkitDisplay] 在服务端启动阶段调用。 */
    fun load() {
        // 四份都读取成功后一起切换。重载中途出错时继续使用上一套展示。
        val nextMotd = loadOne(MOTD_FILE, DisplayComments.MOTD, { newMotd() }, MotdConfig::normalize)
        val nextTab = loadOne(TAB_FILE, DisplayComments.TAB, { newTab() }, TabConfig::normalize)
        val nextBoard = loadOne(SCOREBOARD_FILE, DisplayComments.SCOREBOARD, { newBoard() }, ScoreboardConfig::normalize)
        val nextChat = loadOne(CHAT_FILE, DisplayComments.CHAT, { newChat() }, ChatConfig::normalize)
        motd = nextMotd
        tab = nextTab
        scoreboard = nextBoard
        chat = nextChat

        VoidkitCore.LOG.info(
            "展示层配置就绪：MOTD {} 套 / 记分牌 {} 套 / TAB {} / 聊天 {}",
            motd.variants.size,
            scoreboard.boards.size,
            if (tab.enabled) "开" else "关",
            if (chat.enabled) "开" else "关",
        )
    }

    fun saveMotd() = ConfigFiles.save(MOTD_FILE, motd, DisplayComments.MOTD)

    fun saveTab() = ConfigFiles.save(TAB_FILE, tab, DisplayComments.TAB)

    fun saveScoreboard() = ConfigFiles.save(SCOREBOARD_FILE, scoreboard, DisplayComments.SCOREBOARD)

    fun saveChat() = ConfigFiles.save(CHAT_FILE, chat, DisplayComments.CHAT)

    fun saveAll() {
        saveMotd()
        saveTab()
        saveScoreboard()
        saveChat()
    }

    private inline fun <reified T : Any> loadOne(
        relative: String,
        comments: Map<String, String>,
        noinline fallback: () -> T,
        noinline normalize: (T) -> Unit,
    ): T {
        val value = ConfigFiles.load(relative, T::class.java, comments, fallback)
        normalize(value)
        return value
    }

    // 只在没有现有文件和旧版配置可迁移时使用。旧文件缺字段仍沿用原先的默认值。
    private fun newMotd() = MotdConfig().apply {
        variants.first().lines = mutableListOf("&b&l我的服务器", "&7欢迎加入，祝你玩得开心！")
    }

    private fun newTab() = TabConfig().apply {
        header = mutableListOf("&b&l我的服务器", "&7在线人数 &a%online% &7/ &a%max%")
        footer = mutableListOf(
            "&7延迟 &f%ping% 毫秒    &7游玩时长 &f%playtime%",
            "&7%date%  %time%"
        )
    }

    private fun newBoard() = ScoreboardConfig().apply {
        boards.first().apply {
            title = "&b&l我的服务器"
            lines = mutableListOf(
                "&7玩家  &f%player%",
                "&7世界  &a%world%",
                "&7等级  &e%level%",
                "&7在线  &f%online% &7/ &f%max%",
                "&7延迟  &f%ping% 毫秒"
            )
        }
    }

    private fun newChat() = ChatConfig().apply {
        format = "%prefix% %title%&b{name}&r &8» &f{message}"
        nameHover = mutableListOf("&b%player%", "&7等级 &e%level%", "&7游玩时长 &f%playtime%", "&a点击名字申请传送到对方身边")
    }
}
