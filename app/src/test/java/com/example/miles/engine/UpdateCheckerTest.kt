package com.example.miles.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {
    @Test
    fun `newer version code shows the update card`() {
        assertTrue(UpdateChecker.shouldShowUpdate(latestVersionCode = 14, currentVersionCode = 13))
    }

    @Test
    fun `same or older version code stays silent`() {
        assertFalse(UpdateChecker.shouldShowUpdate(latestVersionCode = 13, currentVersionCode = 13))
        assertFalse(UpdateChecker.shouldShowUpdate(latestVersionCode = 12, currentVersionCode = 13))
    }

    @Test
    fun `the checker never installs - only links out`() {
        // Documentation-as-test: the flow must end at the Releases URL.
        assertEquals("https://github.com/anshlabs716/miles/releases", UpdateChecker.RELEASES_URL)
    }
}
