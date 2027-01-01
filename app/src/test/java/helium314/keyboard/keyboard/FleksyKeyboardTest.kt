// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.text.InputType
import android.view.ContextThemeWrapper
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.edit
import androidx.core.view.children
import androidx.core.view.isVisible
import helium314.keyboard.ShadowInputMethodManager2
import helium314.keyboard.ShadowProximityInfo
import helium314.keyboard.keyboard.internal.PopupShapeDrawable
import helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyCode
import helium314.keyboard.latin.LatinIME
import helium314.keyboard.latin.R
import helium314.keyboard.latin.RichInputMethodManager
import helium314.keyboard.latin.RichInputMethodSubtype
import helium314.keyboard.latin.SuggestedWords
import helium314.keyboard.latin.SuggestedWords.SuggestedWordInfo
import helium314.keyboard.latin.common.Constants.Separators
import helium314.keyboard.latin.dictionary.Dictionary
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.suggestions.FleksyTopBarPage
import helium314.keyboard.latin.suggestions.SuggestionStripView
import helium314.keyboard.latin.utils.FleksyFonts
import helium314.keyboard.latin.utils.SubtypeUtilsAdditional
import helium314.keyboard.latin.utils.prefs
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.Locale
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Draws real keyboards. Set the environment variable FLEKSY_SCREENSHOTS to a folder to look at the results. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w400dp-h800dp-xhdpi", shadows = [ShadowInputMethodManager2::class, ShadowProximityInfo::class])
class FleksyKeyboardTest {
    private lateinit var ime: LatinIME
    private lateinit var activity: Activity

    @BeforeTest fun setUp() {
        ime = Robolectric.setupService(LatinIME::class.java)
        ime.prefs().edit { clear() }
        // like the keyboard window, without title bar: popups are placed relative to the window
        val controller = Robolectric.buildActivity(Activity::class.java)
        controller.get().setTheme(android.R.style.Theme_Material_NoActionBar)
        activity = controller.setup().get()
        RichInputMethodManager.forceSubtype(SubtypeUtilsAdditional.createEmojiCapableAdditionalSubtype(Locale.US, "qwerty", true))
    }

    private fun loadView(change: android.content.SharedPreferences.Editor.() -> Unit = {}): MainKeyboardView {
        ime.prefs().edit { change() }
        Settings.clearCachedTypeface()
        val context = ContextThemeWrapper(ime, KeyboardTheme.getKeyboardTheme(ime).mStyleId)
        KeyboardLayoutSet.onKeyboardThemeChanged()
        val set = KeyboardLayoutSet.Builder(context, EditorInfo().apply { inputType = InputType.TYPE_CLASS_TEXT })
            .setKeyboardGeometry(800, 520)
            .setSubtype(RichInputMethodSubtype.get(SubtypeUtilsAdditional.createEmojiCapableAdditionalSubtype(Locale.US, "qwerty", true)))
            .build()
        val view = MainKeyboardView(context, null).apply { id = R.id.keyboard_view }
        view.setKeyboard(set.getKeyboard(KeyboardId.ELEMENT_ALPHABET))
        val root = FrameLayout(activity)
        root.addView(view, FrameLayout.LayoutParams(800, 520).apply { topMargin = 300 })
        activity.setContentView(root)
        layout(activity.window.decorView)
        return view
    }

    private fun layout(view: View) {
        view.measure(View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY))
        view.layout(0, 0, 800, 1000)
    }

    private fun draw(view: View, name: String): Bitmap {
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(0xFF191919.toInt())
        view.draw(canvas)
        System.getenv("FLEKSY_SCREENSHOTS")?.let { folder ->
            File(folder).mkdirs()
            File(folder, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        return bitmap
    }

    private fun MainKeyboardView.key(label: String) = keyboard!!.sortedKeys.first { it.label.equals(label, true) }

    @Test fun vShapeIndentsAndSpreadFillsRows() {
        val vShape = loadView()
        assertEquals(vShape.key("q").width, vShape.key("a").width)
        draw(vShape, "v_shape")
        val spread = loadView { putBoolean(Settings.PREF_FLEKSY_V_SHAPE, false) }
        val (q, a, z) = listOf("q", "a", "z").map { spread.key(it).width }
        assertTrue(a > q, "$a > $q")
        assertTrue(kotlin.math.abs(a - z) <= 1, "$a = $z") // both rows have 9 keys
        draw(spread, "spread")
    }

    @Test fun lookOptionsChangeTheKeyboard() {
        val normal = draw(loadView(), "normal")
        val changes = mapOf<String, android.content.SharedPreferences.Editor.() -> Unit>(
            "no_homerow" to { putBoolean(Settings.PREF_FLEKSY_SHOW_HOMEROW, false) },
            "logo" to { putBoolean(Settings.PREF_FLEKSY_SPACEBAR_LOGO, true) },
            "capitals" to { putBoolean(Settings.PREF_FLEKSY_CASE_SENSITIVE_LAYOUT, false) },
            "oswald" to { putString(Settings.PREF_FLEKSY_FONT, "asset:Oswald-Regular.ttf") },
        )
        for ((name, change) in changes) {
            val changed = draw(loadView(change), name)
            assertFalse(changed.sameAs(normal), name)
            ime.prefs().edit { clear() }
        }
    }

    @Test fun appShowsThroughInTransparentModes() {
        // something like an app behind the keyboard: light and dark areas with text
        fun app() = Bitmap.createBitmap(800, 520, Bitmap.Config.ARGB_8888).also {
            val canvas = Canvas(it)
            val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { textSize = 34f }
            canvas.drawColor(0xFFFFFFFF.toInt())
            for (i in 0..12) canvas.drawText("Some text of the app behind the keyboard", 20f, 40f * i, paint)
            paint.color = 0xFF0B3D2E.toInt()
            canvas.drawRect(400f, 0f, 800f, 520f, paint)
            paint.color = 0xFFE0E0E0.toInt()
            for (i in 0..12) canvas.drawText("Dark chat", 440f, 40f * i, paint)
        }
        val modes = mapOf("crystal" to Settings.FLEKSY_INVISIBLE_CRYSTAL, "shadow" to Settings.FLEKSY_INVISIBLE_SHADOW, "invisible" to Settings.FLEKSY_INVISIBLE_FULL)
        for ((name, mode) in modes) {
            val view = loadView { putInt(Settings.PREF_FLEKSY_INVISIBLE_MODE, mode) }
            ime.settings.loadSettings(ime)
            FleksyTransparency.setFrameBackground(view)
            val result = app()
            view.draw(Canvas(result))
            System.getenv("FLEKSY_SCREENSHOTS")?.let { folder ->
                File(folder, "through_$name.png").outputStream().use { result.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
            assertEquals(mode == Settings.FLEKSY_INVISIBLE_FULL, result.sameAs(app()), name)
            assertEquals(mode == Settings.FLEKSY_INVISIBLE_FULL, Settings.getValues().mStripHidden)
        }
    }

    @Test fun appKeepsItsSizeBehindTransparentKeyboard() {
        for (mode in FleksyTransparency.MODES.map { it.first }) {
            ime.prefs().edit { putInt(Settings.PREF_FLEKSY_INVISIBLE_MODE, mode) }
            KeyboardSwitcher.getInstance().recreateViews(ime)
            val view = KeyboardSwitcher.getInstance().onCreateInputView(ime, false)!!
            ime.setInputView(view)
            layout(view)
            val insets = android.inputmethodservice.InputMethodService.Insets()
            ime.onComputeInsets(insets)
            val frameTop = view.findViewById<View>(R.id.main_keyboard_frame).top
            assertTrue(frameTop < view.height, "$frameTop")
            if (FleksyTransparency.isTransparent(mode)) assertTrue(insets.contentTopInsets >= view.height, "mode $mode")
            else assertEquals(frameTop, insets.contentTopInsets, "mode $mode")
        }
    }

    @Test fun chameleonRecreatesTheKeyboardInTheNewColor() {
        ime.prefs().edit { putString(Settings.PREF_THEME_COLORS, KeyboardTheme.THEME_FLEKSY_CHAMELEON); putString(Settings.PREF_THEME_COLORS_NIGHT, KeyboardTheme.THEME_FLEKSY_CHAMELEON) }
        val switcher = KeyboardSwitcher.getInstance()
        switcher.recreateViews(ime)
        ime.setInputView(switcher.onCreateInputView(ime, false)!!)
        val colors = mutableSetOf<Int>()
        for (app in listOf("com.discord", "com.whatsapp", "com.spotify.music")) {
            FleksyChameleon.followApp(ime, app) {}
            (FleksyChameleon::class.java.getDeclaredField("worker").apply { isAccessible = true }.get(FleksyChameleon) as java.util.concurrent.ExecutorService).submit {}.get()
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            val old = switcher.mainKeyboardView
            FleksyChameleon.applyFound()
            switcher.recreateViews(ime)
            assertFalse(old === switcher.mainKeyboardView)
            colors.add(Settings.getValues().mColors.get(helium314.keyboard.latin.common.ColorType.MAIN_BACKGROUND))
        }
        assertEquals(3, colors.size)
    }

    @Test fun twoFingerSwipeGoesThroughAllModesAndBack() {
        val down = generateSequence(Settings.FLEKSY_INVISIBLE_OFF) { FleksyTransparency.next(it, true)?.first }.toList()
        assertEquals(FleksyTransparency.MODES.map { it.first }, down)
        assertEquals(down.reversed(), generateSequence(Settings.FLEKSY_INVISIBLE_FULL) { FleksyTransparency.next(it, false)?.first }.toList())
    }

    @Test fun allFontsLoad() {
        FleksyFonts.FONTS.filter { it.first.isNotEmpty() }.forEach { assertNotNull(FleksyFonts.load(ime, it.first), it.second) }
    }

    @Test fun autocorrectAsMagicButton() {
        val view = loadView { putString(Settings.PREF_FLEKSY_MAGIC_BUTTON, "autocorrect") }
        assertNotNull(view.keyboard!!.getKey(KeyCode.TOGGLE_AUTOCORRECT))
        val on = draw(view, "magic_on")
        ime.settings.toggleAutoCorrect()
        view.invalidateAllKeys()
        assertFalse(draw(view, "magic_off").sameAs(on))
    }

    @Test fun popupShapesAndEffects() {
        for (shape in listOf(PopupShapeDrawable.DEFAULT, PopupShapeDrawable.CIRCLE, PopupShapeDrawable.RECTANGLE, PopupShapeDrawable.HEART))
            for (effect in listOf(PopupShapeDrawable.EFFECT_NONE, PopupShapeDrawable.EFFECT_RAINBOW, PopupShapeDrawable.EFFECT_FIREWORKS)) {
                val view = loadView {
                    putString(Settings.PREF_FLEKSY_POPUP_SHAPE, shape)
                    putString(Settings.PREF_FLEKSY_POPUP_EFFECT, effect)
                }
                view.setKeyPreviewPopupEnabled(true)
                val before = draw(activity.window.decorView, "popup_none")
                listOf("q", "g", "l").forEach { view.onKeyPressed(view.key(it), true) }
                layout(activity.window.decorView)
                Robolectric.getForegroundThreadScheduler().advanceBy(100, java.util.concurrent.TimeUnit.MILLISECONDS)
                assertFalse(draw(activity.window.decorView, "popup_${shape}_$effect").sameAs(before), "$shape $effect")
            }
    }

    @Test fun topBarPages() {
        loadView()
        val strip = SuggestionStripView(ContextThemeWrapper(ime, KeyboardTheme.getKeyboardTheme(ime).mStyleId), null)
        strip.setListener(ime, activity.window.decorView)
        val root = LinearLayout(activity).apply { addView(strip, LinearLayout.LayoutParams(800, 80)) }
        activity.setContentView(root)
        val editor = strip.findViewById<ViewGroup>(R.id.fleksy_editor_bar)
        val scrolling = strip.findViewById<View>(R.id.fleksy_phrase_bar_container)
        val suggestions = strip.findViewById<View>(R.id.suggestions_strip)
        val cycle = SuggestionStripView::class.java.getDeclaredMethod("cycleFleksyTopBar", Int::class.java).apply { isAccessible = true }
        fun next(name: String) {
            cycle.invoke(strip, 1)
            Robolectric.flushForegroundThreadScheduler()
            listOf(editor, scrolling).forEach { it.translationX = 0f; it.alpha = 1f }
            layout(activity.window.decorView)
            draw(strip, "bar_$name")
        }
        FleksyTopBarPage.setEnabled(ime, FleksyTopBarPage.entries)
        next("editor")
        assertEquals(5, editor.childCount)
        assertFalse(suggestions.isVisible)
        next("hotkeys")
        assertTrue(scrolling.isVisible)
        assertFalse(editor.isVisible)
        next("numbers")
        assertEquals("1234567890", editor.children.joinToString("") { (it as TextView).text })
        // must still be there when suggestions are updated
        strip.setSuggestions(SuggestedWords.getEmptyInstance(), false)
        assertTrue(editor.isVisible)
        assertFalse(suggestions.isVisible)
        next("apps")
        assertTrue(scrolling.isVisible)
        next("tools")
        assertFalse(scrolling.isVisible)
        next("suggestions")
        assertTrue(suggestions.isVisible)
        // typing leaves the hotkeys
        next("editor")
        next("hotkeys")
        assertFalse(suggestions.isVisible)
        val words = listOf("hel", "hello", "help", "held").mapIndexedTo(ArrayList()) { i, word ->
            SuggestedWordInfo(word, "", 10 - i, if (i == 0) SuggestedWordInfo.KIND_TYPED else SuggestedWordInfo.KIND_CORRECTION,
                Dictionary.DICTIONARY_USER_TYPED, SuggestedWordInfo.NOT_AN_INDEX, SuggestedWordInfo.NOT_A_CONFIDENCE)
        }
        strip.setSuggestions(SuggestedWords(words, null, words[0], false, false, false,
            SuggestedWords.INPUT_STYLE_TYPING, SuggestedWords.NOT_A_SEQUENCE_NUMBER), false)
        assertTrue(suggestions.isVisible)
        assertFalse(scrolling.isVisible)
        assertTrue(strip.findViewById<View>(R.id.pinned_keys).isVisible)
        // corrections of the AI cover the bar until the user has decided
        val accepted = mutableListOf<Int>()
        var copied = -1
        strip.showProofreadReview(listOf("helo → hello", "are → is", "+ to"), { accepted.add(it) }, { copied = it }, {}, {}, { strip.hideProofreadReview() })
        layout(activity.window.decorView)
        draw(strip, "bar_review")
        fun find(text: String) = arrayListOf<View>().also { strip.findViewsWithText(it, text, View.FIND_VIEWS_WITH_TEXT) }.singleOrNull()
        find("are → is")!!.performLongClick()
        assertEquals(1, copied)
        find("are → is")!!.performClick()
        assertEquals(listOf(1), accepted)
        assertEquals(null, find("are → is"))
        find("✕")!!.performClick()
        assertEquals(null, strip.findViewById<View>(R.id.proofread_review))
        FleksyTopBarPage.setEnabled(ime, listOf(FleksyTopBarPage.NUMBERS))
        cycle.invoke(strip, 1)
        assertEquals(10, editor.childCount)
        cycle.invoke(strip, 1)
        assertTrue(suggestions.isVisible)
    }

    /** Creating them again each time made opening the keyboard slow. */
    @Test fun toolbarKeysAreKeptUntilTheyChange() {
        ime.setInputView(ime.onCreateInputView())
        val strip = KeyboardSwitcher.getInstance().suggestionStripView!!
        val toolbar = strip.findViewById<ViewGroup>(R.id.toolbar)
        fun open() = strip.onStartInputView().let { toolbar.children.toList() }
        val keys = open()
        assertTrue(keys.isNotEmpty())
        assertEquals(keys, open())
        ime.prefs().edit { putBoolean(Settings.PREF_TOOLBAR_LONG_PRESS_HINT, !Defaults.PREF_TOOLBAR_LONG_PRESS_HINT) }
        val changed = open()
        assertEquals(keys.map { it.tag }, changed.map { it.tag })
        assertTrue(keys.none { it in changed })
        ime.prefs().edit { putString(Settings.PREF_TOOLBAR_KEYS, "${keys.first().tag}${Separators.KV}true") }
        assertEquals(listOf(keys.first().tag), open().map { it.tag })
    }
}
