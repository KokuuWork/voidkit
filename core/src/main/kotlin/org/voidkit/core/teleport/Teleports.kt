package org.voidkit.core.teleport

import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.phys.Vec3
import org.voidkit.core.data.DataStore
import org.voidkit.core.data.StoredLocation

/** 传送与 /back 的统一实现，所有模块都走这里，保证 back 行为一致。 */
object Teleports {

    /**
     * 传送到目标坐标。
     *
     * @param recordBack 是否把“传送前的位置”记为 /back 目标
     */
    fun to(player: ServerPlayer, location: StoredLocation?, recordBack: Boolean = true): Boolean {
        if (location == null) return false
        if (!location.isValid() || !player.isAlive) return false
        val level = location.resolve(player.server) ?: return false
        val origin = StoredLocation.of(player)
        val moved = try {
            player.teleportTo(level, location.x, location.y, location.z, emptySet(), location.yaw, location.pitch)
        } catch (e: RuntimeException) {
            org.voidkit.core.VoidkitCore.LOG.warn("传送失败 {}", player.uuid, e)
            return false
        }
        if (!moved || player.level() !== level || player.distanceToSqr(location.x, location.y, location.z) > 1e-6) return false
        player.deltaMovement = Vec3.ZERO
        player.fallDistance = 0f
        player.connection.resetPosition()
        if (recordBack && (origin.dim != location.dim || player.distanceToSqr(origin.x, origin.y, origin.z) > 1e-6)) {
            rememberBack(player, origin)
        }
        return true
    }

    fun rememberBack(player: ServerPlayer, location: StoredLocation = StoredLocation.of(player)) {
        val store = DataStore.get() ?: return
        store.profile(player.uuid, player.gameProfile.name).back = location
        store.markDirty()
    }

    /** /back：回到上次记录的位置（死亡点或传送前位置），并把出发位置记为新的 back。 */
    fun back(player: ServerPlayer): Boolean {
        val store = DataStore.get() ?: return false
        val target = store.profile(player.uuid, player.gameProfile.name).back
        return to(player, target)
    }

    fun hasBack(player: ServerPlayer): Boolean =
        DataStore.get()?.profile(player.uuid, null)?.back != null
}
