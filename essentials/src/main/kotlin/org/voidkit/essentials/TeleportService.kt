package org.voidkit.essentials

import net.minecraft.server.level.ServerPlayer
import org.voidkit.core.data.StoredLocation
import org.voidkit.core.teleport.Teleports
import org.voidkit.core.data.DataStore

enum class TeleportFailure {
    COOLDOWN,
    TARGET_UNAVAILABLE,
}

data class TeleportResult(
    val success: Boolean,
    val failure: TeleportFailure? = null,
    val remainingSeconds: Long = 0L,
)

/** Essentials 的统一传送入口，所有传送命令都从这里经过。 */
object EssentialsTeleport {

    internal fun remaining(lastMs: Long, nowMs: Long, seconds: Int): Long {
        if (lastMs == 0L || seconds <= 0) return 0
        val elapsed = (nowMs - lastMs).coerceAtLeast(0L)
        return (seconds - elapsed / 1000L).coerceAtLeast(0)
    }

    fun to(player: ServerPlayer, location: StoredLocation?): TeleportResult {
        val profile = DataStore.get()?.profile(player.uuid, player.gameProfile.name)
        val seconds = EssentialsStore.config.teleportCooldownSeconds
        val wait = remaining(profile?.lastTeleportMs ?: 0L, System.currentTimeMillis(), seconds)
        if (wait > 0) return TeleportResult(false, TeleportFailure.COOLDOWN, wait)
        if (!Teleports.to(player, location)) return TeleportResult(false, TeleportFailure.TARGET_UNAVAILABLE)
        profile?.lastTeleportMs = if (seconds > 0) System.currentTimeMillis() else 0L
        return TeleportResult(true)
    }
}
