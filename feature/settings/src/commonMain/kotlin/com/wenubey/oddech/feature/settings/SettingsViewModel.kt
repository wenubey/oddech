package com.wenubey.oddech.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wenubey.oddech.core.data.SettingsRepository
import com.wenubey.oddech.core.model.AppLanguage
import com.wenubey.oddech.core.model.AppSettings
import com.wenubey.oddech.core.model.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val settings: SettingsRepository) : ViewModel() {

    val uiState: StateFlow<AppSettings> =
        settings.observeSettings().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun onThemeChange(theme: ThemeMode) {
        viewModelScope.launch { settings.setTheme(theme) }
    }

    fun onLanguageChange(language: AppLanguage) {
        viewModelScope.launch { settings.setLanguage(language) }
    }
}
