package com.willfp.libreforge.filters.impl

import com.willfp.eco.core.config.interfaces.Config
import com.willfp.libreforge.ArgType
import com.willfp.libreforge.BonemealedBlocks
import com.willfp.libreforge.NoCompileData
import com.willfp.libreforge.filters.Filter
import com.willfp.libreforge.triggers.TriggerData

object FilterBonemealed : Filter<NoCompileData, Boolean>("bonemealed") {
    override val description = "Matches when the block was (or was not) grown or changed by bone meal."
    override val categories = setOf("world")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf(
        "Set to false to stop rewards for crops and other blocks grown with bone meal, including from dispensers.",
        "Bone meal used before this libreforge version is not tracked.",
        "The mark is cleared when the block is broken or replaced by a placed block.",
        "Passes automatically when no block is present in the trigger data."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean =
        data.block?.let { BonemealedBlocks.isBonemealedAfter(it, data.event) == value } != false
}
