package com.example.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppConstants
import com.example.data.AppDestination
import com.example.data.AppPreferences
import com.example.data.AppSettingsState
import com.example.data.InstalledAppInfo
import com.example.data.InstalledAppsRepository
import com.example.data.MainTab
import com.example.data.WebSessionConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val selectedTab: MainTab = MainTab.WHATSAPP,
    val destination: AppDestination = AppDestination.Home,
    val isProUnlocked: Boolean = false,
    val pendingProFeatureName: String? = null,
    val settings: AppSettingsState = AppSettingsState(),
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val isLoadingApps: Boolean = false,
    val appsLoadedOnce: Boolean = false,
    val appsQuery: String = "",
    val showSystemApps: Boolean = false,
    val clearSessionsToken: Long = 0L,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = AppPreferences(application)
    private val appsRepository = InstalledAppsRepository(application)

    private val _uiState = MutableStateFlow(
        MainUiState(
            settings = preferences.loadSettings(),
            clearSessionsToken = preferences.getClearToken(),
        ),
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(selectedTab = tab, destination = AppDestination.Home) }
        if (tab == MainTab.APPS && !_uiState.value.appsLoadedOnce) {
            refreshInstalledApps()
        }
    }

    fun navigateTo(destination: AppDestination) {
        _uiState.update { it.copy(destination = destination) }
    }

    fun navigateBackHome() {
        _uiState.update { it.copy(destination = AppDestination.Home) }
    }

    fun showProDialog(featureName: String) {
        _uiState.update { it.copy(pendingProFeatureName = featureName) }
    }

    fun dismissProDialog() {
        _uiState.update { it.copy(pendingProFeatureName = null) }
    }

    fun openGoPremiumFromDialog() {
        _uiState.update {
            it.copy(
                pendingProFeatureName = null,
                destination = AppDestination.GoPremium,
            )
        }
    }

    fun buildSessionIntent(session: WebSessionConfig): Intent {
        val state = _uiState.value
        val desktopMode = if (session.defaultDesktopMode) true else state.settings.defaultDesktopMode
        return Intent().apply {
            setClassName(getApplication<Application>().packageName, session.activityClassName)
            putExtra(AppConstants.EXTRA_URL, session.url)
            putExtra(AppConstants.EXTRA_TITLE, session.title)
            putExtra(AppConstants.EXTRA_SESSION_ID, session.id)
            putExtra(AppConstants.EXTRA_DESKTOP_MODE, desktopMode)
            putExtra(AppConstants.EXTRA_THIRD_PARTY_COOKIES, state.settings.thirdPartyCookiesEnabled)
            putExtra(AppConstants.EXTRA_CONFIRM_EXIT, state.settings.confirmBeforeExitWeb)
            putExtra(AppConstants.EXTRA_CLEAR_TOKEN, state.clearSessionsToken)
        }
    }

    fun updateDesktopModeDefault(enabled: Boolean) {
        preferences.setDefaultDesktopMode(enabled)
        _uiState.update { it.copy(settings = it.settings.copy(defaultDesktopMode = enabled)) }
    }

    fun updateThirdPartyCookies(enabled: Boolean) {
        preferences.setThirdPartyCookiesEnabled(enabled)
        _uiState.update { it.copy(settings = it.settings.copy(thirdPartyCookiesEnabled = enabled)) }
    }

    fun updateConfirmBeforeExit(enabled: Boolean) {
        preferences.setConfirmBeforeExitWeb(enabled)
        _uiState.update { it.copy(settings = it.settings.copy(confirmBeforeExitWeb = enabled)) }
    }

    fun markClearAllSessions() {
        val token = preferences.bumpClearToken()
        _uiState.update { it.copy(clearSessionsToken = token) }
    }

    fun updateAppsQuery(query: String) {
        _uiState.update { it.copy(appsQuery = query) }
    }

    fun toggleShowSystemApps(showSystem: Boolean) {
        _uiState.update { it.copy(showSystemApps = showSystem) }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingApps = true) }
            val apps = appsRepository.loadLaunchableApps()
            _uiState.update {
                it.copy(
                    installedApps = apps,
                    isLoadingApps = false,
                    appsLoadedOnce = true,
                )
            }
        }
    }
}
