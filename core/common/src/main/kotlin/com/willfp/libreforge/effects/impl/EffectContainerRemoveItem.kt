package com.willfp.libreforge.effects.impl

import com.willfp.eco.core.config.interfaces.Config
import com.willfp.eco.core.drops.DropQueue
import com.willfp.eco.core.items.Items
import com.willfp.eco.core.items.TestableItem
import com.willfp.libreforge.ArgType
import com.willfp.libreforge.ViolationContext
import com.willfp.libreforge.arguments
import com.willfp.libreforge.containerInventory
import com.willfp.libreforge.effects.Effect
import com.willfp.libreforge.lookupAmount
import com.willfp.libreforge.removeMatching
import com.willfp.libreforge.triggers.TriggerData
import com.willfp.libreforge.triggers.TriggerParameter
import com.willfp.libreforge.withoutAmount

object EffectContainerRemoveItem : Effect<TestableItem>("container_remove_item") {
    override val description = "Takes an item out of the container at the trigger block."
    override val categories = setOf("world", "inventory")
    override val additionalInfo = listOf(
        "Takes up to the amount given; fewer if the container has fewer."
    )

    override val parameters = setOf(
        TriggerParameter.BLOCK
    )

    override val arguments = arguments {
        require(
            name = "item",
            message = "You must specify the item to remove!",
            description = "The item to remove, with an optional amount.",
            type = ArgType.ITEM,
            example = "diamond 16"
        )
        optional(
            name = "give_to_player",
            description = "Whether to give the removed items to the player. Items that do not fit are dropped at the player.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: TestableItem): Boolean {
        val removed = data.block?.containerInventory
            ?.removeMatching(compileData.withoutAmount, compileData.lookupAmount)
            .orEmpty()

        val player = data.player

        if (player != null && removed.isNotEmpty() && config.getBoolOrNull("give_to_player") != false) {
            DropQueue(player)
                .addItems(removed)
                .forceTelekinesis()
                .push()
        }

        return removed.isNotEmpty()
    }

    override fun makeCompileData(config: Config, context: ViolationContext): TestableItem =
        Items.lookup(config.getString("item"))
}
