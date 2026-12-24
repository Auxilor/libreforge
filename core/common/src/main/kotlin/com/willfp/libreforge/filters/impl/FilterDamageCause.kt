package com.willfp.libreforge.filters.impl

import com.willfp.eco.core.config.interfaces.Config
import com.willfp.libreforge.ArgType
import com.willfp.libreforge.NoCompileData
import com.willfp.libreforge.filters.EnumNames
import com.willfp.libreforge.filters.Filter
import com.willfp.libreforge.filters.hasEnumName
import com.willfp.libreforge.triggers.TriggerData
import org.bukkit.event.entity.EntityDamageEvent

object FilterDamageCause : Filter<NoCompileData, Collection<String>>("damage_cause") {
    override val description = "Matches when the server's damage cause, such as FALL or ENTITY_ATTACK, is one of the given causes."
    override val categories = setOf("combat")
    override val valueType = ArgType.STRING_LIST
    override val valueEnumClass = EntityDamageEvent.DamageCause::class
    override val additionalInfo = listOf(
        "The server sets the cause and the list of causes is fixed, so you cannot add your own. To filter by a type you choose yourself, such as bleed or ice, use the damage_type filter.",
        "Damage dealt by effects has the cause CUSTOM, or ENTITY_ATTACK when use_source is true.",
        "Passes automatically when the event is not a damage event."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> {
        return EnumNames(config.getStrings(key))
    }

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val cause = (data.event as? EntityDamageEvent)?.cause ?: return true
        return value.hasEnumName(cause.name)
    }
}
