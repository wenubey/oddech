package com.wenubey.oddech

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import platform.Foundation.NSLocale
import platform.Foundation.NSUserDefaults
import platform.Foundation.preferredLanguages

actual object LocalAppLocale {
    private const val LANGUAGES_KEY = "AppleLanguages"
    private val current = staticCompositionLocalOf { NSLocale.preferredLanguages.first() as String }

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        val defaults = NSUserDefaults.standardUserDefaults
        // Compose resources read NSLocale.preferredLanguages, which honours the app's AppleLanguages.
        if (value == null) defaults.removeObjectForKey(LANGUAGES_KEY) else defaults.setObject(listOf(value), LANGUAGES_KEY)
        return current provides (value ?: NSLocale.preferredLanguages.first() as String)
    }
}
