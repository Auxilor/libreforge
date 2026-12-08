package com.willfp.libreforge.triggers.impl

import com.willfp.libreforge.toDispatcher
import com.willfp.libreforge.triggers.Trigger
import com.willfp.libreforge.triggers.TriggerData
import com.willfp.libreforge.triggers.TriggerParameter
import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityTransformEvent

object TriggerEntityTransform : Trigger("entity_transform") {
    override val description = "Fires when an entity transforms into another entity."

    override val categories = setOf("entity")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity the original entity transformed into.",
        TriggerParameter.LOCATION to "The location of the transformation.",
        TriggerParameter.EVENT to "The transform event."
    )

    override val parameters = setOf(
        TriggerParameter.VICTIM,
        TriggerParameter.LOCATION,
        TriggerParameter.EVENT
    )

    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityTransformEvent) {
        val entity = event.entity

        this.dispatch(
            entity.toDispatcher(),
            TriggerData(
                victim = event.transformedEntity as? LivingEntity,
                location = entity.location,
                event = event
            )
        )
    }
}
