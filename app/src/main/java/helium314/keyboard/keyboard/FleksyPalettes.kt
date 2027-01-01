// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard

import android.graphics.Color
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils
import helium314.keyboard.latin.utils.isBrightColor
import kotlin.math.sqrt

/** Full set of keyboard colors. [gradient] runs top to bottom and is null for flat backgrounds. */
data class FleksyPalette(
    val background: Int,
    val text: Int,
    val hint: Int,
    val accent: Int,
    val key: Int,
    val functionalKey: Int,
    val gradient: List<Int>? = null,
)

class FleksyPreset(
    val id: String,
    val label: String,
    private val background: List<Long>,
    private val text: Long,
    private val accent: Long,
) {
    val palette: FleksyPalette by lazy {
        val colors = background.map { it.toInt() }
        // the navigation bar continues the bottom end of the gradient
        FleksyPalettes.withText(colors.last(), text.toInt(), accent.toInt())
            .copy(gradient = colors.takeIf { it.size > 1 })
    }
    val previewColors: List<Int> get() = background.map { it.toInt() }
    val previewText: Int get() = text.toInt()
}

object FleksyPalettes {
    private val LIGHT_TEXT = 0xFFF2F2F2.toInt()
    private val DARK_TEXT = 0xFF222222.toInt()
    private const val MIN_TEXT_CONTRAST = 5.5

    private const val WHITE_TEXT = 0xFFE1E1E1
    private const val GRAY_TEXT = 0xFF404040
    private const val PURPLE_TEXT = 0xFF322659
    private const val TEAL = 0xFF6EC3B9

    private fun preset(id: String, label: String, text: Long, accent: Long, vararg background: Long) =
        FleksyPreset("fleksy_$id", label, background.toList(), text, accent)

    val PRESETS: List<FleksyPreset> = listOf(
        // dark
        preset("jet_black", "Jet Black", WHITE_TEXT, TEAL, 0xFF323232, 0xFF191919),
        preset("true_black", "True Black", 0xFFCDCDCD, 0xFFA3A3A3, 0xFF000000),
        preset("darkside", "Darkside", WHITE_TEXT, 0xFF34A0C2, 0xFF191919),
        preset("material_dark", "Material Dark", 0xFFECEFF1, 0xFF4DB6AC, 0xFF263238),
        preset("slate", "Slate", 0xFFFFFFFF, 0xFF90A4AE, 0xFF37474F),
        preset("deep_blue", "Deep Blue", WHITE_TEXT, 0xFF38BDF8, 0xFF08404C, 0xFF091E48),
        preset("blueberry", "Blueberry", WHITE_TEXT, 0xFF4FB3D9, 0xFF135670),
        preset("blue_journey", "Blue Journey", WHITE_TEXT, 0xFF7FB8D0, 0xFF306178, 0xFF253995),
        preset("emerald", "Emerald", WHITE_TEXT, 0xFF3FB6C4, 0xFF12636D, 0xFF0C3334),
        preset("forest_green", "Forest Green", WHITE_TEXT, 0xFF4CCBA5, 0xFF137056),
        preset("purple_haze", "Purple Haze", WHITE_TEXT, 0xFFB388EB, 0xFF321240, 0xFF171636),
        preset("material_dream", "Material Dream", 0xFFF0F1F2, 0xFFEC4B69, 0xFF2B1E41),
        preset("midnight_purple", "Midnight Purple", 0xFFD0F3F2, 0xFFF44966, 0xFF322659),
        preset("candyland", "Candyland", WHITE_TEXT, 0xFFF09A7C, 0xFF812F1C, 0xFF801636),
        preset("blood_red", "Blood Red", 0xFFFFFFFF, 0xFFFFB4A9, 0xFFC4161C, 0xFF8E0E08),
        preset("hot_pink", "Hot Pink", 0xFFFFFFFF, 0xFFFF9FC2, 0xFFC2185B),
        // bright
        preset("red_snapper", "Red Snapper", 0xFF2B0B07, 0xFF781309, 0xFFE74C3C),
        preset("sun_kiss", "Sun Kiss", 0xFF33190B, 0xFF6B2412, 0xFFFF9500, 0xFFFF7A4A),
        preset("tangerine", "Tangerine", PURPLE_TEXT, 0xFFC4410A, 0xFFFA9E00),
        preset("sunflower", "Sunflower", GRAY_TEXT, GRAY_TEXT, 0xFFFFEB3B, 0xFFFBC02D),
        preset("gold", "Gold", 0xFF4F3B0C, 0xFF816118, 0xFFE3CB95),
        preset("key_lime", "Key Lime", 0xFF303030, GRAY_TEXT, 0xFFA4E786, 0xFF5AD427),
        preset("spring_green", "Spring Green", PURPLE_TEXT, 0xFF00796B, 0xFF96ED7C),
        preset("teal_dream", "Teal Dream", 0xFF10312C, 0xFF1F5F55, 0xFF60A99F),
        preset("lagoon", "Lagoon", PURPLE_TEXT, 0xFF1D6F84, 0xFF7DD1D5),
        preset("liquid_sky", "Liquid Sky", 0xFF333333, GRAY_TEXT, 0xFF80C8BA, 0xFFA1C0E5),
        preset("lavender", "Lavender", 0xFF263238, 0xFFA02358, 0xFFB39ED6),
        preset("pastel_pink", "Pastel Pink", GRAY_TEXT, 0xFFB03A55, 0xFFFDBBC4),
        // light
        preset("fresh", "Fresh", PURPLE_TEXT, TEAL, 0xFFFFFFFF),
        preset("lightside", "Lightside", GRAY_TEXT, 0xFF34A0C2, 0xFFE1E1E1),
        preset("new_light", "Light", GRAY_TEXT, TEAL, 0xFFD4D4D4),
        preset("material_light", "Material Light", 0xFF263238, 0xFF4DB6AC, 0xFFECEFF1),
    )

    private val presetsById = PRESETS.associateBy { it.id }

    fun find(id: String?): FleksyPreset? = presetsById[id]

    /** Readable palette for any opaque [base] color; moves the background only if neither text color is readable on it. */
    fun fromBackground(@ColorInt base: Int, @ColorInt accent: Int? = null): FleksyPalette {
        val useDarkText = perceivedBrightness(base) >= 170 || ColorUtils.calculateContrast(DARK_TEXT, base) >= MIN_TEXT_CONTRAST
        val text = if (useDarkText) DARK_TEXT else LIGHT_TEXT
        val awayFromText = if (useDarkText) Color.WHITE else Color.BLACK
        var background = base
        var steps = 0
        while (ColorUtils.calculateContrast(text, background) < MIN_TEXT_CONTRAST && steps++ < 30)
            background = ColorUtils.blendARGB(background, awayFromText, 0.06f)
        return withText(background, text, accent)
    }

    fun withText(@ColorInt background: Int, @ColorInt text: Int, @ColorInt accent: Int? = null) = FleksyPalette(
        background = background,
        text = text,
        hint = ColorUtils.setAlphaComponent(text, 0xB3),
        accent = accent?.takeIf { ColorUtils.calculateContrast(it, background) >= 1.5 }?.let { readableAccent(it) }
            ?: readableAccent(ColorUtils.blendARGB(background, text, 0.55f)),
        key = ColorUtils.blendARGB(background, text, 0.10f),
        functionalKey = ColorUtils.blendARGB(background, text, 0.18f),
    )

    /** Text color that is easiest to read on [background]. */
    fun textFor(@ColorInt background: Int): Int =
        if (ColorUtils.calculateContrast(DARK_TEXT, background) >= ColorUtils.calculateContrast(LIGHT_TEXT, background)) DARK_TEXT
        else LIGHT_TEXT

    /**
     * Keeps the hue of a brand color, without the glare: limits saturation, and in dark mode also
     * lightness, because the apps behind the keyboard are dark as well.
     */
    fun tame(@ColorInt color: Int, isNight: Boolean): Int {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(ColorUtils.setAlphaComponent(color, 0xFF), hsl)
        hsl[1] = hsl[1].coerceAtMost(0.62f)
        hsl[2] = if (isNight) hsl[2].coerceIn(0.08f, 0.26f) else hsl[2].coerceAtLeast(0.08f)
        return ColorUtils.HSLToColor(hsl)
    }

    /** Most common color of the [pixels] (not counting transparent, white and black ones), or null if there is none. */
    fun dominantColor(pixels: IntArray): Int? {
        // each bucket: count, red, green, blue
        val buckets = HashMap<Int, IntArray>()
        var opaque = 0
        for (px in pixels) {
            if (Color.alpha(px) < 180) continue
            opaque++
            val r = Color.red(px)
            val g = Color.green(px)
            val b = Color.blue(px)
            if (minOf(r, g, b) > 230 || maxOf(r, g, b) < 25) continue
            val bucket = buckets.getOrPut((r shr 5 shl 6) or (g shr 5 shl 3) or (b shr 5)) { IntArray(4) }
            bucket[0]++
            bucket[1] += r
            bucket[2] += g
            bucket[3] += b
        }
        val best = buckets.values.maxByOrNull { it[0] } ?: return null
        if (best[0] * 50 < opaque) return null // just a few stray pixels
        return Color.rgb(best[1] / best[0], best[2] / best[0], best[3] / best[0])
    }

    fun averageColor(pixels: IntArray): Int {
        if (pixels.isEmpty()) return Color.BLACK
        var r = 0L
        var g = 0L
        var b = 0L
        for (px in pixels) {
            r += Color.red(px)
            g += Color.green(px)
            b += Color.blue(px)
        }
        return Color.rgb((r / pixels.size).toInt(), (g / pixels.size).toInt(), (b / pixels.size).toInt())
    }

    /** DefaultColors draws a dark icon on bright accents and a white one on all others: stay out of the range where white is hard to see. */
    private fun readableAccent(@ColorInt accent: Int): Int {
        var color = ColorUtils.setAlphaComponent(accent, 0xFF)
        while (!isBrightColor(color) && ColorUtils.calculateContrast(Color.WHITE, color) < 2.0)
            color = ColorUtils.blendARGB(color, Color.BLACK, 0.05f)
        return color
    }

    private fun perceivedBrightness(@ColorInt color: Int): Double {
        val r = Color.red(color).toDouble()
        val g = Color.green(color).toDouble()
        val b = Color.blue(color).toDouble()
        return sqrt(r * r * .241 + g * g * .691 + b * b * .068)
    }
}
