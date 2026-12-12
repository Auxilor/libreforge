package com.willfp.libreforge

import com.willfp.eco.core.items.TestableItem
import com.willfp.eco.core.recipe.parts.TestableStack
import org.bukkit.block.Block
import org.bukkit.block.Container
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack

/**
 * The live inventory of this block, or null if it is not a container.
 */
val Block.containerInventory: Inventory?
    get() = (this.state as? Container)?.inventory

/**
 * The item a lookup tests for, without its amount.
 */
val TestableItem.withoutAmount: TestableItem
    get() = (this as? TestableStack)?.handle ?: this

/**
 * The amount a lookup asks for, or 1 if it has none.
 */
val TestableItem.lookupAmount: Int
    get() = (this as? TestableStack)?.amount ?: 1

/**
 * How many items in this inventory match [item].
 */
fun Inventory.countMatching(item: TestableItem): Int =
    this.contents.filterNotNull().filter { item.matches(it) }.sumOf { it.amount }

/**
 * Removes up to [amount] items matching [item] and returns what was removed.
 */
fun Inventory.removeMatching(item: TestableItem, amount: Int): List<ItemStack> {
    val removed = mutableListOf<ItemStack>()
    var remaining = amount

    for (slot in 0 until this.size) {
        val stack = this.getItem(slot)

        if (remaining <= 0 || stack == null || !item.matches(stack)) {
            continue
        }

        val taken = stack.amount.coerceAtMost(remaining)
        removed += stack.clone().apply { this.amount = taken }
        remaining -= taken

        this.setItem(slot, if (taken == stack.amount) null else stack.apply { this.amount -= taken })
    }

    return removed
}
