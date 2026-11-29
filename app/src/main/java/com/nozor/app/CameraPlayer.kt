package com.nozor.app

import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.rtsp.RtspMediaSource
import androidx.media3.ui.PlayerView

@OptIn(UnstableApi::class)
@Composable
fun CameraPlayer(url: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var status by remember(url) { mutableStateOf("Connecting…") }
    
    val player = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            val source = RtspMediaSource.Factory()
                .setForceUseRtpTcp(true)
                .setTimeoutMs(12_000)
                .createMediaSource(MediaItem.fromUri(url))
            setMediaSource(source)
            playWhenReady = true
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    status = when (playbackState) {
                        Player.STATE_BUFFERING -> "Connecting / buffering…"
                        Player.STATE_READY -> "LIVE"
                        Player.STATE_ENDED -> "Stream ended"
                        else -> status
                    }
                }
                override fun onPlayerError(error: PlaybackException) {
                    status = "Stream error: ${error.errorCodeName}"
                }
            })
            prepare()
        }
    }

    DisposableEffect(player) {
        onDispose { player.release() }
    }

    Box(modifier.background(Color.Black)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { PlayerView(it).apply { useController = false; this.player = player } },
            update = { it.player = player }
        )
        Text(
            text = status,
            color = if (status == "LIVE") Color.Green else Color.White,
            modifier = Modifier.align(Alignment.BottomStart)
                .padding(6.dp)
                .background(Color(0x99000000))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
