package tech.devoo.atoutia.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import tech.devoo.atoutia.network.game.DealPhase
import tech.devoo.atoutia.ui.theme.AtoutiaActionButton
import tech.devoo.atoutia.ui.theme.AtoutiaClubSystemBars
import tech.devoo.atoutia.ui.theme.AtoutiaClubTheme
import tech.devoo.atoutia.ui.theme.AtoutiaSpade

/** Local presentation only; starting another match still goes through the host's confirmation. */
@Composable
internal fun SoloOptions(session: GameViewState, title: String?, details: String?, busy: Boolean,
    onClose: () -> Unit, onNewGame: (() -> Unit)?) {
    val match = session.document.snapshot.match.publicMatch
    val density = LocalDensity.current
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        CompositionLocalProvider(LocalDensity provides density) {
            AtoutiaClubTheme {
                AtoutiaClubSystemBars()
                Surface(Modifier.widthIn(max = 640.dp).fillMaxWidth(0.94f).fillMaxHeight(0.94f).testTag("solo-options-dialog"),
                    shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AtoutiaSpade(Modifier.size(24.dp))
                            Text("Votre table", Modifier.weight(1f).testTag("solo-options-title").semantics { heading() },
                                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            AtoutiaActionButton("Fermer", onClose, Modifier.testTag("solo-options-close"))
                        }
                        Column(Modifier.weight(1f).fillMaxWidth().testTag("solo-options-content").verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (!match.score.completed && match.phase == DealPhase.PLAYING && match.taker != null)
                                ContractSummary(session.player, match.taker)
                            match.lastDealSummary?.let { DealSummaryButton(session.player, it, clubStyle = true) }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text("Repères de la donne", Modifier.semantics { heading() },
                                color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                            Text("Donne ${match.dealNumber} · Donneur J${match.dealer.ordinal + 1} · Preneur ${match.taker?.let { "J${it.ordinal + 1}" } ?: "—"}",
                                Modifier.fillMaxWidth().testTag("solo-deal-details"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("D : donneur · P : preneur. Le contour doré indique qui joue.",
                                Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text("Les joueurs", Modifier.semantics { heading() },
                                color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                            Text("Marcel et Samir sont vos adversaires. Éloïse est votre partenaire.", Modifier.fillMaxWidth())
                            title?.let { Text(it, Modifier.fillMaxWidth().testTag("solo-active-bots"), fontWeight = FontWeight.Bold) }
                            details?.let { Text(it, Modifier.fillMaxWidth().testTag("solo-bot-details"), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            if (!match.score.completed && onNewGame != null) AtoutiaActionButton("Nouvelle partie solo", onNewGame,
                                Modifier.fillMaxWidth().testTag("solo-new-game"), enabled = !busy)
                        }
                    }
                }
            }
        }
    }
}
