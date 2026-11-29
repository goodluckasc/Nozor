package com.nozor.app

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CameraTile(
    camera: Camera,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }
    // ফোকাস পেলে বাইরের ফাঁকা জায়গা কমে, তাই টাইল নিজে থেকে বড় দেখায়
    val gap by animateDpAsState(if (focused) 2.dp else 14.dp, label = "gap")
    val shape = RoundedCornerShape(12.dp)
    val yellow = Color(0xFFFFD600)

    Box(
        modifier = modifier
            .padding(gap)
            .aspectRatio(16f / 9f)
            .border(
                width = if (focused) 8.dp else 1.dp,
                color = if (focused) yellow else Color.DarkGray,
                shape = shape
            )
            .padding(6.dp)
            .clip(shape)
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClick = onClick)
    ) {
        CameraPlayer(
            url = camera.rtspUrl(subtype = 1),
            modifier = Modifier.fillMaxSize()
        )
        Text(
            text = camera.name,
            color = if (focused) Color.Black else Color.White,
            fontSize = if (focused) 22.sp else 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopStart)
                .background(if (focused) yellow else Color(0x99000000))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}
