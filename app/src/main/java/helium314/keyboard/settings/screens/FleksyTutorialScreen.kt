// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import helium314.keyboard.settings.SearchSettingsScreen

private data class TutorialGestureItem(
    val icon: String,
    val title: String,
    val description: String,
)

private val TUTORIAL_ITEMS = listOf(
    TutorialGestureItem("→", "Deslizar a la derecha", "Acepta la autocorrección e inserta un espacio."),
    TutorialGestureItem("→ →", "Doble swipe a la derecha", "Añade punto y espacio automáticamente (. ) y activa mayúscula."),
    TutorialGestureItem("←", "Deslizar a la izquierda", "Borra la palabra completa. Mantén arrastrando para borrar varias palabras seguidas."),
    TutorialGestureItem("↓", "Deslizar hacia abajo", "Muestra la siguiente sugerencia de autocorrección, o cambia el signo de puntuación (. , ? ! : ;)."),
    TutorialGestureItem("↑", "Deslizar hacia arriba", "Vuelve a la sugerencia o signo anterior. En la palabra original, guárdala o quítala de tu diccionario."),
    TutorialGestureItem("⇄ 2 dedos", "2 dedos izquierda / derecha (o sobre espacio)", "Cambia al idioma anterior o siguiente al instante."),
    TutorialGestureItem("⇅ 2 dedos", "2 dedos abajo / arriba", "Reduce el tamaño (Grande → Mediano → Pequeño) y activa Minimalista 30% / Teclado Invisible 0% al vuelo."),
)

@Composable
fun FleksyTutorialScreen(onClickBack: () -> Unit) {
    var sandboxText by remember { mutableStateOf("") }

    SearchSettingsScreen(
        onClickBack = onClickBack,
        title = "Tutorial de Gestos Fleksy",
        settings = emptyList(),
    ) {
        Scaffold(contentWindowInsets = WindowInsets(0)) { innerPadding ->
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Zona de práctica en vivo",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            if (sandboxText.isNotEmpty()) {
                                TextButton(onClick = { sandboxText = "" }) {
                                    Text("Limpiar")
                                }
                            }
                        }
                        OutlinedTextField(
                            value = sandboxText,
                            onValueChange = { sandboxText = it },
                            placeholder = { Text("Toca aquí y practica los gestos con FlexyType...") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 4
                        )
                    }
                }

                TUTORIAL_ITEMS.forEach { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.icon,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = item.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
