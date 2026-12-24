package com.willfp.libreforge

import com.willfp.eco.core.config.interfaces.Config
import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDamageEvent
import java.util.Collections
import java.util.UUID
import java.util.WeakHashMap

/**
 * Tracks the custom damage type of damage dealt by effects.
 *
 * A damage type is a free-form ID chosen in config, such as "bleed". It is separate from the
 * [EntityDamageEvent.DamageCause], which the server sets, and from vanilla damage types.
 */
object DamageTypes : Listener {
    private class PendingType(
        val victim: UUID,
        val type: String
    )

    private val pendingByThread = ThreadLocal<PendingType?>()

    private val typesByEvent = Collections.synchronizedMap(WeakHashMap<EntityDamageEvent, String>())

    /**
     * Get the damage type of an [event], or null if it has none.
     */
    fun typeOf(event: EntityDamageEvent): String? =
        typesByEvent[event]

    internal fun <T> tag(victim: LivingEntity, type: String?, action: () -> T): T {
        val previous = pendingByThread.get()
        pendingByThread.set(type?.let { PendingType(victim.uniqueId, it) })

        try {
            return action()
        } finally {
            pendingByThread.set(previous)
        }
    }

    /**
     * The pending type is cleared on first use, so damage dealt while this event is still being
     * handled does not take the same type.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    fun onDamage(event: EntityDamageEvent) {
        val pending = pendingByThread.get() ?: return

        if (event.entity.uniqueId != pending.victim) {
            return
        }

        pendingByThread.remove()
        typesByEvent[event] = pending.type
    }
}

/**
 * The custom damage type of this event, or null if it has none.
 */
val EntityDamageEvent.damageType: String?
    get() = DamageTypes.typeOf(this)

/**
 * Run an [action] that damages this entity, giving the damage a custom damage [type].
 */
fun <T> LivingEntity.withDamageType(type: String?, action: LivingEntity.() -> T): T =
    DamageTypes.tag(this, type) { action() }

internal fun Config.getDamageType(): String? =
    this.getStringOrNull("damage_type")?.takeIf { it.isNotBlank() }
