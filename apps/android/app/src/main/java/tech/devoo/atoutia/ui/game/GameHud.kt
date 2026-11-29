package tech.devoo.atoutia.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import tech.devoo.atoutia.network.game.CardSuit
import tech.devoo.atoutia.network.game.MatchTeam
import tech.devoo.atoutia.network.room.PlayerPosition

@Composable
fun GameHud(
    localPlayer: PlayerPosition,
    dealNumber: Int,
    dealer: PlayerPosition,
    taker: PlayerPosition?,
    trumpSuit: CardSuit?,
    scoreTeam0: Int,
    scoreTeam1: Int,
    targetScore: Int,
    revision: Int,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    showRevision: Boolean = true,
) {
    val ownTeam0 = localPlayer.matchTeam() == MatchTeam.TEAM_0
    val ownScore = if (ownTeam0) scoreTeam0 else scoreTeam1
    val opponentScore = if (ownTeam0) scoreTeam1 else scoreTeam0
    Surface(
        modifier = modifier.fillMaxWidth().testTag("game-hud"),
        shape = RoundedCornerShape(if (compact) 12.dp else 20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            Modifier.padding(horizontal = if (compact) 10.dp else 14.dp, vertical = if (compact) 3.dp else 10.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 8.dp),
        ) {
            if (compact) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        HudScore("Votre équipe", ownScore, "hud-own-score")
                        HudScore("Adversaires", opponentScore, "hud-opponent-score")
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Objectif : $targetScore", modifier = Modifier.testTag("hud-target"),
                            style = MaterialTheme.typography.labelMedium)
                        HudTrump(trumpSuit)
                    }
                }
            } else {
                Text("Score de partie", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                HudScore("Votre équipe", ownScore, "hud-own-score")
                HudScore("Adversaires", opponentScore, "hud-opponent-score")
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Objectif : $targetScore", modifier = Modifier.weight(1f).testTag("hud-target"),
                        style = MaterialTheme.typography.labelMedium)
                    HudTrump(trumpSuit)
                }
            }
            if (!compact) {
                Text(
                    "Donne $dealNumber · Donneur J${dealer.ordinal + 1} · " +
                        "Preneur ${taker?.let { "J${it.ordinal + 1}" } ?: "—"}" +
                        if (showRevision) " · R$revision" else "",
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

@Composable
private fun HudScore(label: String, points: Int, tag: String, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f).testTag("$tag-label"),
            style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
        Text(points.toString(), modifier = Modifier.widthIn(min = 64.dp).width(IntrinsicSize.Max).testTag(tag),
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
            maxLines = 1, softWrap = false, textAlign = TextAlign.End)
    }
}

@Composable
private fun HudTrump(trumpSuit: CardSuit?) {
    Text(
        "Atout ${trumpSuit?.toSymbol() ?: "—"} ${trumpSuit?.toDisplayName() ?: ""}".trim(),
        modifier = Modifier.testTag("hud-trump"),
        style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
        color = trumpSuit?.toSuitColor() ?: MaterialTheme.colorScheme.onSurface,
    )
}

private fun CardSuit.toSymbol():
    String =
    when (
        this
    ) {
        CardSuit.CLUBS ->
            "♣\uFE0E"

        CardSuit.DIAMONDS ->
            "♦\uFE0E"

        CardSuit.HEARTS ->
            "♥\uFE0E"

        CardSuit.SPADES ->
            "♠\uFE0E"
    }

private fun CardSuit.toDisplayName():
    String =
    when (
        this
    ) {
        CardSuit.CLUBS ->
            "trèfle"

        CardSuit.DIAMONDS ->
            "carreau"

        CardSuit.HEARTS ->
            "cœur"

        CardSuit.SPADES ->
            "pique"
    }

@Composable
private fun CardSuit.toSuitColor():
    Color =
    when (
        this
    ) {
        CardSuit.HEARTS,
        CardSuit.DIAMONDS,
        ->
            MaterialTheme.colorScheme.error

        CardSuit.CLUBS,
        CardSuit.SPADES,
        ->
            MaterialTheme.colorScheme.onSurface
    }
