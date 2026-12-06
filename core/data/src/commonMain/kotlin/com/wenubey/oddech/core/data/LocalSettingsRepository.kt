package com.wenubey.oddech.core.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.wenubey.oddech.core.database.OddechDatabase
import com.wenubey.oddech.core.model.AppLanguage
import com.wenubey.oddech.core.model.AppSettings
import com.wenubey.oddech.core.model.ThemeMode
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

internal class LocalSettingsRepository(database: OddechDatabase, private val io: CoroutineDispatcher) : SettingsRepository {

    private val queries = database.oddechQueries

    override fun observeSettings(): Flow<AppSettings> = queries.selectSettings().asFlow().mapToList(io).map { rows ->
        val values = rows.associate { it.key to it.value_ }
        AppSettings(
            theme = values[THEME]?.let { v -> ThemeMode.entries.firstOrNull { it.name == v } } ?: ThemeMode.SYSTEM,
            language = values[LANGUAGE]?.let { v -> AppLanguage.entries.firstOrNull { it.name == v } } ?: AppLanguage.SYSTEM,
        )
    }

    override suspend fun setTheme(theme: ThemeMode) {
        withContext(io) { queries.upsertSetting(THEME, theme.name) }
    }

    override suspend fun setLanguage(language: AppLanguage) {
        withContext(io) { queries.upsertSetting(LANGUAGE, language.name) }
    }

    private companion object {
        const val THEME = "theme"
        const val LANGUAGE = "language"
    }
}
