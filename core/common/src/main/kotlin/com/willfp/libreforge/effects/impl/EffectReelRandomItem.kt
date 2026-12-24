package com.willfp.libreforge.effects.impl

import com.willfp.eco.core.config.interfaces.Config
import com.willfp.eco.core.items.Items
import com.willfp.eco.core.recipe.parts.EmptyTestableItem
import com.willfp.libreforge.ArgType
import com.willfp.libreforge.ViolationContext
import com.willfp.libreforge.arguments
import com.willfp.libreforge.effects.Effect
import com.willfp.libreforge.getStrings
import com.willfp.libreforge.triggers.TriggerData
import com.willfp.libreforge.triggers.TriggerParameter
import org.bukkit.Location
import org.bukkit.inventory.ItemStack
import org.bukkit.util.Vector
import kotlin.math.sqrt

private const val PULL_STRENGTH = 0.1
private const val LIFT_STRENGTH = 0.08
private const val BANK_CLEARANCE = 0.02

object EffectReelRandomItem : Effect<List<ItemStack>>("reel_random_item") {
    override val description =
        "Reels one randomly chosen item from a list in to the player from the trigger location, like a vanilla catch."
    override val categories = setOf("inventory", "fishing")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            listOf("items", "item"),
            "You must specify the list of items to choose from!",
            description = "The pool of items to choose from. One is picked at random per trigger.",
            type = ArgType.ITEM_LIST
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: List<ItemStack>): Boolean {
        val player = data.player
        val location = data.location
        val item = compileData.randomOrNull()

        if (player == null || item == null || location?.world != player.world) {
            return false
        }

        player.world.dropItem(location, item) { reeled ->
            reeled.pickupDelay = 0
            reeled.velocity = reelVelocity(from = location, to = player.location)
        }

        return true
    }

    override fun makeCompileData(config: Config, context: ViolationContext): List<ItemStack> {
        return config.getStrings(pluralPath = "items", singularPath = "item")
            .asSequence()
            .map { Items.lookup(it) }
            .filterNot { it is EmptyTestableItem }
            .map { it.item }
            .toList()
    }

    /** The velocity vanilla gives a caught item, raised so that items from a floating hook clear the bank. */
    internal fun reelVelocity(from: Location, to: Location): Vector {
        val path = to.toVector().subtract(from.toVector())

        return path.clone()
            .multiply(PULL_STRENGTH)
            .add(Vector(0.0, sqrt(path.length()) * LIFT_STRENGTH + BANK_CLEARANCE, 0.0))
    }
}
