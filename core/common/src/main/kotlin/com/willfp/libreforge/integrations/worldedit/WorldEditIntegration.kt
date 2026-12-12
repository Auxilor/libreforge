package com.willfp.libreforge.integrations.worldedit

import com.willfp.eco.core.EcoPlugin
import com.willfp.libreforge.effects.Effects
import com.willfp.libreforge.integrations.LoadableIntegration
import com.willfp.libreforge.integrations.worldedit.impl.EffectPasteSchematic

/** Loaded for WorldEdit or FastAsyncWorldEdit, which cannot run together. */
class WorldEditIntegration(
    private val pluginName: String
) : LoadableIntegration {
    override fun load(plugin: EcoPlugin) {
        Effects.register(EffectPasteSchematic(pluginName))
    }

    override fun getPluginName(): String = pluginName
}
