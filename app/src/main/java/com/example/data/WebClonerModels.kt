package com.example.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector

enum class MainTab {
    WHATSAPP,
    WEB,
    AI,
    APPS,
}

sealed interface AppDestination {
    data object Home : AppDestination
    data object SecretText : AppDestination
    data object TextRepeater : AppDestination
    data object DirectChat : AppDestination
    data object GoPremium : AppDestination
    data object Settings : AppDestination
    data object Faq : AppDestination
}

data class WebSessionConfig(
    val id: String,
    val title: String,
    val subtitle: String,
    val domain: String,
    val url: String,
    val isPro: Boolean,
    val defaultDesktopMode: Boolean,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBackground: Color,
    val activityClassName: String,
    val sessionTag: String,
)

data class InstalledAppInfo(
    val label: String,
    val packageName: String,
    val versionName: String,
    val isSystemApp: Boolean,
    val icon: ImageBitmap?,
)

data class FaqItem(
    val question: String,
    val answer: String,
)

data class AppSettingsState(
    val defaultDesktopMode: Boolean = false,
    val thirdPartyCookiesEnabled: Boolean = true,
    val confirmBeforeExitWeb: Boolean = false,
)

object AppConstants {
    const val BKASH_NUMBER = "01719359646"
    const val PRO_PRICE = "150 BDT"
    const val PRO_DIALOG_MESSAGE = "This is a PRO feature. bKash: 01719359646, Price: 150 BDT"
    const val APP_VERSION = "1.0.0"

    const val EXTRA_URL = "extra_url"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_SESSION_ID = "extra_session_id"
    const val EXTRA_DESKTOP_MODE = "extra_desktop_mode"
    const val EXTRA_THIRD_PARTY_COOKIES = "extra_third_party_cookies"
    const val EXTRA_CONFIRM_EXIT = "extra_confirm_exit"
    const val EXTRA_CLEAR_TOKEN = "extra_clear_token"
}
