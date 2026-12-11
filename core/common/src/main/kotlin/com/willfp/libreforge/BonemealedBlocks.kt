package com.willfp.libreforge

import org.bukkit.NamespacedKey
import org.bukkit.block.Block
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockFertilizeEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.persistence.PersistentDataType

private const val CHUNK_MASK = 15

/**
 * Tracks blocks grown or changed by bone meal, stored in each chunk's persistent data container.
 */
object BonemealedBlocks : Listener {
    /**
     * If [block] was grown or changed by bone meal.
     */
    fun isBonemealed(block: Block): Boolean =
        block.chunk.persistentDataContainer.has(block.bonemealedKey(), PersistentDataType.BYTE)

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onFertilize(event: BlockFertilizeEvent) {
        mark(event.block)

        for (state in event.blocks) {
            mark(state.block)
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onPlace(event: BlockPlaceEvent) {
        unmark(event.block)
    }

    /**
     * Removal waits a tick so that effects running on the same break still see the block as bonemealed.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onBreak(event: BlockBreakEvent) {
        val block = event.block

        plugin.scheduler.at(block.location).runLater(1) {
            unmark(block)
        }
    }

    private fun mark(block: Block) {
        block.chunk.persistentDataContainer.set(block.bonemealedKey(), PersistentDataType.BYTE, 1)
    }

    private fun unmark(block: Block) {
        block.chunk.persistentDataContainer.remove(block.bonemealedKey())
    }

    private fun Block.bonemealedKey(): NamespacedKey =
        plugin.createNamespacedKey("bonemealed_${this.x and CHUNK_MASK}_${this.y}_${this.z and CHUNK_MASK}")
}

/**
 * If this block was grown or changed by bone meal.
 */
val Block.isBonemealed: Boolean
    get() = BonemealedBlocks.isBonemealed(this)
