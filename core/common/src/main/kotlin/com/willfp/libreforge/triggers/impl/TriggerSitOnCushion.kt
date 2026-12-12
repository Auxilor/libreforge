package com.willfp.libreforge.triggers.impl

import com.willfp.libreforge.toDispatcher
import com.willfp.libreforge.triggers.Trigger
import com.willfp.libreforge.triggers.TriggerData
import com.willfp.libreforge.triggers.TriggerParameter
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityMountEvent

private const val CUSHION = "CUSHION"

object TriggerSitOnCushion : Trigger("sit_on_cushion") {
    override val description = "Fires when the player sits on a cushion."
    override val categories = setOf("movement")
    override val additionalInfo = listOf("Requires 26.3 or newer.")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The location of the cushion."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.EVENT
    )

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: EntityMountEvent) {
        val player = event.entity as? Player ?: return

        if (event.mount.type.name != CUSHION) {
            return
        }

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = event.mount.location,
                event = event
            )
        )
    }
}
