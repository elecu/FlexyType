// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin.inputlogic

/** Punctuation marks that replace each other when space is pressed again after a double-space period. */
object FleksyPunctuation {
    private const val CYCLE = ".,?!:;"

    /** The mark following [current], or null if it's not part of the cycle. */
    fun next(current: Char): Char? {
        val index = CYCLE.indexOf(current)
        return if (index < 0) null else CYCLE[(index + 1) % CYCLE.length]
    }
}
