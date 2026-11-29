package tech.devoo.atoutia.ui.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import tech.devoo.atoutia.network.game.BiddingActionSnapshot
import tech.devoo.atoutia.network.game.CardSuit
import tech.devoo.atoutia.ui.theme.AtoutiaActionButton

/** Order and available choices come from the engine. Styling never selects a contract. */
@Composable
internal fun BiddingPanel(
    actions: List<BiddingActionSnapshot>,
    state: GameBiddingUiState,
    enabled: Boolean,
    onAction: (BiddingActionSnapshot) -> Unit,
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        actions.forEach { action ->
            val label = when (action) {
                is BiddingActionSnapshot.Pass -> "Passer"
                is BiddingActionSnapshot.Take -> "Prendre à ${action.suit.displaySuit()}"
            }
            val tag = when (action) {
                is BiddingActionSnapshot.Pass -> "bidding-pass"
                is BiddingActionSnapshot.Take -> "bidding-take-${action.suit.name}"
            }
            AtoutiaActionButton(label = label, onClick = { onAction(action) }, enabled = enabled,
                primary = action is BiddingActionSnapshot.Take,
                modifier = Modifier.fillMaxWidth().testTag(tag))
        }
        when (state) {
            GameBiddingUiState.Idle -> Unit
            GameBiddingUiState.Submitting -> CommandSubmittingRow("Validation de l’enchère…")
            is GameBiddingUiState.Failed -> CommandFailureText(state.message)
        }
    }
}

private fun CardSuit.displaySuit(): String = when (this) {
    CardSuit.CLUBS -> "trèfle"
    CardSuit.DIAMONDS -> "carreau"
    CardSuit.HEARTS -> "cœur"
    CardSuit.SPADES -> "pique"
}
