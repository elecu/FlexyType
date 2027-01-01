// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin

import android.os.Looper
import androidx.core.content.edit
import helium314.keyboard.keyboard.FleksyChameleon
import helium314.keyboard.keyboard.KeyboardTheme
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.prefs
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import java.util.concurrent.ExecutorService
import kotlin.test.Test
import kotlin.test.assertEquals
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

    /** Opens an app, returns whether the keyboard has to be drawn again. */
    private fun open(packageName: String): Boolean {
        var changed = false
        FleksyChameleon.followApp(context, packageName) { changed = true }
        val worker = FleksyChameleon::class.java.getDeclaredField("worker").apply { isAccessible = true }.get(FleksyChameleon) as ExecutorService
        worker.submit {}.get()
        shadowOf(Looper.getMainLooper()).idle()
        return changed
    }

    @Test fun otherThemesNeverReload() {
        setTheme(KeyboardTheme.THEME_LIGHT)
        assertFalse(open("com.whatsapp"))
        assertFalse(open("com.discord"))
    }

    @Test fun appSeenBeforeTheThemeWasChosenGetsItsColor() {
        setTheme(KeyboardTheme.THEME_LIGHT)
        open("com.whatsapp")
        val whatsapp = FleksyChameleon.buildPalette(context)
        open("com.discord")
        assertNotEquals(whatsapp, FleksyChameleon.buildPalette(context))
    }

    @Test fun colorStaysTheSameUntilTheKeyboardIsDrawnAgain() {
        setTheme(KeyboardTheme.THEME_FLEKSY_CHAMELEON)
        open("com.discord")
        FleksyChameleon.applyFound()
        val discord = FleksyChameleon.buildPalette(context)
        assertTrue(open("com.whatsapp"))
        assertEquals(discord, FleksyChameleon.buildPalette(context))
        assertTrue(open("com.whatsapp")) // still waiting
        FleksyChameleon.applyFound()
        assertNotEquals(discord, FleksyChameleon.buildPalette(context))
        assertFalse(open("com.whatsapp"))
        assertFalse(open("com.whatsapp.w4b")) // same color
    }
}
