package com.wenubey.oddech.core.data

import com.wenubey.oddech.core.model.AppLanguage
import com.wenubey.oddech.core.model.AppSettings
import com.wenubey.oddech.core.model.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsRepositoryTest {
    private val db = inMemoryDatabase()
    private val repo = LocalSettingsRepository(db, Dispatchers.Unconfined)

    @Test
    fun defaultsUntilSomethingIsChosen() = runTest {
        assertEquals(AppSettings(ThemeMode.SYSTEM, AppLanguage.SYSTEM), repo.observeSettings().first())
    }

    @Test
    fun choicesAreStoredAndReplaced() = runTest {
        repo.setTheme(ThemeMode.DARK)
        repo.setLanguage(AppLanguage.POLISH)
        repo.setLanguage(AppLanguage.ENGLISH)

        assertEquals(AppSettings(ThemeMode.DARK, AppLanguage.ENGLISH), repo.observeSettings().first())
    }

    @Test
    fun unknownStoredValuesFallBackToDefaults() = runTest {
        db.oddechQueries.upsertSetting("theme", "SEPIA") // e.g. written by a newer version

        assertEquals(ThemeMode.SYSTEM, repo.observeSettings().first().theme)
    }
}
