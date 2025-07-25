package com.flash.disco.flashdiscolight.utils

import android.content.Context
import androidx.constraintlayout.motion.widget.Key
import androidx.core.content.edit

object FlashSettings {
    private const val PREFS_NAME= "flash_settings"

    fun save (context: Context, key: String, value: Boolean){
        val prefs=context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putBoolean(key, value) }
    }

    fun save (context: Context, key: String, value: Int){
        val prefs=context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putInt(key, value) }
    }

    fun save (context: Context, key: String, value: String){
        val prefs=context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(key, value) }
    }

    fun get (context: Context, key: String): Boolean {
        val prefs=context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(key, false)
    }

    fun getTime (context: Context, key: String): String {
        val prefs=context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(key, "") ?: ""
    }

    fun getValue (context: Context, key: String): Int {
        val prefs=context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(key, -1)
    }
}