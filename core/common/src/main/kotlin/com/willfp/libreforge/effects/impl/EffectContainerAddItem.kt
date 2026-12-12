package com.willfp.libreforge.effects.impl

import com.willfp.eco.core.config.interfaces.Config
import com.willfp.eco.core.items.Items
import com.willfp.eco.core.items.TestableItem
import com.willfp.libreforge.ArgType
import com.willfp.libreforge.ViolationContext
import com.willfp.libreforge.arguments
import com.willfp.libreforge.containerInventory
import com.willfp.libreforge.countMatching
import com.willfp.libreforge.effects.Effect
import com.willfp.libreforge.lookupAmount
import com.willfp.libreforge.removeMatching
import com.willfp.libreforge.triggers.TriggerData
import com.willfp.libreforge.triggers.TriggerParameter
import com.willfp.libreforge.withoutAmount

object EffectContainerAddItem : Effect<TestableItem>("container_add_item") {
    override val description = "Puts an item into the container at the trigger block."
    override val categories = setOf("world", "inventory")
    override val additionalInfo = listOf(
        "Only what fits is added.",
        "With from_player, nothing happens unless the player has the full amount."
    )

    override val parameters = setOf(
        TriggerParameter.BLOCK
    )

    override val arguments = arguments {
        require(
            name = "item",
            message = "You must specify the item to add!",
            description = "The item to add, with an optional amount.",
            type = ArgType.ITEM,
            example = "diamond 16"
        )
        optional(
            name = "from_player",
            description = "Whether to move the items from the player's inventory instead of creating them.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: TestableItem): Boolean {
        val container = data.block?.containerInventory
        val fromPlayer = config.getBool("from_player")
        val player = data.player
        val amount = compileData.lookupAmount

        val canAdd = container != null && (!fromPlayer ||
                player != null && player.inventory.countMatching(compileData.withoutAmount) >= amount)

        if (canAdd) {
            val leftover = container.addItem(compileData.item.clone().apply { this.amount = amount })
                .values
                .sumOf { it.amount }

            if (fromPlayer) {
                player?.run { inventory.removeMatching(compileData.withoutAmount, amount - leftover) }
            }
        }

        return canAdd
    }

    override fun makeCompileData(config: Config, context: ViolationContext): TestableItem =
        Items.lookup(config.getString("item"))
}
