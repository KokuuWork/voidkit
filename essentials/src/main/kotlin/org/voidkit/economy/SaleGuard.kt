package org.voidkit.economy

import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.EntityBlock
import net.minecraftforge.common.capabilities.ForgeCapabilities
import org.voidkit.core.api.VItems

/** 只放行普通材料。定价或稀有度不能证明物品可安全回收。 */
internal object SaleGuard {
    fun allows(stack: ItemStack): Boolean = try {
        val item = stack.item
        val plain = item.javaClass == Item::class.java ||
            (item is BlockItem && item.javaClass == BlockItem::class.java && item.block !is EntityBlock)
        eligible(plain, stack.count, stack.maxStackSize, stack.isDamageableItem,
            VItems.hasExtraComponents(stack) || VItems.hasCustomName(stack)) &&
            !stack.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent &&
            !stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent &&
            !stack.getCapability(ForgeCapabilities.ENERGY).isPresent &&
            !stack.save(net.minecraft.nbt.CompoundTag()).contains("ForgeCaps")
    } catch (_: Exception) {
        // 第三方物品无法检查时留在背包。
        false
    }

    internal fun eligible(plain: Boolean, count: Int, limit: Int, damageable: Boolean, stateful: Boolean): Boolean =
        plain && !damageable && !stateful && limit > 1 && count in 1..limit
}
