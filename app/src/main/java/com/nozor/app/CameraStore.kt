package com.nozor.app

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson

class CameraStore(context: Context) {

    private val gson = Gson()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "nozor_secure_prefs",
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun load(): List<Camera> {
        val json = prefs.getString(KEY, null) ?: return emptyList()
        return gson.fromJson(json, Array<Camera>::class.java).toList()
    }

    fun save(cameras: List<Camera>) {
        prefs.edit().putString(KEY, gson.toJson(cameras)).apply()
    }

    private companion object {
        const val KEY = "cameras"
    }
}
