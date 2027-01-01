// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin.suggestions

import android.content.Context
import androidx.core.content.edit
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.prefs

/** Pages of the bar above the keyboard, in the order in which a horizontal swipe shows them. */
enum class FleksyTopBarPage(val id: String, val label: String) {
    SUGGESTIONS("suggestions", "Suggestions"),
    EDITOR("editor", "Editor (All, Copy, Cursor, Paste, Cut)"),
    HOTKEYS("hotkeys", "Hotkeys"),
    NUMBERS("numbers", "Numbers"),
    APPS("apps", "App shortcuts"),
    TOOLS("tools", "Tools");

    companion object {
        /** Pages the user can switch off. */
        val OPTIONAL = entries - SUGGESTIONS

        fun parse(pref: String): List<FleksyTopBarPage> {
            val ids = pref.split(",")
            return entries.filter { it == SUGGESTIONS || it.id in ids }
        }

        fun getEnabled(context: Context) = parse(
            context.prefs().getString(Settings.PREF_FLEKSY_TOP_BAR_PAGES, null) ?: Defaults.PREF_FLEKSY_TOP_BAR_PAGES
        )

        fun setEnabled(context: Context, pages: Collection<FleksyTopBarPage>) =
            context.prefs().edit { putString(Settings.PREF_FLEKSY_TOP_BAR_PAGES, pages.joinToString(",") { it.id }) }

        /** Package names of the apps in the launcher. */
        fun getApps(context: Context): List<String> =
            context.prefs().getString(Settings.PREF_FLEKSY_LAUNCHER_APPS, Defaults.PREF_FLEKSY_LAUNCHER_APPS).orEmpty()
                .split(",").filter { it.isNotEmpty() && it != context.packageName }

        fun setApps(context: Context, apps: List<String>) =
            context.prefs().edit { putString(Settings.PREF_FLEKSY_LAUNCHER_APPS, apps.joinToString(",")) }
    }
}
