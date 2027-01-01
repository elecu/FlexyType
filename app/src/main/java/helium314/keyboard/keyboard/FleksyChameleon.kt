// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard

import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import androidx.core.graphics.toColorInt
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.ResourceUtils
import helium314.keyboard.latin.utils.prefs

/**
 * Fleksy-style Chameleon theme: the keyboard takes the color of the app it is used in
 * (known brand color or dominant color of the icon), or of the wallpaper on the home screen.
 * An input method can't see the actual screen content, so this is as close as it gets.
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

    private val iconColorCache = HashMap<String, Int?>()

    private var currentPackageName: String? = null

    /** Color of the current app, null if it has no usable one. */
    @Volatile
    private var currentColor: Int? = null

    /** The wallpaper is what is really visible behind the keyboard, so unlike app colors it's not darkened in dark mode. */
    @Volatile
    private var isWallpaperColor = false

    /** False while only the package is known: finding its color is slow, so it's done only when the theme needs it. */
    private var isColorResolved = false

    /**
     * Updates the active package. Returns true if the Chameleon theme is active
     * and the resolved color changed (meaning the keyboard theme should reload).
     * Runs each time the keyboard opens, so it must do nothing slow for the other themes.
     */
    fun updateCurrentPackage(context: Context, packageName: String?): Boolean {
        val isSamePackage = packageName == currentPackageName
        currentPackageName = packageName
        if (!isSamePackage) isColorResolved = false
        if (!isActive(context)) return false

        // the wallpaper may have changed since the launcher was last used
        if (isColorResolved && !isWallpaperColor) return false
        val previousColor = currentColor
        val wasWallpaperColor = isWallpaperColor
        resolveColor(context)
        return currentColor != previousColor || isWallpaperColor != wasWallpaperColor
    }

    fun buildPalette(context: Context): FleksyPalette {
        if (!isColorResolved) resolveColor(context)
        val isNight = ResourceUtils.isNight(context.resources)
        val color = currentColor ?: return FleksyPalettes.fromBackground(if (isNight) NEUTRAL_DARK else NEUTRAL_LIGHT)
        return FleksyPalettes.fromBackground(FleksyPalettes.tame(color, isNight && !isWallpaperColor))
    }

    private fun isActive(context: Context): Boolean {
        val prefs = context.prefs()
        return prefs.getString(Settings.PREF_THEME_COLORS, Defaults.PREF_THEME_COLORS) == KeyboardTheme.THEME_FLEKSY_CHAMELEON
            || prefs.getString(Settings.PREF_THEME_COLORS_NIGHT, Defaults.PREF_THEME_COLORS_NIGHT) == KeyboardTheme.THEME_FLEKSY_CHAMELEON
    }

    private fun resolveColor(context: Context) {
        val packageName = currentPackageName
        isWallpaperColor = packageName != null && packageName == getLauncherPackage(context)
        currentColor = if (isWallpaperColor) getWallpaperColor(context) else resolveColorForPackage(context, packageName)
        isColorResolved = true
    }

    private fun getLauncherPackage(context: Context): String? = runCatching {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName
    }.getOrNull()

    private fun getWallpaperColor(context: Context): Int? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O_MR1) return null
        return runCatching {
            WallpaperManager.getInstance(context).getWallpaperColors(WallpaperManager.FLAG_SYSTEM)?.primaryColor?.toArgb()
        }.getOrNull()
    }

    private fun resolveColorForPackage(context: Context, packageName: String?): Int? {
        if (packageName.isNullOrBlank()) return null
        BRAND_COLORS[packageName]?.let { return it }
        return iconColorCache.getOrPut(packageName) {
            runCatching {
                val icon = context.packageManager.getApplicationIcon(packageName)
                val bitmap = Bitmap.createBitmap(ICON_SIZE, ICON_SIZE, Bitmap.Config.ARGB_8888)
                icon.setBounds(0, 0, ICON_SIZE, ICON_SIZE)
                icon.draw(Canvas(bitmap))
                val pixels = IntArray(ICON_SIZE * ICON_SIZE)
                bitmap.getPixels(pixels, 0, ICON_SIZE, 0, 0, ICON_SIZE, ICON_SIZE)
                FleksyPalettes.dominantColor(pixels)
            }.getOrNull()
        }
    }

    private const val ICON_SIZE = 48
    private val NEUTRAL_DARK = "#1C1C1C".toColorInt()
    private val NEUTRAL_LIGHT = "#D4D4D4".toColorInt()
}
