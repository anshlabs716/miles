package com.example.miles.data

import com.example.miles.data.repository.GpxParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

/**
 * Issue #24: the parser must report exactly what the file says — nothing
 * invented, segments split, real timestamps preserved.
 */
class GpxParserTest {

    private val gpx = """<?xml version="1.0" encoding="UTF-8"?>
<gpx version="1.1" creator="test">
  <trk>
    <name>Morning Run</name>
    <type>running</type>
    <trkseg>
      <trkpt lat="52.5200" lon="13.4050"><ele>40.0</ele><time>2026-12-24T08:00:00Z</time></trkpt>
      <trkpt lat="52.5210" lon="13.4060"><ele>41.5</ele><time>2026-12-24T08:01:00Z</time></trkpt>
      <trkpt lat="52.5220" lon="13.4070"><ele>42.0</ele><time>2026-12-24T08:02:00Z</time></trkpt>
    </trkseg>
    <trkseg>
      <trkpt lat="52.5300" lon="13.4100"><ele>45.0</ele><time>2026-12-24T08:10:00Z</time></trkpt>
      <trkpt lat="52.5310" lon="13.4110"><ele>46.0</ele><time>2026-12-24T08:11:00Z</time></trkpt>
    </trkseg>
  </trk>
</gpx>"""

    @Test
    fun `parses both segments as separate tracks data`() {
        val tracks = GpxParser.parse(gpx)
        assertEquals(1, tracks.size)
        assertEquals(2, tracks[0].segments.size)
        assertEquals(3, tracks[0].segments[0].points.size)
        assertEquals(2, tracks[0].segments[1].points.size)
    }

    @Test
    fun `real timestamps and elevations survive`() {
        val p = GpxParser.parse(gpx)[0].segments[0].points
        assertEquals(Instant.parse("2026-12-24T08:00:00Z").toEpochMilli(), p[0].timestampMs)
        assertEquals(40.0, p[0].altitudeMeters!!, 0.0001)
        assertEquals(41.5, p[1].altitudeMeters!!, 0.0001)
    }

    @Test
    fun `name and type captured`() {
        val track = GpxParser.parse(gpx)[0]
        assertEquals("Morning Run", track.name)
        assertEquals("running", track.type)
    }

    @Test
    fun `missing time stays null - nothing invented`() {
        val noTime = """<gpx><trk><name>T</name><trkseg><trkpt lat="1.0" lon="2.0"/></trkseg></trk></gpx>"""
        val tracks = GpxParser.parse(noTime)
        assertEquals(1, tracks.size)
        assertNull(tracks[0].segments[0].points[0].timestampMs)
        assertNull(tracks[0].segments[0].points[0].altitudeMeters)
    }

    @Test
    fun `malformed file yields empty list instead of crashing`() {
        assertTrue(GpxParser.parse("this is not gpx at all").isEmpty())
        assertTrue(GpxParser.parse("<gpx><trk><name>x").isEmpty())
    }

    @Test
    fun `non-gpx content rejected fast`() {
        assertEquals(0, GpxParser.parse("{ \"some\": \"json\" }").size)
    }
}
