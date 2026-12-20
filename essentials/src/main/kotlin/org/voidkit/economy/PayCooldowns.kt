package org.voidkit.economy

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** 仅在转账成功后记录。重连沿用 UUID，过期后统一回收。 */
internal class PayCooldowns {
    private val deadlines = ConcurrentHashMap<UUID, Long>()

    fun remainingSeconds(id: UUID, now: Long): Long {
        val deadline = deadlines[id] ?: return 0
        return ((deadline - now).coerceAtLeast(0L) + 999L) / 1000L
    }

    fun record(id: UUID, seconds: Int, now: Long) {
        if (seconds > 0) deadlines[id] = now + seconds * 1000L
        else deadlines.remove(id)
    }

    fun expire(now: Long) = deadlines.entries.removeIf { it.value <= now }
    fun clear() = deadlines.clear()
}
