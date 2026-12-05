package com.geodemia.gpscam.ui.capture

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.PorterDuff
import android.os.Handler
import android.os.Looper
import androidx.camera.core.CameraEffect
import androidx.camera.effects.OverlayEffect
import com.geodemia.gpscam.stamp.StampSpec
import com.geodemia.gpscam.stamp.StampRenderer
import com.geodemia.gpscam.support.AppLog

/**
 * Burns the live [StampSpec] onto CameraX's VIDEO_CAPTURE pipeline in real time
 * using [OverlayEffect], caching the rendered transparent overlay bitmap so each
 * video frame only performs a fast GPU/canvas blit.
 */
class VideoStampOverlay(private val context: Context) {
    @Volatile
    private var currentSpec: StampSpec? = null

    private var cachedSpec: StampSpec? = null
    private var cachedWidth = 0
    private var cachedHeight = 0
    private var cachedBitmap: Bitmap? = null
    private val lock = Any()

    val effect: OverlayEffect = OverlayEffect(
        CameraEffect.VIDEO_CAPTURE,
        0,
        Handler(Looper.getMainLooper())
    ) { err ->
        AppLog.w("VideoStamp", "OverlayEffect error", err)
    }.apply {
        setOnDrawListener { frame ->
            val canvas = frame.overlayCanvas
            canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
            val spec = currentSpec ?: return@setOnDrawListener true
            val bufW = canvas.width
            val bufH = canvas.height
            if (bufW <= 0 || bufH <= 0) return@setOnDrawListener true

            val rot = ((frame.rotationDegrees % 360) + 360) % 360
            val uprightW = if (rot == 90 || rot == 270) bufH else bufW
            val uprightH = if (rot == 90 || rot == 270) bufW else bufH

            val bmp = synchronized(lock) {
                if (cachedBitmap == null || cachedSpec != spec || cachedWidth != uprightW || cachedHeight != uprightH) {
                    cachedBitmap?.recycle()
                    cachedBitmap = runCatching {
                        StampRenderer.renderOverlayBitmap(context, uprightW, uprightH, spec)
                    }.getOrNull()
                    cachedSpec = spec
                    cachedWidth = uprightW
                    cachedHeight = uprightH
                }
                cachedBitmap
            } ?: return@setOnDrawListener true

            canvas.save()
            when (rot) {
                90 -> {
                    canvas.translate(0f, bufH.toFloat())
                    canvas.rotate(-90f)
                }
                180 -> {
                    canvas.translate(bufW.toFloat(), bufH.toFloat())
                    canvas.rotate(180f)
                }
                270 -> {
                    canvas.translate(bufW.toFloat(), 0f)
                    canvas.rotate(90f)
                }
            }
            canvas.drawBitmap(bmp, 0f, 0f, null)
            canvas.restore()
            true
        }
    }

    fun updateSpec(spec: StampSpec?) {
        currentSpec = spec
    }

    fun close() {
        runCatching { effect.clearOnDrawListener() }
        runCatching { effect.close() }
        synchronized(lock) {
            cachedBitmap?.recycle()
            cachedBitmap = null
        }
    }
}
