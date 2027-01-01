// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin

import helium314.keyboard.latin.inputlogic.ProofreadReview
import helium314.keyboard.latin.inputlogic.ProofreadReview.Companion.findFixes
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ProofreadReviewTest {
    private fun labels(original: String, corrected: String) = findFixes(original, corrected).map { it.label }

    @Test fun fixesAreSeparate() {
        assertEquals(listOf("helo → hello", "wrld → world"), labels("helo wrld", "hello world"))
        assertEquals(listOf("do not → don't"), labels("I do not know", "I don't know"))
        assertEquals(listOf("− the"), labels("in the the house", "in the house"))
        assertEquals(listOf("+ to"), labels("I want go", "I want to go"))
        assertEquals(listOf("␣ a"), labels("a  b", "a b"))
        assertEquals(emptyList(), labels(" fine\n", "fine"))
    }

    @Test fun singleFixesInAnyOrder() {
        val original = " helo  my wrld, it are fine "
        val review = ProofreadReview(original, findFixes(original, "hello my world, it is fine"), 0)
        var text = original
        fun accept(vararg indices: Int) = review.accept(indices.toList()).let {
            text = text.replaceRange(it.start, it.end, it.text)
            assertEquals(review.currentText, text)
        }
        accept(1)
        assertEquals(" helo  my world, it are fine ", text)
        accept(0)
        accept(*review.pending.toIntArray())
        assertEquals(" hello my world, it is fine ", text)
        assertTrue(review.pending.isEmpty())
    }

    @Test fun acceptingEverythingGivesTheCorrection() {
        val random = Random(1)
        fun text() = List(random.nextInt(1, 12)) { listOf("a", "b", "c", "dd").random(random) }.joinToString(" ")
        repeat(500) {
            val original = text()
            val corrected = text()
            val review = ProofreadReview(original, findFixes(original, corrected), 0)
            assertEquals(corrected, review.correctedText.trim(), original)
            var current = original
            review.pending.shuffled(random).forEach { i ->
                review.accept(listOf(i)).let { current = current.replaceRange(it.start, it.end, it.text) }
                assertEquals(review.currentText, current)
            }
            assertEquals(corrected, current.trim())
        }
    }
}
