// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.core.graphics.ColorUtils
import helium314.keyboard.latin.R
import helium314.keyboard.latin.common.ColorType
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.isBrightColor

/**
 * The invisible modes that let the app behind show through: crystal (faint glass keys), shadow (a hint of the
 * letters) and invisible (nothing at all is drawn). The keyboard keeps its size, and keys work as usual.
 */
object FleksyTransparency {
    const val CRYSTAL_LABEL_ALPHA = 235
    const val SHADOW_LABEL_ALPHA = 80
    private const val SHADOW_SCRIM_ALPHA = 20

    /** From fully visible to fully invisible, the order in which the two finger swipe goes through them. */
    val MODES = listOf(
        Settings.FLEKSY_INVISIBLE_OFF to "Visible",
        Settings.FLEKSY_INVISIBLE_MINIMAL to "Minimal",
        Settings.FLEKSY_INVISIBLE_CRYSTAL to "Crystal",
        Settings.FLEKSY_INVISIBLE_SHADOW to "Shadow",
        Settings.FLEKSY_INVISIBLE_FULL to "Invisible",
    )

    /** The mode one step [down] (less visible) or up from [mode], null if there is none. */
    fun next(mode: Int, down: Boolean): Pair<Int, String>? {
        val index = MODES.indexOfFirst { it.first == mode }.coerceAtLeast(0)
        return MODES.getOrNull(if (down) index + 1 else index - 1)
    }

    fun isTransparent(mode: Int) = mode == Settings.FLEKSY_INVISIBLE_CRYSTAL
        || mode == Settings.FLEKSY_INVISIBLE_SHADOW || mode == Settings.FLEKSY_INVISIBLE_FULL

    /** Sets the background behind the docked keyboard and its top bar. */
    fun setFrameBackground(frame: View) {
        val sv = Settings.getValues()
        val background = sv.mColors.get(ColorType.MAIN_BACKGROUND)
        frame.background = when (sv.mFleksyInvisibleMode) {
            Settings.FLEKSY_INVISIBLE_CRYSTAL -> GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(
                    ColorUtils.setAlphaComponent(ColorUtils.blendARGB(background, Color.WHITE, 0.2f), 110),
                    ColorUtils.setAlphaComponent(background, 90)
                )
            )
            Settings.FLEKSY_INVISIBLE_SHADOW -> ColorDrawable(Color.argb(SHADOW_SCRIM_ALPHA, 0, 0, 0))
            Settings.FLEKSY_INVISIBLE_FULL -> null
            else -> {
                sv.mColors.setBackground(frame, ColorType.MAIN_BACKGROUND)
                return
            }
        }
        // these rely on the background of the frame, and can't be used when the app shows through
        for (id in intArrayOf(R.id.emoji_palettes_view, R.id.clipboard_history_view, R.id.handwriting_view, R.id.gif_picker_view))
            frame.findViewById<View>(id)?.let { sv.mColors.setBackground(it, ColorType.MAIN_BACKGROUND) }
    }

    /** One key of the crystal mode: a faint glass tile with a thin light edge. */
    fun drawCrystalKey(canvas: Canvas, width: Float, height: Float, isPressed: Boolean, density: Float, paint: Paint) {
        val margin = 2 * density
        val radius = 8 * density
        val previousStrokeWidth = paint.strokeWidth
        paint.style = Paint.Style.FILL
        paint.color = Color.argb(if (isPressed) 90 else 22, 255, 255, 255)
        canvas.drawRoundRect(margin, margin, width - margin, height - margin, radius, radius, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = density
        paint.color = Color.argb(70, 255, 255, 255)
        canvas.drawRoundRect(margin, margin, width - margin, height - margin, radius, radius, paint)
        paint.style = Paint.Style.FILL
        paint.strokeWidth = previousStrokeWidth
    }

    /** The app behind can have any color, so text gets a soft edge of the opposite brightness. */
    fun setTextEdge(paint: Paint, textColor: Int, density: Float) =
        paint.setShadowLayer(2 * density, 0f, 0f, if (isBrightColor(textColor)) Color.BLACK else Color.WHITE)
}
