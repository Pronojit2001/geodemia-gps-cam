package com.geodemia.gpscam.ui.common

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage

/**
 * Lightweight inline video player backed by Android's [VideoView] and
 * [MediaController], showing a Coil-decoded poster frame until the user taps play.
 */
@Composable
fun VideoPlayerPane(
    uriString: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var started by remember(uriString) { mutableStateOf(false) }
    val videoView = remember(uriString) {
        VideoView(context).apply {
            val hostView = this
            val controller = MediaController(context).apply { setAnchorView(hostView) }
            setMediaController(controller)
            setVideoURI(Uri.parse(uriString))
        }
    }

    DisposableEffect(videoView) {
        onDispose { runCatching { videoView.stopPlayback() } }
    }

    Box(modifier = modifier.background(Color.Black), contentAlignment = Alignment.Center) {
        if (started) {
            AndroidView(
                factory = {
                    videoView.apply {
                        setOnPreparedListener { mp ->
                            mp.isLooping = false
                            start()
                        }
                        setOnCompletionListener { started = false }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AsyncImage(
                model = uriString,
                contentDescription = "Video thumbnail",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xB3000000))
                    .clickable(role = Role.Button, onClickLabel = "Play video") { started = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.PlayArrow,
                    contentDescription = "Play video",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}
