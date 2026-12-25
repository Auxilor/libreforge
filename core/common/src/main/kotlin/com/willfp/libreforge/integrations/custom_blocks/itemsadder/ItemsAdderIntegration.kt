package com.willfp.libreforge.integrations.custom_blocks.itemsadder

import com.willfp.eco.core.EcoPlugin
import com.willfp.libreforge.integrations.LoadableIntegration
import com.willfp.libreforge.integrations.custom_blocks.itemsadder.impl.TriggerItemsAdderBlockItemDrop
import com.willfp.libreforge.integrations.customblocks.CustomBlockBreakers
import com.willfp.libreforge.integrations.customblocks.ItemsAdderBlockBreaker

object ItemsAdderIntegration : LoadableIntegration {
    override fun load(plugin: EcoPlugin) {
        plugin.eventManager.registerListener(TriggerItemsAdderBlockItemDrop)
        CustomBlockBreakers.register(ItemsAdderBlockBreaker)
    }

    override fun getPluginName(): String {
        return "ItemsAdder"
    }
}
