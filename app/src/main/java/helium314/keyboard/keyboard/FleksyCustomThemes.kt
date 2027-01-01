// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.annotation.WorkerThread
import androidx.core.content.edit
import androidx.core.graphics.ColorUtils
import helium314.keyboard.latin.common.FileUtils
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.BitmapUtils
import helium314.keyboard.latin.utils.CenterCropDrawable
import helium314.keyboard.latin.utils.DeviceProtectedUtils
import helium314.keyboard.latin.utils.Log
import helium314.keyboard.latin.utils.prefs
import java.io.File
import java.util.UUID
import kotlin.math.roundToInt

/**
 * Themes made by the user from a color or a photo. Colors are stored like those of any other user-defined
 * theme, so they can be fine-tuned in ColorsScreen. The optional photo belongs to one theme only.
 */
object FleksyCustomThemes {
    private const val TAG = "FleksyCustomThemes"
    private const val PREF_IMAGE_PREFIX = "user_theme_image_"
    private const val PREF_IMAGE_OPACITY_PREFIX = "user_theme_opacity_"
    // has to start like this to be included in backups
    private const val IMAGE_FILE_PREFIX = "custom_background_image_theme_"
    private const val IMAGE_MAX_DIM = 1280

    class Photo(val file: File, val preview: Bitmap, val dominantColor: Int, val averageColor: Int)

    private class CachedImage(val key: String, val drawable: Drawable)
    @Volatile private var cachedImage: CachedImage? = null

    fun getNames(prefs: SharedPreferences): List<String> = KeyboardTheme.getExistingThemeNames(prefs).toList()

    /** Copies the image to app storage. The caller has to either save a theme using it, or delete the file. */
    @WorkerThread
    fun importPhoto(context: Context, uri: Uri): Photo? {
        val file = File(DeviceProtectedUtils.getFilesDir(context), IMAGE_FILE_PREFIX + UUID.randomUUID())
        try {
            FileUtils.copyContentUriToNewFile(uri, context, file)
            val bitmap = BitmapUtils.decodeSampledBitmap(file, IMAGE_MAX_DIM)
            if (bitmap != null) {
                val small = Bitmap.createScaledBitmap(bitmap, 48, 48, true)
                val pixels = IntArray(small.width * small.height)
                small.getPixels(pixels, 0, small.width, 0, 0, small.width, small.height)
                val average = FleksyPalettes.averageColor(pixels)
                return Photo(file, bitmap, FleksyPalettes.dominantColor(pixels) ?: average, average)
            }
        } catch (e: Exception) {
            Log.w(TAG, "could not import photo", e)
        }
        file.delete()
        return null
    }

    /** What the text is actually drawn on: the photo (if any) blended with the background color. */
    fun effectiveBackground(background: Int, photo: Photo?, opacityPercent: Int) =
        if (photo == null) background
        else ColorUtils.blendARGB(background, photo.averageColor, opacityPercent / 100f)

    /** Stores the theme and selects it, returns the name it was stored with. */
    fun save(
        prefs: SharedPreferences, name: String, palette: FleksyPalette, photo: Photo?, opacityPercent: Int
    ): String {
        val themeName = KeyboardTheme.getUnusedThemeName(name, prefs)
        KeyboardTheme.writeUserColors(prefs, themeName, listOf(
            ColorSetting(KeyboardTheme.COLOR_BACKGROUND, false, palette.background),
            ColorSetting(KeyboardTheme.COLOR_TEXT, false, palette.text),
            ColorSetting(KeyboardTheme.COLOR_HINT_TEXT, false, palette.hint),
            ColorSetting(KeyboardTheme.COLOR_ACCENT, false, palette.accent),
            ColorSetting(KeyboardTheme.COLOR_KEYS, false, palette.key),
            ColorSetting(KeyboardTheme.COLOR_FUNCTIONAL_KEYS, false, palette.functionalKey),
            ColorSetting(KeyboardTheme.COLOR_SPACEBAR, false, palette.key),
            ColorSetting(KeyboardTheme.COLOR_SPACEBAR_TEXT, false, palette.hint),
        ))
        prefs.edit {
            if (photo != null) {
                putString(PREF_IMAGE_PREFIX + themeName, photo.file.name)
                putInt(PREF_IMAGE_OPACITY_PREFIX + themeName, opacityPercent)
            }
            putString(Settings.PREF_THEME_COLORS, themeName)
            putString(Settings.PREF_THEME_COLORS_NIGHT, themeName)
        }
        return themeName
    }

    fun delete(context: Context, name: String) {
        val prefs = context.prefs()
        deleteImage(context, name)
        prefs.edit {
            remove(Settings.PREF_USER_COLORS_PREFIX + name)
            remove(Settings.PREF_USER_ALL_COLORS_PREFIX + name)
            remove(Settings.PREF_USER_MORE_COLORS_PREFIX + name)
            if (prefs.getString(Settings.PREF_THEME_COLORS, Defaults.PREF_THEME_COLORS) == name)
                remove(Settings.PREF_THEME_COLORS)
            if (prefs.getString(Settings.PREF_THEME_COLORS_NIGHT, Defaults.PREF_THEME_COLORS_NIGHT) == name)
                remove(Settings.PREF_THEME_COLORS_NIGHT)
        }
    }

    fun deleteImage(context: Context, name: String) {
        val prefs = context.prefs()
        getImageFile(context, prefs, name)?.delete()
        prefs.edit {
            remove(PREF_IMAGE_PREFIX + name)
            remove(PREF_IMAGE_OPACITY_PREFIX + name)
        }
    }

    fun renameImage(prefs: SharedPreferences, editor: SharedPreferences.Editor, from: String, to: String) {
        val fileName = prefs.getString(PREF_IMAGE_PREFIX + from, null) ?: return
        editor.putString(PREF_IMAGE_PREFIX + to, fileName)
            .putInt(PREF_IMAGE_OPACITY_PREFIX + to, prefs.getInt(PREF_IMAGE_OPACITY_PREFIX + from, 100))
            .remove(PREF_IMAGE_PREFIX + from)
            .remove(PREF_IMAGE_OPACITY_PREFIX + from)
    }

    /** Photo of the theme, faded into [background] according to the chosen opacity. Null if the theme has no photo. */
    fun readImage(context: Context, name: String, background: Int): Drawable? {
        val prefs = context.prefs()
        val file = getImageFile(context, prefs, name) ?: return null
        val opacity = prefs.getInt(PREF_IMAGE_OPACITY_PREFIX + name, 100).coerceIn(0, 100)
        // colors are re-created whenever settings are loaded, don't decode the image each time
        val key = "${file.name},$opacity,$background"
        cachedImage?.let { if (it.key == key) return it.drawable }
        val bitmap = BitmapUtils.decodeSampledBitmap(file, IMAGE_MAX_DIM) ?: return null
        val scrim = ColorUtils.setAlphaComponent(background, ((100 - opacity) * 2.55f).roundToInt())
        return CenterCropDrawable(bitmap, scrim).also { cachedImage = CachedImage(key, it) }
    }

    private fun getImageFile(context: Context, prefs: SharedPreferences, name: String): File? {
        val fileName = prefs.getString(PREF_IMAGE_PREFIX + name, null) ?: return null
        return File(DeviceProtectedUtils.getFilesDir(context), fileName).takeIf { it.isFile }
    }
}
