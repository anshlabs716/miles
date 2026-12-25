package com.example.miles.tiles

import org.junit.Assert.assertEquals
import org.junit.Test

class PrimarySportMappingTest {
    @Test
    fun `primary sport maps to activity type`() {
        assertEquals(com.example.miles.data.model.ActivityType.RUNNING, "RUNNING".primarySportAsActivityType())
        assertEquals(com.example.miles.data.model.ActivityType.CYCLING, "cycling".primarySportAsActivityType())
        assertEquals(com.example.miles.data.model.ActivityType.WALKING, "WALKING".primarySportAsActivityType())
    }

    @Test
    fun `unknown sport falls back to running`() {
        assertEquals(com.example.miles.data.model.ActivityType.RUNNING, "SWIMMING".primarySportAsActivityType())
        assertEquals(com.example.miles.data.model.ActivityType.RUNNING, "".primarySportAsActivityType())
    }
}
