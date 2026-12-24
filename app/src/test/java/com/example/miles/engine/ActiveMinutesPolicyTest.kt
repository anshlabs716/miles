package com.example.miles.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Issue #21: Active Minutes must ignore micro-movement. A minute only counts
 * once ~500 ft (152.4 m) of real measured movement has accumulated.
 */
class ActiveMinutesPolicyTest {

    @Test
    fun `tiny shuffle does not credit an active minute`() {
        // The exact reporter complaint: 10 ft of movement counted as activity.
        val tenFeetInSteps = 4 // ~3 m at 0.762 m stride
        assertFalse(ActiveMinutesPolicy.shouldCredit(tenFeetInSteps))
    }

    @Test
    fun `crossing the 500 ft floor credits`() {
        val stepsFor152m = (152.4 / ActiveMinutesPolicy.DEFAULT_STRIDE_M).toInt() // ~200 steps
        assertTrue(ActiveMinutesPolicy.shouldCredit(stepsFor152m))
        assertFalse(ActiveMinutesPolicy.shouldCredit(stepsFor152m - 1))
    }

    @Test
    fun `zero steps never credit`() {
        assertFalse(ActiveMinutesPolicy.shouldCredit(0))
    }

    @Test
    fun `negative input clamps to zero`() {
        assertFalse(ActiveMinutesPolicy.shouldCredit(-50))
        assertEquals(0.0, ActiveMinutesPolicy.stepsToMeters(-5))
    }

    @Test
    fun `consumption carries the remainder`() {
        val consumed = ActiveMinutesPolicy.stepsConsumedPerCredit()
        assertEquals(200, consumed)
        // 250 steps -> one credit, 50 steps carry over toward the next one
        val after = 250 - consumed
        assertFalse(ActiveMinutesPolicy.shouldCredit(after))
        assertTrue(ActiveMinutesPolicy.shouldCredit(after + 150))
    }
}
