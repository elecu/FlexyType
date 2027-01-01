// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard.internal

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.SystemClock
import android.view.View
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Draws a short burst of sparks above each pressed key. */
class PopupFireworksView(context: Context) : View(context) {
    private class Burst(val x: Float, val y: Float, val radius: Float, val startTime: Long, val duration: Long) {
        val hue = Random.nextFloat() * 360f
        val turn = Random.nextFloat() * PI.toFloat()
    }

    private val bursts = ArrayList<Burst>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val hsv = floatArrayOf(0f, 0.8f, 1f)

    fun burst(x: Float, y: Float, radius: Float, duration: Long) {
        if (duration <= 0L) return // animations are disabled
        if (bursts.size >= MAX_BURSTS) bursts.removeAt(0)
        bursts.add(Burst(x, y, radius, SystemClock.uptimeMillis(), duration))
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val now = SystemClock.uptimeMillis()
        bursts.removeAll { now - it.startTime >= it.duration }
        for (burst in bursts) {
            val progress = (now - burst.startTime).toFloat() / burst.duration
            val distance = burst.radius * (1f - (1f - progress) * (1f - progress)) // slows down
            for (i in 0 until SPARKS) {
                val angle = burst.turn + 2 * PI.toFloat() * i / SPARKS
                // two rings
                val sparkDistance = if (i % 2 == 0) distance else distance * 0.65f
                hsv[0] = (burst.hue + i * 360f / SPARKS) % 360f
                paint.color = Color.HSVToColor((255 * (1f - progress)).toInt(), hsv)
                canvas.drawCircle(
                    burst.x + cos(angle) * sparkDistance,
                    burst.y + sin(angle) * sparkDistance + burst.radius * 0.25f * progress * progress, // falls
                    burst.radius * 0.08f * (1f - progress / 2), paint
                )
            }
        }
        if (bursts.isNotEmpty()) postInvalidateOnAnimation()
    }

    fun clear() = bursts.clear()

    private companion object {
        const val SPARKS = 14
        const val MAX_BURSTS = 6
    }
}
