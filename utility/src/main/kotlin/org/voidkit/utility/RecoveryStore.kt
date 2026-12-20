package org.voidkit.utility

import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtIo
import net.minecraft.server.MinecraftServer
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.storage.LevelResource
import java.io.DataInputStream
import java.io.DataOutputStream
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import java.util.UUID

internal fun pruneCooldowns(times: MutableMap<String, Long>, now: Long, duration: Long) {
    times.entries.removeIf { now - it.value >= duration }
}

// 不能依赖在线实体解析，离线玩家的 UUID 也必须保留。Owner 是拾取限制，优先于投掷者。
internal fun dropOwner(entity: ItemEntity): UUID? {
    val tag = CompoundTag()
    entity.addAdditionalSaveData(tag)
    return when {
        tag.contains("Owner") -> tag.getUUID("Owner")
        tag.contains("Thrower") -> tag.getUUID("Thrower")
        else -> null
    }
}

internal fun publicDrop(entity: ItemEntity): Boolean =
    runCatching { dropOwner(entity) == null }.getOrDefault(false)

// 只在正常停止时生成可恢复文件。完整解码并原子移走后才开放领取，避免旧快照重复发放。
internal class RecoveryStore(private val server: MinecraftServer) {
    private val file = server.getWorldPath(LevelResource.ROOT).resolve("voidkit-trash.dat")

    fun save(bins: Collection<TrashBin>) {
        val live = bins.filterNot { it.isEmpty() }
        if (live.isEmpty()) return
        val temp = Files.createTempFile(file.parent, "voidkit-trash-", ".tmp")
        DataOutputStream(Files.newOutputStream(temp).buffered()).use { out ->
            out.writeInt(1)
            out.writeInt(live.size)
            for (bin in live) {
                out.writeUTF(bin.owner?.toString().orEmpty())
                out.writeInt(bin.size())
                for (entry in bin.snapshot()) {
                    out.writeLong(entry.count)
                    out.writeLong(entry.score)
                    val tag = entry.sample.save(server.registryAccess()) as CompoundTag
                    NbtIo.write(tag, out)
                }
            }
        }
        Files.move(temp, file, ATOMIC_MOVE)
    }

    fun load(): Map<UUID?, TrashBin> = consumeSnapshot(file) { input ->
        val result = mutableMapOf<UUID?, TrashBin>()
        require(input.readInt() == 1)
        repeat(input.readInt().also { require(it > 0) }) {
            val owner = input.readUTF().takeIf { it.isNotEmpty() }?.let(UUID::fromString)
            val bin = TrashBin(owner)
            require(result.put(owner, bin) == null)
            repeat(input.readInt().also { require(it in 1..TrashMenu.ITEM_SLOTS) }) { slot ->
                val count = input.readLong()
                val score = input.readLong()
                val tag = requireNotNull(NbtIo.read(input))
                val sample = ItemStack.parse(server.registryAccess(), tag).orElseThrow()
                require(count > 0 && !sample.isEmpty && sample.count == 1)
                bin.restore(BinEntry("restored-$slot", sample, count, score))
            }
        }
        require(input.read() == -1)
        result
    } ?: emptyMap()
}

internal fun <T> consumeSnapshot(file: Path, decode: (DataInputStream) -> T): T? {
    if (Files.notExists(file)) return null
    val decoded = DataInputStream(Files.newInputStream(file).buffered()).use(decode)
    Files.move(file, file.resolveSibling("voidkit-trash.consumed"), ATOMIC_MOVE, REPLACE_EXISTING)
    return decoded
}
