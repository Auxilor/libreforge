package com.willfp.libreforge.filters.impl

import com.willfp.eco.core.config.interfaces.Config
import com.willfp.eco.core.items.Items
import com.willfp.eco.core.items.TestableItem
import com.willfp.eco.core.recipe.parts.EmptyTestableItem
import com.willfp.eco.core.recipe.parts.TestableStack
import com.willfp.libreforge.ArgType
import com.willfp.libreforge.ViolationContext
import com.willfp.libreforge.filters.Filter
import com.willfp.libreforge.triggers.TriggerData
import org.bukkit.block.Container

object FilterContainerContains : Filter<Collection<TestableItem>, Collection<String>>("container_contains") {
    override val description = "Matches when the block is a container holding any of the given items."
    override val categories = setOf("world", "inventory")
    override val valueType = ArgType.ITEM_LIST
    override val additionalInfo = listOf(
        "Works with chests, barrels, shulker boxes, hoppers and other containers.",
        "Add an amount to need at least that many in total, e.g. diamond 16.",
        "Does not match when the block is not a container.",
        "Passes automatically when no block is present in the trigger data."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> =
        config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: Collection<TestableItem>): Boolean {
        val block = data.block ?: return true
        val contents = (block.state as? Container)?.run { inventory.contents.filterNotNull() }.orEmpty()

        return compileData.any { test ->
            val stack = test as? TestableStack
            val item = stack?.handle ?: test

            contents.filter { item.matches(it) }.sumOf { it.amount } >= stack?.amount ?: 1
        }
    }

    override fun makeCompileData(
        config: Config,
        context: ViolationContext,
        values: Collection<String>
    ): Collection<TestableItem> =
        values.map { Items.lookup(it) }.filterNot { it is EmptyTestableItem }
}
