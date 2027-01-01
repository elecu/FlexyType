// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin

import androidx.core.content.edit
import helium314.keyboard.keyboard.FleksyChameleon
import helium314.keyboard.keyboard.KeyboardTheme
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.prefs
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class FleksyChameleonTest {
    private val context = RuntimeEnvironment.getApplication()

    private fun setTheme(name: String) = context.prefs().edit(commit = true) {
        putString(Settings.PREF_THEME_COLORS, name)
        putString(Settings.PREF_THEME_COLORS_NIGHT, name)
    }

    @Test fun otherThemesNeverReload() {
        setTheme(KeyboardTheme.THEME_LIGHT)
        assertFalse(FleksyChameleon.updateCurrentPackage(context, "com.whatsapp"))
        assertFalse(FleksyChameleon.updateCurrentPackage(context, "com.discord"))
    }

    @Test fun appSeenBeforeTheThemeWasChosenGetsItsColor() {
        setTheme(KeyboardTheme.THEME_LIGHT)
        FleksyChameleon.updateCurrentPackage(context, "com.whatsapp")
        val whatsapp = FleksyChameleon.buildPalette(context)
        FleksyChameleon.updateCurrentPackage(context, "com.discord")
        assertNotEquals(whatsapp, FleksyChameleon.buildPalette(context))
    }

    @Test fun reloadsOnlyWhenTheColorChanges() {
        setTheme(KeyboardTheme.THEME_FLEKSY_CHAMELEON)
        FleksyChameleon.updateCurrentPackage(context, "com.discord")
        assertTrue(FleksyChameleon.updateCurrentPackage(context, "com.whatsapp"))
        assertFalse(FleksyChameleon.updateCurrentPackage(context, "com.whatsapp"))
        assertFalse(FleksyChameleon.updateCurrentPackage(context, "com.whatsapp.w4b")) // same color
    }
}
