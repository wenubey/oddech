package com.wenubey.oddech.feature.settings

import com.wenubey.oddech.core.data.SettingsRepository
import com.wenubey.oddech.core.model.AppLanguage
import com.wenubey.oddech.core.model.AppSettings
import com.wenubey.oddech.core.model.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

private class FakeSettings : SettingsRepository {
    val state = MutableStateFlow(AppSettings())
    override fun observeSettings() = state
    override suspend fun setTheme(theme: ThemeMode) = state.update { it.copy(theme = theme) }
    override suspend fun setLanguage(language: AppLanguage) = state.update { it.copy(language = language) }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun choicesAreSavedAndReflected() = runTest {
        val repo = FakeSettings()
        val vm = SettingsViewModel(repo)

        vm.onThemeChange(ThemeMode.DARK)
        vm.onLanguageChange(AppLanguage.POLISH)

        assertEquals(AppSettings(ThemeMode.DARK, AppLanguage.POLISH), repo.state.value)
        assertEquals(AppSettings(ThemeMode.DARK, AppLanguage.POLISH), vm.uiState.first { it.theme == ThemeMode.DARK })
    }
}
