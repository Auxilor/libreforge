package com.willfp.libreforge.filters.impl

import com.willfp.eco.core.config.interfaces.Config
import com.willfp.libreforge.ArgType
import com.willfp.libreforge.NoCompileData
import com.willfp.libreforge.filters.EnumNames
import com.willfp.libreforge.filters.Filter
import com.willfp.libreforge.filters.hasEnumName
import com.willfp.libreforge.triggers.TriggerData
import org.bukkit.event.entity.EntityTransformEvent

object FilterTransformReason : Filter<NoCompileData, Collection<String>>("transform_reason") {
    override val description = "Matches when the transform reason matches one of the given reasons."
    override val categories = setOf("entity")
    override val valueType = ArgType.STRING_LIST
    override val valueEnumClass = EntityTransformEvent.TransformReason::class
    override val additionalInfo = listOf("Passes automatically when the event is not a transform event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> =
        EnumNames(config.getStrings(key))

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val reason = (data.event as? EntityTransformEvent)?.transformReason ?: return true
        return value.hasEnumName(reason.name)
    }
}
