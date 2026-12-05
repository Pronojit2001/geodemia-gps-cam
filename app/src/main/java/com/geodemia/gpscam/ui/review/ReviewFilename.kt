package com.geodemia.gpscam.ui.review

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Builds the human-quotable capture filename shown on the review screen and
 * used as the MediaStore display name, e.g. `IMG_20260731_014052_Champadanga.jpg`.
 * Address-derived so field staff can read it aloud on site (design section 04).
 * Seconds are included so two shots in the same minute never share a name.
 * Pure; no Android dependency.
 */
object ReviewFilename {
    fun generate(place: String?, epochMs: Long): String {
        val ts = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(epochMs))
        val slug = slug(place)
        return if (slug != null) "IMG_${ts}_$slug.jpg" else "IMG_$ts.jpg"
    }

    fun generateVideo(place: String?, epochMs: Long): String {
        val ts = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(epochMs))
        val slug = slug(place)
        return if (slug != null) "VID_${ts}_$slug.mp4" else "VID_$ts.mp4"
    }

    private fun slug(place: String?): String? = place
        ?.substringBefore(",")
        ?.trim()
        ?.filter { it.isLetterOrDigit() }
        ?.takeIf { it.isNotBlank() }

    /** "0:12" or "1:05:03" for video duration badges and recording timers. */
    fun formatDuration(durationMs: Long): String {
        val totalSec = (durationMs / 1000L).coerceAtLeast(0L)
        val hours = totalSec / 3600L
        val minutes = (totalSec % 3600L) / 60L
        val seconds = totalSec % 60L
        return if (hours > 0) String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        else String.format(Locale.US, "%d:%02d", minutes, seconds)
    }

    /** "3.2 MB" / "812 KB" — for the size caption under the filename. */
    fun formatSize(bytes: Long): String = when {
        bytes >= 1_000_000 -> "%.1f MB".format(Locale.US, bytes / 1_000_000.0)
        bytes >= 1_000 -> "%d KB".format(Locale.US, bytes / 1_000)
        else -> "$bytes B"
    }
}
