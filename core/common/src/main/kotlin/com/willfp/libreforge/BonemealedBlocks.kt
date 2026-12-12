package com.willfp.libreforge

import org.bukkit.NamespacedKey
import org.bukkit.block.Block
import org.bukkit.event.Event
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

    /**
     * If [block] is bonemealed once [event] completes. Triggers read filters before this listener
     * sees the event, so a block being fertilised counts as bonemealed and a block being placed does not.
     */
    fun isBonemealedAfter(block: Block, event: Event?): Boolean = when (event) {
        is BlockFertilizeEvent -> event.block == block || event.blocks.any { it.block == block } || isBonemealed(block)
        is BlockPlaceEvent -> event.block != block && isBonemealed(block)
        else -> isBonemealed(block)
    }

    /**
     * Forgets the mark on [block], for blocks removed without a [BlockBreakEvent].
     */
    fun clear(block: Block) {
        block.chunk.persistentDataContainer.remove(block.bonemealedKey())
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onFertilize(event: BlockFertilizeEvent) {
        mark(event.block)

        for (state in event.blocks) {
            mark(state.block)
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onPlace(event: BlockPlaceEvent) {
        clear(event.block)
    }

    /**
     * Removal waits a tick so that effects running on the same break still see the block as bonemealed.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onBreak(event: BlockBreakEvent) {
        val block = event.block

        plugin.scheduler.at(block.location).runLater(1) {
            clear(block)
        }
    }

    private fun mark(block: Block) {
        block.chunk.persistentDataContainer.set(block.bonemealedKey(), PersistentDataType.BYTE, 1)
    }

    private fun Block.bonemealedKey(): NamespacedKey =
        plugin.createNamespacedKey("bonemealed_${this.x and CHUNK_MASK}_${this.y}_${this.z and CHUNK_MASK}")
}

/**
 * If this block was grown or changed by bone meal.
 */
val Block.isBonemealed: Boolean
    get() = BonemealedBlocks.isBonemealed(this)
