package com.wenubey.oddech.core.database

import app.cash.sqldelight.db.SqlDriver

/** Opens the on-device SQLite database; each platform stores it where its apps keep data. */
expect class DatabaseDriverFactory {
    fun create(): SqlDriver
}

internal const val DATABASE_NAME = "oddech.db"

fun createDatabase(driver: SqlDriver): OddechDatabase = OddechDatabase(driver)
