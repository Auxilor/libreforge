package com.willfp.libreforge.triggers

import com.willfp.eco.core.items.HashedItem
import com.willfp.libreforge.Dispatcher
import com.willfp.libreforge.EmptyProvidedHolder
import com.willfp.libreforge.GlobalDispatcher
import com.willfp.libreforge.NamedValue
import com.willfp.libreforge.ProvidedHolder
import com.willfp.libreforge.getProvider
import com.willfp.libreforge.triggers.impl.TriggerBlank
import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.entity.Projectile
import org.bukkit.event.Event
import org.bukkit.event.entity.EntityDamageEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.util.Vector
import java.util.Objects

enum class TriggerParameter(
    vararg val inheritsFrom: TriggerParameter
) {
    PLAYER,
    VICTIM,
    BLOCK,
    EVENT,
    LOCATION(VICTIM, PLAYER),
    PROJECTILE,
    VELOCITY(PLAYER, VICTIM),
    ITEM(PLAYER, VICTIM),
    TEXT,
    VALUE,
    ALT_VALUE
}

class TriggerData(
    val dispatcher: Dispatcher<*> = GlobalDispatcher,
    val player: Player? = null,
    val victim: LivingEntity? = null,
    val block: Block? = null,
    val event: Event? = null,
    val location: Location? = victim?.location ?: player?.location,
    val projectile: Projectile? = null,
    val velocity: Vector? = player?.velocity ?: victim?.velocity,
    val item: ItemStack? = player?.inventory?.itemInMainHand ?: victim?.equipment?.itemInMainHand,
    val text: String? = null,
    val value: Double = 1.0,
    val altValue: Double = 1.0
) {
    // The holders and dispatchers are automatically added when triggers are dispatched,
    // so they are not included in the constructor.
    var holder: ProvidedHolder = EmptyProvidedHolder
        internal set

    /*
    This is a bodge inherited from v3, but it's the only real way to do this.
    Essentially, the player can get messed up by mutators, and that causes
    placeholders to parse incorrectly when doing Config#get<x>FromExpression.

    It's really not very nice, but it's good enough. Just don't think about it.
     */
    internal var originalPlayer: Player? = player

    /*
    This is a patch that allows for more fluent TriggerData -> DispatchedTrigger
    conversions. Essentially, it passes a reference to the original trigger's
    placeholders so that when a DispatchedTrigger is created from a TriggerData,
    it can inherit the placeholders from the original trigger.
     */
    internal var inheritedTriggerPlaceholders: Collection<NamedValue>? = null

    /*
    The damage behind a trigger that doesn't provide its event, so that its damage type
    can be filtered without other filters or effects being able to use the event.
     */
    internal var damageEvent: EntityDamageEvent? = null

    /**
     * Shorthand to get the item (if any) that is attached to the trigger / holder.
     */
    val foundItem: ItemStack?
        get() = holder.getProvider() ?: item

    // Computed on first use, as the holder is set after construction. A racing thread computes the same value.
    private var hashCode = 0

    // Written after hashCode, so a thread that sees it set also sees the hash.
    @Volatile
    private var isHashed = false

    private fun computeHashCode(): Int =
        Objects.hash(
            holder,
            player,
            victim,
            block,
            event,
            damageEvent,
            location,
            projectile,
            velocity,
            item?.let { HashedItem.of(it) },
            text,
            value,
            altValue
        )

    /**
     * Turn into a dispatched trigger for a new [dispatcher].
     */
    fun dispatch(dispatcher: Dispatcher<*>) = DispatchedTrigger(
        dispatcher,
        TriggerBlank,
        this
    ).apply {
        inheritedTriggerPlaceholders?.let {
            addPlaceholders(it)
        }
    }

    /**
     * Copy this [TriggerData], optionally overriding some values.
     */
    fun copy(
        dispatcher: Dispatcher<*> = this.dispatcher,
        player: Player? = this.player,
        victim: LivingEntity? = this.victim,
        block: Block? = this.block,
        event: Event? = this.event,
        location: Location? = this.location,
        projectile: Projectile? = this.projectile,
        velocity: Vector? = this.velocity,
        item: ItemStack? = this.item,
        text: String? = this.text,
        value: Double = this.value,
        altValue: Double = this.altValue
    ): TriggerData {
        val copy = TriggerData(
            dispatcher,
            player,
            victim,
            block,
            event,
            location,
            projectile,
            velocity,
            item,
            text,
            value,
            altValue
        )

        copy.holder = this.holder
        copy.originalPlayer = this.originalPlayer
        copy.inheritedTriggerPlaceholders = this.inheritedTriggerPlaceholders
        copy.damageEvent = this.damageEvent

        return copy
    }

    override fun hashCode(): Int {
        if (!isHashed) {
            hashCode = computeHashCode()
            isHashed = true
        }

        return hashCode
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TriggerData) return false
        if (other.hashCode() != this.hashCode()) return false

        return holder == other.holder
                && player == other.player
                && victim == other.victim
                && block == other.block
                && event == other.event
                && location == other.location
                && projectile == other.projectile
                && velocity == other.velocity
                && text == other.text
                && value == other.value
                && altValue == other.altValue
    }

    /*
    Everything below this line is *horrible*, but it's the only way to make trigger data
    work nicely with previous versions, when TriggerData was a data class.

    All of this stuff is mangling with how kotlin compiles data classes for the JVM,
    and it's really not pretty.

    DO NOT UNDER ANY CIRCUMSTANCES change or remove this code in any way!
     */

    @Suppress("UNUSED_PARAMETER")
    @Deprecated(
        "This is internal! Do not use!",
        ReplaceWith("TriggerData()"),
        DeprecationLevel.ERROR
    )
    constructor(
        holder: ProvidedHolder?,
        player: Player?,
        victim: LivingEntity?,
        block: Block?,
        event: Event?,
        location: Location?,
        projectile: Projectile?,
        velocity: Vector?,
        item: ItemStack?,
        text: String?,
        value: Double,
        altValue: Double,
        originalPlayer: Player?,
        internal1: Int,
        internal2: kotlin.jvm.internal.DefaultConstructorMarker?
    ) : this(
        GlobalDispatcher,
        player,
        victim,
        block,
        event,
        location,
        projectile,
        velocity,
        item,
        text,
        value,
        altValue
    ) {
        this.holder = holder ?: EmptyProvidedHolder
        this.originalPlayer = originalPlayer
    }

    @Suppress("UNUSED_PARAMETER")
    @Deprecated(
        "This is internal! Do not use!",
        ReplaceWith("TriggerData()"),
        DeprecationLevel.ERROR
    )
    constructor(
        holder: ProvidedHolder?,
        dispatcher: Dispatcher<*>?,
        player: Player?,
        victim: LivingEntity?,
        block: Block?,
        event: Event?,
        location: Location?,
        projectile: Projectile?,
        velocity: Vector?,
        item: ItemStack?,
        text: String?,
        value: Double,
        altValue: Double,
        originalPlayer: Player?,
        internal1: Int,
        internal2: kotlin.jvm.internal.DefaultConstructorMarker?
    ) : this(
        dispatcher ?: GlobalDispatcher,
        player,
        victim,
        block,
        event,
        location,
        projectile,
        velocity,
        item,
        text,
        value,
        altValue
    ) {
        this.holder = holder ?: EmptyProvidedHolder
        this.originalPlayer = originalPlayer
    }
}
