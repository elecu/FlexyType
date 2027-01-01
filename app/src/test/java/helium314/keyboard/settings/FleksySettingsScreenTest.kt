// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.content.edit
import helium314.keyboard.ShadowInputMethodManager2
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.LatinIME
import helium314.keyboard.latin.R
import helium314.keyboard.latin.common.Constants.Separators
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.suggestions.FleksyTopBarPage
import helium314.keyboard.latin.utils.ToolbarKey
import helium314.keyboard.latin.utils.getPinnedToolbarKeys
import helium314.keyboard.latin.utils.prefs
import helium314.keyboard.settings.screens.FleksySettingsScreen
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w400dp-h1400dp-xhdpi", shadows = [ShadowInputMethodManager2::class])
class FleksySettingsScreenTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private fun screenshot(name: String) {
        val folder = System.getenv("FLEKSY_SCREENSHOTS") ?: return
        rule.waitForIdle()
        val view = rule.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        File(folder, "settings_$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun optionsAreShownAndStored() {
        // what earlier versions have stored
        rule.activity.prefs().edit(commit = true) {
            putBoolean("flexy_clean_defaults_v4", true)
            remove("flexy_simple_top_bar")
            putString(Settings.PREF_PINNED_TOOLBAR_KEYS, 
                listOf("VOICE", "PROOFREAD", "CLIPBOARD", "TEXT_EDIT").joinToString(Separators.ENTRY) { it + Separators.KV + true })
            putString(Settings.PREF_FLEKSY_TOP_BAR_PAGES, "editor,hotkeys,numbers,apps,tools")
        }
        val ime = Robolectric.setupService(LatinIME::class.java)
        val prefs = ime.prefs()
        rule.setContent { MaterialTheme { Surface { FleksySettingsScreen({}, {}, {}, {}, {}, {}) } } }

        fun click(text: String) = rule.onAllNodesWithText(text).onFirst().performScrollTo().performClick()
        screenshot("themes")
        click("Tangerine")
        assertEquals("fleksy_tangerine", prefs.getString(Settings.PREF_THEME_COLORS, ""))
        click("Create theme")
        rule.onNodeWithText("Theme name").performScrollTo().assertIsDisplayed()
        screenshot("builder")
        click("Save")
        assertEquals("My theme", prefs.getString(Settings.PREF_THEME_COLORS, ""))

        click("V-shape letters layout (off: letters spread out)")
        assertFalse(prefs.getBoolean(Settings.PREF_FLEKSY_V_SHAPE, true))
        click("Heart")
        assertEquals("heart", prefs.getString(Settings.PREF_FLEKSY_POPUP_SHAPE, ""))
        screenshot("look")
        click("Swipe up: previous suggestion")
        assertFalse(prefs.getBoolean(Settings.PREF_FLEKSY_SWIPE_UP, true))
        screenshot("gestures")
        click("Auto-correction after punctuation")
        assertEquals("space", prefs.getString(Settings.PREF_AUTO_CORRECT_TRIGGER, Defaults.PREF_AUTO_CORRECT_TRIGGER))
        assertEquals(listOf(ToolbarKey.VOICE, ToolbarKey.PROOFREAD), getPinnedToolbarKeys(prefs))
        click("Voice")
        assertEquals(listOf(ToolbarKey.PROOFREAD), getPinnedToolbarKeys(prefs))
        click("Clipboard")
        assertEquals(listOf(ToolbarKey.PROOFREAD, ToolbarKey.CLIPBOARD), getPinnedToolbarKeys(prefs))
        val pages = FleksyTopBarPage.entries - FleksyTopBarPage.EDITOR - FleksyTopBarPage.APPS
        assertEquals(pages, FleksyTopBarPage.getEnabled(ime))
        click("App shortcuts")
        assertEquals(pages + FleksyTopBarPage.APPS, FleksyTopBarPage.getEnabled(ime).sortedBy { it == FleksyTopBarPage.APPS })
        screenshot("top_bar")
        screenshot("extensions")
    }

    @Test fun wizardStartsWithTheLogo() {
        Robolectric.setupService(LatinIME::class.java)
        rule.setContent { MaterialTheme { WelcomeWizard({}, {}) } }
        screenshot("wizard")
        val folder = System.getenv("FLEKSY_SCREENSHOTS") ?: return
        val icon = rule.activity.getDrawable(R.mipmap.ic_launcher)!!
        val bitmap = Bitmap.createBitmap(432, 432, Bitmap.Config.ARGB_8888)
        icon.setBounds(0, 0, 432, 432)
        icon.draw(Canvas(bitmap))
        File(folder, "icon.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun aboutOffersToSupportBothProjects() {
        Robolectric.setupService(LatinIME::class.java)
        SettingsActivity.settingsContainer = SettingsContainer(rule.activity)
        rule.setContent { MaterialTheme { Surface { helium314.keyboard.settings.screens.AboutScreen {} } } }
        rule.onNodeWithText("Support FlexyType").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Support LeanType").performScrollTo().assertIsDisplayed()
        screenshot("about")
    }
}
