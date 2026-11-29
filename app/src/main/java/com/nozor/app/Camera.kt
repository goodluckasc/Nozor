package com.nozor.app

import android.net.Uri
import java.util.UUID

data class DvrDevice(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val host: String,
    val rtspPort: Int = 554,
    val httpPort: Int = 80,
    val username: String,
    val password: String,
    val channelCount: Int = 4,
    val channels: List<CameraChannel> = (1..4).map {
        CameraChannel(number = it, name = "Channel $it")
    }
)

data class CameraChannel(
    val number: Int,
    val name: String,
    val enabled: Boolean = true
)

data class NozorSettings(
    val motionAlerts: Boolean = true,
    val humanAlerts: Boolean = true,
    val offlineAlerts: Boolean = true,
    val notificationSound: Boolean = true,
    val motionSensitivity: Int = 60,
    val irAutoPreference: Boolean = true,
    val lightAutoPreference: Boolean = true
)

fun DvrDevice.rtspUrl(channel: Int, subtype: Int): String {
    val user = Uri.encode(username)
    val pass = Uri.encode(password)
    return "rtsp://$user:$pass@$host:$rtspPort/cam/realmonitor?channel=$channel&subtype=$subtype"
}
