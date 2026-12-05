package com.geodemia.gpscam.ui.legal

import com.geodemia.gpscam.util.launchSafely
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.geodemia.gpscam.analytics.Analytics
import com.geodemia.gpscam.data.AppDatabase
import com.geodemia.gpscam.data.CapturePreferences
import com.geodemia.gpscam.location.map.OfflineMaps
import com.geodemia.gpscam.stamp.StampPreferences
import com.geodemia.gpscam.storage.MediaStoreImageSaver
import com.geodemia.gpscam.support.AppLog
import com.geodemia.gpscam.support.CrashCatcher
import com.geodemia.gpscam.support.ReportThreads
import com.geodemia.gpscam.ui.onboarding.OnboardingPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class AboutLegalViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.get(application)
    private val stampPreferences = StampPreferences(application)
    private val capturePreferences = CapturePreferences(application)
    private val onboardingPreferences = OnboardingPreferences(application)

    /**
     * Clears the app's own data: the capture index and projects, geocode cache,
     * every cached file (map tiles, half-saved captures), saved offline map
     * areas, org logo, every preference (stamp, capture incl. the copy folder
     * and its access grant, profile/onboarding), report conversations, the app
     * log and the analytics choice. Deliberately does NOT touch the saved
     * photos themselves (nor copies already written to the copy folder): those
     * live in the user's gallery and are theirs to keep or delete. The UI says so.
     *
     * [onDone] gets true when everything went, false when some part failed
     * (the rest is still cleared).
     */
    fun deleteAllData(onDone: (Boolean) -> Unit) {
        viewModelScope.launchSafely(tag = "AboutLegal", onError = { onDone(false) }) {
            val context = getApplication<Application>()
            var ok = true
            withContext(Dispatchers.IO) {
                // Photos index, geocode cache and projects in one go.
                runCatching { db.clearAllTables() }.onFailure { ok = false; AppLog.w("AboutLegal", "clearAllTables failed", it) }
                runCatching { File(context.filesDir, "org_logo.png").delete() }
                runCatching { File(context.filesDir, "org_logo").deleteRecursively() }
                // Everything in cache: map tiles plus any capture_*.jpg a killed
                // process left behind mid-save (those hold unstamped photos).
                runCatching { context.cacheDir.listFiles()?.forEach { it.deleteRecursively() } }
                // The copy folder's grant would otherwise outlive the setting that used it.
                runCatching {
                    context.contentResolver.persistedUriPermissions.forEach { p ->
                        context.contentResolver.releasePersistableUriPermission(
                            p.uri,
                            (if (p.isReadPermission) android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION else 0) or
                                (if (p.isWritePermission) android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION else 0)
                        )
                    }
                }
                runCatching { MediaStoreImageSaver.forgetCopies(context) }
                runCatching { ReportThreads.clearAll(context) }.onFailure { ok = false }
                runCatching { CrashCatcher.clear(context) }
                runCatching { AppLog.clear() }
            }
            capturePreferences.setCopyFolder(null)
            capturePreferences.setActiveProject(null)
            capturePreferences.setNote("")
            capturePreferences.setFlashMode(0)
            stampPreferences.clearAll()
            onboardingPreferences.clearAll()
            if (!runCatching { OfflineMaps.deleteAll(context) }.getOrDefault(false)) ok = false
            if (Analytics.isAvailable) {
                // Collection off now; dropping the stored choice makes the next launch ask again.
                Analytics.setConsent(context, usage = false, demographics = false)
                withContext(Dispatchers.IO) { context.deleteSharedPreferences("analytics_consent") }
            }
            onDone(ok)
        }
    }
}
