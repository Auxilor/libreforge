package com.willfp.libreforge.effects.impl

import com.willfp.libreforge.WorkstationUsers
import com.willfp.libreforge.effects.templates.MultiplierEffect
import com.willfp.libreforge.toDispatcher
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.block.BrewingStartEvent
import kotlin.math.roundToInt

object EffectBrewTimeMultiplier : MultiplierEffect("brew_time_multiplier") {
    override val description = "Multiplies the time taken to brew potions while the holder is active."
    override val categories = setOf("player")
    override val additionalInfo = listOf("Applies to brewing stands the player last used.")

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: BrewingStartEvent) {
        val player = WorkstationUsers.userAt(event.block.location) ?: return
        val multiplier = getMultiplier(player.toDispatcher())

        event.brewingTime = (event.brewingTime * multiplier).roundToInt().coerceAtLeast(1)
        event.recipeBrewTime = (event.recipeBrewTime * multiplier).roundToInt().coerceAtLeast(1)
    }
}
