package com.nozor.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun CameraTile(
    device: DvrDevice,
    channel: CameraChannel,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.padding(5.dp).clickable(enabled = channel.enabled) { onOpen() }) {
        Column(Modifier.background(Color.Black)) {
            Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
                if (channel.enabled) {
                    CameraPlayer(
                        url = device.rtspUrl(channel.number, 1),
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text("Channel disabled", color = Color.LightGray, modifier = Modifier.padding(12.dp))
                }
            }
            Text(
                "${device.name} • ${channel.name}",
                color = Color.White,
                modifier = Modifier.padding(9.dp)
            )
        }
    }
}
