package com.willfp.libreforge.integrations.customblocks

import com.willfp.eco.util.DurabilityUtils
import com.willfp.libreforge.drops.LibreforgeDrops
import com.willfp.libreforge.filterNotEmpty
import com.willfp.libreforge.triggers.event.DropCause
import com.willfp.libreforge.triggers.event.DropContext
import dev.lone.itemsadder.api.CustomBlock
import org.bukkit.Bukkit
import org.bukkit.Effect
import org.bukkit.GameMode
import org.bukkit.block.Block
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.event.block.BlockBreakEvent
import kotlin.random.Random

/**
 * ItemsAdder cancels every event that is exactly a [BlockBreakEvent] for its blocks, and leaves
 * subclasses alone.
 */
private class ItemsAdderBlockBreakEvent(block: Block, player: Player) : BlockBreakEvent(block, player)

object ItemsAdderBlockBreaker : CustomBlockBreaker {
    override fun handles(player: Player, block: Block): Boolean =
        player.gameMode != GameMode.CREATIVE && CustomBlock.byAlreadyPlaced(block) != null

    override fun breakBlock(player: Player, block: Block, silent: Boolean) {
        val event = ItemsAdderBlockBreakEvent(block, player)

        if (!silent) {
            Bukkit.getPluginManager().callEvent(event)
        }

        val customBlock = CustomBlock.byAlreadyPlaced(block)

        if (event.isCancelled || customBlock == null) {
            return
        }

        val tool = player.inventory.itemInMainHand
        val location = block.location
        val context = DropContext(player = player, block = block, blockState = block.state, tool = tool.clone())
        val loot = if (event.isDropItems) customBlock.getLoot(tool, true).filterNotEmpty() else emptyList()
        val contribution = LibreforgeDrops.contributions(DropCause.BLOCK, context, location)

        block.world.playEffect(location, Effect.STEP_SOUND, block.type)
        CustomBlock.remove(location)

        if (silent) {
            loot.forEach { block.world.dropItemNaturally(location, it) }
            return
        }

        if (Random.nextInt(tool.getEnchantmentLevel(Enchantment.UNBREAKING) + 1) == 0) {
            DurabilityUtils.damageItem(player, tool, 1)
        }

        LibreforgeDrops.dropAll(loot, DropCause.BLOCK, context, location, contribution, event.expToDrop)
    }
}
