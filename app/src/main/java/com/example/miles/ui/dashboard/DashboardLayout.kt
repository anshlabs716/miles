package com.example.miles.ui.dashboard

/**
 * Issue: make the dashboard the user's own — every card can be shown/hidden,
 * resized (compact / standard / expanded) and reordered, and the layout
 * persists across restarts. Hand-rolled serialization keeps this pure-JVM
 * unit-testable (no org.json in unit tests).
 */
enum class DashboardCardId { RINGS, QUICK_SPORTS, WEATHER, STREAKS, RECORDS, TELEMETRY, PET, RECENT }

enum class DashboardCardSize { COMPACT, STANDARD, EXPANDED }

data class DashboardCardState(
    val id: DashboardCardId,
    val visible: Boolean = true,
    val size: DashboardCardSize = DashboardCardSize.STANDARD
)

object DashboardLayout {

    const val LABEL_RINGS = "Today's Activity Rings"
    const val LABEL_QUICK_SPORTS = "Quick Start Sports"
    const val LABEL_WEATHER = "Weather & Environment"
    const val LABEL_STREAKS = "Daily Goals & Streaks"
    const val LABEL_RECORDS = "Personal Records"
    const val LABEL_TELEMETRY = "Hardware Telemetry"
    const val LABEL_PET = "Fitness Pet"
    const val LABEL_RECENT = "Recent Workouts"

    fun label(id: DashboardCardId): String = when (id) {
        DashboardCardId.RINGS -> LABEL_RINGS
        DashboardCardId.QUICK_SPORTS -> LABEL_QUICK_SPORTS
        DashboardCardId.WEATHER -> LABEL_WEATHER
        DashboardCardId.STREAKS -> LABEL_STREAKS
        DashboardCardId.RECORDS -> LABEL_RECORDS
        DashboardCardId.TELEMETRY -> LABEL_TELEMETRY
        DashboardCardId.PET -> LABEL_PET
        DashboardCardId.RECENT -> LABEL_RECENT
    }

    fun default(): List<DashboardCardState> = DashboardCardId.entries.map { DashboardCardState(it) }

    /** "RINGS:1:S;QUICK_SPORTS:1:M;..." — unknown entries are dropped, missing ones appended. */
    fun serialize(cards: List<DashboardCardState>): String =
        cards.joinToString(";") { "${it.id.name}:${if (it.visible) 1 else 0}:${it.size.name}" }

    fun deserialize(raw: String?): List<DashboardCardState> {
        val byId = default().associateBy { it.id }.toMutableMap()
        val ordered = mutableListOf<DashboardCardState>()
        raw?.split(';')?.forEach { entry ->
            val parts = entry.split(':')
            if (parts.size == 3) {
                val id = DashboardCardId.entries.firstOrNull { it.name == parts[0] } ?: return@forEach
                val state = byId.remove(id) ?: return@forEach
                ordered.add(
                    state.copy(
                        visible = parts[1] == "1",
                        size = DashboardCardSize.entries.firstOrNull { it.name == parts[2] } ?: state.size
                    )
                )
            }
        }
        // Cards the saved layout did not mention: keep default state, in default order.
        return ordered + byId.values.toList()
    }

    fun move(cards: List<DashboardCardState>, id: DashboardCardId, up: Boolean): List<DashboardCardState> {
        val idx = cards.indexOfFirst { it.id == id }
        if (idx < 0) return cards
        val target = if (up) idx - 1 else idx + 1
        if (target !in cards.indices) return cards
        val mutable = cards.toMutableList()
        val item = mutable.removeAt(idx)
        mutable.add(target, item)
        return mutable
    }
}
