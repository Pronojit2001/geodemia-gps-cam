package com.geodemia.gpscam

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.VideoFrameDecoder
import com.geodemia.gpscam.location.map.OfflineMaps
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GeodemiaGpsCamApp : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .components { add(VideoFrameDecoder.Factory()) }
        .build()

    /** Lives as long as the process; for work that must outlast any one screen. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        com.geodemia.gpscam.support.AppLog.init(this)
        // Google Play build only, and only after consent; a no-op in the foss build.
        com.geodemia.gpscam.analytics.Analytics.init(this)
        com.geodemia.gpscam.support.CrashCatcher.install(this)
        // Native crashes and freezes from the last run (Android 11+), kept for the crash offer.
        appScope.launch(Dispatchers.IO) { runCatching { com.geodemia.gpscam.support.CrashCatcher.collectSystemExits(this@GeodemiaGpsCamApp) } }
        // A shot is held in cache only until it is saved; one left by a killed process
        // still has GPS in it and is never coming back, so remove it.
        appScope.launch(Dispatchers.IO) {
            runCatching {
                val cutoff = System.currentTimeMillis() - 60 * 60 * 1000L
                cacheDir.listFiles { f -> f.name.startsWith("capture_") && f.lastModified() < cutoff }?.forEach { it.delete() }
            }
        }
        // Answers to the user's own reports: keep the background check scheduled while a
        // conversation is open, and look once now that the app is open.
        appScope.launch(Dispatchers.IO) {
            runCatching {
                com.geodemia.gpscam.support.ReplyCheckWorker.createChannel(this@GeodemiaGpsCamApp)
                com.geodemia.gpscam.support.ReplyCheckWorker.sync(this@GeodemiaGpsCamApp)
                com.geodemia.gpscam.support.ReplyCheckWorker.checkSoon(this@GeodemiaGpsCamApp)
            }
        }
        // Picks up offline map downloads that were cut off when the app last closed.
        appScope.launch { runCatching { OfflineMaps.load(this@GeodemiaGpsCamApp) } }
    }
}
