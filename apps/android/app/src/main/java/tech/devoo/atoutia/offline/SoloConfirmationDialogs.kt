package tech.devoo.atoutia.offline

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import tech.devoo.atoutia.network.game.PlayerCard
import tech.devoo.atoutia.ui.game.BeloteCard
import tech.devoo.atoutia.ui.game.BeloteCardSize
import tech.devoo.atoutia.ui.theme.AtoutiaActionButton
import tech.devoo.atoutia.ui.theme.AtoutiaClubSystemBars
import tech.devoo.atoutia.ui.theme.AtoutiaClubTheme
import tech.devoo.atoutia.ui.theme.AtoutiaSpade

/** These windows display an intention; the host still validates revision and legal actions. */
@Composable
internal fun SoloCardConfirmation(card: PlayerCard, busy: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    SoloConfirmationFrame("solo-card-confirmation", onDismiss) {
        val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            // The whole card grows with its glyphs; the preview has no play action.
            Box(Modifier.width(BeloteCardSize.LARGE.width * scale).verticalScroll(rememberScrollState())
                .testTag("solo-confirmation-body"), contentAlignment = Alignment.Center) {
                BeloteCard(card, Modifier.requiredSize(BeloteCardSize.LARGE.width * scale, BeloteCardSize.LARGE.height * scale)
                    .testTag("solo-confirmation-card"), size = BeloteCardSize.LARGE)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ConfirmationHeading("Jouer cette carte ?")
                Spacer(Modifier.height(4.dp))
                AtoutiaActionButton("Jouer la carte", onConfirm,
                    Modifier.fillMaxWidth().testTag("solo-confirmation-confirm"), enabled = !busy, primary = true)
                AtoutiaActionButton("Annuler", onDismiss, Modifier.fillMaxWidth().testTag("solo-confirmation-cancel"))
            }
        }
    }
}

@Composable
internal fun SoloNewGameConfirmation(botLabel: String, busy: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    SoloConfirmationFrame("solo-new-game-confirmation", onDismiss) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ConfirmationHeading("Nouvelle partie solo ?")
            Column(Modifier.weight(1f, fill = false).fillMaxWidth().verticalScroll(rememberScrollState())
                .testTag("solo-confirmation-body"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("La partie solo enregistrée sera remplacée.", Modifier.fillMaxWidth().testTag("solo-new-game-replacement"))
                Text("Les statistiques sont conservées.", Modifier.fillMaxWidth().testTag("solo-new-game-statistics"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("PNJ choisis : $botLabel.", Modifier.fillMaxWidth().testTag("solo-new-game-bots"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            AtoutiaActionButton("Nouvelle partie", onConfirm,
                Modifier.fillMaxWidth().testTag("solo-confirmation-confirm"), enabled = !busy, primary = true)
            AtoutiaActionButton("Annuler", onDismiss, Modifier.fillMaxWidth().testTag("solo-confirmation-cancel"))
        }
    }
}

@Composable
private fun ConfirmationHeading(title: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        AtoutiaSpade(Modifier.size(20.dp))
        Text(title, Modifier.weight(1f).testTag("solo-confirmation-title").semantics { heading() },
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SoloConfirmationFrame(tag: String, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        CompositionLocalProvider(LocalDensity provides density) {
            AtoutiaClubTheme {
                AtoutiaClubSystemBars()
                BoxWithConstraints {
                    Surface(Modifier.widthIn(max = 640.dp).fillMaxWidth(0.94f).heightIn(max = maxHeight * 0.94f).testTag(tag),
                        color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), content = content)
                }
            }
        }
    }
}
