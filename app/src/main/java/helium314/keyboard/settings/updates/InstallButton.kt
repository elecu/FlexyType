// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.updates

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import helium314.keyboard.latin.R
import kotlinx.coroutines.launch

/** Downloads and installs the latest release of [app], showing the progress and what went wrong. */
@Composable
fun InstallButton(app: ApkInstaller.App, text: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var progress by remember { mutableStateOf<Float?>(null) }
    var error by remember { mutableStateOf<Int?>(null) }
    Column(modifier) {
        Button(
            enabled = progress == null,
            onClick = {
                progress = 0f
                error = null
                scope.launch {
                    try {
                        error = ApkInstaller.installLatest(context, app) { progress = it }
                    } finally {
                        progress = null
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(progress?.let { stringResource(R.string.updates_downloading, (it * 100).toInt()) } ?: text)
        }
        progress?.let { value ->
            LinearProgressIndicator(progress = { value }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
        }
        error?.let {
            Text(stringResource(it), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
        }
    }
}
