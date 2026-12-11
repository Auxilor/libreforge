package com.willfp.libreforge.effects.impl

import com.willfp.libreforge.WorkstationUsers
import com.willfp.libreforge.effects.templates.MultiplierEffect
import com.willfp.libreforge.toDispatcher
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.inventory.BrewingStandFuelEvent
import kotlin.math.roundToInt

object EffectBrewingFuelMultiplier : MultiplierEffect("brewing_fuel_multiplier") {
    override val description = "Multiplies the brews each fuel item gives in brewing stands the player last used."
    override val categories = setOf("inventory")

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: BrewingStandFuelEvent) {
        val player = WorkstationUsers.userAt(event.block.location) ?: return

        event.fuelPower = (event.fuelPower * getMultiplier(player.toDispatcher())).roundToInt().coerceAtLeast(1)
    }
}
