package com.example.miles.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Issue #23: the Coach setting must gate every spoken cue, and the configured
 * volume must actually reach the TTS engine instead of a hard-coded 1.0f.
 */
class CoachAudioPolicyTest {

    @Test
    fun `speak allowed when coach is explicitly on`() {
        assertTrue(CoachAudioPolicy.speakAllowed(voiceAnnouncements = true, text = "Split: 1 km"))
    }

    @Test
    fun `speak blocked when coach is off`() {
        // Regression: this was the reported bug — TTS played with the Coach setting off.
        assertFalse(CoachAudioPolicy.speakAllowed(voiceAnnouncements = false, text = "Split: 1 km"))
    }

    @Test
    fun `speak allowed when preferences not yet loaded (legacy behaviour)`() {
        assertTrue(CoachAudioPolicy.speakAllowed(voiceAnnouncements = null, text = "Split: 1 km"))
    }

    @Test
    fun `blank text never spoken`() {
        assertFalse(CoachAudioPolicy.speakAllowed(voiceAnnouncements = true, text = "  "))
        assertFalse(CoachAudioPolicy.speakAllowed(voiceAnnouncements = null, text = ""))
    }

    @Test
    fun `volume maps percent into engine range`() {
        assertEquals(0.0f, CoachAudioPolicy.coachVolume(0))
        assertEquals(0.8f, CoachAudioPolicy.coachVolume(80))
        assertEquals(1.0f, CoachAudioPolicy.coachVolume(100))
    }

    @Test
    fun `volume clamps out-of-range prefs`() {
        assertEquals(0.0f, CoachAudioPolicy.coachVolume(-20))
        assertEquals(1.0f, CoachAudioPolicy.coachVolume(240))
    }
}
