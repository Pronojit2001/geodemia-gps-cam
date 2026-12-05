package com.geodemia.gpscam.ui.review

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewFilenameVideoTest {
    @Test
    fun generateVideo_withPlace_usesVidPrefixAndMp4Extension() {
        val name = ReviewFilename.generateVideo("North Gate, Site 4", 1_700_000_000_000L)
        assertTrue(name.startsWith("VID_"))
        assertTrue(name.endsWith("_NorthGate.mp4"))
    }

    @Test
    fun generateVideo_withoutPlace_usesTimestampOnly() {
        val name = ReviewFilename.generateVideo(null, 1_700_000_000_000L)
        assertTrue(name.startsWith("VID_"))
        assertTrue(name.endsWith(".mp4"))
    }

    @Test
    fun formatDuration_formatsSecondsMinutesHours() {
        assertEquals("0:00", ReviewFilename.formatDuration(0L))
        assertEquals("0:09", ReviewFilename.formatDuration(9_400L))
        assertEquals("1:05", ReviewFilename.formatDuration(65_000L))
        assertEquals("1:02:03", ReviewFilename.formatDuration(3_723_000L))
    }
}
