package com.nozor.app

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class CameraStore(context: Context) {
    private val gson = Gson()
    private val prefs = EncryptedSharedPreferences.create(
        context,
        "nozor_secure_prefs",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun loadDevices(): List<DvrDevice> = runCatching {
        val json = prefs.getString(DEVICES_KEY, null) ?: return emptyList()
        val type = object : TypeToken<List<DvrDevice>>() {}.type
        gson.fromJson<List<DvrDevice>>(json, type) ?: emptyList()
    }.getOrDefault(emptyList())

    fun saveDevices(devices: List<DvrDevice>) {
        prefs.edit().putString(DEVICES_KEY, gson.toJson(devices)).apply()
    }

    fun loadSettings(): NozorSettings = runCatching {
        gson.fromJson(prefs.getString(SETTINGS_KEY, null), NozorSettings::class.java)
            ?: NozorSettings()
    }.getOrDefault(NozorSettings())

    fun saveSettings(settings: NozorSettings) {
        prefs.edit().putString(SETTINGS_KEY, gson.toJson(settings)).apply()
    }

    private companion object {
        const val DEVICES_KEY = "dvr_devices_v2"
        const val SETTINGS_KEY = "nozor_settings_v2"
    }
}
