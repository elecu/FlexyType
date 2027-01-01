// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard.internal

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable

/** Fills the upper [shapeHeight] px with a key popup [shape]. The part below, which covers the pressed key, stays empty. */
class PopupShapeDrawable(private val shape: String, color: Int, private val shapeHeight: Int, private val radius: Float) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
    private val path = Path()

    override fun draw(canvas: Canvas) {
        val left = bounds.left.toFloat()
        val top = bounds.top.toFloat()
        val w = bounds.width().toFloat()
        val h = shapeHeight.toFloat()
        when (shape) {
            CIRCLE -> canvas.drawCircle(left + w / 2, top + h / 2, minOf(w, h) / 2, paint)
            HEART -> {
                path.rewind()
                path.moveTo(left + w / 2, top + h)
                path.cubicTo(left - w * 0.28f, top + h * 0.52f, left + w * 0.08f, top - h * 0.2f, left + w / 2, top + h * 0.2f)
                path.cubicTo(left + w * 0.92f, top - h * 0.2f, left + w * 1.28f, top + h * 0.52f, left + w / 2, top + h)
                path.close()
                canvas.drawPath(path, paint)
            }
            RECTANGLE -> canvas.drawRect(left, top, left + w, top + h, paint)
            else -> canvas.drawRoundRect(left, top, left + w, top + h, radius, radius, paint)
        }
    }

    override fun setAlpha(alpha: Int) { paint.alpha = alpha }
    override fun setColorFilter(colorFilter: ColorFilter?) { paint.colorFilter = colorFilter }
    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT

    companion object {
        const val DEFAULT = "default"
        const val CIRCLE = "circle"
        const val RECTANGLE = "rectangle"
        const val HEART = "heart"

        const val EFFECT_NONE = "none"
        const val EFFECT_RAINBOW = "rainbow"
        const val EFFECT_FIREWORKS = "fireworks"
    }
}
