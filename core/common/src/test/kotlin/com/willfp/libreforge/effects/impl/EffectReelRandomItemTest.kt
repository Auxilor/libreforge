package com.willfp.libreforge.effects.impl

import org.bukkit.Location
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class EffectReelRandomItemTest {
    @Test
    fun `velocity clears the bank`() {
        val velocity = EffectReelRandomItem.reelVelocity(
            from = Location(null, 9.0, 60.0, 12.0),
            to = Location(null, 0.0, 60.0, 0.0)
        )

        assertEquals(-0.9, velocity.x, 1e-6)
        assertEquals(0.329838, velocity.y, 1e-6)
        assertEquals(-1.2, velocity.z, 1e-6)
    }
}
