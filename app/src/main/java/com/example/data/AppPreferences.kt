package com.example.data

import android.content.Context

class AppPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): AppSettingsState = AppSettingsState(
        defaultDesktopMode = prefs.getBoolean(KEY_DESKTOP_MODE, false),
        thirdPartyCookiesEnabled = prefs.getBoolean(KEY_THIRD_PARTY_COOKIES, true),
        confirmBeforeExitWeb = prefs.getBoolean(KEY_CONFIRM_EXIT, false),
    )

    fun setDefaultDesktopMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DESKTOP_MODE, enabled).apply()
    }

    fun setThirdPartyCookiesEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_THIRD_PARTY_COOKIES, enabled).apply()
    }

    fun setConfirmBeforeExitWeb(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_CONFIRM_EXIT, enabled).apply()
    }

    fun getClearToken(): Long = prefs.getLong(KEY_CLEAR_TOKEN, 0L)

    fun bumpClearToken(): Long {
        val next = System.currentTimeMillis()
        prefs.edit().putLong(KEY_CLEAR_TOKEN, next).apply()
        return next
    }

    companion object {
        private const val PREFS_NAME = "webcloner_ai_prefs"
        private const val KEY_DESKTOP_MODE = "default_desktop_mode"
        private const val KEY_THIRD_PARTY_COOKIES = "third_party_cookies"
        private const val KEY_CONFIRM_EXIT = "confirm_exit_web"
        private const val KEY_CLEAR_TOKEN = "clear_sessions_token"
    }
}
