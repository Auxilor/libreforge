package com.willfp.libreforge.effects.impl

import com.willfp.libreforge.WorkstationUsers
import com.willfp.libreforge.effects.templates.MultiplierEffect
import com.willfp.libreforge.toDispatcher
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.inventory.FurnaceBurnEvent
import kotlin.math.roundToInt

object EffectFurnaceBurnTimeMultiplier : MultiplierEffect("furnace_burn_time_multiplier") {
    override val description = "Multiplies how long fuel burns in furnaces, smokers and blast furnaces the player last used."
    override val categories = setOf("inventory")

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: FurnaceBurnEvent) {
        val player = WorkstationUsers.userAt(event.block.location)?.takeUnless { event.fuel.type.isAir } ?: return

        event.burnTime = (event.burnTime * getMultiplier(player.toDispatcher())).roundToInt().coerceAtLeast(1)
    }
}
