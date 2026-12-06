package com.wenubey.oddech.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wenubey.oddech.core.designsystem.SectionHeader
import com.wenubey.oddech.core.model.AppLanguage
import com.wenubey.oddech.core.model.AppSettings
import com.wenubey.oddech.core.model.ThemeMode
import com.wenubey.oddech.feature.settings.generated.resources.Res
import com.wenubey.oddech.feature.settings.generated.resources.about_privacy
import com.wenubey.oddech.feature.settings.generated.resources.about_source
import com.wenubey.oddech.feature.settings.generated.resources.language_system
import com.wenubey.oddech.feature.settings.generated.resources.settings_about
import com.wenubey.oddech.feature.settings.generated.resources.settings_language
import com.wenubey.oddech.feature.settings.generated.resources.settings_theme
import com.wenubey.oddech.feature.settings.generated.resources.settings_title
import com.wenubey.oddech.feature.settings.generated.resources.theme_dark
import com.wenubey.oddech.feature.settings.generated.resources.theme_light
import com.wenubey.oddech.feature.settings.generated.resources.theme_system
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val PRIVACY_URL = "https://wenubey.github.io/oddech/privacy-policy.html"
private const val SOURCE_URL = "https://github.com/wenubey/oddech"

@Composable
fun SettingsRoute(viewModel: SettingsViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(state, viewModel::onThemeChange, viewModel::onLanguageChange)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: AppSettings,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(Res.string.settings_title)) }) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            SectionHeader(stringResource(Res.string.settings_theme), Modifier.padding(top = 8.dp))
            Choices(
                options = ThemeMode.entries,
                selected = state.theme,
                label = {
                    when (it) {
                        ThemeMode.SYSTEM -> stringResource(Res.string.theme_system)
                        ThemeMode.LIGHT -> stringResource(Res.string.theme_light)
                        ThemeMode.DARK -> stringResource(Res.string.theme_dark)
                    }
                },
                onSelect = onThemeChange,
            )

            SectionHeader(stringResource(Res.string.settings_language), Modifier.padding(top = 16.dp))
            Choices(
                options = AppLanguage.entries,
                selected = state.language,
                // Each language is named in itself, so it can be found whatever language is active.
                label = {
                    when (it) {
                        AppLanguage.SYSTEM -> stringResource(Res.string.language_system)
                        AppLanguage.POLISH -> "Polski"
                        AppLanguage.ENGLISH -> "English"
                    }
                },
                onSelect = onLanguageChange,
            )

            SectionHeader(stringResource(Res.string.settings_about), Modifier.padding(top = 16.dp))
            Text(
                "Oddech · GIOŚ",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { uriHandler.openUri(PRIVACY_URL) }) { Text(stringResource(Res.string.about_privacy)) }
                TextButton(onClick = { uriHandler.openUri(SOURCE_URL) }) { Text(stringResource(Res.string.about_source)) }
            }
        }
    }
}

/** A radio group: one row per option, the whole row selectable, announced as radio buttons. */
@Composable
private fun <T> Choices(options: List<T>, selected: T, label: @Composable (T) -> String, onSelect: (T) -> Unit) {
    Column(Modifier.selectableGroup()) {
        options.forEach { option ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .selectable(selected = option == selected, onClick = { onSelect(option) }, role = Role.RadioButton),
            ) {
                RadioButton(selected = option == selected, onClick = null)
                Text(label(option), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 12.dp))
            }
        }
    }
}
