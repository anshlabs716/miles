package com.example.miles.engine

/**
 * Issue #21: Active Minutes used to credit every minute that contained any
 * detected step — even shuffling 10 feet to the fridge. The reporter suggested
 * a distance floor (~500 ft); we accumulate real measured movement and only
 * credit an active minute once that floor is crossed.
 */
object ActiveMinutesPolicy {
    /** ~500 ft in metres (reporter's suggested floor). */
    const val DISTANCE_THRESHOLD_M = 152.4

    /** Fallback stride (2.5 ft) when the user hasn't set a height. */
    const val DEFAULT_STRIDE_M = 0.762

    fun stepsToMeters(steps: Int, strideMeters: Double = DEFAULT_STRIDE_M): Double =
        steps.coerceAtLeast(0) * strideMeters

    /** True when accumulated real movement crosses the active-minutes floor. */
    fun shouldCredit(pendingSteps: Int, strideMeters: Double = DEFAULT_STRIDE_M,
                     thresholdMeters: Double = DISTANCE_THRESHOLD_M): Boolean =
        // Epsilon guards the floating-point edge: 200 * 0.762 == 152.39999...98,
        // which must still count as having reached 152.4.
        stepsToMeters(pendingSteps, strideMeters) + 1e-9 >= thresholdMeters

    /** Steps consumed when a credit is granted; the remainder keeps accumulating. */
    fun stepsConsumedPerCredit(strideMeters: Double = DEFAULT_STRIDE_M,
                               thresholdMeters: Double = DISTANCE_THRESHOLD_M): Int =
        kotlin.math.ceil(thresholdMeters / strideMeters).toInt().coerceAtLeast(1)
}
