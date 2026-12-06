package com.wenubey.oddech

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue

/**
 * Overrides the language Compose resources resolve strings in, for the language chosen in settings.
 * [provides] null to follow the device again. Each platform switches its own notion of the current
 * language (Android configuration, iOS AppleLanguages, JVM default Locale); the caller wraps the UI
 * in key(language) so every string is read again.
 */
expect object LocalAppLocale {
    @Composable
    infix fun provides(value: String?): ProvidedValue<*>
}
