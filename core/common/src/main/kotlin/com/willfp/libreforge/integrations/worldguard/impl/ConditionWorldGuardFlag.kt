package com.willfp.libreforge.integrations.worldguard.impl

import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldguard.WorldGuard
import com.sk89q.worldguard.bukkit.WorldGuardPlugin
import com.sk89q.worldguard.protection.flags.StateFlag
import com.willfp.eco.core.config.interfaces.Config
import com.willfp.libreforge.ArgType
import com.willfp.libreforge.Dispatcher
import com.willfp.libreforge.NoCompileData
import com.willfp.libreforge.ProvidedHolder
import com.willfp.libreforge.arguments
import com.willfp.libreforge.conditions.Condition
import com.willfp.libreforge.get
import org.bukkit.entity.Player

object ConditionWorldGuardFlag : Condition<NoCompileData>("wg_flag") {
    override val description = "Passes when a WorldGuard state flag has the given value where the player is standing."
    override val categories = setOf("world")
    override val additionalInfo = listOf(
        "Requires the WorldGuard plugin.",
        "Works with any state flag, including flags added by other plugins.",
        "For players, region membership is taken into account, as WorldGuard does for build and similar flags.",
        "Use none to check that no region sets the flag and it has no default."
    )

    override val arguments = arguments {
        require(
            name = "flag",
            message = "You must specify the flag!",
            description = "The WorldGuard state flag to check.",
            type = ArgType.STRING,
            example = "pvp"
        )
        optional(
            name = "state",
            description = "The value the flag must have.",
            type = ArgType.STRING,
            default = "allow",
            choices = listOf("allow", "deny", "none")
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val location = dispatcher.location
        val flag = WorldGuard.getInstance().flagRegistry.get(config.getString("flag")) as? StateFlag

        if (location == null || flag == null) {
            return false
        }

        val state = WorldGuard.getInstance().platform.regionContainer.createQuery().queryState(
            BukkitAdapter.adapt(location),
            dispatcher.get<Player>()?.let { WorldGuardPlugin.inst().wrapPlayer(it) },
            flag
        ) ?: flag.default

        return (state?.name ?: "none").equals(config.getStringOrNull("state") ?: "allow", ignoreCase = true)
    }
}
