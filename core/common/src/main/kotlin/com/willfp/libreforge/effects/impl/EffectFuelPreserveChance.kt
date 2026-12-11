package com.willfp.libreforge.effects.impl

import com.willfp.libreforge.WorkstationUsers
import com.willfp.libreforge.effects.templates.ChanceMultiplierEffect
import com.willfp.libreforge.toDispatcher
import org.bukkit.Location
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.inventory.BrewingStandFuelEvent
import org.bukkit.event.inventory.FurnaceBurnEvent

object EffectFuelPreserveChance : ChanceMultiplierEffect("fuel_preserve_chance") {
    override val description = "Gives a percentage chance for brewing stands and furnaces the player last used to burn fuel without using it up."
    override val categories = setOf("inventory")

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: BrewingStandFuelEvent) {
        if (passes(event.block.location)) {
            event.isConsuming = false
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: FurnaceBurnEvent) {
        if (!event.fuel.type.isAir && passes(event.block.location)) {
            event.setConsumeFuel(false)
        }
    }

    private fun passes(location: Location): Boolean =
        WorkstationUsers.userAt(location)?.let { passesChance(it.toDispatcher()) } == true
}
