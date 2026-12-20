package org.voidkit.essentials

import java.util.UUID
import java.util.concurrent.ConcurrentMap

internal data class TpaRequest(
    val from: UUID,
    val to: UUID,
    val here: Boolean,
    val expiresAt: Long,
    val token: String = UUID.randomUUID().toString(),
)

/** 手输无参数命令处理当前请求，按钮只能消费它所展示的那一条。 */
internal fun ConcurrentMap<UUID, TpaRequest>.takeRequest(
    target: UUID, token: String?, now: Long
): TpaRequest? {
    val current = this[target] ?: return null
    if (token != null && current.token != token) return null
    if (!remove(target, current)) return null
    return current.takeIf { it.expiresAt > now }
}
