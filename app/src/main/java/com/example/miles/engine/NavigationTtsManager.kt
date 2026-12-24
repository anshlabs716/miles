package com.example.miles.engine

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.miles.data.local.MilesPreferences
import kotlinx.coroutines.flow.firstOrNull
import java.util.Locale

class NavigationTtsManager(
    private val context: Context,
    private val preferences: MilesPreferences? = null
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isTtsReady: Boolean = false
    @Volatile private var voiceAnnouncementsLive: Boolean? = null
    @Volatile private var coachVolumePercentLive: Int = 100

    /** Called when the user flips Coach settings mid-workout (MainActivity pushes prefs). */
    fun applyCoachSettings(voiceAnnouncements: Boolean?, volumePercent: Int) {
        voiceAnnouncementsLive = voiceAnnouncements
        coachVolumePercentLive = volumePercent.coerceIn(0, 100)
    }
    private var lastAnnouncementTimeMs: Long = 0L
    private var lastSpokenMessage: String = ""

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }.onFailure {
            Log.w("NavigationTtsManager", "TTS initialization failed: ${it.message}")
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.getDefault())
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.US)
            }
            tts?.setSpeechRate(1.02f)
            tts?.setPitch(1.0f)
            isTtsReady = true
        } else {
            isTtsReady = false
            Log.w("NavigationTtsManager", "TextToSpeech init status: $status")
        }
    }

    fun speak(text: String, isHighPriority: Boolean = false) {
        if (!isTtsReady || tts == null) return
        // Issue #23: the Coach setting must gate every spoken cue. Before this
        // check, speak() ignored the "Voice Announcements" toggle entirely.
        if (!CoachAudioPolicy.speakAllowed(voiceAnnouncementsLive ?: preferences?.voiceAnnouncements, text)) return

        val now = System.currentTimeMillis()
        if (!isHighPriority && text == lastSpokenMessage && (now - lastAnnouncementTimeMs) < 6000L) {
            return
        }

        lastSpokenMessage = text
        lastAnnouncementTimeMs = now

        val queueMode = if (isHighPriority) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, CoachAudioPolicy.coachVolume(coachVolumePercentLive.takeIf { voiceAnnouncementsLive != null } ?: (preferences?.audioCueVolumePercent ?: 100)))
        }
        val utteranceId = "miles_nav_${System.currentTimeMillis()}"

        runCatching {
            tts?.speak(text, queueMode, params, utteranceId)
        }
    }

    fun announceTurnManeuver(instruction: String, distanceMeters: Double) {
        val distanceText = when {
            distanceMeters < 30.0 -> "Turn now"
            distanceMeters < 1000.0 -> "In ${distanceMeters.toInt()} meters"
            else -> "In ${String.format(Locale.US, "%.1f", distanceMeters / 1000.0)} kilometers"
        }
        val speech = if (distanceMeters < 30.0) {
            "$instruction now"
        } else {
            "$distanceText, $instruction"
        }
        speak(speech)
    }

    fun announceRerouting() {
        speak("Off route. Recalculating route.", isHighPriority = true)
    }

    fun announceArrival(destinationName: String = "your destination") {
        speak("You have arrived at $destinationName.", isHighPriority = true)
    }

    fun announceWorkoutAlert(alertMessage: String) {
        speak(alertMessage, isHighPriority = true)
    }

    fun announceIntervalChange(intervalName: String, durationSec: Int, instruction: String) {
        val durationMins = durationSec / 60
        val durationDesc = if (durationMins > 0) "$durationMins minutes" else "$durationSec seconds"
        val message = if (instruction.isNotBlank()) {
            "$intervalName for $durationDesc. $instruction"
        } else {
            "$intervalName phase for $durationDesc"
        }
        speak(message, isHighPriority = true)
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
            tts = null
            isTtsReady = false
        }
    }
}

/**
 * Pure decision logic for coach/voice audio. Kept side-effect free so the
 * gating behaviour is unit-testable without an Android TTS stack (issue #23).
 */
object CoachAudioPolicy {
    /** Voice announcements are opt-in: null (not yet loaded) keeps legacy behaviour. */
    fun speakAllowed(voiceAnnouncements: Boolean?, text: String): Boolean =
        voiceAnnouncements != false && text.isNotBlank()

    /** Maps the user's 0-100 volume preference to TTS engine volume (was hard-coded 1.0f). */
    fun coachVolume(volumePercent: Int): Float = volumePercent.coerceIn(0, 100) / 100f
}
