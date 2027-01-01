// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard

import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.graphics.toColorInt
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.ResourceUtils
import helium314.keyboard.latin.utils.prefs
import java.util.concurrent.Executors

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

    /** The wallpaper is what is really visible behind the keyboard, so unlike app colors it's not darkened in dark mode. */
    private data class AppColor(val color: Int?, val isWallpaper: Boolean)

    private val iconColorCache = HashMap<String, Int?>()
    private val worker = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    private var currentPackageName: String? = null

    /** The color the keyboard is drawn with, null if it was not needed yet. */
    private var applied: AppColor? = null

    /** The color of the current app, replaces [applied] when the keyboard is drawn again. */
    private var found: AppColor? = null

    /**
     * Looks up the color of the app in the background, as this is slow and the keyboard may be about to open.
     * [onChanged] is called on the main thread if the keyboard should be drawn again after [applyFound].
     */
    fun followApp(context: Context, packageName: String?, onChanged: () -> Unit) {
        val isSamePackage = packageName == currentPackageName
        currentPackageName = packageName
        if (!isActive(context)) {
            applied = null
            found = null
            return
        }
        // the wallpaper may have changed since the launcher was last used
        if (isSamePackage && found?.isWallpaper == false) {
            if (hasNewColor(context)) onChanged()
            return
        }
        worker.execute {
            val color = findColor(context, packageName)
            mainHandler.post {
                if (packageName != currentPackageName || !isActive(context)) return@post
                found = color
                if (hasNewColor(context)) onChanged()
            }
        }
    }

    /** Whether the keyboard would look different after [applyFound]. */
    fun hasNewColor(context: Context): Boolean {
        val new = found ?: return false
        return applied == null || paletteOf(new, context) != paletteOf(applied!!, context)
    }

    fun applyFound() {
        found?.let { applied = it }
    }

    fun buildPalette(context: Context): FleksyPalette {
        val color = applied ?: findColor(context, currentPackageName).also { applied = it; found = it }
        return paletteOf(color, context)
    }

    private fun paletteOf(appColor: AppColor, context: Context): FleksyPalette {
        val isNight = ResourceUtils.isNight(context.resources)
        val color = appColor.color ?: return FleksyPalettes.fromBackground(if (isNight) NEUTRAL_DARK else NEUTRAL_LIGHT)
        return FleksyPalettes.fromBackground(FleksyPalettes.tame(color, isNight && !appColor.isWallpaper))
    }

    private fun isActive(context: Context): Boolean {
        val prefs = context.prefs()
        return prefs.getString(Settings.PREF_THEME_COLORS, Defaults.PREF_THEME_COLORS) == KeyboardTheme.THEME_FLEKSY_CHAMELEON
            || prefs.getString(Settings.PREF_THEME_COLORS_NIGHT, Defaults.PREF_THEME_COLORS_NIGHT) == KeyboardTheme.THEME_FLEKSY_CHAMELEON
    }

    @Synchronized
    private fun findColor(context: Context, packageName: String?): AppColor {
        val isWallpaper = packageName != null && packageName == getLauncherPackage(context)
        return AppColor(if (isWallpaper) getWallpaperColor(context) else resolveColorForPackage(context, packageName), isWallpaper)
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
