// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin

import helium314.keyboard.latin.inputlogic.FleksyPunctuation
import helium314.keyboard.latin.suggestions.FleksyTopBarPage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FleksyOptionsTest {
    @Test fun punctuationCycleReturnsToStart() {
        var mark = '.'
        val seen = mutableListOf<Char>()
        do {
            seen.add(mark)
            mark = FleksyPunctuation.next(mark)!!
        } while (mark != '.')
        assertEquals(listOf('.', ',', '?', '!', ':', ';'), seen)
        assertNull(FleksyPunctuation.next('a'))
    }

    @Test fun suggestionsCanNotBeDisabled() {
        assertEquals(listOf(FleksyTopBarPage.SUGGESTIONS), FleksyTopBarPage.parse(""))
        assertEquals(
            listOf(FleksyTopBarPage.SUGGESTIONS, FleksyTopBarPage.NUMBERS, FleksyTopBarPage.TOOLS),
            FleksyTopBarPage.parse("tools,unknown,numbers")
        )
    }
}
