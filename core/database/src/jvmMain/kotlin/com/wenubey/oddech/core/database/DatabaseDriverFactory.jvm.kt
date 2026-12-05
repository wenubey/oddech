package com.wenubey.oddech.core.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.io.File
import java.util.Properties

/** Desktop: the per-user app-data folder of the OS (macOS, Windows or Linux). */
actual class DatabaseDriverFactory(private val directory: File = appDataDirectory()) {
    actual fun create(): SqlDriver {
        directory.mkdirs()
        // This constructor creates the schema on first run and migrates it on later versions.
        return JdbcSqliteDriver("jdbc:sqlite:${File(directory, DATABASE_NAME).absolutePath}", Properties(), OddechDatabase.Schema)
    }
}

internal fun appDataDirectory(): File {
    val os = System.getProperty("os.name").lowercase()
    val home = System.getProperty("user.home")
    return when {
        "mac" in os -> File(home, "Library/Application Support/Oddech")
        "win" in os -> File(System.getenv("APPDATA") ?: "$home\\AppData\\Roaming", "Oddech")
        else -> File(System.getenv("XDG_DATA_HOME") ?: "$home/.local/share", "oddech")
    }
}
