package tech.devoo.atoutia.ui.game

import tech.devoo.atoutia.ui.theme.AtoutiaClubPalette
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import tech.devoo.atoutia.network.game.PlayerCard

/** Every card keeps a complete, separate hit target. The rail never scrolls with details. */
@Composable
internal fun SoloHandRail(hand: List<PlayerCard>, legalCards: List<PlayerCard>, canPlay: Boolean,
    busy: Boolean, size: BeloteCardSize, onPlayCard: ((PlayerCard) -> Unit)?) {
    Surface(Modifier.fillMaxWidth().height(size.height + 8.dp).testTag("player-hand"),
        color = AtoutiaClubPalette.raised, shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        border = BorderStroke(1.dp, AtoutiaClubPalette.gold.copy(alpha = 0.2f))) {
        Row(Modifier.fillMaxSize().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.Bottom) {
            hand.forEach { card ->
                val legal = canPlay && card in legalCards
                val enabled = !busy && (!canPlay || legal)
                Box(Modifier.height(size.height + 8.dp), contentAlignment = Alignment.BottomCenter) {
                    BeloteCard(card, Modifier.padding(bottom = if (legal) 6.dp else 2.dp).testTag("hand-${card.rank.name}-${card.suit.name}"),
                        size = size, enabled = enabled, highlighted = legal,
                        onClick = if (canPlay && onPlayCard != null) { { if (enabled && legal) onPlayCard(card) } } else null)
                }
            }
        }
    }
}
