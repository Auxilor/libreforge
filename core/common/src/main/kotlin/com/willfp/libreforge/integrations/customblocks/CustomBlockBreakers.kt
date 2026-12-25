package com.willfp.libreforge.integrations.customblocks

import org.bukkit.block.Block
import org.bukkit.entity.Player
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Breaks blocks that belong to a custom block plugin which refuses breaks it did not start.
 */
interface CustomBlockBreaker {
    /**
     * If [block] belongs to this plugin and [player] can't break it through the server.
     */
    fun handles(player: Player, block: Block): Boolean

    /**
     * Break [block] as [player], dropping the loot of the custom block.
     *
     * @param player The player.
     * @param block The block.
     * @param silent If no events should be fired.
     */
    fun breakBlock(player: Player, block: Block, silent: Boolean)
}

object CustomBlockBreakers {
    private val breakers = CopyOnWriteArrayList<CustomBlockBreaker>()

    fun register(breaker: CustomBlockBreaker) {
        breakers.addIfAbsent(breaker)
    }

    fun handles(player: Player, block: Block): Boolean = find(player, block) != null

    /**
     * Break [block] through the plugin that owns it, returning false if the server should break it instead.
     */
    fun breakBlock(player: Player, block: Block, silent: Boolean): Boolean {
        find(player, block)?.breakBlock(player, block, silent) ?: return false
        return true
    }

    private fun find(player: Player, block: Block): CustomBlockBreaker? =
        breakers.firstOrNull { it.handles(player, block) }
}
