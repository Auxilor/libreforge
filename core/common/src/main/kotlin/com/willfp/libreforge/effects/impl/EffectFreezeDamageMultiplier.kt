package com.willfp.libreforge.effects.impl

import com.willfp.libreforge.effects.templates.MultiplierEffect
import com.willfp.libreforge.toDispatcher
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityDamageEvent

object EffectFreezeDamageMultiplier : MultiplierEffect("freeze_damage_multiplier") {
    override val description = "Multiplies the freezing damage the entity takes."
    override val categories = setOf("combat")

    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityDamageEvent) {
        if (event.cause != EntityDamageEvent.DamageCause.FREEZE) {
            return
        }

        event.damage *= getMultiplier(event.entity.toDispatcher())
    }
}
