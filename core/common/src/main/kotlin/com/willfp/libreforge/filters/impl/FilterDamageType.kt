package com.willfp.libreforge.filters.impl

import com.willfp.eco.core.config.interfaces.Config
import com.willfp.eco.core.integrations.DisabledIntegrations
import com.willfp.libreforge.ArgType
import com.willfp.libreforge.NoCompileData
import com.willfp.libreforge.damageType
import com.willfp.libreforge.filters.Filter
import com.willfp.libreforge.triggers.TriggerData
import io.lumine.mythic.bukkit.events.MythicDamageEvent
import org.bukkit.event.entity.EntityDamageEvent

object FilterDamageType : Filter<NoCompileData, Collection<String>>("damage_type") {
    override val description = "Matches when the damage was dealt by an effect with one of the given custom damage types."
    override val categories = setOf("combat")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf(
        "Damage types are IDs you choose yourself, set with the damage_type argument on effects such as damage_victim. The bleed effect uses the type bleed by default.",
        "Normal hits, fall damage, fire and other vanilla damage have no damage type, so they never match. To filter by how the server dealt the damage, such as FALL or ENTITY_ATTACK, use the damage_cause filter.",
        "These are not Minecraft's own damage types from datapacks.",
        "Passes automatically when the event is not a damage event."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> =
        config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event ?: data.damageEvent

        if (event is EntityDamageEvent) {
            return value.any { it.equals(event.damageType, ignoreCase = true) }
        }

        return !DisabledIntegrations.isEnabled("MythicMobs") || event !is MythicDamageEvent
    }
}
