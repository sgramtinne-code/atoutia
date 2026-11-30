package tech.devoo.atoutia.offline

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import tech.devoo.atoutia.BuildConfig
import java.io.File
import java.security.SecureRandom

internal data class OnlineModeActions(val openSoloSettings: () -> Unit, val openSoloProfile: () -> Unit, val openModes: () -> Unit)

@Composable
internal fun OfflineEntryHost(context: Context, onlineContent: @Composable (OnlineModeActions) -> Unit) {
    val app = context.applicationContext
    val preferences = remember { app.getSharedPreferences("atoutia_game_mode", Context.MODE_PRIVATE) }
    val saveStore = remember(app) { AndroidOfflineSaveStore(app) }
    val settingsStore = remember(app) { AndroidOfflineSaveStore(File(app.filesDir, "offline/preferences.json")) }
    GameModeHost(
        onlineEnabled = BuildConfig.ATOUTIA_ONLINE_ENABLED,
        initialMode = preferences.getString("mode", "MENU") ?: "MENU",
        onModeChanged = { preferences.edit().putString("mode", it).apply() },
        controllerFactory = {
            OfflineSoloController(AndroidOfflineRuntime(app), saveStore) {
                SecureRandom().nextInt(Int.MAX_VALUE)
            }
        },
        statisticsLoader = { OfflineProgress.decode(saveStore.read()).statistics },
        preferencesLoader = { SoloPreferences.decode(settingsStore.read()) },
        preferencesWriter = { settingsStore.write(it.encode()) },
        onlineContent = onlineContent,
    )
}

@Composable
internal fun GameModeHost(
    initialMode: String = "MENU",
    onModeChanged: (String) -> Unit = {},
    controllerFactory: () -> OfflineSoloController,
    statisticsLoader: () -> OfflineStatistics = { OfflineStatistics() },
    preferencesLoader: () -> SoloPreferences = { SoloPreferences() },
    preferencesWriter: (SoloPreferences) -> Unit = {},
    onlineEnabled: Boolean = true,
    onlineContent: @Composable (OnlineModeActions) -> Unit,
) {
    var mode by rememberSaveable { mutableStateOf(initialMode.takeIf { it in setOf("SOLO", "ONLINE", "STATS", "PROFILE", "SETTINGS", "LEARN") } ?: "MENU") }
    fun select(value: String) {
        val destination = if (!onlineEnabled && value == "ONLINE") "MENU" else value
        mode = destination
        onModeChanged(destination)
    }
    // Gate synchronously: a stored/restored online mode must never compose network services.
    val visibleMode = if (!onlineEnabled && mode == "ONLINE") "MENU" else mode
    LaunchedEffect(mode, onlineEnabled) {
        if (!onlineEnabled && mode == "ONLINE") select("MENU")
    }
    when (visibleMode) {
        "SOLO" -> SoloPreferencesGate(load = preferencesLoader, onHome = { select("MENU") }) { preferences ->
            OfflineSoloScreen(controllerFactory = controllerFactory, preferences = preferences, onHome = { select("MENU") })
        }
        "SETTINGS" -> SoloPreferencesGate(load = preferencesLoader, onHome = { select("MENU") }) { preferences ->
            SoloSettingsScreen(initial = preferences, save = preferencesWriter, onHome = { select("MENU") })
        }
        "LEARN" -> BeloteTutorialScreen(onHome = { select("MENU") }, soloLabel = if (onlineEnabled) "Solo hors ligne" else "Jouer en solo")
        "STATS" -> {
            BackHandler { select("MENU") }
            OfflineStatisticsScreen(loadStatistics = statisticsLoader, onHome = { select("MENU") }, onProfile = { select("PROFILE") })
        }
        "PROFILE" -> OfflineProfileScreen(loadStatistics = statisticsLoader, onBack = { select("STATS") })
        "ONLINE" -> {
            // Child game handlers still take precedence; Back at the online home opens modes.
            BackHandler { select("MENU") }
            var overlay by rememberSaveable { mutableStateOf<String?>(null) }
            onlineContent(OnlineModeActions(openSoloSettings = { overlay = "SETTINGS" }, openSoloProfile = { overlay = "PROFILE" }, openModes = { select("MENU") }))
            if (overlay != null) Dialog(onDismissRequest = { overlay = null },
                properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
                if (overlay == "PROFILE") OfflineProfileScreen(loadStatistics = statisticsLoader, onBack = { overlay = null }, backLabel = "Fermer le profil")
                else SoloPreferencesGate(load = preferencesLoader, onHome = { overlay = null }) { preferences ->
                    SoloSettingsScreen(initial = preferences, save = preferencesWriter, onHome = { overlay = null })
                }
            }
        }
        else -> AtoutiaHomeScreen(onlineEnabled = onlineEnabled, onSelect = ::select)
    }
}
