package com.willfp.libreforge

import com.willfp.eco.core.cache.EcoCache
import org.bukkit.Location
import org.bukkit.entity.HumanEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.inventory.BrewerInventory
import org.bukkit.inventory.FurnaceInventory
import org.bukkit.inventory.Inventory
import java.time.Duration

private const val USER_EXPIRY_MINUTES = 15L

/**
 * The last player to use each brewing stand and furnace, so that block events without a
 * player, such as fuel burning, can be credited to them.
 */
object WorkstationUsers : Listener {
    private val users = EcoCache.builder<Location, Player>()
        .expireAfterWrite(Duration.ofMinutes(USER_EXPIRY_MINUTES))
        .build()

    /**
     * The last online player to use the workstation at [location], if any.
     */
    fun userAt(location: Location): Player? =
        users.get(location.block.location)?.takeIf { it.isOnline }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onClick(event: InventoryClickEvent) {
        record(event.view.topInventory, event.whoClicked)
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onDrag(event: InventoryDragEvent) {
        record(event.view.topInventory, event.whoClicked)
    }

    private fun record(inventory: Inventory, user: HumanEntity) {
        val location = inventory.location?.takeIf { inventory is BrewerInventory || inventory is FurnaceInventory }

        if (location != null && user is Player) {
            users.put(location.block.location, user)
        }
    }
}
