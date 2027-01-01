// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin.utils

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

data class LearningEntry(
    val original: String,
    val corrected: String,
    val timestamp: Long,
    val timesMade: Int = 1,
    val mastered: Boolean = false,
    val relapses: Int = 0,
)

data class LearningStats(
    val totalChecks: Int,
    val cleanChecks: Int,
    val currentStreak: Int,
    val bestStreak: Int,
    val masteredCount: Int,
) {
    val scorePercent: Int
        get() = if (totalChecks <= 0) 100 else ((cleanChecks * 100) / totalChecks).coerceIn(0, 100)
}

data class RecordResult(
    val isRepeat: Boolean,
    val isRelapse: Boolean,
    val timesMade: Int,
    val shortDiff: String,
)

object FleksyLearningLog {
    private const val PREF_KEY = "fleksy_learning_log"
    private const val PREF_TOTAL = "fleksy_learn_total"
    private const val PREF_CLEAN = "fleksy_learn_clean"
    private const val PREF_STREAK = "fleksy_learn_streak"
    private const val PREF_BEST_STREAK = "fleksy_learn_best_streak"
    private const val MAX_ENTRIES = 150

    fun getStats(context: Context): LearningStats {
        val p = context.prefs()
        val mastered = getAllEntries(context).count { it.mastered }
        return LearningStats(
            totalChecks = p.getInt(PREF_TOTAL, 0),
            cleanChecks = p.getInt(PREF_CLEAN, 0),
            currentStreak = p.getInt(PREF_STREAK, 0),
            bestStreak = p.getInt(PREF_BEST_STREAK, 0),
            masteredCount = mastered,
        )
    }

    fun recordCleanCheck(context: Context) {
        val p = context.prefs()
        val total = p.getInt(PREF_TOTAL, 0) + 1
        val clean = p.getInt(PREF_CLEAN, 0) + 1
        val streak = p.getInt(PREF_STREAK, 0) + 1
        val best = maxOf(p.getInt(PREF_BEST_STREAK, 0), streak)
        p.edit {
            putInt(PREF_TOTAL, total)
            putInt(PREF_CLEAN, clean)
            putInt(PREF_STREAK, streak)
            putInt(PREF_BEST_STREAK, best)
        }
    }

    fun getAllEntries(context: Context): List<LearningEntry> {
        val raw = context.prefs().getString(PREF_KEY, "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                LearningEntry(
                    original = obj.optString("o", ""),
                    corrected = obj.optString("c", ""),
                    timestamp = obj.optLong("t", 0L),
                    timesMade = obj.optInt("n", 1).coerceAtLeast(1),
                    mastered = obj.optBoolean("m", false),
                    relapses = obj.optInt("r", 0).coerceAtLeast(0),
                )
            }.filter { it.original.isNotBlank() && it.corrected.isNotBlank() }
        }.getOrElse { emptyList() }
    }

    fun getActiveEntries(context: Context): List<LearningEntry> =
        getAllEntries(context).filter { !it.mastered }

    fun recordCorrection(context: Context, original: String, corrected: String): RecordResult {
        val o = original.trim()
        val c = corrected.trim()
        val p = context.prefs()
        p.edit {
            putInt(PREF_TOTAL, p.getInt(PREF_TOTAL, 0) + 1)
            putInt(PREF_STREAK, 0)
        }
        val diff = buildShortDiff(o, c)
        if (o.isEmpty() || c.isEmpty() || o == c) return RecordResult(false, false, 0, diff)

        val list = getAllEntries(context).toMutableList()
        val existingIdx = list.indexOfFirst {
            it.original.equals(o, ignoreCase = true) ||
                (diff.isNotEmpty() && buildShortDiff(it.original, it.corrected).equals(diff, ignoreCase = true))
        }
        var wasMastered = false
        val newCount: Int
        val newRelapses: Int
        if (existingIdx >= 0) {
            val prev = list.removeAt(existingIdx)
            wasMastered = prev.mastered
            newCount = prev.timesMade + 1
            newRelapses = if (wasMastered) prev.relapses + 1 else prev.relapses
        } else {
            newCount = 1
            newRelapses = 0
        }

        list.add(
            0,
            LearningEntry(
                original = o,
                corrected = c,
                timestamp = System.currentTimeMillis(),
                timesMade = newCount,
                mastered = false,
                relapses = newRelapses,
            )
        )
        save(context, list.take(MAX_ENTRIES))
        return RecordResult(
            isRepeat = newCount > 1,
            isRelapse = wasMastered,
            timesMade = newCount,
            shortDiff = diff,
        )
    }

    fun markMastered(context: Context, entry: LearningEntry) {
        val list = getAllEntries(context).map {
            if (it.original == entry.original && it.corrected == entry.corrected && it.timestamp == entry.timestamp) {
                it.copy(mastered = true)
            } else it
        }
        save(context, list)
    }

    fun deleteEntry(context: Context, entry: LearningEntry) {
        val list = getAllEntries(context).filterNot {
            it.original == entry.original && it.corrected == entry.corrected && it.timestamp == entry.timestamp
        }
        save(context, list)
    }

    fun clearAll(context: Context) {
        context.prefs().edit {
            putString(PREF_KEY, "[]")
            putInt(PREF_TOTAL, 0)
            putInt(PREF_CLEAN, 0)
            putInt(PREF_STREAK, 0)
            putInt(PREF_BEST_STREAK, 0)
        }
    }

    private fun buildShortDiff(original: String, corrected: String): String {
        val oWords = original.split(Regex("\\s+"))
        val cWords = corrected.split(Regex("\\s+"))
        var start = 0
        while (start < oWords.size && start < cWords.size && oWords[start] == cWords[start]) start++
        var oEnd = oWords.size - 1
        var cEnd = cWords.size - 1
        while (oEnd >= start && cEnd >= start && oWords[oEnd] == cWords[cEnd]) {
            oEnd--; cEnd--
        }
        val oSnippet = if (start <= oEnd) oWords.subList(start, oEnd + 1).joinToString(" ") else original
        val cSnippet = if (start <= cEnd) cWords.subList(start, cEnd + 1).joinToString(" ") else corrected
        val left = if (oSnippet.length > 28) oSnippet.take(28) + "…" else oSnippet
        val right = if (cSnippet.length > 28) cSnippet.take(28) + "…" else cSnippet
        return "$left → $right"
    }

    private fun save(context: Context, list: List<LearningEntry>) {
        val arr = JSONArray()
        for (e in list) {
            arr.put(JSONObject().apply {
                put("o", e.original)
                put("c", e.corrected)
                put("t", e.timestamp)
                put("n", e.timesMade)
                put("m", e.mastered)
                put("r", e.relapses)
            })
        }
        context.prefs().edit { putString(PREF_KEY, arr.toString()) }
    }
}
