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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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
    FleksyThemePreset(KeyboardTheme.THEME_FLEKSY_CHAMELEON, "Chameleon", Color(0xFF075E55), Color(0xFF2DD4BF)),
    FleksyThemePreset(KeyboardTheme.THEME_FLEKSY_JET_BLACK, "Jet Black", Color(0xFF1C1C1C), Color(0xFF6EC3B9)),
    FleksyThemePreset(KeyboardTheme.THEME_FLEKSY_DEEP_BLUE, "Deep Blue", Color(0xFF082C4A), Color(0xFF38BDF8)),
    FleksyThemePreset(KeyboardTheme.THEME_FLEKSY_FRESH, "Fresh", Color(0xFFFFFFFF), Color(0xFF322659)),
    FleksyThemePreset(KeyboardTheme.THEME_FLEKSY_KEY_LIME, "Key Lime", Color(0xFF7BD852), Color(0xFF303030)),
    FleksyThemePreset(KeyboardTheme.THEME_FLEKSY_SUNFLOWER, "Sunflower", Color(0xFFFBC02D), Color(0xFF303030)),
    FleksyThemePreset(KeyboardTheme.THEME_FLEKSY_HOT_PINK, "Hot Pink", Color(0xFFC2185B), Color(0xFFFF80AB)),
    FleksyThemePreset(KeyboardTheme.THEME_FLEKSY_NEW_LIGHT, "Light", Color(0xFFD4D4D4), Color(0xFF404040)),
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
    var magicButton by remember {
        mutableStateOf(prefs.getString(Settings.PREF_FLEKSY_MAGIC_BUTTON, Defaults.PREF_FLEKSY_MAGIC_BUTTON) ?: "emoji")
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

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var previewText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        runCatching {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    fun reloadKeyboard() {
        runCatching {
            KeyboardSwitcher.getInstance().setThemeNeedsReload()
            KeyboardSwitcher.getInstance().reloadKeyboard()
        }
    }

    SearchSettingsScreen(
        onClickBack = onClickBack,
        title = "Fleksy",
        settings = emptyList(),
    ) {
        Scaffold(contentWindowInsets = WindowInsets(0)) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
            ) {
                // Pinned live-test bar so the real keyboard stays open below while customizing
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = previewText,
                        onValueChange = { previewText = it },
                        placeholder = { Text("Live keyboard preview...") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester)
                    )
                    if (previewText.isNotEmpty()) {
                        TextButton(onClick = { previewText = "" }) {
                            Text("Clear")
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                FleksySectionCard(title = "Gestures") {
                    Preference(
                        name = "Gesture tutorial",
                        onClick = onClickTutorial,
                        icon = R.drawable.ic_settings_gesture
                    ) { NextScreenIcon() }
                    FleksySwitchRow(
                        title = "Fleksy gestures",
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
                        title = "Invert swipe up / down",
                        checked = invertVertical,
                        onCheckedChange = {
                            invertVertical = it
                            prefs.edit { putBoolean(Settings.PREF_FLEKSY_INVERT_VERTICAL, it) }
                        }
                    )
                    FleksySwitchRow(
                        title = "2-finger language switch",
                        checked = twoFingerLang,
                        onCheckedChange = {
                            twoFingerLang = it
                            prefs.edit { putBoolean(Settings.PREF_FLEKSY_TWO_FINGER_LANG, it) }
                        }
                    )
                    FleksySwitchRow(
                        title = "2-finger resize / invisible",
                        checked = twoFingerVertical,
                        onCheckedChange = {
                            twoFingerVertical = it
                            prefs.edit { putBoolean(Settings.PREF_FLEKSY_TWO_FINGER_VERTICAL, it) }
                        }
                    )
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                        Text(
                            text = "Swipe sensitivity (${swipeThresholdDp}dp)",
                            style = MaterialTheme.typography.bodyMedium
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
                }

                FleksySectionCard(title = "Look") {
                    Text(
                        text = "Invisible mode",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Settings.FLEKSY_INVISIBLE_OFF to "Visible",
                            Settings.FLEKSY_INVISIBLE_MINIMAL to "Minimal",
                            Settings.FLEKSY_INVISIBLE_FULL to "Invisible"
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

                    Text(
                        text = "Keyboard size",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("small" to "Small", "medium" to "Medium", "big" to "Large").forEach { (id, label) ->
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
                        title = "Minimal mode (hide spacebar)",
                        checked = hideSpacebar,
                        onCheckedChange = {
                            hideSpacebar = it
                            prefs.edit { putBoolean(Settings.PREF_FLEKSY_HIDE_SPACEBAR, it) }
                            reloadKeyboard()
                        }
                    )
                    if (!hideSpacebar) {
                        Text(
                            text = "Magic button",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "emoji" to "Emoji",
                                "comma" to "Comma",
                                "language" to "Language",
                                "voice" to "Voice",
                                "settings" to "Settings"
                            ).forEach { (id, label) ->
                                FilterChip(
                                    selected = magicButton == id,
                                    onClick = {
                                        magicButton = id
                                        prefs.edit { putString(Settings.PREF_FLEKSY_MAGIC_BUTTON, id) }
                                        reloadKeyboard()
                                    },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                    FleksySwitchRow(
                        title = "Keypress popups",
                        checked = showPopups,
                        onCheckedChange = {
                            showPopups = it
                            prefs.edit { putBoolean(Settings.PREF_POPUP_ON, it) }
                            reloadKeyboard()
                        }
                    )
                    FleksySwitchRow(
                        title = "Boxes around letters",
                        checked = boxedKeys,
                        onCheckedChange = {
                            boxedKeys = it
                            prefs.edit { putBoolean(Settings.PREF_THEME_KEY_BORDERS, it) }
                            reloadKeyboard()
                        }
                    )
                }

                FleksySectionCard(title = "Themes") {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FLEKSY_THEME_PRESETS.forEach { preset ->
                            val selected = currentTheme == preset.id
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) preset.accentColor else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        currentTheme = preset.id
                                        prefs.edit {
                                            putString(Settings.PREF_THEME_COLORS, preset.id)
                                            putString(Settings.PREF_THEME_COLORS_NIGHT, preset.id)
                                        }
                                        reloadKeyboard()
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(preset.bgColor)
                                        .border(2.dp, preset.accentColor, CircleShape)
                                )
                                Text(text = preset.label, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                FleksySectionCard(title = "Typing & Sound") {
                    FleksySwitchRow(
                        title = "Aggressive autocorrection",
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
                    FleksySwitchRow(
                        title = "Auto-capitalisation",
                        checked = autoCap,
                        onCheckedChange = {
                            autoCap = it
                            prefs.edit { putBoolean(Settings.PREF_AUTO_CAP, it) }
                        }
                    )
                    FleksySwitchRow(
                        title = "Next-word predictions",
                        checked = nextWordPredictions,
                        onCheckedChange = {
                            nextWordPredictions = it
                            prefs.edit { putBoolean(Settings.PREF_BIGRAM_PREDICTIONS, it) }
                        }
                    )
                    FleksySwitchRow(
                        title = "Emoji suggestions",
                        checked = emojiPredictions,
                        onCheckedChange = {
                            emojiPredictions = it
                            prefs.edit { putBoolean(Settings.PREF_SUGGEST_EMOJIS, it) }
                        }
                    )
                    FleksySwitchRow(
                        title = "Sound on keypress",
                        checked = soundOn,
                        onCheckedChange = {
                            soundOn = it
                            prefs.edit { putBoolean(Settings.PREF_SOUND_ON, it) }
                        }
                    )
                    FleksySwitchRow(
                        title = "Vibration on keypress",
                        checked = vibrateOn,
                        onCheckedChange = {
                            vibrateOn = it
                            prefs.edit { putBoolean(Settings.PREF_VIBRATE_ON, it) }
                        }
                    )
                    Preference(
                        name = "Sound packs",
                        onClick = onClickSound,
                        icon = R.drawable.ic_settings_preferences
                    ) { NextScreenIcon() }
                }

                FleksySectionCard(title = "Extensions") {
                    FleksySwitchRow(
                        title = "Number row",
                        checked = showNumberRow,
                        onCheckedChange = {
                            showNumberRow = it
                            prefs.edit { putBoolean(Settings.PREF_SHOW_NUMBER_ROW, it) }
                            reloadKeyboard()
                        }
                    )
                    FleksySwitchRow(
                        title = "Hotkeys bar",
                        checked = showPhraseBar,
                        onCheckedChange = {
                            showPhraseBar = it
                            prefs.edit { putBoolean(Settings.PREF_FLEKSY_SHOW_PHRASE_BAR, it) }
                            reloadKeyboard()
                        }
                    )
                    Preference(
                        name = "Hotkeys",
                        onClick = onClickPhraseBank,
                        icon = R.drawable.ic_edit
                    ) { NextScreenIcon() }
                    Preference(
                        name = "Shortcuts",
                        onClick = onClickTextExpander,
                        icon = R.drawable.ic_settings_correction
                    ) { NextScreenIcon() }
                    Preference(
                        name = "Personal dictionary",
                        onClick = onClickPersonalDictionary,
                        icon = R.drawable.ic_settings_languages
                    ) { NextScreenIcon() }
                }
                Spacer(modifier = Modifier.height(16.dp))
                }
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
        Column(modifier = Modifier.padding(vertical = 6.dp)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelMedium,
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
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f).padding(end = 12.dp)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
