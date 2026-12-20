package org.voidkit.core.config

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import org.voidkit.core.VoidkitCore
import org.voidkit.core.util.ConfigFiles

/**
 * 旧版 `core/config.json` 的原始值留存。
 *
 * ## 为什么需要它
 *
 * 早期所有插件的配置都堆在内核那一份 `config.json` 里（`apiPort`、`tpaTimeoutSeconds`、
 * `clearLagIntervalSeconds` …）。现在按归属下放到各插件自己的文件，但**存量服务器
 * 的旧文件不能白扔** —— 服主改过的端口、令牌、传送超时都得跟过去。
 *
 * 做法：内核加载配置时**先把旧文件原样读一份存下来**，各插件在"自己的配置文件还不存在"
 * 时从这里取值生成初版。之后就以各自的文件为准，不再回看。
 *
 * 时序上这是安全的：[ServerLifecycle] 的监听器在插件之前注册（core 是依赖最底层，
 * 先加载），所以内核一定先跑完再轮到插件。
 */
object LegacyConfig {

    private var raw: Map<String, Any?> = emptyMap()

    /** 由 [VoidkitCore.loadConfig] 在改写文件之前调用。 */
    fun capture() {
        raw = runCatching { ConfigFiles.readRaw(VoidkitCore.CORE_FILE) }.getOrNull() ?: emptyMap()
    }

    internal fun display(relative: String): JsonObject? {
        val name = relative.removePrefix("display/").removeSuffix(".json")
        val fields = when (name) {
            "motd" -> "updateSeconds rotation variants lines"
            "tab" -> "updateSeconds header footer useGroupPrefix"
            "scoreboard" -> "updateSeconds boards title lines"
            "chat" -> "format colorEnabled colorPermission placeholderPermission blockMuted nameHover nameHoverEnabled nameClick"
            else -> return null
        }
        val old = com.google.gson.Gson().toJsonTree(raw).asJsonObject
        val section = old.get(name)?.takeIf { it.isJsonObject }?.asJsonObject
        val result = JsonObject()
        for (key in ("enabled $fields").split(' ')) {
            val value = section?.get(key) ?: old.get(name + key.replaceFirstChar { it.uppercaseChar() }) ?: continue
            if (!value.isJsonNull) result.add(key, value)
        }
        if (name == "motd" || name == "scoreboard") {
            val list = if (name == "motd") "variants" else "boards"
            val entry = JsonObject()
            result.remove("lines")?.takeIf { it.isJsonArray }?.let { entry.add("lines", it) }
            result.remove("title")?.let { entry.add("title", it) }
            if (!result.has(list) && entry.size() > 0) result.add(list, JsonArray().apply { add(entry) })
        }
        return result.takeIf { it.size() > 0 }
    }

    /** 旧文件里有没有这一项（用来区分"设成了 false"和"根本没这一项"）。 */
    fun has(key: String): Boolean = raw.containsKey(key)

    fun bool(key: String): Boolean? = raw[key] as? Boolean

    fun int(key: String): Int? = (raw[key] as? Number)?.toInt()

    fun string(key: String): String? = (raw[key] as? String)?.takeIf { it.isNotBlank() }

    /** 供 `/voidkit status` 显示"这次从旧配置里搬了多少项"。 */
    fun capturedSize(): Int = raw.size
}
