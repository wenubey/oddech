package com.wenubey.oddech.core.model

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** [tag] is a BCP 47 language tag; null follows the device language. */
enum class AppLanguage(val tag: String?) { SYSTEM(null), POLISH("pl"), ENGLISH("en") }

data class AppSettings(val theme: ThemeMode = ThemeMode.SYSTEM, val language: AppLanguage = AppLanguage.SYSTEM)
