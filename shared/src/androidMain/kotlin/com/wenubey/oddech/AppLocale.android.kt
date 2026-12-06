package com.wenubey.oddech

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

actual object LocalAppLocale {
    @Suppress("DEPRECATION") // updateConfiguration: the documented way for Compose resources to follow an in-app locale
    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        val configuration = LocalConfiguration.current
        // "Same as device" reads the system locale, not a default this process may already have overridden.
        val locale = value?.let(Locale::forLanguageTag) ?: Resources.getSystem().configuration.locales[0]
        Locale.setDefault(locale)
        configuration.setLocale(locale)
        val resources = LocalContext.current.resources
        resources.updateConfiguration(configuration, resources.displayMetrics)
        return LocalConfiguration provides configuration
    }
}
