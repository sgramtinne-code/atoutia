package tech.devoo.atoutia.offline

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tech.devoo.atoutia.ui.theme.AtoutiaClubPalette as Club
import tech.devoo.atoutia.ui.theme.AtoutiaActionButton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tech.devoo.atoutia.network.game.MatchTeam
import kotlin.math.roundToInt

internal data class OfflineStatisticsRead(val value: OfflineStatistics?, val failed: Boolean, val retry: () -> Unit)

@Composable
internal fun rememberOfflineStatistics(loadStatistics: () -> OfflineStatistics): OfflineStatisticsRead {
    var statistics by remember { mutableStateOf<OfflineStatistics?>(null) }
    var failed by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }
    LaunchedEffect(attempt) {
        statistics = null
        failed = false
        try {
            statistics = withContext(Dispatchers.IO) { loadStatistics() }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            failed = true
        }
    }
    return OfflineStatisticsRead(statistics, failed) { attempt++ }
}

@Composable
internal fun OfflineStatisticsScreen(loadStatistics: () -> OfflineStatistics, onHome: () -> Unit, onProfile: (() -> Unit)? = null) {
    val read = rememberOfflineStatistics(loadStatistics)
    ClubReadingLayout("Statistiques solo", "Bilan solo", "Retour à l’accueil", "offline-statistics-screen", onHome) { wide ->
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val current = read.value
            if (current == null) {
                ClubReadingLoad(read.failed, "Les statistiques n’ont pas pu être chargées.", read.retry, "offline-statistics-error")
                if (onProfile != null) ProfileLink(onProfile)
            } else {
                if (wide) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatisticsTotals(current, Modifier.weight(0.54f))
                    StatisticsLastResult(current, onProfile, Modifier.weight(0.46f))
                } else {
                    StatisticsTotals(current)
                    StatisticsLastResult(current, onProfile)
                }
                ClubReadingNote("Enregistrées sur cet appareil. Les parties en cours ne sont pas comptées.")
            }
        }
    }
}

@Composable
private fun StatisticsTotals(current: OfflineStatistics, modifier: Modifier = Modifier) {
    ClubReadingCard(modifier.testTag("offline-statistics-ready"), emphasized = true) {
        Text("Parties terminées : ${current.completed}", color = Club.cream,
            fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
        Text("Victoires : ${current.wins}", color = Club.gold, fontSize = 16.sp, lineHeight = 22.sp)
        Text("Défaites : ${current.losses}", color = Club.muted, fontSize = 16.sp, lineHeight = 22.sp)
        val rate = if (current.completed == 0L) "—" else
            "${(100.0 * current.wins.toDouble() / current.completed.toDouble()).roundToInt()} %"
        Text("Taux de victoire : $rate", color = Club.cream, fontSize = 16.sp, lineHeight = 22.sp)
    }
}

@Composable
private fun StatisticsLastResult(current: OfflineStatistics, onProfile: (() -> Unit)?, modifier: Modifier = Modifier) {
    ClubReadingCard(modifier) {
        val last = current.lastResult
        if (last == null) {
            Text("Votre première partie", color = Club.cream, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold)
            ClubReadingNote("Termine une partie solo pour commencer tes statistiques.")
        } else {
            Text(if (last.winner == MatchTeam.TEAM_0) "Dernière partie : victoire" else "Dernière partie : défaite",
                color = if (last.winner == MatchTeam.TEAM_0) Club.gold else Club.cream, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold)
            ClubReadingNote("Votre équipe : ${last.team0} · Adversaires : ${last.team1}")
        }
        if (onProfile != null) ProfileLink(onProfile)
    }
}

@Composable
private fun ProfileLink(onProfile: () -> Unit) {
    AtoutiaActionButton("Mon profil solo", onProfile, Modifier.fillMaxWidth().testTag("statistics-profile"), primary = true)
}
