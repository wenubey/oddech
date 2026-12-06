package com.wenubey.oddech.core.data

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.wenubey.oddech.core.database.OddechDatabase
import kotlin.test.Test
import kotlin.test.assertEquals

/** Installs from before settings existed (schema 1) must gain the table without losing their data. */
class MigrationTest {

    @Test
    fun version1GainsTheSettingsTableAndKeepsFavourites() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        OddechDatabase.Schema.create(driver)
        // Recreate a version-1 database: today's schema without the setting table, plus a favourite.
        driver.execute(null, "DROP TABLE setting", 0)
        driver.execute(null, "INSERT INTO favorite (station_id, added_at) VALUES (52, 1)", 0)

        OddechDatabase.Schema.migrate(driver, oldVersion = 1, newVersion = OddechDatabase.Schema.version)

        val db = OddechDatabase(driver)
        db.oddechQueries.upsertSetting("theme", "DARK")
        assertEquals(listOf("DARK"), db.oddechQueries.selectSettings().executeAsList().map { it.value_ })
        assertEquals(listOf(52L), db.oddechQueries.selectFavoriteIds().executeAsList())
    }
}
