// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import helium314.keyboard.keyboard.KeyboardSwitcher
import helium314.keyboard.keyboard.internal.PopupShapeDrawable
import helium314.keyboard.latin.R
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.suggestions.FleksyTopBarPage
import helium314.keyboard.latin.utils.FleksyFonts
import helium314.keyboard.latin.utils.ToolbarKey
import helium314.keyboard.latin.utils.addPinnedKey
import helium314.keyboard.latin.utils.getPinnedToolbarKeys
import helium314.keyboard.latin.utils.prefs
import helium314.keyboard.latin.utils.removePinnedKey
import helium314.keyboard.settings.NextScreenIcon
import helium314.keyboard.settings.SearchSettingsScreen
import helium314.keyboard.settings.preferences.Preference
import helium314.keyboard.latin.settings.createPrefKeyForBooleanSettings
import helium314.keyboard.latin.settings.getProfileAwarePrefKey
import helium314.keyboard.latin.utils.ScreenProfile
import helium314.keyboard.settings.Setting
import helium314.keyboard.settings.SettingsDestination
import helium314.keyboard.settings.SettingsWithoutKey
import helium314.keyboard.settings.preferences.CustomFontPreference
import helium314.keyboard.settings.preferences.SliderPreference

private val TOP_BAR_ICONS = listOf(
    ToolbarKey.VOICE to "Voice",
    ToolbarKey.PROOFREAD to "AI wand",
    ToolbarKey.CLIPBOARD to "Clipboard",
    ToolbarKey.TEXT_EDIT to "Cursor",
    ToolbarKey.UNDO to "Undo",
    ToolbarKey.TRANSLATE to "Translate",
    ToolbarKey.SETTINGS to "Settings",
)

// Paddings as scales of the keyboard's default padding; roughly 0 / 4 / 8 / 12 dp on a phone in portrait.
// null keeps the app default.
private val SIDE_PADDINGS = listOf<Pair<Float?, String>>(
    null to "Default", 0f to "None", 0.125f to "Small", 0.25f to "Medium", 0.375f to "Large",
)
private val BOTTOM_PADDINGS = listOf<Pair<Float?, String>>(
    null to "Default", 0f to "None", 0.4f to "Small", 0.85f to "Medium", 1.25f to "Large",
)
private val SKIN_TONES = listOf(
    "" to "Default",
    "\uD83C\uDFFB" to "\uD83C\uDFFB",
    "\uD83C\uDFFC" to "\uD83C\uDFFC",
    "\uD83C\uDFFD" to "\uD83C\uDFFD",
    "\uD83C\uDFFE" to "\uD83C\uDFFE",
    "\uD83C\uDFFF" to "\uD83C\uDFFF",
)
private val VIBRATION_LEVELS = listOf(-1, 25, 40)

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
    var autoCorrect by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_AUTO_CORRECTION, Defaults.PREF_AUTO_CORRECTION))
    }
    var doubleSpacePeriod by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_KEY_USE_DOUBLE_SPACE_PERIOD, Defaults.PREF_KEY_USE_DOUBLE_SPACE_PERIOD))
    }
    var autospacePunctuation by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_AUTOSPACE_AFTER_PUNCTUATION, Defaults.PREF_AUTOSPACE_AFTER_PUNCTUATION))
    }
    var backspaceReverts by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_BACKSPACE_REVERTS_AUTOCORRECT, Defaults.PREF_BACKSPACE_REVERTS_AUTOCORRECT))
    }
    var showHints by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_SHOW_HINTS, Defaults.PREF_SHOW_HINTS))
    }
    var learnWords by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_KEY_USE_PERSONALIZED_DICTS, Defaults.PREF_KEY_USE_PERSONALIZED_DICTS))
    }
    var wordSuggestions by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_SHOW_SUGGESTIONS, Defaults.PREF_SHOW_SUGGESTIONS))
    }
    var deleteKeySwipe by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_DELETE_SWIPE, Defaults.PREF_DELETE_SWIPE))
    }
    var topToolbar by remember {
        mutableStateOf(prefs.getString(Settings.PREF_TOOLBAR_MODE, Defaults.PREF_TOOLBAR_MODE) != "HIDDEN")
    }
    var spaceBarText by remember {
        mutableStateOf(prefs.getString(Settings.PREF_SPACE_BAR_TEXT, Defaults.PREF_SPACE_BAR_TEXT) ?: "")
    }
    var skinTone by remember {
        mutableStateOf(prefs.getString(Settings.PREF_EMOJI_SKIN_TONE, Defaults.PREF_EMOJI_SKIN_TONE) ?: "")
    }
    var vibrationDuration by remember {
        mutableIntStateOf(prefs.getInt(Settings.PREF_VIBRATION_DURATION_SETTINGS, Defaults.PREF_VIBRATION_DURATION_SETTINGS))
    }
    // Portrait paddings. Bottom padding is profile aware, so the compact-profile key is written too.
    val sidePaddingKey = createPrefKeyForBooleanSettings(Settings.PREF_SIDE_PADDING_SCALE_PREFIX, 0, 2)
    val bottomPaddingKey = createPrefKeyForBooleanSettings(Settings.PREF_BOTTOM_PADDING_SCALE_PREFIX, 0, 1)
    val bottomPaddingCompactKey = getProfileAwarePrefKey(bottomPaddingKey, ScreenProfile.COMPACT)
    var sidePadding by remember {
        mutableStateOf(if (prefs.contains(sidePaddingKey)) prefs.getFloat(sidePaddingKey, 0f) else null)
    }
    var bottomPadding by remember {
        mutableStateOf(
            if (prefs.contains(bottomPaddingCompactKey)) prefs.getFloat(bottomPaddingCompactKey, 0f)
            else if (prefs.contains(bottomPaddingKey)) prefs.getFloat(bottomPaddingKey, 0f)
            else null
        )
    }
    var showPhraseBar by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_FLEKSY_SHOW_PHRASE_BAR, Defaults.PREF_FLEKSY_SHOW_PHRASE_BAR))
    }
    var vShape by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_FLEKSY_V_SHAPE, Defaults.PREF_FLEKSY_V_SHAPE))
    }
    var showHomerow by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_FLEKSY_SHOW_HOMEROW, Defaults.PREF_FLEKSY_SHOW_HOMEROW))
    }
    var predictionAnimation by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_FLEKSY_PREDICTION_ANIMATION, Defaults.PREF_FLEKSY_PREDICTION_ANIMATION))
    }
    var spacebarLogo by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_FLEKSY_SPACEBAR_LOGO, Defaults.PREF_FLEKSY_SPACEBAR_LOGO))
    }
    var swipeRight by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_FLEKSY_SWIPE_RIGHT, Defaults.PREF_FLEKSY_SWIPE_RIGHT))
    }
    var swipeLeft by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_FLEKSY_SWIPE_LEFT, Defaults.PREF_FLEKSY_SWIPE_LEFT))
    }
    var swipeUp by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_FLEKSY_SWIPE_UP, Defaults.PREF_FLEKSY_SWIPE_UP))
    }
    var swipeDown by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_FLEKSY_SWIPE_DOWN, Defaults.PREF_FLEKSY_SWIPE_DOWN))
    }
    var doubleSpaceCycle by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_FLEKSY_DOUBLE_SPACE_CYCLE, Defaults.PREF_FLEKSY_DOUBLE_SPACE_CYCLE))
    }
    var caseSensitiveLayout by remember {
        mutableStateOf(prefs.getBoolean(Settings.PREF_FLEKSY_CASE_SENSITIVE_LAYOUT, Defaults.PREF_FLEKSY_CASE_SENSITIVE_LAYOUT))
    }
    var popupShape by remember {
        mutableStateOf(prefs.getString(Settings.PREF_FLEKSY_POPUP_SHAPE, Defaults.PREF_FLEKSY_POPUP_SHAPE) ?: Defaults.PREF_FLEKSY_POPUP_SHAPE)
    }
    var popupEffect by remember {
        mutableStateOf(prefs.getString(Settings.PREF_FLEKSY_POPUP_EFFECT, Defaults.PREF_FLEKSY_POPUP_EFFECT) ?: Defaults.PREF_FLEKSY_POPUP_EFFECT)
    }
    var font by remember {
        mutableStateOf(prefs.getString(Settings.PREF_FLEKSY_FONT, Defaults.PREF_FLEKSY_FONT) ?: Defaults.PREF_FLEKSY_FONT)
    }
    var correctAfterPunctuation by remember {
        mutableStateOf(prefs.getString(Settings.PREF_AUTO_CORRECT_TRIGGER, Defaults.PREF_AUTO_CORRECT_TRIGGER) != "space")
    }
    var pinnedKeys by remember { mutableStateOf(getPinnedToolbarKeys(prefs)) }
    var topBarPages by remember { mutableStateOf(FleksyTopBarPage.getEnabled(ctx)) }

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
                FleksySectionCard(title = "Themes") {
                    FleksyThemesSection(onThemeChanged = ::reloadKeyboard)
                }

                FleksySectionCard(title = "Top bar") {
                    FleksyLabel("Icons always shown next to the suggestions")
                    FlowRow(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TOP_BAR_ICONS.forEach { (key, label) ->
                            FilterChip(
                                selected = key in pinnedKeys,
                                onClick = {
                                    if (key in pinnedKeys) removePinnedKey(prefs, key) else addPinnedKey(prefs, key)
                                    pinnedKeys = getPinnedToolbarKeys(prefs)
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                    FleksyLabel("Pages when swiping the bar sideways")
                    FlowRow(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FleksyTopBarPage.OPTIONAL.forEach { page ->
                            FilterChip(
                                selected = page in topBarPages,
                                onClick = {
                                    topBarPages = if (page in topBarPages) topBarPages - page else topBarPages + page
                                    FleksyTopBarPage.setEnabled(ctx, topBarPages)
                                },
                                label = { Text(page.label) }
                            )
                        }
                    }
                }

                FleksySectionCard(title = "Look") {
                    FleksyLabel("Keyboard height")
                    FleksyChips(
                        options = Settings.FLEKSY_SIZE_PRESETS.map { it.first to it.second },
                        selected = sizePreset,
                    ) { id ->
                        sizePreset = id
                        Settings.applyFleksySizePreset(prefs, id)
                        reloadKeyboard()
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
                    FleksyLabel("Side padding")
                    FleksyChips(options = SIDE_PADDINGS, selected = sidePadding) { value ->
                        sidePadding = value
                        prefs.edit {
                            if (value == null) remove(sidePaddingKey) else putFloat(sidePaddingKey, value)
                        }
                        reloadKeyboard()
                    }
                    FleksyLabel("Bottom padding")
                    FleksyChips(options = BOTTOM_PADDINGS, selected = bottomPadding) { value ->
                        bottomPadding = value
                        prefs.edit {
                            if (value == null) {
                                remove(bottomPaddingKey)
                                remove(bottomPaddingCompactKey)
                            } else {
                                putFloat(bottomPaddingKey, value)
                                putFloat(bottomPaddingCompactKey, value)
                            }
                        }
                        reloadKeyboard()
                    }
                    FleksySwitchRow(
                        title = "Boxes around letters",
                        checked = boxedKeys,
                        onCheckedChange = {
                            boxedKeys = it
                            prefs.edit { putBoolean(Settings.PREF_THEME_KEY_BORDERS, it) }
                            reloadKeyboard()
                        }
                    )
                    FleksySwitchRow(
                        title = "V-shape letters layout (off: letters spread out)",
                        checked = vShape,
                        onCheckedChange = {
                            vShape = it
                            prefs.edit { putBoolean(Settings.PREF_FLEKSY_V_SHAPE, it) }
                            reloadKeyboard()
                        }
                    )
                    FleksySwitchRow(
                        title = "Display middle row band",
                        checked = showHomerow,
                        onCheckedChange = {
                            showHomerow = it
                            prefs.edit { putBoolean(Settings.PREF_FLEKSY_SHOW_HOMEROW, it) }
                            reloadKeyboard()
                        }
                    )
                    FleksySwitchRow(
                        title = "Keypress popups",
                        checked = showPopups,
                        onCheckedChange = {
                            showPopups = it
                            prefs.edit { putBoolean(Settings.PREF_POPUP_ON, it) }
                            reloadKeyboard()
                        }
                    )
                    if (showPopups) {
                        FleksyLabel("Popup shape")
                        FleksyChips(
                            options = listOf(
                                PopupShapeDrawable.DEFAULT to "Default",
                                PopupShapeDrawable.CIRCLE to "Circle",
                                PopupShapeDrawable.RECTANGLE to "Rectangular",
                                PopupShapeDrawable.HEART to "Heart",
                            ),
                            selected = popupShape,
                        ) { shape ->
                            popupShape = shape
                            prefs.edit { putString(Settings.PREF_FLEKSY_POPUP_SHAPE, shape) }
                            reloadKeyboard()
                        }
                        FleksyLabel("Popup effect")
                        FleksyChips(
                            options = listOf(
                                PopupShapeDrawable.EFFECT_NONE to "None",
                                PopupShapeDrawable.EFFECT_RAINBOW to "Rainbow",
                                PopupShapeDrawable.EFFECT_FIREWORKS to "Fireworks",
                            ),
                            selected = popupEffect,
                        ) { effect ->
                            popupEffect = effect
                            prefs.edit { putString(Settings.PREF_FLEKSY_POPUP_EFFECT, effect) }
                            reloadKeyboard()
                        }
                    }
                    FleksyLabel("Keyboard font")
                    FleksyChips(options = FleksyFonts.FONTS, selected = font) { id ->
                        font = id
                        prefs.edit { putString(Settings.PREF_FLEKSY_FONT, id) }
                        Settings.clearCachedTypeface()
                        reloadKeyboard()
                    }
                    // the file is the "Default" font
                    if (font.isEmpty())
                        CustomFontPreference(
                            setting = Setting(SettingsWithoutKey.CUSTOM_FONT, "Default font from file") {},
                            fontFile = Settings.getCustomFontFile(ctx),
                            title = R.string.custom_font,
                        )
                    FleksySwitchRow(
                        title = "Top toolbar",
                        checked = topToolbar,
                        onCheckedChange = {
                            topToolbar = it
                            prefs.edit {
                                if (it) remove(Settings.PREF_TOOLBAR_MODE)
                                else putString(Settings.PREF_TOOLBAR_MODE, "HIDDEN")
                            }
                            reloadKeyboard()
                        }
                    )
                    FleksySwitchRow(
                        title = "Animate word predictions",
                        checked = predictionAnimation,
                        onCheckedChange = {
                            predictionAnimation = it
                            prefs.edit { putBoolean(Settings.PREF_FLEKSY_PREDICTION_ANIMATION, it) }
                            reloadKeyboard()
                        }
                    )
                    FleksySwitchRow(
                        title = "Show logo on spacebar",
                        checked = spacebarLogo,
                        onCheckedChange = {
                            spacebarLogo = it
                            prefs.edit { putBoolean(Settings.PREF_FLEKSY_SPACEBAR_LOGO, it) }
                            reloadKeyboard()
                        }
                    )
                    // A custom spacebar text replaces the language name, so only offer this while there is none.
                    if (spaceBarText.isBlank() && !spacebarLogo) {
                        FleksySwitchRow(
                            title = "Show language on spacebar",
                            checked = spaceBarText.isEmpty(),
                            onCheckedChange = {
                                spaceBarText = if (it) "" else " "
                                prefs.edit { putString(Settings.PREF_SPACE_BAR_TEXT, spaceBarText) }
                                reloadKeyboard()
                            }
                        )
                    }
                    if (!hideSpacebar) {
                        FleksyLabel("Magic button")
                        FleksyChips(
                            options = listOf(
                                "emoji" to "Emoji",
                                "voice" to "Voice",
                                "settings" to "Settings",
                                "comma" to "Comma",
                                "language" to "Language",
                                "autocorrect" to "Auto-correction"
                            ),
                            selected = magicButton,
                        ) { id ->
                            magicButton = id
                            prefs.edit { putString(Settings.PREF_FLEKSY_MAGIC_BUTTON, id) }
                            reloadKeyboard()
                        }
                    }
                    FleksyLabel("Emoji skin tone")
                    FleksyChips(options = SKIN_TONES, selected = skinTone) { tone ->
                        skinTone = tone
                        prefs.edit { putString(Settings.PREF_EMOJI_SKIN_TONE, tone) }
                        reloadKeyboard()
                    }
                    FleksyLabel("Invisible mode")
                    FleksyChips(
                        options = listOf(
                            Settings.FLEKSY_INVISIBLE_OFF to "Visible",
                            Settings.FLEKSY_INVISIBLE_MINIMAL to "Minimal",
                            Settings.FLEKSY_INVISIBLE_FULL to "Invisible"
                        ),
                        selected = invisibleMode,
                    ) { mode ->
                        invisibleMode = mode
                        prefs.edit { putInt(Settings.PREF_FLEKSY_INVISIBLE_MODE, mode) }
                        reloadKeyboard()
                    }
                }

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
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                        Text(
                            text = "Swipe length (${swipeThresholdDp}dp)",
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
                    SliderPreference(
                        name = "Long-press delay",
                        key = Settings.PREF_KEY_LONGPRESS_TIMEOUT,
                        default = Defaults.PREF_KEY_LONGPRESS_TIMEOUT,
                        range = 100f..500f,
                        description = { "$it ms" }
                    )
                    if (fleksyGesturesOn) {
                        FleksySwitchRow(
                            title = "Swipe right: space",
                            checked = swipeRight,
                            onCheckedChange = {
                                swipeRight = it
                                prefs.edit { putBoolean(Settings.PREF_FLEKSY_SWIPE_RIGHT, it) }
                            }
                        )
                        FleksySwitchRow(
                            title = "Swipe left: delete word",
                            checked = swipeLeft,
                            onCheckedChange = {
                                swipeLeft = it
                                prefs.edit { putBoolean(Settings.PREF_FLEKSY_SWIPE_LEFT, it) }
                            }
                        )
                        FleksySwitchRow(
                            title = "Swipe up: previous suggestion",
                            checked = swipeUp,
                            onCheckedChange = {
                                swipeUp = it
                                prefs.edit { putBoolean(Settings.PREF_FLEKSY_SWIPE_UP, it) }
                            }
                        )
                        FleksySwitchRow(
                            title = "Swipe down: next suggestion",
                            checked = swipeDown,
                            onCheckedChange = {
                                swipeDown = it
                                prefs.edit { putBoolean(Settings.PREF_FLEKSY_SWIPE_DOWN, it) }
                            }
                        )
                    }
                    FleksySwitchRow(
                        title = "Swipe on delete key to delete",
                        checked = deleteKeySwipe,
                        onCheckedChange = {
                            deleteKeySwipe = it
                            prefs.edit { putBoolean(Settings.PREF_DELETE_SWIPE, it) }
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
                }

                FleksySectionCard(title = "Typing") {
                    FleksySwitchRow(
                        title = "Double-space period",
                        checked = doubleSpacePeriod,
                        onCheckedChange = {
                            doubleSpacePeriod = it
                            prefs.edit { putBoolean(Settings.PREF_KEY_USE_DOUBLE_SPACE_PERIOD, it) }
                        }
                    )
                    if (doubleSpacePeriod) {
                        FleksySwitchRow(
                            title = "More spaces change the punctuation ( . , ? ! )",
                            checked = doubleSpaceCycle,
                            onCheckedChange = {
                                doubleSpaceCycle = it
                                prefs.edit { putBoolean(Settings.PREF_FLEKSY_DOUBLE_SPACE_CYCLE, it) }
                            }
                        )
                    }
                    FleksySwitchRow(
                        title = "Autospace after punctuation",
                        checked = autospacePunctuation,
                        onCheckedChange = {
                            autospacePunctuation = it
                            prefs.edit { putBoolean(Settings.PREF_AUTOSPACE_AFTER_PUNCTUATION, it) }
                        }
                    )
                    FleksySwitchRow(
                        title = "Backspace to undo autocorrection",
                        checked = backspaceReverts,
                        onCheckedChange = {
                            backspaceReverts = it
                            prefs.edit { putBoolean(Settings.PREF_BACKSPACE_REVERTS_AUTOCORRECT, it) }
                        }
                    )
                    FleksySwitchRow(
                        title = "Case sensitive layout (off: always capitals)",
                        checked = caseSensitiveLayout,
                        onCheckedChange = {
                            caseSensitiveLayout = it
                            prefs.edit { putBoolean(Settings.PREF_FLEKSY_CASE_SENSITIVE_LAYOUT, it) }
                            reloadKeyboard()
                        }
                    )
                    FleksySwitchRow(
                        title = "Long-press hints on keys",
                        checked = showHints,
                        onCheckedChange = {
                            showHints = it
                            prefs.edit { putBoolean(Settings.PREF_SHOW_HINTS, it) }
                            reloadKeyboard()
                        }
                    )
                }

                FleksySectionCard(title = "Dictionary") {
                    FleksySwitchRow(
                        title = "Auto-correction",
                        checked = autoCorrect,
                        onCheckedChange = {
                            autoCorrect = it
                            prefs.edit { putBoolean(Settings.PREF_AUTO_CORRECTION, it) }
                        }
                    )
                    if (autoCorrect) {
                        FleksySwitchRow(
                            title = "Auto-correction after punctuation",
                            checked = correctAfterPunctuation,
                            onCheckedChange = {
                                correctAfterPunctuation = it
                                prefs.edit { putString(Settings.PREF_AUTO_CORRECT_TRIGGER, if (it) "both" else "space") }
                            }
                        )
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
                    }
                    FleksySwitchRow(
                        title = "Auto-capitalisation",
                        checked = autoCap,
                        onCheckedChange = {
                            autoCap = it
                            prefs.edit { putBoolean(Settings.PREF_AUTO_CAP, it) }
                        }
                    )
                    FleksySwitchRow(
                        title = "Auto-learn words",
                        checked = learnWords,
                        onCheckedChange = {
                            learnWords = it
                            prefs.edit { putBoolean(Settings.PREF_KEY_USE_PERSONALIZED_DICTS, it) }
                        }
                    )
                    FleksySwitchRow(
                        title = "Word suggestions",
                        checked = wordSuggestions,
                        onCheckedChange = {
                            wordSuggestions = it
                            prefs.edit { putBoolean(Settings.PREF_SHOW_SUGGESTIONS, it) }
                            reloadKeyboard()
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
                    Preference(
                        name = "Personal dictionary",
                        onClick = onClickPersonalDictionary,
                        icon = R.drawable.ic_settings_languages
                    ) { NextScreenIcon() }
                }

                FleksySectionCard(title = "Sound") {
                    FleksySwitchRow(
                        title = "Sound on keypress",
                        checked = soundOn,
                        onCheckedChange = {
                            soundOn = it
                            prefs.edit { putBoolean(Settings.PREF_SOUND_ON, it) }
                        }
                    )
                    if (soundOn) {
                        SliderPreference(
                            name = "Volume on keypress",
                            key = Settings.PREF_KEYPRESS_SOUND_VOLUME,
                            default = Defaults.PREF_KEYPRESS_SOUND_VOLUME,
                            range = -0.01f..1f,
                            description = { if (it < 0) "System default" else "${(it * 100).toInt()}%" }
                        )
                    }
                    Preference(
                        name = "Sound packs",
                        onClick = onClickSound,
                        icon = R.drawable.ic_settings_preferences
                    ) { NextScreenIcon() }
                    FleksyLabel(
                        if (vibrateOn && vibrationDuration !in VIBRATION_LEVELS) "Vibration on keypress (custom: $vibrationDuration ms)"
                        else "Vibration on keypress"
                    )
                    FleksyChips(
                        options = listOf<Pair<Int?, String>>(null to "Off", -1 to "Haptic", 25 to "Low", 40 to "High"),
                        selected = if (vibrateOn) vibrationDuration else null,
                    ) { level ->
                        vibrateOn = level != null
                        if (level != null) vibrationDuration = level
                        prefs.edit {
                            putBoolean(Settings.PREF_VIBRATE_ON, level != null)
                            if (level != null) putInt(Settings.PREF_VIBRATION_DURATION_SETTINGS, level)
                        }
                    }
                }

                FleksySectionCard(title = "Languages") {
                    Preference(
                        name = "Languages",
                        onClick = { SettingsDestination.navigateTo(SettingsDestination.Languages) },
                        icon = R.drawable.ic_settings_languages
                    ) { NextScreenIcon() }
                    Preference(
                        name = "Dictionaries",
                        onClick = { SettingsDestination.navigateTo(SettingsDestination.Dictionaries) },
                        icon = R.drawable.ic_settings_languages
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
private fun FleksyLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> FleksyChips(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (value, label) ->
            FilterChip(
                selected = selected == value,
                onClick = { onSelect(value) },
                label = { Text(label) }
            )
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
