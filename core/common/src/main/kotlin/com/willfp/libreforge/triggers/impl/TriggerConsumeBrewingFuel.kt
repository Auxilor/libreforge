package com.willfp.libreforge.triggers.impl

import com.willfp.libreforge.WorkstationUsers
import com.willfp.libreforge.toDispatcher
import com.willfp.libreforge.triggers.Trigger
import com.willfp.libreforge.triggers.TriggerData
import com.willfp.libreforge.triggers.TriggerParameter
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.inventory.BrewingStandFuelEvent

object TriggerConsumeBrewingFuel : Trigger("consume_brewing_fuel") {
    override val description = "Fires when a brewing stand the player last used burns a fuel item."
    override val categories = setOf("inventory")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The location of the brewing stand.",
        TriggerParameter.ITEM to "The fuel item.",
        TriggerParameter.VALUE to "The number of brews the fuel gives."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.BLOCK,
        TriggerParameter.ITEM,
        TriggerParameter.EVENT,
        TriggerParameter.VALUE
    )

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: BrewingStandFuelEvent) {
        val player = WorkstationUsers.userAt(event.block.location) ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = event.block.location,
                block = event.block,
                item = event.fuel,
                event = event,
                value = event.fuelPower.toDouble()
            )
        )
    }
}
