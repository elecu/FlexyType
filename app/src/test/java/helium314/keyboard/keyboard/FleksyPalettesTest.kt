// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard

import android.graphics.Color
import androidx.core.graphics.ColorUtils
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class FleksyPalettesTest {
    @Test fun presetsAreReadableAndUnique() {
        assertEquals(FleksyPalettes.PRESETS.size, FleksyPalettes.PRESETS.map { it.id }.toSet().size)
        FleksyPalettes.PRESETS.forEach { preset ->
            preset.previewColors.forEach {
                assertTrue(ColorUtils.calculateContrast(preset.previewText, it) >= 4.5, preset.id)
            }
        }
    }

    @Test fun anyAppColorIsReadable() {
        for (r in 0..255 step 51) for (g in 0..255 step 51) for (b in 0..255 step 51) for (night in listOf(true, false)) {
            val palette = FleksyPalettes.fromBackground(FleksyPalettes.tame(Color.rgb(r, g, b), night))
            assertTrue(ColorUtils.calculateContrast(palette.text, palette.background) >= 5.5, "$r $g $b $night")
        }
    }

    @Test fun dominantColorIgnoresWhiteAndTransparent() {
        val red = Color.rgb(200, 30, 30)
        assertEquals(red, FleksyPalettes.dominantColor(IntArray(100) { if (it < 20) red else if (it < 60) Color.WHITE else Color.TRANSPARENT }))
        assertNull(FleksyPalettes.dominantColor(IntArray(100) { Color.WHITE }))
    }
}
