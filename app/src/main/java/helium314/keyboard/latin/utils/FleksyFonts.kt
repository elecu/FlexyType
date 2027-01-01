// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin.utils

import android.content.Context
import android.graphics.Typeface

/** Fonts that can be chosen without loading a file. The bundled ones are under the SIL Open Font License, see assets/fonts. */
object FleksyFonts {
    private const val SYSTEM_PREFIX = "system:"
    private const val ASSET_PREFIX = "asset:"

    /** id to label; the empty id is the font of the keyboard theme, or the font file loaded by the user. */
    val FONTS = listOf(
        "" to "Default",
        ASSET_PREFIX + "Poppins-Medium.ttf" to "Poppins",
        ASSET_PREFIX + "Montserrat-Medium.ttf" to "Montserrat",
        ASSET_PREFIX + "FiraSans-Regular.ttf" to "Fira Sans",
        ASSET_PREFIX + "TitilliumWeb-Regular.ttf" to "Titillium",
        ASSET_PREFIX + "Oswald-Regular.ttf" to "Oswald",
        ASSET_PREFIX + "ZillaSlab-Medium.ttf" to "Zilla Slab",
        SYSTEM_PREFIX + "sans-serif" to "Roboto",
        SYSTEM_PREFIX + "sans-serif-light" to "Roboto Light",
        SYSTEM_PREFIX + "sans-serif-medium" to "Roboto Medium",
    )

    fun load(context: Context, id: String?): Typeface? = when {
        id.isNullOrEmpty() -> null
        id.startsWith(ASSET_PREFIX) -> runCatching {
            Typeface.createFromAsset(context.assets, "fonts/" + id.removePrefix(ASSET_PREFIX))
        }.getOrNull()
        id.startsWith(SYSTEM_PREFIX) -> Typeface.create(id.removePrefix(SYSTEM_PREFIX), Typeface.NORMAL)
        else -> null
    }
}
