// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.toColorInt
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.prefs

/**
 * Fleksy-style Chameleon adaptive theming: picks the accent/surface tint
 * from the active foreground app package, with an automatic launcher-icon
 * color fallback for apps not in the curated table.
 */
object FleksyChameleon {
    private val BRAND_COLORS = mapOf(
        "com.whatsapp" to "#075E55".toColorInt(),
        "com.whatsapp.w4b" to "#075E55".toColorInt(),
        "org.telegram.messenger" to "#229ED9".toColorInt(),
        "org.telegram.messenger.web" to "#229ED9".toColorInt(),
        "org.thoughtcrime.securesms" to "#3A76F0".toColorInt(), // Signal
        "com.instagram.android" to "#C13584".toColorInt(),
        "com.twitter.android" to "#1D9BF0".toColorInt(),
        "com.facebook.katana" to "#1877F2".toColorInt(),
        "com.facebook.orca" to "#0084FF".toColorInt(),
        "com.google.android.youtube" to "#CC0000".toColorInt(),
        "com.spotify.music" to "#1DB954".toColorInt(),
        "com.discord" to "#5865F2".toColorInt(),
        "com.Slack" to "#611F69".toColorInt(),
        "com.google.android.gm" to "#EA4335".toColorInt(),
        "com.android.chrome" to "#4285F4".toColorInt(),
        "com.reddit.frontpage" to "#FF4500".toColorInt(),
        "com.linkedin.android" to "#0A66C2".toColorInt(),
        "com.zhiliaoapp.musically" to "#FE2C55".toColorInt(), // TikTok
        "md.obsidian" to "#7C3AED".toColorInt(),
        "notion.id" to "#4B5563".toColorInt(),
        "com.github.android" to "#2EA043".toColorInt(),
        "com.google.android.apps.messaging" to "#1A73E8".toColorInt(),
        "com.google.android.keep" to "#F59E0B".toColorInt(),
        "com.viber.voip" to "#774F99".toColorInt(),
        "com.snapchat.android" to "#EAB308".toColorInt(),
        "com.pinterest" to "#E60023".toColorInt(),
        "com.amazon.mShop.android.shopping" to "#FF9900".toColorInt(),
    )

    private val iconColorCache = HashMap<String, Int>()
    private val DEFAULT_ACCENT = "#00D2FF".toColorInt()

    @Volatile
    var currentPackageName: String? = null
        private set

    @Volatile
    var currentAccentColor: Int = DEFAULT_ACCENT
        private set

    /**
     * Updates the active package color. Returns true if Chameleon theme is active
     * and the resolved accent color changed (meaning the keyboard theme should reload).
     */
    fun updateCurrentPackage(context: Context, packageName: String?): Boolean {
        val prefs = context.prefs()
        val themeDay = prefs.getString(Settings.PREF_THEME_COLORS, Defaults.PREF_THEME_COLORS)
        val themeNight = prefs.getString(Settings.PREF_THEME_COLORS_NIGHT, Defaults.PREF_THEME_COLORS_NIGHT)
        val isChameleonActive = themeDay == KeyboardTheme.THEME_FLEKSY_CHAMELEON || themeNight == KeyboardTheme.THEME_FLEKSY_CHAMELEON

        if (packageName == currentPackageName) return false
        currentPackageName = packageName
        val newColor = resolveColorForPackage(context, packageName)
        val changed = newColor != currentAccentColor
        currentAccentColor = newColor
        return isChameleonActive && changed
    }

    private fun resolveColorForPackage(context: Context, packageName: String?): Int {
        if (packageName.isNullOrBlank()) return DEFAULT_ACCENT
        BRAND_COLORS[packageName]?.let { return it }
        iconColorCache[packageName]?.let { return it }

        val extracted = runCatching {
            val drawable = context.packageManager.getApplicationIcon(packageName)
            val bmp = if (drawable is BitmapDrawable && drawable.bitmap != null) {
                drawable.bitmap
            } else {
                val b = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888)
                val c = Canvas(b)
                drawable.setBounds(0, 0, c.width, c.height)
                drawable.draw(c)
                b
            }
            extractVibrantColor(bmp)
        }.getOrNull() ?: DEFAULT_ACCENT

        iconColorCache[packageName] = extracted
        return extracted
    }

    private fun extractVibrantColor(bitmap: Bitmap): Int {
        val scaled = Bitmap.createScaledBitmap(bitmap, 16, 16, true)
        var bestColor = DEFAULT_ACCENT
        var bestScore = -1f
        val hsv = FloatArray(3)
        for (y in 0 until scaled.height) {
            for (x in 0 until scaled.width) {
                val px = scaled.getPixel(x, y)
                if (Color.alpha(px) < 180) continue
                Color.colorToHSV(px, hsv)
                val sat = hsv[1]
                val value = hsv[2]
                // Prefer colorful, non-white, non-black pixels
                if (value < 0.2f || (sat < 0.2f && value > 0.85f)) continue
                val score = sat * 2f + value * 0.5f
                if (score > bestScore) {
                    bestScore = score
                    bestColor = px
                }
            }
        }
        return bestColor
    }

    /**
     * Builds authentic Fleksy Chameleon palette: the keyboard background IS the app's
     * brand color, with subtle tonal shifts for keys and automatic light/dark text contrast.
     */
    fun buildChameleonColors(): ChameleonColors {
        val brand = currentAccentColor
        val isLight = ColorUtils.calculateLuminance(brand) > 0.52
        val keyBg = if (isLight) ColorUtils.blendARGB(brand, Color.BLACK, 0.06f) else ColorUtils.blendARGB(brand, Color.WHITE, 0.08f)
        val funcBg = if (isLight) ColorUtils.blendARGB(brand, Color.BLACK, 0.14f) else ColorUtils.blendARGB(brand, Color.BLACK, 0.18f)
        val text = if (isLight) "#2B2B2B".toColorInt() else "#F2F2F2".toColorInt()
        val hint = if (isLight) "#802B2B2B".toColorInt() else "#80F2F2F2".toColorInt()
        val accent = if (isLight) ColorUtils.blendARGB(brand, Color.BLACK, 0.25f) else ColorUtils.blendARGB(brand, Color.WHITE, 0.35f)
        return ChameleonColors(
            accent = accent,
            background = brand,
            keyBg = keyBg,
            funcBg = funcBg,
            text = text,
            hint = hint,
        )
    }

    data class ChameleonColors(
        val accent: Int,
        val background: Int,
        val keyBg: Int,
        val funcBg: Int,
        val text: Int,
        val hint: Int,
    )
}
