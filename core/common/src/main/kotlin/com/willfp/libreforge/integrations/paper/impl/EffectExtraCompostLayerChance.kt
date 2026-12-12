package com.willfp.libreforge.integrations.paper.impl

import com.willfp.libreforge.effects.templates.ChanceMultiplierEffect
import com.willfp.libreforge.plugin
import com.willfp.libreforge.toDispatcher
import io.papermc.paper.event.entity.EntityCompostItemEvent
import org.bukkit.block.data.Levelled
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority

private const val LAST_BONUS_LEVEL = 6

object EffectExtraCompostLayerChance : ChanceMultiplierEffect("extra_compost_layer_chance") {
    override val description = "Gives a percentage chance for composting an item to add an extra layer to the composter."
    override val categories = setOf("interaction")
    override val additionalInfo = listOf(
        "Requires Paper to be installed.",
        "Only applies when the item adds a layer, and never fills the composter: the last layer is left to the item."
    )

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: EntityCompostItemEvent) {
        val player = event.entity as? Player ?: return

        if (!event.willRaiseLevel() || !passesChance(player.toDispatcher())) {
            return
        }

        val block = event.block

        plugin.scheduler.at(block.location).runLater(1) {
            val composter = block.blockData as? Levelled

            if (composter != null && composter.level in 1..<LAST_BONUS_LEVEL) {
                block.blockData = composter.apply { level += 1 }
            }
        }
    }
}
