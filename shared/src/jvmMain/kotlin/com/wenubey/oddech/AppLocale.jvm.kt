package com.wenubey.oddech

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

actual object LocalAppLocale {
    /** The JVM's locale at start-up, i.e. the operating system's. */
    private val system: Locale = Locale.getDefault()
    private val current = staticCompositionLocalOf { system.toLanguageTag() }

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        val locale = value?.let(Locale::forLanguageTag) ?: system
        Locale.setDefault(locale)
        return current provides locale.toLanguageTag()
    }
}
