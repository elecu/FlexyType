// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import helium314.keyboard.keyboard.KeyboardSwitcher
import helium314.keyboard.keyboard.KeyboardTheme
import helium314.keyboard.latin.R
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.prefs
import helium314.keyboard.settings.NextScreenIcon
import helium314.keyboard.settings.SearchSettingsScreen
import helium314.keyboard.settings.preferences.Preference

private data class FleksyThemePreset(
    val id: String,
    val label: String,
    val bgColor: Color,
    val accentColor: Color,
)

private val FLEKSY_THEME_PRESETS = listOf(
    FleksyThemePreset(KeyboardTheme.THEME_FLEKSY_CHAMELEON, "Chameleon (Auto)", Color(0xFF075E55), Color(0xFF2DD4BF)),
    FleksyThemePreset(KeyboardTheme.THEME_FLEKSY_JET_BLACK, "Jet Black", Color(0xFF000000), Color(0xFF00D2FF)),
    FleksyThemePreset(KeyboardTheme.THEME_FLEKSY_DEEP_BLUE, "Deep Blue", Color(0xFF0A192F), Color(0xFF38BDF8)),
    FleksyThemePreset(KeyboardTheme.THEME_FLEKSY_FRESH, "Fresh", Color(0xFF0F292E), Color(0xFF2DD4BF)),
    FleksyThemePreset(KeyboardTheme.THEME_FLEKSY_KEY_LIME, "Key Lime", Color(0xFF141A10), Color(0xFFA3E635)),
    FleksyThemePreset(KeyboardTheme.THEME_FLEKSY_HOT_PINK, "Hot Pink", Color(0xFF1C0D16), Color(0xFFF43F5E)),
    FleksyThemePreset(KeyboardTheme.THEME_FLEKSY_NEW_LIGHT, "New Light", Color(0xFFECEFF4), Color(0xFF0284C7)),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FleksySettingsScreen(
    onClickTutorial: () -> Unit,
    onClickPhraseBank: () -> Unit,
    onClickTextExpander: () -> Unit,
    onClickPersonalDictionary: () -> Unit,
    onClickSound: () -> Unit,
    onClickBack: () -> Unit,
) {
    val ctx = LocalContext.current
    val prefs = ctx.prefs()

    var fleksyGesturesOn by remember {
        mutableStateOf(prefs.getString(Settings.PREF_FULL_KEYBOARD_SWIPE, Defaults.PREF_FULL_KEYBOARD_SWIPE) == "fleksy")
    }
    var invertVertical by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_FLEKSY_INVERT_VERTICAL, Defaults.PREF_FLEKSY_INVERT_VERTICAL))
    }
    var twoFingerLang by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_FLEKSY_TWO_FINGER_LANG, Defaults.PREF_FLEKSY_TWO_FINGER_LANG))
    }
    var twoFingerVertical by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_FLEKSY_TWO_FINGER_VERTICAL, Defaults.PREF_FLEKSY_TWO_FINGER_VERTICAL))
    }
    var swipeThresholdDp by remember {
        mutableIntStateOf(prefs.getInt(Settings.PREF_FLEKSY_SWIPE_THRESHOLD_DP, Defaults.PREF_FLEKSY_SWIPE_THRESHOLD_DP))
    }
    var aggressiveAutocorrect by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_MORE_AUTO_CORRECTION, Defaults.PREF_MORE_AUTO_CORRECTION))
    }
    var invisibleMode by remember {
        mutableIntStateOf(prefs.getInt(Settings.PREF_FLEKSY_INVISIBLE_MODE, Defaults.PREF_FLEKSY_INVISIBLE_MODE))
    }
    var hideSpacebar by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_FLEKSY_HIDE_SPACEBAR, Defaults.PREF_FLEKSY_HIDE_SPACEBAR))
    }
    var sizePreset by remember {
        mutableStateOf(prefs.getString(Settings.PREF_FLEKSY_SIZE_PRESET, Defaults.PREF_FLEKSY_SIZE_PRESET) ?: "medium")
    }
    var showPopups by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_POPUP_ON, Defaults.PREF_POPUP_ON))
    }
    var boxedKeys by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_THEME_KEY_BORDERS, Defaults.PREF_THEME_KEY_BORDERS))
    }
    var autoCap by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_AUTO_CAP, Defaults.PREF_AUTO_CAP))
    }
    var nextWordPredictions by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_BIGRAM_PREDICTIONS, Defaults.PREF_BIGRAM_PREDICTIONS))
    }
    var emojiPredictions by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_SUGGEST_EMOJIS, Defaults.PREF_SUGGEST_EMOJIS))
    }
    var soundOn by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_SOUND_ON, Defaults.PREF_SOUND_ON))
    }
    var vibrateOn by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_VIBRATE_ON, Defaults.PREF_VIBRATE_ON))
    }
    var showNumberRow by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_SHOW_NUMBER_ROW, Defaults.PREF_SHOW_NUMBER_ROW))
    }
    var showPhraseBar by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_FLEKSY_SHOW_PHRASE_BAR, Defaults.PREF_FLEKSY_SHOW_PHRASE_BAR))
    }
    var currentTheme by remember {
        mutableStateOf(prefs.getString(Settings.PREF_THEME_COLORS, Defaults.PREF_THEME_COLORS) ?: KeyboardTheme.THEME_FLEKSY_JET_BLACK)
    }

    fun reloadKeyboard() {
        runCatching { KeyboardSwitcher.getInstance().setThemeNeedsReload() }
    }

    SearchSettingsScreen(
        onClickBack = onClickBack,
        title = "Modo Fleksy",
        settings = emptyList(),
    ) {
        Scaffold(contentWindowInsets = WindowInsets(0)) { innerPadding ->
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 0. Tutorial interactivo
                FleksySectionCard(title = "Tutorial") {
                    Preference(
                        name = "Tutorial interactivo de gestos Fleksy",
                        description = "Practica todos los gestos en vivo sin salir de la app",
                        onClick = onClickTutorial,
                        icon = R.drawable.ic_settings_gesture
                    ) { NextScreenIcon() }
                }

                // 1. Gestos Fleksy
                FleksySectionCard(title = "Gestos y Escritura Fleksy") {
                    FleksySwitchRow(
                        title = "Gestos Fleksy activos",
                        subtitle = "Der: espacio / punto · Izq: borrar palabra · Arriba/Abajo: sugerencias y puntuación",
                        checked = fleksyGesturesOn,
                        onCheckedChange = {
                            fleksyGesturesOn = it
                            prefs.edit {
                                putString(Settings.PREF_FULL_KEYBOARD_SWIPE, if (it) "fleksy" else "none")
                                if (it) putBoolean(Settings.PREF_GESTURE_INPUT, false)
                            }
                        }
                    )
                    FleksySwitchRow(
                        title = "Invertir swipe arriba / abajo",
                        subtitle = "Intercambia el orden al ciclar sugerencias y signos",
                        checked = invertVertical,
                        onCheckedChange = {
                            invertVertical = it
                            prefs.edit { putBoolean(Settings.PREF_FLEKSY_INVERT_VERTICAL, it) }
                        }
                    )
                    FleksySwitchRow(
                        title = "Swipe con 2 dedos para cambiar idioma",
                        subtitle = "Desliza horizontalmente con dos dedos sobre el teclado",
                        checked = twoFingerLang,
                        onCheckedChange = {
                            twoFingerLang = it
                            prefs.edit { putBoolean(Settings.PREF_FLEKSY_TWO_FINGER_LANG, it) }
                        }
                    )
                    FleksySwitchRow(
                        title = "Swipe 2 dedos arriba / abajo (Tamaño e Invisible)",
                        subtitle = "Encoge el teclado y activa modo invisible al vuelo con 2 dedos",
                        checked = twoFingerVertical,
                        onCheckedChange = {
                            twoFingerVertical = it
                            prefs.edit { putBoolean(Settings.PREF_FLEKSY_TWO_FINGER_VERTICAL, it) }
                        }
                    )
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                        Text(
                            text = "Sensibilidad del swipe (${swipeThresholdDp}dp)",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Menor valor = gestos más cortos y rápidos · Mayor valor = menos falsos positivos",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = swipeThresholdDp.toFloat(),
                            onValueChange = { swipeThresholdDp = it.toInt() },
                            onValueChangeFinished = {
                                prefs.edit { putInt(Settings.PREF_FLEKSY_SWIPE_THRESHOLD_DP, swipeThresholdDp) }
                            },
                            valueRange = 14f..44f
                        )
                    }
                    FleksySwitchRow(
                        title = "Autocorrección agresiva estilo Fleksy",
                        subtitle = "Más tolerante al escribir rápido o en modo invisible",
                        checked = aggressiveAutocorrect,
                        onCheckedChange = {
                            aggressiveAutocorrect = it
                            prefs.edit { putBoolean(Settings.PREF_AUTO_CORRECTION, true) }
                            Settings.applyAutoCorrectAggressivenessPreset(
                                prefs,
                                if (it) Settings.AUTO_CORRECT_LEVEL_AGGRESSIVE else Settings.AUTO_CORRECT_LEVEL_BALANCED
                            )
                        }
                    )
                }

                // 2. Teclado Invisible, Sin Barra Espaciadora y Tamaño
                FleksySectionCard(title = "Teclado Invisible y Diseño") {
                    Text(
                        text = "Nivel de Teclado Invisible",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Settings.FLEKSY_INVISIBLE_OFF to "Visible",
                            Settings.FLEKSY_INVISIBLE_MINIMAL to "Minimal 30%",
                            Settings.FLEKSY_INVISIBLE_FULL to "Invisible 0%"
                        ).forEach { (mode, label) ->
                            FilterChip(
                                selected = invisibleMode == mode,
                                onClick = {
                                    invisibleMode = mode
                                    prefs.edit { putInt(Settings.PREF_FLEKSY_INVISIBLE_MODE, mode) }
                                    reloadKeyboard()
                                },
                                label = { Text(label) }
                            )
                        }
                    }

                    FleksySwitchRow(
                        title = "Modo sin barra espaciadora",
                        subtitle = "Oculta la barra espaciadora (usa swipe derecha para espacio)",
                        checked = hideSpacebar,
                        onCheckedChange = {
                            hideSpacebar = it
                            prefs.edit { putBoolean(Settings.PREF_FLEKSY_HIDE_SPACEBAR, it) }
                            reloadKeyboard()
                        }
                    )

                    Text(
                        text = "Tamaño del teclado",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("small" to "Pequeño", "medium" to "Mediano", "big" to "Grande").forEach { (id, label) ->
                            FilterChip(
                                selected = sizePreset == id,
                                onClick = {
                                    sizePreset = id
                                    Settings.applyFleksySizePreset(prefs, id)
                                    reloadKeyboard()
                                },
                                label = { Text(label) }
                            )
                        }
                    }

                    FleksySwitchRow(
                        title = "Pop-ups al pulsar teclas",
                        subtitle = "Muestra burbuja ampliada sobre cada tecla",
                        checked = showPopups,
                        onCheckedChange = {
                            showPopups = it
                            prefs.edit { putBoolean(Settings.PREF_POPUP_ON, it) }
                        }
                    )
                    FleksySwitchRow(
                        title = "Bordes alrededor de letras (Boxed keys)",
                        subtitle = "Muestra o quita los recuadros de cada tecla",
                        checked = boxedKeys,
                        onCheckedChange = {
                            boxedKeys = it
                            prefs.edit { putBoolean(Settings.PREF_THEME_KEY_BORDERS, it) }
                            reloadKeyboard()
                        }
                    )
                }

                // 2b. Escritura, Predicciones, Sonido y Vibración (Opciones clásicas de Fleksy)
                FleksySectionCard(title = "Escritura, Sonido y Vibración") {
                    FleksySwitchRow(
                        title = "Auto-mayúsculas",
                        subtitle = "Mayúscula automática al iniciar frase o tras doble swipe derecha",
                        checked = autoCap,
                        onCheckedChange = {
                            autoCap = it
                            prefs.edit { putBoolean(Settings.PREF_AUTO_CAP, it) }
                        }
                    )
                    FleksySwitchRow(
                        title = "Predicción de siguiente palabra",
                        subtitle = "Sugiere la siguiente palabra tras aceptar un espacio",
                        checked = nextWordPredictions,
                        onCheckedChange = {
                            nextWordPredictions = it
                            prefs.edit { putBoolean(Settings.PREF_BIGRAM_PREDICTIONS, it) }
                        }
                    )
                    FleksySwitchRow(
                        title = "Sugerencias de emojis",
                        subtitle = "Muestra emojis relacionados en la barra superior al escribir",
                        checked = emojiPredictions,
                        onCheckedChange = {
                            emojiPredictions = it
                            prefs.edit { putBoolean(Settings.PREF_SUGGEST_EMOJIS, it) }
                        }
                    )
                    FleksySwitchRow(
                        title = "Sonido al pulsar / deslizar",
                        subtitle = "Efecto de sonido en taps y gestos",
                        checked = soundOn,
                        onCheckedChange = {
                            soundOn = it
                            prefs.edit { putBoolean(Settings.PREF_SOUND_ON, it) }
                        }
                    )
                    FleksySwitchRow(
                        title = "Vibración al pulsar / deslizar",
                        subtitle = "Feedback háptico al escribir y hacer swipes",
                        checked = vibrateOn,
                        onCheckedChange = {
                            vibrateOn = it
                            prefs.edit { putBoolean(Settings.PREF_VIBRATE_ON, it) }
                        }
                    )
                    Preference(
                        name = "Ajustes avanzados de sonido y packs",
                        description = "Volumen, tono y packs de sonido personalizados",
                        onClick = onClickSound,
                        icon = R.drawable.ic_settings_preferences
                    ) { NextScreenIcon() }
                }

                // 3. Temas rápidos Fleksy
                FleksySectionCard(title = "Temas Fleksy") {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FLEKSY_THEME_PRESETS.forEach { preset ->
                            val selected = currentTheme == preset.id
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) preset.accentColor else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        currentTheme = preset.id
                                        prefs.edit {
                                            putString(Settings.PREF_THEME_COLORS, preset.id)
                                            putString(Settings.PREF_THEME_COLORS_NIGHT, preset.id)
                                        }
                                        reloadKeyboard()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(preset.bgColor)
                                        .border(2.dp, preset.accentColor, CircleShape)
                                )
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

                // 4. Extensiones y Productividad
                FleksySectionCard(title = "Extensiones y Productividad") {
                    FleksySwitchRow(
                        title = "Extensión: Fila numérica",
                        subtitle = "Muestra los números 1-0 de forma fija arriba",
                        checked = showNumberRow,
                        onCheckedChange = {
                            showNumberRow = it
                            prefs.edit { putBoolean(Settings.PREF_SHOW_NUMBER_ROW, it) }
                            reloadKeyboard()
                        }
                    )
                    FleksySwitchRow(
                        title = "Extensión: Barra de Banco de Frases (Hotkeys)",
                        subtitle = "Muestra tus frases rápidas en la barra superior para insertarlas con 1 toque",
                        checked = showPhraseBar,
                        onCheckedChange = {
                            showPhraseBar = it
                            prefs.edit { putBoolean(Settings.PREF_FLEKSY_SHOW_PHRASE_BAR, it) }
                            reloadKeyboard()
                        }
                    )
                    Preference(
                        name = "Gestionar Banco de Frases (Hotkeys)",
                        description = "Añade, edita o elimina tus frases de un toque",
                        onClick = onClickPhraseBank,
                        icon = R.drawable.ic_edit
                    ) { NextScreenIcon() }
                    Preference(
                        name = "Atajos de texto (Shortcuts)",
                        description = "Expande abreviaturas automáticamente al escribir",
                        onClick = onClickTextExpander,
                        icon = R.drawable.ic_settings_correction
                    ) { NextScreenIcon() }
                    Preference(
                        name = "Diccionario personal (Importar / Exportar)",
                        description = "Gestiona o importa tus palabras en .txt sin cuentas",
                        onClick = onClickPersonalDictionary,
                        icon = R.drawable.ic_settings_languages
                    ) { NextScreenIcon() }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun FleksySectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
            content()
        }
    }
}

@Composable
private fun FleksySwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
