package com.example.miles.data.repository

import org.xml.sax.Attributes
import org.xml.sax.helpers.DefaultHandler
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import javax.xml.parsers.SAXParserFactory

/**
 * Faithful GPX parsing (issue #24). Pure JVM (SAX), no Android dependencies,
 * so imports can be unit-tested without Robolectric.
 *
 * Guarantees: every emitted value comes from the file. Missing <time> stays
 * null — the caller decides the fallback and labels it. Nothing is invented.
 */
data class GpxPoint(
    val latitude: Double,
    val longitude: Double,
    val altitudeMeters: Double?,
    val timestampMs: Long?
)

data class GpxSegment(val points: List<GpxPoint>)

data class GpxTrackData(
    val name: String?,
    val type: String?,
    val segments: List<GpxSegment>
)

object GpxParser {

    fun parse(content: String): List<GpxTrackData> {
        if (!content.contains("<gpx", ignoreCase = true)) return emptyList()
        return try {
            val handler = Handler()
            SAXParserFactory.newInstance().apply { isNamespaceAware = false }.newSAXParser()
                .parse(content.byteInputStream(), handler)
            handler.tracks
        } catch (_: Exception) {
            emptyList()
        }
    }

    /** Accepts the ISO-8601 shapes GPX files actually use. Null when absent/unparseable. */
    fun parseTimestamp(raw: String): Long? = runCatching {
        val t = raw.trim()
        when {
            t.isEmpty() -> null
            t.endsWith("Z") || t.last() == 'z' || t.contains('+') || Regex("-[0-9]{2}:[0-9]{2}$").containsMatchIn(t) ->
                Instant.parse(t).toEpochMilli()
            else -> LocalDateTime.parse(t, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                .toInstant(ZoneOffset.UTC).toEpochMilli()
        }
    }.getOrNull()

    private class Handler : DefaultHandler() {
        val tracks = mutableListOf<GpxTrackData>()
        private var inTrk = false
        private var inTrkseg = false
        private var inTrkpt = false
        private var inEle = false
        private var inTime = false
        private var inName = false
        private var inType = false
        private var text = StringBuilder()
        private var curName: String? = null
        private var curType: String? = null
        private var curLat = 0.0
        private var curLon = 0.0
        private var curEle: Double? = null
        private var curTime: Long? = null
        private val curPoints = mutableListOf<GpxPoint>()
        private val curSegments = mutableListOf<GpxSegment>()

        override fun startElement(uri: String?, localName: String?, qName: String?, attributes: Attributes?) {
            when (qName) {
                "trk" -> { inTrk = true; curName = null; curType = null; curSegments.clear() }
                "trkseg" -> { inTrkseg = true; curPoints.clear() }
                "trkpt" -> {
                    inTrkpt = true
                    curLat = attributes?.getValue("lat")?.toDoubleOrNull() ?: return
                    curLon = attributes?.getValue("lon")?.toDoubleOrNull() ?: return
                    curEle = null; curTime = null
                }
                "ele" -> if (inTrkpt) { inEle = true; text.setLength(0) }
                "time" -> if (inTrkpt) { inTime = true; text.setLength(0) }
                "name" -> if (inTrk && !inTrkpt) { inName = true; text.setLength(0) }
                "type" -> if (inTrk && !inTrkpt) { inType = true; text.setLength(0) }
            }
        }

        override fun characters(ch: CharArray?, start: Int, length: Int) {
            if (inEle || inTime || inName || inType) text.append(ch, start, length)
        }

        override fun endElement(uri: String?, localName: String?, qName: String?) {
            when (qName) {
                "ele" -> { if (inEle) { curEle = text.toString().trim().toDoubleOrNull(); inEle = false } }
                "time" -> { if (inTime) { curTime = parseTimestamp(text.toString()); inTime = false } }
                "name" -> { if (inName) { curName = text.toString().trim().ifEmpty { null }; inName = false } }
                "type" -> { if (inType) { curType = text.toString().trim().ifEmpty { null }; inType = false } }
                "trkpt" -> {
                    if (inTrkpt) {
                        curPoints.add(GpxPoint(curLat, curLon, curEle, curTime))
                        inTrkpt = false
                    }
                }
                "trkseg" -> {
                    if (inTrkseg && curPoints.isNotEmpty()) {
                        curSegments.add(GpxSegment(curPoints.toList()))
                        curPoints.clear()
                    }
                    inTrkseg = false
                }
                "trk" -> {
                    if (inTrk) {
                        if (curSegments.isNotEmpty()) {
                            tracks.add(GpxTrackData(curName, curType, curSegments.toList()))
                        }
                        curSegments.clear()
                        inTrk = false
                    }
                }
            }
        }
    }
}
