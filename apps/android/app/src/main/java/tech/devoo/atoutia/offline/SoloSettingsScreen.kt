package tech.devoo.atoutia.offline

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tech.devoo.atoutia.ui.theme.AtoutiaClubTheme
import tech.devoo.atoutia.ui.theme.AtoutiaClubSystemBars
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** No runtime is constructed until preferences have been read successfully. */
@Composable
internal fun SoloPreferencesGate(
    load: () -> SoloPreferences,
    onHome: () -> Unit,
    content: @Composable (SoloPreferences) -> Unit,
) {
    var value by remember { mutableStateOf<SoloPreferences?>(null) }
    var failed by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }
    LaunchedEffect(attempt) {
        failed = false
        try {
            value = withContext(Dispatchers.IO) { load() }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) { failed = true }
    }
    val loaded = value
    if (loaded != null) content(loaded) else AtoutiaClubTheme {
        AtoutiaClubSystemBars()
        BackHandler(onBack = onHome)
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onHome) { Text("Retour à l’accueil") }
                if (failed) {
                    Text("Les réglages solo n’ont pas pu être chargés.")
                    Button(onClick = { attempt++ }) { Text("Réessayer") }
                } else Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator()
                    Text("Chargement des réglages…")
                }
            }
        }
    }
}

@Composable
internal fun SoloSettingsScreen(initial: SoloPreferences, save: (SoloPreferences) -> Unit, onHome: () -> Unit) {
    var value by remember { mutableStateOf(initial) }
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    BackHandler { if (!saving) onHome() }
    fun change(next: SoloPreferences) {
        if (saving || next == value) return
        saving = true
        failed = false
        scope.launch {
            try {
                withContext(Dispatchers.IO) { save(next) }
                value = next
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) { failed = true }
            finally { saving = false }
        }
    }
    SoloSettingsContent(value, saving, failed, ::change, onHome)
}
