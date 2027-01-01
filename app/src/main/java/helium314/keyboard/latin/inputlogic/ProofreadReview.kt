// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin.inputlogic

/** Replaces [original], which is at [start] of the reviewed text, with [replacement]. */
data class ProofreadFix(val start: Int, val original: String, val replacement: String) {
    val end get() = start + original.length

    /** One line for the user, e.g. "helo → hello". */
    val label: String get() {
        val from = original.trim()
        val to = replacement.trim()
        return when {
            from == to -> "␣ $to" // only the spacing is different
            from.isEmpty() -> "+ $to"
            to.isEmpty() -> "− $from"
            else -> "$from → $to"
        }.replace('\n', ' ')
    }
}

/** A replacement to do in the current text. */
data class ProofreadReplacement(val start: Int, val end: Int, val text: String)

/**
 * Keeps track of which [fixes] of [original] have been accepted.
 * [origin] is the position of [original] in the text field.
 */
class ProofreadReview(val original: String, val fixes: List<ProofreadFix>, val origin: Int) {
    private val accepted = sortedSetOf<Int>()

    val pending get() = fixes.indices.filterNot { it in accepted }
    val hasAccepted get() = accepted.isNotEmpty()

    /** The text with all accepted fixes, which is what should be in the text field. */
    val currentText get() = textWith(accepted)
    val correctedText get() = textWith(fixes.indices.toSet())

    private fun textWith(indices: Set<Int>) = buildString {
        var position = 0
        fixes.forEachIndexed { i, fix ->
            append(original, position, fix.start)
            append(if (i in indices) fix.replacement else fix.original)
            position = fix.end
        }
        append(original, position, original.length)
    }

    /** Accepts the fixes and returns the single replacement that applies them to the previous [currentText]. */
    fun accept(indices: Collection<Int>): ProofreadReplacement {
        val first = indices.min()
        val last = indices.max()
        fun shift(until: Int) = accepted.filter { it < until }.sumOf { fixes[it].replacement.length - fixes[it].original.length }
        val start = fixes[first].start + shift(first)
        val oldLength = currentText.length
        val end = fixes[last].end + shift(last + 1)
        accepted.addAll(indices)
        val newText = currentText
        return ProofreadReplacement(start, end, newText.substring(start, end + newText.length - oldLength))
    }

    companion object {
        private val TOKEN = Regex("""\S+\s*""")
        private const val MAX_COMPARISONS = 4_000_000L

        /** The word-wise differences. Whitespace around the text is not considered, the AI always drops it. */
        fun findFixes(original: String, corrected: String): List<ProofreadFix> {
            val offset = original.length - original.trimStart().length
            val old = TOKEN.findAll(original.trim()).map { it.value }.toList()
            val new = TOKEN.findAll(corrected.trim()).map { it.value }.toList()
            var prefix = 0
            while (prefix < old.size && prefix < new.size && old[prefix] == new[prefix]) prefix++
            var suffix = 0
            while (suffix < old.size - prefix && suffix < new.size - prefix
                && old[old.size - 1 - suffix] == new[new.size - 1 - suffix]) suffix++

            val fixes = mutableListOf<ProofreadFix>()
            var position = offset + old.take(prefix).sumOf { it.length }
            fun add(from: List<String>, to: List<String>) {
                // same number of words: most likely independent fixes
                val parts = if (from.size == to.size) from.zip(to) else listOf(from.joinToString("") to to.joinToString(""))
                for ((a, b) in parts) {
                    if (a != b) fixes.add(ProofreadFix(position, a, b))
                    position += a.length
                }
            }

            val a = old.subList(prefix, old.size - suffix)
            val b = new.subList(prefix, new.size - suffix)
            if (a.size.toLong() * b.size > MAX_COMPARISONS) {
                add(a, b)
                return fixes
            }
            // longest common subsequence
            val lengths = Array(a.size + 1) { IntArray(b.size + 1) }
            for (i in a.indices.reversed()) for (j in b.indices.reversed())
                lengths[i][j] = if (a[i] == b[j]) lengths[i + 1][j + 1] + 1 else maxOf(lengths[i + 1][j], lengths[i][j + 1])
            var i = 0
            var j = 0
            var changedI = 0
            var changedJ = 0
            while (i < a.size && j < b.size) {
                if (a[i] == b[j]) {
                    add(a.subList(changedI, i), b.subList(changedJ, j))
                    position += a[i].length
                    i++
                    j++
                    changedI = i
                    changedJ = j
                } else if (lengths[i + 1][j] >= lengths[i][j + 1]) i++ else j++
            }
            add(a.subList(changedI, a.size), b.subList(changedJ, b.size))
            return fixes
        }
    }
}
