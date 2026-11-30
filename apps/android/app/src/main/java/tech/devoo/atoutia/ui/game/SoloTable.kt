package tech.devoo.atoutia.ui.game

import tech.devoo.atoutia.ui.theme.AtoutiaClubPalette
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tech.devoo.atoutia.R
import tech.devoo.atoutia.network.game.*
import tech.devoo.atoutia.network.room.PlayerPosition

internal fun PlayerPosition.soloName(): String = when (this) {
    PlayerPosition.PLAYER_0 -> "Vous"; PlayerPosition.PLAYER_1 -> "Marcel"
    PlayerPosition.PLAYER_2 -> "Éloïse"; PlayerPosition.PLAYER_3 -> "Samir"
}

@Composable
internal fun SoloTable(session: GameViewState, busy: Boolean, biddingState: GameBiddingUiState,
    playState: GamePlayCardUiState, onBid: ((BiddingActionSnapshot) -> Unit)?, modifier: Modifier = Modifier, trickReveal: CompletedTrickSnapshot? = null) {
    val snapshot = session.document.snapshot
    val match = snapshot.match.publicMatch
    val actions = snapshot.actions
    val current = if (trickReveal != null) null else if (match.phase == DealPhase.BIDDING) match.biddingPlayer else match.currentTrick?.currentPlayer
    BoxWithConstraints(modifier.testTag("belote-table")) {
        val compact = maxHeight < 180.dp
        Canvas(Modifier.matchParentSize()) {
            val margin = 2.dp.toPx()
            val origin = Offset(margin, margin)
            val oval = Size(size.width - margin * 2, size.height - margin * 2)
            drawOval(Brush.radialGradient(listOf(AtoutiaClubPalette.glow, AtoutiaClubPalette.felt, AtoutiaClubPalette.raised),
                center = center, radius = size.width * 0.65f), origin, oval)
            drawOval(AtoutiaClubPalette.gold.copy(alpha = 0.5f), origin, oval, style = Stroke(1.dp.toPx()))
            drawOval(AtoutiaClubPalette.gold.copy(alpha = 0.16f), Offset(margin + 5.dp.toPx(), margin + 5.dp.toPx()),
                Size(oval.width - 10.dp.toPx(), oval.height - 10.dp.toPx()), style = Stroke(1.dp.toPx()))
        }
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 4.dp, Alignment.CenterVertically)) {
            Row(Modifier.fillMaxWidth().height(if (compact) 24.dp else 50.dp),
                horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                listOf(PlayerPosition.PLAYER_1, PlayerPosition.PLAYER_2, PlayerPosition.PLAYER_3).forEach { player ->
                    SoloSeat(player, match, current, compact, Modifier.weight(1f), trickReveal == null)
                }
            }
            if (match.phase == DealPhase.BIDDING && trickReveal == null) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp).testTag("solo-bidding-controls"),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    BeloteCard(match.turnUpCard, Modifier.testTag("bidding-table-status")
                        .semantics { stateDescription = "Carte retournée" }, size = BeloteCardSize.SMALL)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (actions.mode != PlayerActionMode.BID) Text(
                            if (busy) "Validation de l’enchère…" else "${current?.soloName() ?: "La table"} réfléchit…",
                            color = AtoutiaClubPalette.cream, fontSize = 14.sp)
                        else if (!compact) Text("À vous d’enchérir", color = AtoutiaClubPalette.cream, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        actions.biddingActions.chunked(2).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                row.forEach { action -> SoloBidButton(action, !busy && onBid != null,
                                    { onBid?.invoke(action) }, Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            } else {
                Row(Modifier.fillMaxWidth().height(24.dp).padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    val status = when {
                        trickReveal != null -> if (trickReveal.winner == session.player) "Vous remportez le pli" else "${trickReveal.winner.soloName()} remporte le pli"
                        busy -> "Validation…"
                        actions.mode == PlayerActionMode.PLAY_CARD -> "À vous de jouer"
                        current == null -> "Préparation du prochain tour"
                        current == session.player -> "Mise à jour de votre tour"
                        else -> "${current.soloName()} joue…"
                    }
                    Text(status, Modifier.weight(1f).testTag("table-seat-${session.player.name}").semantics { liveRegion = LiveRegionMode.Polite },
                        color = AtoutiaClubPalette.cream, fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold)
                    if (trickReveal != null) Text("Donne ${trickReveal.dealNumber}", Modifier.testTag("solo-trick-reveal"),
                        color = AtoutiaClubPalette.cream, fontSize = 12.sp, lineHeight = 17.sp)
                    else match.taker?.let {
                        Text(if (it.matchTeam() == session.player.matchTeam()) "Votre équipe prend" else "Votre équipe défend",
                            Modifier.testTag("solo-contract-chip"), color = AtoutiaClubPalette.cream, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                    Text(if (trickReveal != null) "Pli ${trickReveal.trickNumber} · 4/4" else "Pli · ${match.currentTrick?.plays?.size ?: 0}/4", Modifier.background(AtoutiaClubPalette.raised, RoundedCornerShape(8.dp)).padding(horizontal = 6.dp).testTag("table-trick-status"),
                        color = AtoutiaClubPalette.gold, fontSize = 12.sp, lineHeight = 17.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(if (compact) 24.dp else 40.dp),
                    verticalAlignment = Alignment.Top) {
                    listOf(PlayerPosition.PLAYER_1, PlayerPosition.PLAYER_2, PlayerPosition.PLAYER_3, session.player).forEach { player ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            val card = (trickReveal?.plays ?: match.currentTrick?.plays)?.firstOrNull { it.player == player }?.card
                            if (card != null) BeloteCard(card, Modifier.testTag("table-card-${player.name}").then(
                                if (trickReveal?.winner == player) Modifier.border(3.dp, AtoutiaClubPalette.gold, RoundedCornerShape(8.dp))
                                    .semantics { stateDescription = "Carte gagnante du pli" } else Modifier), size = BeloteCardSize.SMALL)
                            else Box(Modifier.size(54.dp, 76.dp).border(1.dp, AtoutiaClubPalette.cream.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .semantics { contentDescription = "${player.soloName()} n’a pas encore joué" }, contentAlignment = Alignment.Center) {
                                Text("♠", color = AtoutiaClubPalette.cream.copy(alpha = 0.16f), fontSize = 28.sp)
                            }
                            if (!compact) Text(player.soloName(), color = AtoutiaClubPalette.cream, fontSize = 12.sp, lineHeight = 16.sp)
                        }
                    }
                }
            }
        }
        val failure = (biddingState as? GameBiddingUiState.Failed)?.message ?: (playState as? GamePlayCardUiState.Failed)?.message
        var dismissedFailure by remember(session.revision, failure) { mutableStateOf(false) }
        if (failure != null && !dismissedFailure) AlertDialog(
            onDismissRequest = { dismissedFailure = true },
            title = { Text("Action non validée") }, text = { Text(failure) },
            confirmButton = { TextButton(onClick = { dismissedFailure = true }) { Text("Fermer") } })
    }
}

@Composable
private fun SoloSeat(player: PlayerPosition, match: PublicMatchSnapshot, current: PlayerPosition?, compact: Boolean, modifier: Modifier, showMarkers: Boolean = true) {
    val portrait = when (player) {
        PlayerPosition.PLAYER_1 -> R.drawable.solo_marcel
        PlayerPosition.PLAYER_2 -> R.drawable.solo_eloise
        else -> R.drawable.solo_samir
    }
    Row(modifier.padding(horizontal = 4.dp).background(AtoutiaClubPalette.raised, RoundedCornerShape(24.dp)).testTag("table-seat-${player.name}").semantics {
        contentDescription = "${player.soloName()}, ${if (player == PlayerPosition.PLAYER_2) "partenaire" else "adversaire"}, J${player.ordinal + 1}" +
            (if (showMarkers && match.dealer == player) ", donneur" else "") + (if (showMarkers && match.taker == player) ", preneur" else "") +
            (if (current == player) ", à jouer" else "")
    }, horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(if (compact) 24.dp else 48.dp).clip(CircleShape)
            .border(if (current == player) 2.dp else 1.dp, if (current == player) AtoutiaClubPalette.gold else AtoutiaClubPalette.muted.copy(alpha = 0.35f), CircleShape)) {
            Image(painterResource(portrait), contentDescription = null,
                modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = 1.1f; scaleY = 1.1f },
                contentScale = ContentScale.Crop)
        }
        val markers = listOfNotNull(if (showMarkers && match.dealer == player) "D" else null, if (showMarkers && match.taker == player) "P" else null).joinToString(" · ")
        Column {
            Text(player.soloName() + if (compact) " · ${if (player == PlayerPosition.PLAYER_2) "Alliée" else "Adversaire"}" else "", color = AtoutiaClubPalette.cream,
                fontSize = if (compact) 11.sp else 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold)
            if (!compact) Text((if (player == PlayerPosition.PLAYER_2) "Partenaire" else "Adversaire") + if (markers.isNotEmpty()) " · $markers" else "",
                color = AtoutiaClubPalette.muted, fontSize = 11.sp, lineHeight = 14.sp)
        }
    }
}

@Composable
private fun SoloBidButton(action: BiddingActionSnapshot, enabled: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val take = action as? BiddingActionSnapshot.Take
    Button(onClick, enabled = enabled, modifier = modifier.heightIn(min = 48.dp).testTag(
        if (take == null) "bidding-pass" else "bidding-take-${take.suit.name}"),
        shape = RoundedCornerShape(14.dp), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        border = if (take == null) BorderStroke(1.dp, AtoutiaClubPalette.gold) else null,
        colors = ButtonDefaults.buttonColors(containerColor = if (take == null) AtoutiaClubPalette.raised else AtoutiaClubPalette.gold,
            contentColor = if (take == null) AtoutiaClubPalette.cream else AtoutiaClubPalette.background)) {
        Text(if (take == null) "Passer" else "Prendre à ${take.suit.soloSuit()}", fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold)
    }
}
