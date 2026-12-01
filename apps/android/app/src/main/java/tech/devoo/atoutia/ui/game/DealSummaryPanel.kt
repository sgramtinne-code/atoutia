package tech.devoo.atoutia.ui.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import tech.devoo.atoutia.ui.theme.AtoutiaActionButton
import tech.devoo.atoutia.ui.theme.AtoutiaClubTheme
import tech.devoo.atoutia.ui.theme.AtoutiaClubSystemBars
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import tech.devoo.atoutia.network.game.CardSuit
import tech.devoo.atoutia.network.game.DealSummaryStatus
import tech.devoo.atoutia.network.game.MatchTeam
import tech.devoo.atoutia.network.game.PublicDealSummary
import tech.devoo.atoutia.network.game.TeamPointsSnapshot
import tech.devoo.atoutia.network.room.PlayerPosition

@Composable
internal fun DealSummaryButton(localPlayer: PlayerPosition, summary: PublicDealSummary, clubStyle: Boolean = false) {
    var open by remember(localPlayer, summary) { mutableStateOf(false) }
    val density = LocalDensity.current
    AtoutiaActionButton(label = "Bilan de la donne ${summary.dealNumber}", onClick = { open = true },
        modifier = Modifier.fillMaxWidth().testTag("open-deal-summary"))
    if (open) Dialog(onDismissRequest = { open = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        if (clubStyle) CompositionLocalProvider(LocalDensity provides density) {
            AtoutiaClubTheme {
                AtoutiaClubSystemBars()
                DealSummaryContent(localPlayer, summary) { open = false }
            }
        } else DealSummaryContent(localPlayer, summary) { open = false }
    }
}

@Composable
private fun DealSummaryContent(localPlayer: PlayerPosition, summary: PublicDealSummary, onClose: () -> Unit) {
    Surface(Modifier.widthIn(max = 640.dp).fillMaxWidth(0.94f).fillMaxHeight(0.94f).testTag("deal-summary-dialog"),
        shape = MaterialTheme.shapes.large) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Bilan de la donne ${summary.dealNumber}", Modifier.fillMaxWidth().semantics { heading() },
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val taking = summary.taker?.matchTeam() == localPlayer.matchTeam()
                Text(when (summary.status) {
                    DealSummaryStatus.ALL_PASSED -> "Tout le monde a passé"
                    DealSummaryStatus.LITIGE -> "Litige : égalité"
                    DealSummaryStatus.CONTRACT_MADE -> if (taking) "Votre équipe réussit le contrat" else "Les adversaires réussissent le contrat"
                    DealSummaryStatus.CONTRACT_FAILED -> if (taking) "Votre équipe chute" else "Les adversaires chutent"
                }, Modifier.fillMaxWidth().testTag("deal-summary-outcome"), style = MaterialTheme.typography.titleMedium)
                summary.taker?.let { taker ->
                    val who = when { taker == localPlayer -> "vous"; taking -> "votre partenaire"; else -> "adversaire" }
                    val trump = when (summary.trumpSuit) {
                        CardSuit.CLUBS -> "trèfle"; CardSuit.DIAMONDS -> "carreau"
                        CardSuit.HEARTS -> "cœur"; CardSuit.SPADES -> "pique"; null -> "—"
                    }
                    Text("Preneur : $who (J${taker.ordinal + 1}) · Atout $trump", Modifier.fillMaxWidth())
                }
                if (summary.status != DealSummaryStatus.ALL_PASSED) {
                    Text("Points de la donne, Belote comprise", fontWeight = FontWeight.Bold)
                    DealPoints(localPlayer, summary.comparisonPoints, "deal-comparison", false)
                }
                Text("Ajout au score de partie", fontWeight = FontWeight.Bold)
                DealPoints(localPlayer, summary.awardedPoints, "deal-awarded", true)
                fun teamName(team: MatchTeam) = if (team == localPlayer.matchTeam()) "votre équipe" else "les adversaires"
                summary.beloteTeam?.let { Text("Belote : ${teamName(it)} (+20)", Modifier.fillMaxWidth()) }
                summary.capotTeam?.let { Text("Capot : ${teamName(it)}", Modifier.fillMaxWidth()) }
                if (summary.carriedLitigePoints > 0) Text(
                    "Ancien litige attribué : ${summary.carriedLitigePoints} points, inclus dans l’ajout au score.", Modifier.fillMaxWidth())
                if (summary.pendingLitigePoints > 0) Text(
                    "Litige en attente : ${summary.pendingLitigePoints} points.", Modifier.fillMaxWidth().testTag("deal-pending-litige"))
                if (summary.status == DealSummaryStatus.ALL_PASSED) Text(
                    "Aucun point attribué. Un éventuel litige reste en attente.", Modifier.fillMaxWidth())
            }
            AtoutiaActionButton(label = "Fermer", onClick = onClose,
                modifier = Modifier.fillMaxWidth().testTag("close-deal-summary"))
        }
    }
}

@Composable
private fun DealPoints(localPlayer: PlayerPosition, points: TeamPointsSnapshot, tag: String, addition: Boolean) {
    val own0 = localPlayer.matchTeam() == MatchTeam.TEAM_0
    val prefix = if (addition) "+" else ""
    Text("Votre équipe : $prefix${if (own0) points.team0 else points.team1}",
        Modifier.fillMaxWidth().testTag("$tag-own"))
    Text("Adversaires : $prefix${if (own0) points.team1 else points.team0}",
        Modifier.fillMaxWidth().testTag("$tag-opponent"))
}
