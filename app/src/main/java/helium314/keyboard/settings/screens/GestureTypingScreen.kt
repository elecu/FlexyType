// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.screens

import android.content.Context
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import helium314.keyboard.keyboard.KeyboardActionListener
import helium314.keyboard.latin.R
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.getActivity
import helium314.keyboard.latin.utils.prefs
import helium314.keyboard.settings.Setting
import helium314.keyboard.settings.SearchSettingsScreen
import helium314.keyboard.settings.SettingsActivity
import helium314.keyboard.settings.preferences.ExpandablePreference
import helium314.keyboard.settings.preferences.SliderPreference
import helium314.keyboard.settings.preferences.SwitchPreference
import helium314.keyboard.settings.Theme
import helium314.keyboard.settings.initPreview
import helium314.keyboard.settings.previewDark
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import helium314.keyboard.settings.preferences.ListPreference

@Composable
fun GestureTypingScreen(
    onClickBack: () -> Unit,
) {
    val ctx = LocalContext.current
    val prefs = ctx.prefs()
    val activity = ctx.getActivity() as? SettingsActivity
    val prefChanged = (activity?.prefChanged ?: MutableStateFlow(0)).collectAsState()

    val fineTuneSwipesExpanded = prefs.getBoolean(Settings.PREF_EXPAND_FINE_TUNE_SWIPES, Defaults.PREF_EXPAND_FINE_TUNE_SWIPES)

    val items = remember(fineTuneSwipesExpanded, prefChanged.value) {
        buildList {
            add(R.string.settings_category_gestures_advanced)
            add(Settings.PREF_SPACE_HORIZONTAL_SWIPE)
            add(Settings.PREF_DELETE_SWIPE)
            add(Settings.PREF_FULL_KEYBOARD_SWIPE)
            add(Settings.PREF_TOUCHPAD_FULLSCREEN)
            add(Settings.PREF_EXPAND_FINE_TUNE_SWIPES)
            if (fineTuneSwipesExpanded) {
                if (Settings.readFullKeyboardSwipe(prefs) != KeyboardActionListener.SWIPE_NO_ACTION
                    || Settings.readHorizontalSpaceSwipe(prefs) == KeyboardActionListener.SWIPE_SWITCH_LANGUAGE) {
                    add(Settings.PREF_LANGUAGE_SWIPE_DISTANCE)
                }
                add(Settings.PREF_VERTICAL_SWIPE_THRESHOLD)
                add(Settings.PREF_SPACE_VERTICAL_SWIPE)
                add(Settings.PREF_SPACE_VERTICAL_DOWN_SWIPE)
                add(Settings.PREF_TOOLBAR_SWIPE_UP_GESTURE)
                add(Settings.PREF_TOOLBAR_SWIPE_DOWN_GESTURE)
                add(Settings.PREF_TOUCHPAD_SENSITIVITY)
            }
        }
    }
    SearchSettingsScreen(
        onClickBack = onClickBack,
        title = stringResource(R.string.settings_screen_gesture),
        settings = items
    )
}

fun createGestureTypingSettings(context: Context) = listOf(
    Setting(context, Settings.PREF_FULL_KEYBOARD_SWIPE, R.string.full_keyboard_swipe_gesture, R.string.full_keyboard_swipe_gesture_summary) {
        val items = listOf(
            stringResource(R.string.full_keyboard_swipe_fleksy) to "fleksy",
            stringResource(R.string.switch_language) to "switch_language",
            stringResource(R.string.space_swipe_move_cursor_entry) to "move_cursor",
            stringResource(R.string.space_swipe_toggle_numpad_entry) to "toggle_numpad",
            stringResource(R.string.space_swipe_hide_keyboard_entry) to "hide_keyboard",
            stringResource(R.string.action_none) to "none",
        )
        val ctx = LocalContext.current
        ListPreference(it, items, Defaults.PREF_FULL_KEYBOARD_SWIPE) { selected ->
            if (selected != "none") {
                ctx.prefs().edit { putBoolean(Settings.PREF_GESTURE_INPUT, false) }
            }
        }
    },
    Setting(context, Settings.PREF_LANGUAGE_SWIPE_DISTANCE, R.string.prefs_language_swipe_distance) { setting ->
        SliderPreference(
            name = setting.title,
            key = setting.key,
            default = Defaults.PREF_LANGUAGE_SWIPE_DISTANCE,
            range = 2f..18f,
            description = { it.toString() }
        )
    },
    Setting(context, Settings.PREF_SPACE_HORIZONTAL_SWIPE, R.string.show_horizontal_space_swipe) {
        val items = listOf(
            stringResource(R.string.space_swipe_move_cursor_entry) to "move_cursor",
            stringResource(R.string.switch_language) to "switch_language",
            stringResource(R.string.space_swipe_toggle_numpad_entry) to "toggle_numpad",
            stringResource(R.string.action_none) to "none",
        )
        ListPreference(it, items, Defaults.PREF_SPACE_HORIZONTAL_SWIPE)
    },
    Setting(context, Settings.PREF_SPACE_VERTICAL_SWIPE, R.string.show_vertical_space_swipe) {
        val items = listOf(
            stringResource(R.string.space_swipe_move_cursor_entry) to "move_cursor",
            stringResource(R.string.switch_language) to "switch_language",
            stringResource(R.string.space_swipe_toggle_numpad_entry) to "toggle_numpad",
            stringResource(R.string.space_swipe_hide_keyboard_entry) to "hide_keyboard",
            stringResource(R.string.space_swipe_touchpad_mode_entry) to "touchpad_mode",
            stringResource(R.string.action_none) to "none",
        )
        ListPreference(it, items, Defaults.PREF_SPACE_VERTICAL_SWIPE)
    },
    Setting(context, Settings.PREF_SPACE_VERTICAL_DOWN_SWIPE, R.string.show_vertical_down_space_swipe) {
        val items = listOf(
            stringResource(R.string.space_swipe_move_cursor_entry) to "move_cursor",
            stringResource(R.string.switch_language) to "switch_language",
            stringResource(R.string.space_swipe_toggle_numpad_entry) to "toggle_numpad",
            stringResource(R.string.space_swipe_hide_keyboard_entry) to "hide_keyboard",
            stringResource(R.string.space_swipe_touchpad_mode_entry) to "touchpad_mode",
            stringResource(R.string.action_none) to "none",
        )
        ListPreference(it, items, Defaults.PREF_SPACE_VERTICAL_DOWN_SWIPE)
    },
    Setting(context, Settings.PREF_TOOLBAR_SWIPE_UP_GESTURE, R.string.toolbar_swipe_up_gesture) {
        val items = listOf(
            stringResource(R.string.space_swipe_move_cursor_entry) to "move_cursor",
            stringResource(R.string.switch_language) to "switch_language",
            stringResource(R.string.space_swipe_toggle_numpad_entry) to "toggle_numpad",
            stringResource(R.string.space_swipe_hide_keyboard_entry) to "hide_keyboard",
            stringResource(R.string.space_swipe_touchpad_mode_entry) to "touchpad_mode",
            stringResource(R.string.toolbar_swipe_more_suggestions_entry) to "more_suggestions",
            stringResource(R.string.action_none) to "none",
        )
        ListPreference(it, items, Defaults.PREF_TOOLBAR_SWIPE_UP_GESTURE)
    },
    Setting(context, Settings.PREF_TOOLBAR_SWIPE_DOWN_GESTURE, R.string.toolbar_swipe_down_gesture) {
        val items = listOf(
            stringResource(R.string.space_swipe_move_cursor_entry) to "move_cursor",
            stringResource(R.string.switch_language) to "switch_language",
            stringResource(R.string.space_swipe_toggle_numpad_entry) to "toggle_numpad",
            stringResource(R.string.space_swipe_hide_keyboard_entry) to "hide_keyboard",
            stringResource(R.string.space_swipe_touchpad_mode_entry) to "touchpad_mode",
            stringResource(R.string.toolbar_swipe_more_suggestions_entry) to "more_suggestions",
            stringResource(R.string.action_none) to "none",
        )
        val prefs = LocalContext.current.prefs()
        val defaultVal = if (!prefs.contains(Settings.PREF_TOOLBAR_SWIPE_DOWN_GESTURE)
            && prefs.getBoolean(Settings.PREF_TOOLBAR_SWIPE_DOWN_DISMISS, Defaults.PREF_TOOLBAR_SWIPE_DOWN_DISMISS)) {
            "hide_keyboard"
        } else {
            Defaults.PREF_TOOLBAR_SWIPE_DOWN_GESTURE
        }
        ListPreference(it, items, defaultVal)
    },
    Setting(context, Settings.PREF_VERTICAL_SWIPE_THRESHOLD, R.string.vertical_swipe_threshold, R.string.vertical_swipe_threshold_summary) {
        SliderPreference(
            name = it.title,
            key = it.key,
            default = Defaults.PREF_VERTICAL_SWIPE_THRESHOLD,
            range = 10f..60f,
            stepSize = 1,
            description = { value ->
                if (value.toInt() == Defaults.PREF_VERTICAL_SWIPE_THRESHOLD) {
                    "${value.toInt()} dp (${stringResource(R.string.button_default)})"
                } else {
                    "${value.toInt()} dp"
                }
            }
        )
    },
    Setting(context, Settings.PREF_TOUCHPAD_SENSITIVITY, R.string.touchpad_sensitivity) {
        SliderPreference(
            name = it.title,
            key = it.key,
            default = Defaults.PREF_TOUCHPAD_SENSITIVITY,
            range = 0f..100f,
            description = { value -> value.toInt().toString() }
        )
    },
    Setting(context, Settings.PREF_TOUCHPAD_FULLSCREEN, R.string.touchpad_fullscreen, R.string.touchpad_fullscreen_summary) {
        SwitchPreference(it, Defaults.PREF_TOUCHPAD_FULLSCREEN)
    },
    Setting(context, Settings.PREF_DELETE_SWIPE, R.string.delete_swipe, R.string.delete_swipe_summary) {
        SwitchPreference(it, Defaults.PREF_DELETE_SWIPE)
    },
    Setting(context, Settings.PREF_DELETE_SWIPE_WORD_BY_WORD, R.string.delete_swipe_word_by_word, R.string.delete_swipe_word_by_word_summary) {
        val prefs = LocalContext.current.prefs()
        SwitchPreference(
            it,
            Defaults.PREF_DELETE_SWIPE_WORD_BY_WORD,
            enabled = prefs.getBoolean(Settings.PREF_DELETE_SWIPE, Defaults.PREF_DELETE_SWIPE)
        )
    },
    Setting(context, Settings.PREF_EXPAND_FINE_TUNE_SWIPES,
        R.string.fine_tune_swipes_title, R.string.fine_tune_swipes_summary
    ) {
        ExpandablePreference(it, Defaults.PREF_EXPAND_FINE_TUNE_SWIPES)
    },
)

@Preview
@Composable
private fun Preview() {
    initPreview(LocalContext.current)
    Theme(previewDark) {
        Surface {
            GestureTypingScreen { }
        }
    }
}
