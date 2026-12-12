package com.willfp.libreforge.filters.impl

import com.willfp.eco.core.blocks.Blocks
import com.willfp.eco.core.blocks.TestableBlock
import com.willfp.eco.core.blocks.matches
import com.willfp.eco.core.config.interfaces.Config
import com.willfp.libreforge.ArgType
import com.willfp.libreforge.ViolationContext
import com.willfp.libreforge.filters.EnumNames
import com.willfp.libreforge.filters.Filter
import com.willfp.libreforge.filters.hasEnumName
import com.willfp.libreforge.triggers.TriggerData
import org.bukkit.Material
import org.bukkit.block.BlockFace
import java.util.Locale

object FilterBlockAbove : Filter<Collection<TestableBlock>, Collection<String>>("block_above") {
    override val description = "Matches when the block directly above the block is in the given list."
    override val categories = setOf("world")
    override val valueType = ArgType.BLOCK_LIST
    override val additionalInfo = listOf(
        "For example, only run when a chest sits on top of the mined or clicked block.",
        "Passes automatically when no block is present in the trigger data."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> =
        EnumNames(config.getStrings(key))

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: Collection<TestableBlock>): Boolean =
        data.block?.run {
            val above = getRelative(BlockFace.UP)
            value.hasEnumName(above.type.name) || compileData.matches(above)
        } != false

    override fun makeCompileData(
        config: Config,
        context: ViolationContext,
        values: Collection<String>
    ): Collection<TestableBlock> =
        values.filter { Material.getMaterial(it.uppercase(Locale.ROOT)) == null }.map { Blocks.lookup(it) }
}
