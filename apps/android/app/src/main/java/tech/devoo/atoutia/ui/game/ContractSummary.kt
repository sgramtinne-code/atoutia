package tech.devoo.atoutia.ui.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import tech.devoo.atoutia.network.room.PlayerPosition

/** Presentation of the public taker only: no live points or contract outcome inferred here. */
@Composable
internal fun ContractSummary(localPlayer: PlayerPosition, taker: PlayerPosition) {
    val taking = localPlayer.matchTeam() == taker.matchTeam()
    val takerLabel = when {
        taker == localPlayer -> "vous"
        taking -> "votre partenaire"
        else -> "adversaire"
    }
    OutlinedCard(Modifier.fillMaxWidth().testTag("contract-summary")) {
        Column(Modifier.padding(horizontal = 8.dp, vertical = 2.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                if (taking) "Votre équipe prend" else "Votre équipe défend",
                modifier = Modifier.fillMaxWidth().testTag("contract-role").semantics { heading() },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Text("Preneur : $takerLabel (J${taker.ordinal + 1})",
                modifier = Modifier.fillMaxWidth().testTag("contract-taker"),
                style = MaterialTheme.typography.bodySmall)
            Text(
                if (taking) "Votre équipe doit marquer plus de points que les adversaires sur cette donne."
                else "Les adversaires doivent marquer plus de points que votre équipe sur cette donne.",
                modifier = Modifier.fillMaxWidth().testTag("contract-goal"),
                style = MaterialTheme.typography.bodySmall,
            )
            Text("La Belote compte dans cette comparaison. À égalité : litige.",
                modifier = Modifier.fillMaxWidth().testTag("contract-tie"),
                style = MaterialTheme.typography.bodySmall)
        }
    }
}
