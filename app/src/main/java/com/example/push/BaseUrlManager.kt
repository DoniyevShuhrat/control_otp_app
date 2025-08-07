package com.example.push

import android.content.Context
import androidx.core.content.edit

class BaseUrlManager(context: Context) {
    private val prefs = context.getSharedPreferences("prefs", Context.MODE_PRIVATE)

    fun saveBaseUrl(url: String) {
        prefs.edit { putString("base_url", url) }
    }

    fun getBaseUrl(): String {
        return prefs.getString("base_url", "http://65.108.246.48:8080/")!!
    }

    fun saveSender(sender: String) {
        prefs.edit { putString("sender", sender) }
    }

    fun getSender(): String {
        return prefs.getString("sender", "")!!
    }

}
