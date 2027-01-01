// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard

import android.provider.UserDictionary
import android.widget.Toast
import androidx.core.content.edit
import helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyCode
import helium314.keyboard.latin.AudioAndHapticFeedbackManager
import helium314.keyboard.latin.LatinIME
import helium314.keyboard.latin.RichInputMethodManager
import helium314.keyboard.latin.SuggestedWords
import helium314.keyboard.latin.SuggestedWords.SuggestedWordInfo
import helium314.keyboard.latin.common.Constants
import helium314.keyboard.latin.dictionary.Dictionary
import helium314.keyboard.latin.inputlogic.FleksyPunctuation
import helium314.keyboard.latin.inputlogic.InputLogic
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.prefs

/**
 * Fleksy-style gestures anywhere on the keyboard:
 *  - swipe right: commit word + autocorrect + space (shows alternatives strip);
 *                 second swipe right after a word inserts ". " and updates auto-caps
 *  - swipe left:  delete the previous word (chained drag deletes word by word)
 *  - swipe down:  next alternative for the last word, or next punctuation mark after ". "
 *  - swipe up:    previous alternative, previous punctuation mark, or save/remove word in dictionary
 * Vertical directions automatically invert when PREF_FLEKSY_INVERT_VERTICAL is enabled.
 */
class FleksyGestureHandler(
    private val latinIME: LatinIME,
    private val inputLogic: InputLogic,
    private val listener: KeyboardActionListener,
    private val haptic: () -> Unit,
) {
    private val connection get() = inputLogic.connection

    // Candidates for the most recently committed word. Index 0 is always the literal typed word.
    private var candidates: List<String> = emptyList()
    private var shownIndex = -1
    // What we last put in the suggestion strip; other suggestion updates are held back while it is valid.
    private var shownStrip: SuggestedWords? = null

    init {
        instance = this
    }

    fun onSwipe(direction: Int, steps: Int = 1): Boolean {
        if (steps != 2 && !isSwipeEnabled(direction)) return false
        if (steps == 3 && direction == KeyboardActionListener.FLEKSY_RIGHT) {
            // Flick Right & Hold -> remove the trailing space added on initial flick right (if any) and trigger Enter/Search/Send
            reset()
            if (connection.getTextBeforeCursor(1, 0)?.toString() == " ") {
                connection.deleteTextBeforeCursor(1)
            }
            listener.onCodeInput(Constants.CODE_ENTER, Constants.NOT_A_COORDINATE, Constants.NOT_A_COORDINATE, false)
            KeyboardView.triggerFleksySwipeFlash(KeyboardActionListener.FLEKSY_RIGHT)
            haptic()
            return true
        }
        if (steps == 2 && (direction == KeyboardActionListener.FLEKSY_UP || direction == KeyboardActionListener.FLEKSY_DOWN)) {
            handleTwoFingerVerticalSwipe(isDown = direction == KeyboardActionListener.FLEKSY_DOWN)
            KeyboardView.triggerFleksySwipeFlash(direction)
            haptic()
            return true
        }
        val invertVertical = Settings.getValues().mFleksyInvertVertical
        val effectiveDir = when (direction) {
            KeyboardActionListener.FLEKSY_DOWN -> if (invertVertical) KeyboardActionListener.FLEKSY_UP else KeyboardActionListener.FLEKSY_DOWN
            KeyboardActionListener.FLEKSY_UP -> if (invertVertical) KeyboardActionListener.FLEKSY_DOWN else KeyboardActionListener.FLEKSY_UP
            else -> direction
        }
        when (effectiveDir) {
            KeyboardActionListener.FLEKSY_RIGHT -> swipeRight()
            KeyboardActionListener.FLEKSY_LEFT -> swipeLeft()
            KeyboardActionListener.FLEKSY_DOWN -> swipeDown()
            KeyboardActionListener.FLEKSY_UP -> swipeUp()
            else -> return false
        }
        KeyboardView.triggerFleksySwipeFlash(effectiveDir)
        haptic()
        AudioAndHapticFeedbackManager.getInstance().performAudioFeedback(
            if (effectiveDir == KeyboardActionListener.FLEKSY_LEFT) KeyCode.DELETE else Constants.CODE_SPACE,
            helium314.keyboard.event.HapticEvent.KEY_PRESS
        )
        return true
    }

    private fun isSwipeEnabled(direction: Int): Boolean {
        val sv = Settings.getValues()
        return when (direction) {
            KeyboardActionListener.FLEKSY_RIGHT -> sv.mFleksySwipeRight
            KeyboardActionListener.FLEKSY_LEFT -> sv.mFleksySwipeLeft
            KeyboardActionListener.FLEKSY_UP -> sv.mFleksySwipeUp
            KeyboardActionListener.FLEKSY_DOWN -> sv.mFleksySwipeDown
            else -> true
        }
    }

    /**
     * Classic Fleksy 2-finger vertical gesture:
     * Swipe down: one size smaller; from the smallest size: Minimal 30% -> Invisible 0%
     * Swipe up:   Invisible 0% -> Minimal 30% -> visible, then one size larger
     */
    private fun handleTwoFingerVerticalSwipe(isDown: Boolean) {
        val prefs = latinIME.prefs()
        val invMode = prefs.getInt(Settings.PREF_FLEKSY_INVISIBLE_MODE, Defaults.PREF_FLEKSY_INVISIBLE_MODE)
        val stored = prefs.getString(Settings.PREF_FLEKSY_SIZE_PRESET, Defaults.PREF_FLEKSY_SIZE_PRESET)
        val sizes = Settings.FLEKSY_SIZE_PRESETS
        val index = sizes.indexOfFirst { it.first == stored }.takeIf { it >= 0 }
            ?: sizes.indexOfFirst { it.first == Defaults.PREF_FLEKSY_SIZE_PRESET }

        fun setInvisibleMode(mode: Int, label: String): String {
            prefs.edit { putInt(Settings.PREF_FLEKSY_INVISIBLE_MODE, mode) }
            return label
        }
        fun setSize(newIndex: Int): String {
            val (id, label) = sizes[newIndex]
            Settings.applyFleksySizePreset(prefs, id)
            return "Size: $label"
        }

        val label: String = if (isDown) {
            when {
                invMode == Settings.FLEKSY_INVISIBLE_OFF && index > 0 -> setSize(index - 1)
                invMode == Settings.FLEKSY_INVISIBLE_OFF -> setInvisibleMode(Settings.FLEKSY_INVISIBLE_MINIMAL, "Minimal")
                invMode == Settings.FLEKSY_INVISIBLE_MINIMAL -> setInvisibleMode(Settings.FLEKSY_INVISIBLE_FULL, "Invisible")
                else -> "Invisible"
            }
        } else {
            when {
                invMode == Settings.FLEKSY_INVISIBLE_FULL -> setInvisibleMode(Settings.FLEKSY_INVISIBLE_MINIMAL, "Minimal")
                invMode == Settings.FLEKSY_INVISIBLE_MINIMAL -> setInvisibleMode(Settings.FLEKSY_INVISIBLE_OFF, "Visible")
                index < sizes.lastIndex -> setSize(index + 1)
                else -> "Size: ${sizes[index].second}"
            }
        }
        KeyboardSwitcher.getInstance().setThemeNeedsReload()
        KeyboardSwitcher.getInstance().updateKeyboardTheme(latinIME)
        Toast.makeText(latinIME, label, Toast.LENGTH_SHORT).show()
    }

    private fun swipeLeft() {
        reset()
        listener.onCodeInput(KeyCode.DELETE_WORD, Constants.NOT_A_COORDINATE, Constants.NOT_A_COORDINATE, false)
    }

    private fun swipeRight() {
        if (inputLogic.wordComposer.isComposingWord()) {
            commitWithSpace()
            return
        }
        reset()
        val before = connection.getTextBeforeCursor(2, 0)?.toString().orEmpty()
        if (before.length == 2 && before[1] == ' ' && Character.isLetterOrDigit(before[0])) {
            // "word |" -> "word. |"
            replaceBeforeCursor(1, ". ")
        } else if (Settings.getValues().mFleksyDoubleSpaceCycle && before.length == 2 && before[1] == ' '
            && FleksyPunctuation.next(before[0]) != null) {
            replaceBeforeCursor(2, "${FleksyPunctuation.next(before[0])} ")
        } else {
            listener.onCodeInput(Constants.CODE_SPACE, Constants.NOT_A_COORDINATE, Constants.NOT_A_COORDINATE, false)
        }
    }

    private fun swipeDown() {
        if (inputLogic.wordComposer.isComposingWord()) {
            commitWithSpace()
        }
        if (isStateValid()) {
            if (shownIndex < candidates.size - 1) showCandidate(shownIndex + 1) else showStrip()
            return
        }
        reset()
        // Cycle punctuation forward: "word. |" -> "word, |" -> "word? |" -> ...
        cyclePunctuation(step = 1)
    }

    private fun swipeUp() {
        if (inputLogic.wordComposer.isComposingWord()) {
            commitWithSpace()
        }
        if (isStateValid()) {
            if (shownIndex > 0) showCandidate(shownIndex - 1) else toggleDictionaryWord(candidates[0])
            return
        }
        reset()
        // If right after punctuation + space, cycle punctuation backward!
        if (cyclePunctuation(step = -1)) return
        // Otherwise save/toggle the previous word in personal dictionary
        lastWordBeforeTrailingSpace()?.let { toggleDictionaryWord(it) }
    }

    private fun cyclePunctuation(step: Int): Boolean {
        val before = connection.getTextBeforeCursor(2, 0)?.toString().orEmpty()
        if (before.length == 2 && before[1] == ' ') {
            val idx = PUNCTUATION.indexOf(before[0])
            if (idx >= 0) {
                val nextIdx = (idx + step + PUNCTUATION.length) % PUNCTUATION.length
                replaceBeforeCursor(2, "${PUNCTUATION[nextIdx]} ")
                return true
            }
        }
        return false
    }

    /** Called when a word in the suggestion strip is tapped. Returns true if it was one of our alternatives. */
    fun onSuggestionTapped(word: String): Boolean {
        if (shownStrip == null || !isStateValid()) return false
        if (word == SAVE_MARKER || word == REMOVE_MARKER) {
            toggleDictionaryWord(candidates[0])
            showStrip()
            return true
        }
        val idx = candidates.indexOf(word)
        if (idx < 0) return false
        showCandidate(idx)
        return true
    }

    /** True if [incoming] should not replace the alternatives currently shown in the strip. */
    fun blocksSuggestionUpdate(incoming: SuggestedWords): Boolean {
        val shown = shownStrip ?: return false
        if (incoming === shown) return false
        if (isStateValid()) return true
        reset()
        return false
    }

    /** Commit the composing word with Fleksy-style aggressive autocorrection, remembering alternatives. */
    private fun commitWithSpace() {
        val typed = inputLogic.wordComposer.getTypedWord()
        val suggested = inputLogic.suggestedWords
        val alternatives = (0 until suggested.size()).map { suggested.getWord(it) }
        val shouldForceCorrect = Settings.getValues().mAutoCorrectEnabled &&
            !suggested.mWillAutoCorrect &&
            !suggested.mTypedWordValid &&
            suggested.size() > 1 &&
            suggested.getWord(1).isNotBlank() &&
            !suggested.getWord(1).contains(' ')

        if (shouldForceCorrect) {
            latinIME.pickSuggestionManually(suggested.getInfo(1))
            if (connection.getTextBeforeCursor(1, 0)?.toString() != " ") {
                listener.onCodeInput(Constants.CODE_SPACE, Constants.NOT_A_COORDINATE, Constants.NOT_A_COORDINATE, false)
            }
        } else {
            listener.onCodeInput(Constants.CODE_SPACE, Constants.NOT_A_COORDINATE, Constants.NOT_A_COORDINATE, false)
        }

        val committed = lastWordBeforeTrailingSpace()
        if (committed == null || typed.isEmpty()) {
            reset()
            return
        }
        val list = (listOf(typed, committed) + alternatives)
            .filter { it.isNotBlank() && !it.contains(' ') }
            .distinct()
            .take(MAX_CANDIDATES)
        candidates = list
        shownIndex = list.indexOf(committed)
        showStrip()
    }

    private fun showCandidate(index: Int) {
        val current = candidates[shownIndex]
        replaceBeforeCursor(current.length + 1, "${candidates[index]} ")
        shownIndex = index
        showStrip()
    }

    /** Strip layout with autocorrect on: index 1 is the highlighted centre, index 0 left, index 2+ right. */
    private fun showStrip() {
        val left = if (shownIndex == 0) {
            if (isInUserDictionary(candidates[0])) REMOVE_MARKER else SAVE_MARKER
        } else candidates[shownIndex - 1]
        val words = listOf(left, candidates[shownIndex]) + candidates.drop(shownIndex + 1)
        val infos = ArrayList(words.mapIndexed { i, w ->
            SuggestedWordInfo(
                w, "", Int.MAX_VALUE - i,
                if (i == 0) SuggestedWordInfo.KIND_TYPED else SuggestedWordInfo.KIND_CORRECTION,
                Dictionary.DICTIONARY_USER_TYPED,
                SuggestedWordInfo.NOT_AN_INDEX, SuggestedWordInfo.NOT_A_CONFIDENCE
            )
        })
        val strip = SuggestedWords(
            infos, null, infos[0], false, true, false,
            SuggestedWords.INPUT_STYLE_TYPING, SuggestedWords.NOT_A_SEQUENCE_NUMBER
        )
        shownStrip = strip
        latinIME.showFleksySuggestions(strip)
    }

    private fun isStateValid(): Boolean {
        if (shownIndex !in candidates.indices) return false
        val expected = candidates[shownIndex] + " "
        return connection.getTextBeforeCursor(expected.length, 0)?.toString() == expected
    }

    private fun replaceBeforeCursor(deleteCount: Int, text: String) {
        connection.beginBatchEdit()
        connection.deleteTextBeforeCursor(deleteCount)
        connection.commitText(text, 1)
        connection.endBatchEdit()
        KeyboardSwitcher.getInstance().requestUpdatingShiftState(latinIME.currentAutoCapsState, latinIME.currentRecapitalizeState)
    }

    private fun lastWordBeforeTrailingSpace(): String? {
        val text = connection.getTextBeforeCursor(64, 0)?.toString() ?: return null
        if (!text.endsWith(" ")) return null
        val body = text.dropLast(1)
        var start = body.length
        while (start > 0 && (Character.isLetterOrDigit(body[start - 1]) || body[start - 1] == '\'' || body[start - 1] == '-')) start--
        return body.substring(start).ifEmpty { null }
    }

    private fun isInUserDictionary(word: String): Boolean {
        if (word.length < 2) return false
        return runCatching {
            latinIME.contentResolver.query(
                UserDictionary.Words.CONTENT_URI,
                arrayOf(UserDictionary.Words._ID),
                "${UserDictionary.Words.WORD} = ?",
                arrayOf(word),
                null
            )?.use { it.count > 0 } ?: false
        }.getOrElse { false }
    }

    private fun toggleDictionaryWord(word: String) {
        if (word.length < 2) return
        runCatching {
            val locale = RichInputMethodManager.getInstance().currentSubtypeLocale
            val cr = latinIME.contentResolver
            val deleted = cr.delete(
                UserDictionary.Words.CONTENT_URI,
                "${UserDictionary.Words.WORD} = ?",
                arrayOf(word)
            )
            if (deleted > 0) {
                Toast.makeText(latinIME, "\"$word\" removed", Toast.LENGTH_SHORT).show()
            } else {
                UserDictionary.Words.addWord(latinIME, word, 250, null, locale)
                Toast.makeText(latinIME, "\"$word\" saved", Toast.LENGTH_SHORT).show()
            }
            if (isStateValid()) showStrip()
        }
    }

    private fun reset() {
        candidates = emptyList()
        shownIndex = -1
        shownStrip = null
    }

    companion object {
        private const val PUNCTUATION = ".,?!:;-'\"()"
        private const val MAX_CANDIDATES = 8
        /** Shown left of the typed word: swipe up (or tap it) to save/remove the word. */
        private const val SAVE_MARKER = "+"
        private const val REMOVE_MARKER = "−"

        @Volatile
        var instance: FleksyGestureHandler? = null
            private set
    }
}
