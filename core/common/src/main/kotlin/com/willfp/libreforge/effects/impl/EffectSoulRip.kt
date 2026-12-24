package com.willfp.libreforge.effects.impl

import com.willfp.eco.core.config.interfaces.Config
import com.willfp.libreforge.ArgType
import com.willfp.libreforge.NoCompileData
import com.willfp.libreforge.Regions
import com.willfp.libreforge.arguments
import com.willfp.libreforge.dealDamage
import com.willfp.libreforge.effects.Effect
import com.willfp.libreforge.getDamageType
import com.willfp.libreforge.getDoubleFromExpression
import com.willfp.libreforge.getOrNull
import com.willfp.libreforge.triggers.TriggerData
import com.willfp.libreforge.triggers.TriggerParameter
import com.willfp.libreforge.withDamageType
import org.bukkit.attribute.Attribute
import org.bukkit.entity.LivingEntity

object EffectSoulRip : Effect<NoCompileData>("soul_rip") {
    override val description = "Damages nearby enemies within a radius and heals the player based on the damage dealt."
    override val categories = setOf("combat", "player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            "radius",
            "You must specify the radius!",
            description = "The radius around the player to search for targets. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "5 + %level% * 0.5"
        )
        require(
            "damage",
            "You must specify the damage to deal!",
            description = "The amount of damage dealt to each nearby entity. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 2"
        )
        optional(
            "heal_multiplier",
            description = "A multiplier applied to the total damage dealt before it is converted to healing.",
            type = ArgType.EXPRESSION,
            default = "1.0",
            example = "0.5 + %level% * 0.02"
        )
        optional(
            "true_damage",
            description = "If true, damage bypasses armor and resistance effects.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "use_source",
            description = "If true, the player is attributed as the damage source.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "damage_type",
            description = "A custom damage type ID of your choice, read by the damage_type filter. This does not change the damage cause. Has no effect with true_damage.",
            type = ArgType.STRING,
            example = "ice"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val location = data.location ?: return false
        val radius = config.getDoubleFromExpression("radius", data)
        val damage = config.getDoubleFromExpression("damage", data)
        val healMultiplier = config.getOrNull("heal_multiplier") { getDoubleFromExpression(it, data) } ?: 1.0
        val trueDamage = config.getBool("true_damage")
        val source = if (config.getBool("use_source")) player else null
        val damageType = config.getDamageType()

        if (!Regions.canReach(location, radius)) {
            return false
        }

        val targets = location.world?.getNearbyEntities(location, radius, radius, radius)
            ?.filterIsInstance<LivingEntity>()
            ?.filter { it != player }
            ?.takeIf { it.isNotEmpty() }
            ?: return false

        var totalHeal = 0.0
        for (entity in targets) {
            totalHeal += minOf(damage, entity.health)
            entity.withDamageType(damageType) { dealDamage(damage, source, trueDamage) }
        }

        val maxHealth = player.getAttribute(Attribute.MAX_HEALTH)!!.value
        player.health = (player.health + totalHeal * healMultiplier).coerceAtMost(maxHealth)

        return true
    }
}
