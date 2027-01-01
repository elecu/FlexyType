// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin.utils

import android.content.Context
import androidx.core.content.edit
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import org.json.JSONArray

object FleksyPhraseBank {
    fun getPhrases(context: Context): List<String> {
        val raw = context.prefs().getString(Settings.PREF_FLEKSY_PHRASE_BANK, Defaults.PREF_FLEKSY_PHRASE_BANK)
            ?: Defaults.PREF_FLEKSY_PHRASE_BANK
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { arr.getString(it) }.filter { it.isNotBlank() }
        }.getOrElse { emptyList() }
    }

    fun savePhrases(context: Context, phrases: List<String>) {
        val arr = JSONArray()
        phrases.filter { it.isNotBlank() }.forEach { arr.put(it) }
        context.prefs().edit { putString(Settings.PREF_FLEKSY_PHRASE_BANK, arr.toString()) }
    }

    fun addPhrase(context: Context, phrase: String) {
        val trimmed = phrase.trim()
        if (trimmed.isEmpty()) return
        val list = getPhrases(context).toMutableList()
        if (!list.contains(trimmed)) {
            list.add(trimmed)
            savePhrases(context, list)
        }
    }

    fun removePhrase(context: Context, index: Int) {
        val list = getPhrases(context).toMutableList()
        if (index in list.indices) {
            list.removeAt(index)
            savePhrases(context, list)
        }
    }

    fun updatePhrase(context: Context, index: Int, newPhrase: String) {
        val trimmed = newPhrase.trim()
        if (trimmed.isEmpty()) return
        val list = getPhrases(context).toMutableList()
        if (index in list.indices) {
            list[index] = trimmed
            savePhrases(context, list)
        }
    }
}
