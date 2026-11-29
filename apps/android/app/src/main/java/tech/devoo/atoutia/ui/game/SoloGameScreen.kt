package tech.devoo.atoutia.ui.game

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import tech.devoo.atoutia.network.game.*
import tech.devoo.atoutia.ui.theme.AtoutiaActionButton

/** A local scene, with no dependency on a network session or a second rules engine. */
internal object SoloPalette {
    val background = Color(0xFF071C1A)
    val raised = Color(0xFF102C29)
    val felt = Color(0xFF125B42)
    val glow = Color(0xFF1B6A50)
    val cream = Color(0xFFFFF5E6)
    val muted = Color(0xFFB6C8BA)
    val gold = Color(0xFFE7C16B)
    val red = Color(0xFFFFB9B0)
}

@Composable
internal fun SoloGameScreen(
    session: GameViewState,
    biddingState: GameBiddingUiState,
    playCardState: GamePlayCardUiState,
    onBiddingAction: ((BiddingActionSnapshot) -> Unit)?,
    onPlayCard: ((PlayerCard) -> Unit)?,
    onReplay: (() -> Unit)?,
    onHistory: (() -> Unit)?,
    onHome: (() -> Unit)?,
    onReturnToHome: (() -> Unit)?,
    botTitle: String?,
    botDetails: String?,
    onNewGame: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val window = LocalContext.current.soloActivity()?.window
    DisposableEffect(window, view) {
        val bars = window?.let { WindowCompat.getInsetsController(it, view) }
        val lightStatus = bars?.isAppearanceLightStatusBars
        val lightNavigation = bars?.isAppearanceLightNavigationBars
        bars?.isAppearanceLightStatusBars = false
        bars?.isAppearanceLightNavigationBars = false
        onDispose {
            if (lightStatus != null) bars?.isAppearanceLightStatusBars = lightStatus
            if (lightNavigation != null) bars?.isAppearanceLightNavigationBars = lightNavigation
        }
    }
    val snapshot = session.document.snapshot
    val match = snapshot.match
    val publicMatch = match.publicMatch
    val actions = snapshot.actions
    val completed = publicMatch.score.completed
    val busy = biddingState is GameBiddingUiState.Submitting || playCardState is GamePlayCardUiState.Submitting
    var expanded by remember(session.player, publicMatch.dealNumber) { mutableStateOf(false) }
    var options by remember { mutableStateOf(false) }
    val canExpand = !completed && publicMatch.phase == DealPhase.PLAYING && match.hand.isNotEmpty()
    val home = if (completed) onHome else onReturnToHome
    BackHandler(enabled = !completed && onReturnToHome != null) { if (!busy) onReturnToHome?.invoke() }
    if (expanded && canExpand) ExpandedBeloteHand(match.hand, actions.legalCards,
        actions.mode == PlayerActionMode.PLAY_CARD, busy, onPlayCard, onClose = { expanded = false })
    if (options) SoloOptions(session, botTitle, botDetails, busy,
        onClose = { options = false }, onNewGame = onNewGame?.let { callback -> { options = false; callback() } })

    BoxWithConstraints(modifier.fillMaxSize().background(SoloPalette.background).safeDrawingPadding()
        .padding(horizontal = 8.dp).testTag("solo-scene")) {
        val handSize = if (maxWidth >= 720.dp && maxHeight >= 330.dp) BeloteCardSize.MEDIUM else BeloteCardSize.SMALL
        val showWordmark = maxWidth >= 720.dp
        Column(Modifier.fillMaxSize().testTag("game-landscape-layout"), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SoloHeader(session, busy, home, canExpand, { expanded = true }, { options = true }, showWordmark)
            if (completed) {
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MatchFinishedPanel(session.player, publicMatch.score.scores.team0, publicMatch.score.scores.team1,
                        publicMatch.score.winner, null, onHistory, onHome)
                    publicMatch.lastDealSummary?.let { DealSummaryButton(session.player, it) }
                }
                onReplay?.let { AtoutiaActionButton("Rejouer", it, Modifier.fillMaxWidth().testTag("match-replay"), primary = true) }
            } else {
                SoloTable(session, busy, biddingState, playCardState, onBiddingAction, Modifier.weight(1f).fillMaxWidth())
                if (match.hand.isNotEmpty()) SoloHandRail(match.hand, actions.legalCards,
                    actions.mode == PlayerActionMode.PLAY_CARD, busy, handSize, onPlayCard)
            }
        }
    }
}

@Composable
private fun SoloHeader(session: GameViewState, busy: Boolean, home: (() -> Unit)?, canExpand: Boolean,
    expand: () -> Unit, options: () -> Unit, wordmark: Boolean) {
    val match = session.document.snapshot.match.publicMatch
    val own0 = session.player.matchTeam() == MatchTeam.TEAM_0
    Row(Modifier.fillMaxWidth().height(48.dp).testTag("solo-header"),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { home?.invoke() }, enabled = !busy && home != null,
            modifier = Modifier.size(48.dp).testTag("solo-home").semantics { contentDescription = "Retour à l’accueil" }) {
            Text("‹", color = SoloPalette.cream, fontSize = 32.sp)
        }
        if (wordmark) Text("♠  ATOUTIA", color = SoloPalette.gold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Column(Modifier.weight(1f).testTag("game-hud")) {
            SoloScore("Votre équipe", if (own0) match.score.scores.team0 else match.score.scores.team1, "hud-own-score")
            SoloScore("Adversaires", if (own0) match.score.scores.team1 else match.score.scores.team0, "hud-opponent-score")
        }
        Column(Modifier.width(142.dp), horizontalAlignment = Alignment.End) {
            Text("Atout ${match.trumpSuit?.soloSymbol() ?: "—"} ${match.trumpSuit?.soloSuit() ?: ""}".trim(),
                Modifier.testTag("hud-trump"), color = if (match.trumpSuit in listOf(CardSuit.HEARTS, CardSuit.DIAMONDS)) SoloPalette.red else SoloPalette.cream,
                fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
            Text("Objectif : ${match.score.targetScore}", Modifier.testTag("hud-target"),
                color = SoloPalette.muted, fontSize = 12.sp, lineHeight = 16.sp)
        }
        if (canExpand) TextButton(expand, enabled = !busy,
            modifier = Modifier.width(72.dp).height(48.dp).testTag("expand-player-hand")
                .semantics { contentDescription = "Agrandir la main" }, contentPadding = PaddingValues(4.dp)) {
            Text("Main ↗", color = SoloPalette.cream, fontSize = 14.sp)
        }
        IconButton(options, enabled = !busy, modifier = Modifier.size(48.dp).testTag("solo-options")
            .semantics { contentDescription = "Options de la partie" }) {
            Text("⋯", color = SoloPalette.cream, fontSize = 28.sp)
        }
    }
}

@Composable
private fun SoloScore(label: String, score: Int, tag: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, Modifier.weight(1f).testTag("$tag-label"), color = SoloPalette.muted,
            fontSize = 12.sp, lineHeight = 16.sp)
        Text(score.toString(), Modifier.testTag(tag), color = SoloPalette.cream,
            fontSize = 14.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SoloOptions(session: GameViewState, title: String?, details: String?, busy: Boolean,
    onClose: () -> Unit, onNewGame: (() -> Unit)?) {
    val match = session.document.snapshot.match.publicMatch
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.widthIn(max = 640.dp).fillMaxWidth(0.94f).fillMaxHeight(0.94f).testTag("solo-options-dialog"),
            shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Votre table", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    AtoutiaActionButton("Fermer", onClose, Modifier.testTag("solo-options-close"))
                }
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (!match.score.completed && match.phase == DealPhase.PLAYING && match.taker != null)
                        ContractSummary(session.player, match.taker)
                    match.lastDealSummary?.let { DealSummaryButton(session.player, it) }
                    Text("Donne ${match.dealNumber} · Donneur J${match.dealer.ordinal + 1} · Preneur ${match.taker?.let { "J${it.ordinal + 1}" } ?: "—"}")
                    Text("D : donneur · P : preneur. Le contour doré indique qui joue.")
                    title?.let { Text(it, Modifier.testTag("solo-active-bots"), fontWeight = FontWeight.Bold) }
                    details?.let { Text(it) }
                    Text("Marcel et Samir sont vos adversaires. Éloïse est votre partenaire. Les portraits sont décoratifs ; le style des PNJ dépend des paramètres de la partie.")
                    if (!match.score.completed && onNewGame != null) AtoutiaActionButton("Nouvelle partie solo", onNewGame,
                        Modifier.fillMaxWidth().testTag("solo-new-game"), enabled = !busy)
                }
            }
        }
    }
}

internal fun CardSuit.soloSuit(): String = when (this) {
    CardSuit.CLUBS -> "trèfle"; CardSuit.DIAMONDS -> "carreau"; CardSuit.HEARTS -> "cœur"; CardSuit.SPADES -> "pique"
}
internal fun CardSuit.soloSymbol(): String = when (this) {
    CardSuit.CLUBS -> "♣\uFE0E"; CardSuit.DIAMONDS -> "♦\uFE0E"; CardSuit.HEARTS -> "♥\uFE0E"; CardSuit.SPADES -> "♠\uFE0E"
}

private tailrec fun Context.soloActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.soloActivity()
    else -> null
}
