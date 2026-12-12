package com.wenubey.oddech.feature.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import com.wenubey.oddech.core.designsystem.OddechTheme
import com.wenubey.oddech.core.model.AppLanguage
import com.wenubey.oddech.core.model.AppSettings
import com.wenubey.oddech.core.model.ThemeMode
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SettingsScreenTest {

    @Test
    fun showsTheCurrentChoicesAndReportsNewOnes() = runComposeUiTest {
        var theme: ThemeMode? = null
        var language: AppLanguage? = null
        setContent {
            OddechTheme {
                SettingsScreen(AppSettings(ThemeMode.LIGHT, AppLanguage.ENGLISH), { theme = it }, { language = it })
            }
        }

        onNodeWithText("Light").assertIsSelected()
        onNodeWithText("English").assertIsSelected()

        onNodeWithText("Dark").performClick()
        onNodeWithText("Polski").performClick()
        assertEquals(ThemeMode.DARK, theme)
        assertEquals(AppLanguage.POLISH, language)
    }

    @Test
    fun linksTheOfficialSourceAndSaysTheAppIsNotGovernmental() = runComposeUiTest {
        val opened = mutableListOf<String>()
        setContent {
            CompositionLocalProvider(LocalUriHandler provides object : UriHandler {
                override fun openUri(uri: String) { opened += uri }
            }) {
                OddechTheme { SettingsScreen(AppSettings(), {}, {}) }
            }
        }

        onNodeWithText("not a government app", substring = true).assertExists()
        onNodeWithText("powietrze.gios.gov.pl").performScrollTo().performClick()
        assertEquals(listOf("https://powietrze.gios.gov.pl"), opened)
    }
}
