// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.core.graphics.ColorUtils
import helium314.keyboard.keyboard.FleksyCustomThemes
import helium314.keyboard.keyboard.FleksyPalette
import helium314.keyboard.keyboard.FleksyPalettes
import helium314.keyboard.keyboard.KeyboardTheme
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.prefs
import helium314.keyboard.settings.FeedbackManager
import helium314.keyboard.settings.SettingsDestination
import helium314.keyboard.settings.dialogs.ColorPickerDialog
import helium314.keyboard.settings.dialogs.ConfirmationDialog
import helium314.keyboard.settings.filePicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Theme choice plus theme builder. [onThemeChanged] has to reload the keyboard. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FleksyThemesSection(onThemeChanged: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = ctx.prefs()
    var currentTheme by remember {
        mutableStateOf(prefs.getString(Settings.PREF_THEME_COLORS, Defaults.PREF_THEME_COLORS) ?: Defaults.PREF_THEME_COLORS)
    }
    var customThemes by remember { mutableStateOf(FleksyCustomThemes.getNames(prefs)) }
    var showBuilder by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    fun select(id: String) {
        currentTheme = id
        prefs.edit {
            putString(Settings.PREF_THEME_COLORS, id)
            putString(Settings.PREF_THEME_COLORS_NIGHT, id)
        }
        onThemeChanged()
    }

    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("My themes", style = MaterialTheme.typography.bodyMedium)
        if (customThemes.isNotEmpty())
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                customThemes.forEach { name ->
                    val colors = remember(name) { KeyboardTheme.readUserColors(prefs, name) }
                    val background = colors.firstOrNull { it.name == KeyboardTheme.COLOR_BACKGROUND }?.color
                    val text = colors.firstOrNull { it.name == KeyboardTheme.COLOR_TEXT }?.color
                    ThemeChip(
                        label = name,
                        background = listOf(background?.let { Color(it) } ?: MaterialTheme.colorScheme.surface),
                        text = text?.let { Color(it) } ?: MaterialTheme.colorScheme.onSurface,
                        selected = currentTheme == name,
                        onClick = { select(name) }
                    )
                }
            }
        if (showBuilder) {
            ThemeBuilder(
                onCancel = { showBuilder = false },
                onSaved = { name ->
                    showBuilder = false
                    currentTheme = name
                    customThemes = FleksyCustomThemes.getNames(prefs)
                    onThemeChanged()
                }
            )
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { showBuilder = true }) { Text("Create theme") }
                if (currentTheme in customThemes) {
                    TextButton(onClick = { SettingsDestination.navigateTo(SettingsDestination.Colors + currentTheme) }) { Text("Edit") }
                    TextButton(onClick = { showDeleteDialog = true }) { Text("Delete") }
                }
            }
        }

        Text("Fleksy themes", style = MaterialTheme.typography.bodyMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemeChip(
                label = "Chameleon",
                background = CHAMELEON_PREVIEW,
                text = Color.White,
                selected = currentTheme == KeyboardTheme.THEME_FLEKSY_CHAMELEON,
                onClick = { select(KeyboardTheme.THEME_FLEKSY_CHAMELEON) }
            )
            FleksyPalettes.PRESETS.forEach { preset ->
                ThemeChip(
                    label = preset.label,
                    background = preset.previewColors.map { Color(it) },
                    text = Color(preset.previewText),
                    selected = currentTheme == preset.id,
                    onClick = { select(preset.id) }
                )
            }
        }
    }

    if (showDeleteDialog)
        ConfirmationDialog(
            onDismissRequest = { showDeleteDialog = false },
            onConfirmed = {
                FleksyCustomThemes.delete(ctx, currentTheme)
                customThemes = FleksyCustomThemes.getNames(prefs)
                currentTheme = prefs.getString(Settings.PREF_THEME_COLORS, Defaults.PREF_THEME_COLORS) ?: Defaults.PREF_THEME_COLORS
                onThemeChanged()
            },
            content = { Text("Delete \"$currentTheme\"?") },
            confirmButtonText = "Delete"
        )
}

private val CHAMELEON_PREVIEW = listOf(Color(0xFF075E55), Color(0xFF1F4FA3), Color(0xFF7A2A5E))

/** The chip is a miniature of the theme: its background with its text color. */
@Composable
private fun ThemeChip(label: String, background: List<Color>, text: Color, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = shape
            )
            .padding(if (selected) 5.dp else 1.dp)
            .clip(RoundedCornerShape(8.dp))
            // a gradient needs at least 2 colors
            .background(Brush.verticalGradient(if (background.size > 1) background else background + background))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            color = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else null
        )
    }
}

private enum class PickedColor { BACKGROUND, LETTERS, ACCENT }

/** Background (color or photo with opacity), letters and accent. Letters are chosen automatically until set by the user. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThemeBuilder(onCancel: () -> Unit, onSaved: (String) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var background by remember { mutableIntStateOf(0xFF2B3A55.toInt()) }
    var letters: Int? by remember { mutableStateOf(null) }
    var accent: Int? by remember { mutableStateOf(null) }
    var photo: FleksyCustomThemes.Photo? by remember { mutableStateOf(null) }
    var opacity by remember { mutableFloatStateOf(DEFAULT_PHOTO_OPACITY) }
    var loading by remember { mutableStateOf(false) }
    var picking: PickedColor? by remember { mutableStateOf(null) }

    fun discardPhoto() {
        photo?.file?.delete()
        photo = null
    }
    fun cancel() {
        discardPhoto()
        onCancel()
    }
    BackHandler { cancel() }

    val photoPicker = filePicker { uri ->
        loading = true
        scope.launch {
            val imported = withContext(Dispatchers.IO) { FleksyCustomThemes.importPhoto(ctx, uri) }
            loading = false
            if (imported == null) {
                FeedbackManager.message(ctx, "Could not read this image")
                return@launch
            }
            discardPhoto()
            photo = imported
            // same brightness as the photo, so the letters stay readable at any opacity
            val photoIsDark = ColorUtils.calculateLuminance(imported.averageColor) < 0.35
            background = FleksyPalettes.tame(imported.dominantColor, photoIsDark)
        }
    }

    val visibleBackground = FleksyCustomThemes.effectiveBackground(background, photo, opacity.toInt())
    val textColor = letters ?: FleksyPalettes.textFor(visibleBackground)
    val palette = FleksyPalettes.withText(background, textColor, accent)
    val isHardToRead = ColorUtils.calculateContrast(textColor, visibleBackground) < 3.0

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ThemeBuilderPreview(palette, photo, opacity / 100f)
        if (isHardToRead)
            Text(
                "These letters are hard to read on this background",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ColorButton("Background", background) { picking = PickedColor.BACKGROUND }
            ColorButton("Letters", textColor) { picking = PickedColor.LETTERS }
            ColorButton("Accent", palette.accent) { picking = PickedColor.ACCENT }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                enabled = !loading,
                onClick = {
                    photoPicker.launch(
                        Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*")
                    )
                }
            ) { Text(if (photo == null) "Add photo" else "Change photo") }
            if (photo != null)
                TextButton(onClick = { discardPhoto() }) { Text("Remove photo") }
            if (loading)
                CircularProgressIndicator(Modifier.size(24.dp))
        }
        if (photo != null) {
            Text("Photo opacity (${opacity.toInt()}%)", style = MaterialTheme.typography.bodyMedium)
            Slider(value = opacity, onValueChange = { opacity = it }, valueRange = 10f..100f)
        }
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Theme name") },
            placeholder = { Text(DEFAULT_THEME_NAME) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                enabled = !loading,
                onClick = {
                    // the name is part of the navigation route of the color editor, e.g. "/" would break it
                    val themeName = name.replace(Regex("[^\\p{L}\\p{N} _-]"), "").trim().ifEmpty { DEFAULT_THEME_NAME }
                    onSaved(FleksyCustomThemes.save(ctx.prefs(), themeName, palette, photo, opacity.toInt()))
                }
            ) { Text("Save") }
            TextButton(onClick = { cancel() }) { Text("Cancel") }
        }
    }

    picking?.let { target ->
        ColorPickerDialog(
            onDismissRequest = { picking = null },
            initialColor = when (target) {
                PickedColor.BACKGROUND -> background
                PickedColor.LETTERS -> textColor
                PickedColor.ACCENT -> palette.accent
            },
            title = when (target) {
                PickedColor.BACKGROUND -> "Background"
                PickedColor.LETTERS -> "Letters"
                PickedColor.ACCENT -> "Accent"
            },
            showDefault = target != PickedColor.BACKGROUND,
            onDefault = {
                if (target == PickedColor.LETTERS) letters = null
                else accent = null
                picking = null // the dialog doesn't close itself in this case
            }
        ) { picked ->
            val color = ColorUtils.setAlphaComponent(picked, 0xFF)
            when (target) {
                PickedColor.BACKGROUND -> background = color
                PickedColor.LETTERS -> letters = color
                PickedColor.ACCENT -> accent = color
            }
        }
    }
}

private const val DEFAULT_THEME_NAME = "My theme"
private const val DEFAULT_PHOTO_OPACITY = 60f

@Composable
private fun ColorButton(label: String, color: Int, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick) {
        Box(
            Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(Color(color))
                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
        )
        Text(label, Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun ThemeBuilderPreview(palette: FleksyPalette, photo: FleksyCustomThemes.Photo?, photoOpacity: Float) {
    val text = Color(palette.text)
    Box(
        Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(palette.background))
    ) {
        if (photo != null)
            Image(
                bitmap = remember(photo) { photo.preview.asImageBitmap() },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = photoOpacity,
                modifier = Modifier.matchParentSize()
            )
        Column(Modifier.matchParentSize(), verticalArrangement = Arrangement.SpaceEvenly) {
            listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM").forEachIndexed { index, row ->
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        // the highlighted middle row
                        .background(if (index == 1) text.copy(alpha = 0.09f) else Color.Transparent)
                        .padding(vertical = 8.dp)
                ) {
                    row.forEach { Text(it.toString(), color = text, fontSize = 18.sp) }
                    if (index == 2)
                        Box(Modifier.size(24.dp).clip(CircleShape).background(Color(palette.accent)))
                }
            }
        }
    }
}
