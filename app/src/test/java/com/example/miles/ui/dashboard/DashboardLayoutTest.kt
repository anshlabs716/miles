package com.example.miles.ui.dashboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DashboardLayoutTest {
    @Test
    fun `round trip preserves order visibility and size`() {
        val cards = DashboardLayout.default().toMutableList()
        cards[0] = cards[0].copy(size = DashboardCardSize.EXPANDED, visible = false)
        val restored = DashboardLayout.deserialize(DashboardLayout.serialize(cards))
        assertEquals(cards, restored)
    }

    @Test
    fun `unknown entries dropped missing entries appended in default order`() {
        val cards = DashboardLayout.deserialize("RINGS:1:COMPACT;NOT_A_CARD:1:STANDARD")
        assertEquals(DashboardCardId.RINGS, cards.first().id)
        assertEquals(DashboardCardSize.COMPACT, cards.first().size)
        assertEquals(DashboardCardId.entries.size, cards.size)
    }

    @Test
    fun `reorder moves within bounds`() {
        val cards = DashboardLayout.default()
        val moved = DashboardLayout.move(cards, DashboardCardId.RINGS, up = true)
        assertEquals(cards, moved)
        val movedDown = DashboardLayout.move(cards, DashboardCardId.RINGS, up = false)
        assertEquals(DashboardCardId.QUICK_SPORTS, movedDown.first().id)
        assertEquals(DashboardCardId.RINGS, movedDown[1].id)
    }

    @Test
    fun `hidden card survives round trip`() {
        val cards = DashboardLayout.default().map { if (it.id == DashboardCardId.PET) it.copy(visible = false) else it }
        val restored = DashboardLayout.deserialize(DashboardLayout.serialize(cards))
        assertFalse(restored.first { it.id == DashboardCardId.PET }.visible)
        assertTrue(restored.first { it.id == DashboardCardId.RINGS }.visible)
    }
}
