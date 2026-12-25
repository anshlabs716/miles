package com.example.miles.engine

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Issue: "check for new update — doesn't install, only takes to GitHub releases."
 * Opt-in, throttled, read-only: one GET to the public releases API, no
 * download, no install — the app only deep-links the user to the Releases page.
 */
object UpdateChecker {
    const val RELEASES_URL = "https://github.com/anshlabs716/miles/releases"
    private const val API_URL = "https://api.github.com/repos/anshlabs716/miles/releases/latest"

    data class UpdateInfo(val tagName: String, val htmlUrl: String)

    /** Pure decision: show the card only when the latest release is NEWER. */
    fun shouldShowUpdate(latestVersionCode: Int, currentVersionCode: Int): Boolean =
        latestVersionCode > currentVersionCode

    /** One network call; returns null on any failure (never throws to the UI). */
    fun fetchLatestRelease(): UpdateInfo? = runCatching {
        val conn = URL(API_URL).openConnection() as HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        try {
            if (conn.responseCode != 200) return@runCatching null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name").ifEmpty { return@runCatching null }
            UpdateInfo(tagName = tag, htmlUrl = RELEASES_URL)
        } finally {
            conn.disconnect()
        }
    }.getOrNull()
}
