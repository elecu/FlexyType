// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import helium314.keyboard.latin.R
import helium314.keyboard.latin.utils.SubtypeLocaleUtils.displayName
import helium314.keyboard.latin.utils.SubtypeSettings
import helium314.keyboard.settings.NextScreenIcon
import helium314.keyboard.settings.SearchSettingsScreen
import helium314.keyboard.settings.SettingsDestination
import helium314.keyboard.settings.Theme
import helium314.keyboard.settings.initPreview
import helium314.keyboard.settings.preferences.Preference
import helium314.keyboard.settings.previewDark
import helium314.keyboard.settings.updates.AppUpdatesManager

@Composable
fun MainSettingsScreen(
    onClickUpdates: () -> Unit,
    onClickAbout: () -> Unit,
    onClickTextCorrection: () -> Unit,
    onClickSuggestions: () -> Unit,
    onClickPreferences: () -> Unit,
    onClickToolbar: () -> Unit,
    onClickGestureTyping: () -> Unit,
    onClickAdvanced: () -> Unit,
    onClickAppearance: () -> Unit,
    onClickLanguage: () -> Unit,
    onClickLibraries: () -> Unit,
    onClickAIIntegration: () -> Unit,
    onClickBack: () -> Unit,
) {
    val enabledSubtypes = remember { SubtypeSettings.getEnabledSubtypes(true) }
    val enabledSubtypesDescription = remember(enabledSubtypes) {
        enabledSubtypes.joinToString(", ") { it.displayName() }
    }
    var testText by remember { mutableStateOf("") }

    val context = LocalContext.current
    val updateState by AppUpdatesManager.updateState.collectAsState()
    val hasUpdate = remember(updateState) { AppUpdatesManager.hasAnyUpdate(context) }
    LaunchedEffect(Unit) { AppUpdatesManager.checkUpdatesIfNeeded(context) }

    SearchSettingsScreen(
        onClickBack = onClickBack,
        title = "FlexyType",
        settings = emptyList(),
    ) {
        Scaffold(contentWindowInsets = WindowInsets(0)) { innerPadding ->
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .imePadding()
                    .padding(vertical = 8.dp)
            ) {
                OutlinedTextField(
                    value = testText,
                    onValueChange = { testText = it },
                    placeholder = { Text("Tap to test keyboard...") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )

                // Core Fleksy
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column {
                        Preference(
                            name = "Customize",
                            description = "Live preview · Themes, invisible, size & gestures",
                            onClick = { SettingsDestination.navigateTo(SettingsDestination.FleksyMode) },
                            icon = R.drawable.ic_settings_appearance
                        ) { NextScreenIcon() }
                        Preference(
                            name = stringResource(R.string.language_and_layouts_title),
                            description = enabledSubtypesDescription,
                            onClick = onClickLanguage,
                            icon = R.drawable.ic_settings_languages
                        ) { NextScreenIcon() }
                        Preference(
                            name = "Personal dictionary",
                            onClick = { SettingsDestination.navigateTo(SettingsDestination.PersonalDictionaries) },
                            icon = R.drawable.ic_settings_languages
                        ) { NextScreenIcon() }
                        Preference(
                            name = "Hotkeys",
                            onClick = { SettingsDestination.navigateTo(SettingsDestination.PhraseBank) },
                            icon = R.drawable.ic_edit
                        ) { NextScreenIcon() }
                        Preference(
                            name = "Shortcuts",
                            onClick = { SettingsDestination.navigateTo(SettingsDestination.TextExpander) },
                            icon = R.drawable.ic_settings_correction
                        ) { NextScreenIcon() }
                        Preference(
                            name = "Tutorial",
                            onClick = { SettingsDestination.navigateTo(SettingsDestination.FleksyTutorial) },
                            icon = R.drawable.ic_settings_gesture
                        ) { NextScreenIcon() }
                    }
                }

                // Extras (Whisper Offline, AI Proofread, Learning)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column {
                        Preference(
                            name = "Voice (Whisper Offline)",
                            onClick = { SettingsDestination.navigateTo(SettingsDestination.OfflineVoice) },
                            icon = R.drawable.sym_keyboard_voice_rounded
                        ) { NextScreenIcon() }
                        Preference(
                            name = "AI Proofread",
                            onClick = onClickAIIntegration,
                            icon = R.drawable.ic_proofread
                        ) { NextScreenIcon() }
                        Preference(
                            name = "Learning",
                            onClick = { SettingsDestination.navigateTo(SettingsDestination.LearningLog) },
                            icon = R.drawable.ic_edit
                        ) { NextScreenIcon() }
                        Preference(
                            name = stringResource(R.string.settings_screen_updates),
                            description = if (hasUpdate) stringResource(R.string.updates_new_update_title) else null,
                            onClick = onClickUpdates,
                            icon = R.drawable.ic_settings_updates
                        ) { NextScreenIcon() }
                        Preference(
                            name = "About",
                            onClick = onClickAbout,
                            icon = R.drawable.ic_settings_about
                        ) { NextScreenIcon() }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun PreviewScreen() {
    initPreview(LocalContext.current)
    Theme(previewDark) {
        Surface {
            MainSettingsScreen({}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
        }
    }
}
