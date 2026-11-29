package com.nozor.app

import android.net.Uri

data class Camera(
    val id: String,
    val name: String,
    val host: String,
    val port: Int = 554,
    val username: String,
    val password: String,
    val channel: Int = 1
) {
    // subtype 0 = মেইন স্ট্রিম (ফুল-স্ক্রিন), subtype 1 = সাব স্ট্রিম (গ্রিড)
    fun rtspUrl(subtype: Int): String {
        val user = Uri.encode(username)
        val pass = Uri.encode(password)
        return "rtsp://$user:$pass@$host:$port/cam/realmonitor?channel=$channel&subtype=$subtype"
    }
}
