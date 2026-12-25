package com.example.miles.ui.pet

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChibikaEggTest {
    @Test
    fun `seven taps unlock`() {
        var taps = 0
        var unlocked = false
        repeat(7) { taps += 1; if (chibikaUnlockedAfterTap(taps)) unlocked = true }
        assertTrue(unlocked)
        assertEquals(7, taps)
    }

    @Test
    fun `fewer than seven taps do not unlock`() {
        assertFalse(chibikaUnlockedAfterTap(6))
        assertFalse(chibikaUnlockedAfterTap(0))
    }

    @Test
    fun `taps beyond seven stay unlocked`() {
        assertTrue(chibikaUnlockedAfterTap(99))
    }

    @Test
    fun `name is hardcoded`() {
        assertEquals("chibika", CHIBIKA_NAME)
    }
}
