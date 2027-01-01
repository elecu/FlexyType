// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.screens

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.net.toUri
import helium314.keyboard.latin.BuildConfig
import helium314.keyboard.latin.R
import helium314.keyboard.latin.common.Links
import helium314.keyboard.latin.utils.JniUtils
import helium314.keyboard.latin.utils.SubtypeLocaleUtils.displayName
import helium314.keyboard.latin.utils.SubtypeSettings
import helium314.keyboard.latin.utils.prefs
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.settings.NextScreenIcon
import helium314.keyboard.settings.SearchSettingsScreen
import helium314.keyboard.settings.updates.AppUpdatesManager
import helium314.keyboard.settings.Theme
import helium314.keyboard.settings.dialogs.SponsorDialog
import helium314.keyboard.settings.initPreview
import helium314.keyboard.settings.preferences.Preference
import helium314.keyboard.settings.previewDark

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
    onClickGesture: () -> Unit,
    onClickLibraries: () -> Unit,
    onClickDictionaries: () -> Unit,
    onClickAIIntegration: () -> Unit,
    onClickBack: () -> Unit,
) {
    SearchSettingsScreen(
        onClickBack = onClickBack,
        title = stringResource(R.string.ime_settings),
        settings = emptyList(),
    ) {
        val enabledSubtypes = remember { SubtypeSettings.getEnabledSubtypes(true) }
        val enabledSubtypesDescription = remember(enabledSubtypes) {
            enabledSubtypes.joinToString(", ") { it.displayName() }
        }
        val ctx = LocalContext.current
        val prefs = ctx.prefs()
        val neverShowAgain = prefs.getBoolean(
            Settings.PREF_DONT_SHOW_SPONSOR_DIALOG,
            Defaults.PREF_DONT_SHOW_SPONSOR_DIALOG
        )
        val lastShown = prefs.getLong(
            Settings.PREF_LAST_SPONSOR_DIALOG_SHOWN,
            Defaults.PREF_LAST_SPONSOR_DIALOG_SHOWN
        )
        var settingsOpenCount by remember { mutableStateOf(prefs.getInt("settings_open_count", 0)) }
        LaunchedEffect(Unit) {
            val newCount = settingsOpenCount + 1
            prefs.edit { putInt("settings_open_count", newCount) }
            settingsOpenCount = newCount
            AppUpdatesManager.checkUpdatesIfNeeded(ctx)
        }
        val updateTrigger by AppUpdatesManager.updateState.collectAsState()
        val hasAnyUpdate = remember(updateTrigger) { AppUpdatesManager.hasAnyUpdate(ctx) }
        val hasPluginUpdate = remember(updateTrigger) { AppUpdatesManager.hasAnyPluginUpdate(ctx) }

        Scaffold(contentWindowInsets = WindowInsets(0)) { innerPadding ->
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .padding(vertical = 8.dp)
            ) {
                // Group 0: FlexyType — Modo Fleksy, Banco de Frases, Atajos y Diccionario
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Column {
                        Preference(
                            name = "Modo Fleksy (Gestos, Invisible, Temas y Tamaño)",
                            description = "Gestos Fleksy, teclado invisible, modo sin espacio y extensiones",
                            onClick = { helium314.keyboard.settings.SettingsDestination.navigateTo(helium314.keyboard.settings.SettingsDestination.FleksyMode) },
                            icon = R.drawable.ic_settings_gesture
                        ) { NextScreenIcon() }
                        Preference(
                            name = "Tutorial interactivo de gestos",
                            description = "Guía y zona de práctica en vivo para los gestos Fleksy",
                            onClick = { helium314.keyboard.settings.SettingsDestination.navigateTo(helium314.keyboard.settings.SettingsDestination.FleksyTutorial) },
                            icon = R.drawable.ic_settings_about
                        ) { NextScreenIcon() }
                        Preference(
                            name = "Banco de Frases (Hotkeys)",
                            description = "Frases rápidas de 1 toque en la barra superior",
                            onClick = { helium314.keyboard.settings.SettingsDestination.navigateTo(helium314.keyboard.settings.SettingsDestination.PhraseBank) },
                            icon = R.drawable.ic_edit
                        ) { NextScreenIcon() }
                        Preference(
                            name = stringResource(R.string.text_expander_title),
                            description = "Atajos de texto que se expanden al escribir",
                            onClick = { helium314.keyboard.settings.SettingsDestination.navigateTo(helium314.keyboard.settings.SettingsDestination.TextExpander) },
                            icon = R.drawable.ic_settings_correction
                        ) { NextScreenIcon() }
                        Preference(
                            name = "Diccionario personal (Importar / Exportar)",
                            description = "Palabras guardadas e importación .txt sin cuentas",
                            onClick = { helium314.keyboard.settings.SettingsDestination.navigateTo(helium314.keyboard.settings.SettingsDestination.PersonalDictionaries) },
                            icon = R.drawable.ic_settings_languages
                        ) { NextScreenIcon() }
                    }
                }

                // Group 1: General (Languages, Preferences, Appearance, Toolbar)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Column {
                        Preference(
                            name = stringResource(R.string.language_and_layouts_title),
                            description = enabledSubtypesDescription,
                            onClick = onClickLanguage,
                            icon = R.drawable.ic_settings_languages
                        ) { NextScreenIcon() }
                        Preference(
                            name = "Dictado por voz (Whisper Offline)",
                            description = "Reconocimiento de voz 100% local sin internet (ES-MX / EN-UK)",
                            onClick = { helium314.keyboard.settings.SettingsDestination.navigateTo(helium314.keyboard.settings.SettingsDestination.OfflineVoice) },
                            icon = R.drawable.sym_keyboard_voice_rounded
                        ) { NextScreenIcon() }
                        Preference(
                            name = "Corrector IA (Gemini Flash gratis · EN-UK / ES-MX)",
                            description = "Corrige verbos y orden de palabras respetando inglés británico y modismos locales",
                            onClick = onClickAIIntegration,
                            icon = R.drawable.ic_proofread
                        ) { NextScreenIcon() }
                        Preference(
                            name = "Cuaderno de Aprendizaje (Puntuación y errores)",
                            description = "Precisión, racha limpia y repaso de correcciones",
                            onClick = { helium314.keyboard.settings.SettingsDestination.navigateTo(helium314.keyboard.settings.SettingsDestination.LearningLog) },
                            icon = R.drawable.ic_edit
                        ) { NextScreenIcon() }
                        Preference(
                            name = stringResource(R.string.settings_screen_preferences),
                            onClick = onClickPreferences,
                            icon = R.drawable.ic_settings_preferences
                        ) { NextScreenIcon() }
                        Preference(
                            name = stringResource(R.string.settings_screen_appearance),
                            onClick = onClickAppearance,
                            icon = R.drawable.ic_settings_appearance
                        ) { NextScreenIcon() }
                        Preference(
                            name = stringResource(R.string.settings_screen_toolbar),
                            onClick = onClickToolbar,
                            icon = R.drawable.ic_settings_toolbar
                        ) { NextScreenIcon() }
                    }
                }

                // Group 2: Typing (Gesture, Correction, Dictionaries)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Column {
                        Preference(
                            name = stringResource(R.string.settings_screen_gesture),
                            onClick = onClickGestureTyping,
                            icon = R.drawable.ic_settings_gesture
                        ) { NextScreenIcon() }
                        Preference(
                            name = stringResource(R.string.settings_screen_correction),
                            onClick = onClickTextCorrection,
                            icon = R.drawable.ic_settings_correction
                        ) { NextScreenIcon() }
                        Preference(
                            name = stringResource(R.string.settings_screen_suggestions),
                            onClick = onClickSuggestions,
                            icon = R.drawable.ic_settings_suggestions
                        ) { NextScreenIcon() }
                        Preference(
                            name = stringResource(R.string.text_expander_title),
                            onClick = { helium314.keyboard.settings.SettingsDestination.navigateTo(helium314.keyboard.settings.SettingsDestination.TextExpander) },
                            icon = R.drawable.ic_edit
                        ) { NextScreenIcon() }
                    }
                }

                // Group 3: Other (Advanced, About)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Column {
                        Preference(
                            name = stringResource(R.string.settings_screen_advanced),
                            onClick = onClickAdvanced,
                            icon = R.drawable.ic_settings_advanced
                        ) { NextScreenIcon() }
                        Preference(
                            name = stringResource(R.string.settings_screen_updates),
                            onClick = onClickUpdates,
                            icon = R.drawable.ic_settings_updates
                        ) { NextScreenIcon(hasUpdateBadge = hasAnyUpdate) }
                        Preference(
                            name = stringResource(R.string.settings_screen_about),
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
            MainSettingsScreen({}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
        }
    }
}
