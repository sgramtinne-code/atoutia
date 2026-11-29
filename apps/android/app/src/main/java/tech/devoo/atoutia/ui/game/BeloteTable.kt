package tech.devoo.atoutia.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import tech.devoo.atoutia.network.game.DealPhase
import tech.devoo.atoutia.network.game.GameRealtimeConnectionStateName
import tech.devoo.atoutia.network.game.GameRealtimePresence
import tech.devoo.atoutia.network.game.PlayerCard
import tech.devoo.atoutia.network.game.PublicCurrentTrickSnapshot
import tech.devoo.atoutia.network.room.PlayerPosition

@Composable
fun BeloteTable(
    localPlayer: PlayerPosition,
    dealer: PlayerPosition,
    taker: PlayerPosition?,
    currentPlayer: PlayerPosition?,
    trick: PublicCurrentTrickSnapshot?,
    phase: DealPhase,
    turnUpCard: PlayerCard,
    presence: GameRealtimePresence? = null,
    modifier: Modifier = Modifier,
) {
    val leftPlayer = localPlayer.offsetBy(1)
    val topPlayer = localPlayer.offsetBy(2)
    val rightPlayer = localPlayer.offsetBy(3)

    BoxWithConstraints(modifier.fillMaxWidth()) {
        val compact = maxWidth >= 520.dp || maxHeight <= 300.dp
        val seat: @Composable (PlayerPosition, Modifier) -> Unit = { player, seatModifier ->
            PlayerSeatBadge(
                player = player,
                localPlayer = localPlayer,
                dealer = dealer,
                taker = taker,
                currentPlayer = currentPlayer,
                presence = presence,
                compact = compact,
                modifier = seatModifier.widthIn(max = if (phase == DealPhase.BIDDING) 132.dp else 108.dp).testTag("table-seat-${player.name}"),
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth().height(if (compact) 300.dp else 410.dp)
                .testTag("belote-table"),
            shape = RoundedCornerShape(if (compact) 24.dp else 30.dp),
            color = TablePalette.rail,
            border = BorderStroke(2.dp, TablePalette.rail),
            shadowElevation = 6.dp,
        ) {
            Box(Modifier.fillMaxSize()) {
                TableFelt(Modifier.matchParentSize())
                val tablePadding = if (compact) 6.dp else 14.dp
                val tableVerticalPadding = if (compact) 2.dp else tablePadding
                if (phase == DealPhase.BIDDING) {
                    Box(Modifier.fillMaxSize().padding(horizontal = tablePadding, vertical = tableVerticalPadding)) {
                        seat(topPlayer, Modifier.align(Alignment.TopCenter))
                        seat(leftPlayer, Modifier.align(Alignment.CenterStart))
                        seat(rightPlayer, Modifier.align(Alignment.CenterEnd))
                        seat(localPlayer, Modifier.align(Alignment.BottomCenter))
                        BiddingTableStatus(turnUpCard, compact, Modifier.align(Alignment.Center))
                    }
                } else {
                    val card: @Composable (PlayerPosition) -> Unit = { player ->
                        PlayedCardSlot(trick.cardPlayedBy(player), player)
                    }
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = tablePadding, vertical = tableVerticalPadding),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            seat(leftPlayer, Modifier)
                            card(leftPlayer)
                        }

                        Column(
                            modifier = Modifier.weight(1.8f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                seat(topPlayer, Modifier.weight(1f))
                                card(topPlayer)
                            }

                            Surface(
                                modifier = Modifier.testTag("table-trick-status"),
                                shape = RoundedCornerShape(10.dp),
                                color = TablePalette.seat,
                                contentColor = TablePalette.paper,
                            ) {
                                Column(
                                    Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    if (phase == DealPhase.FINISHED && !compact) {
                                        Text(
                                            "Donne terminée",
                                            color = TablePalette.paper,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                    Text(
                                        "Pli · ${trick?.plays?.size ?: 0}/4",
                                        color = TablePalette.paper,
                                        style = MaterialTheme.typography.labelMedium,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                seat(localPlayer, Modifier.weight(1f))
                                card(localPlayer)
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            seat(rightPlayer, Modifier)
                            card(rightPlayer)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerSeatBadge(
    player:
        PlayerPosition,

    localPlayer:
        PlayerPosition,

    dealer:
        PlayerPosition,

    taker:
        PlayerPosition?,

    currentPlayer:
        PlayerPosition?,

    presence:
        GameRealtimePresence?,

    compact:
        Boolean,

    modifier:
        Modifier =
        Modifier,
) {
    val isLocalPlayer =
        player ==
            localPlayer

    val isCurrentPlayer =
        player ==
            currentPlayer

    val connectionState =
        presence
            ?.connectionStates
            ?.firstOrNull {
                state ->
                state.player ==
                    player
            }
            ?.state

    val connectionLabel =
        when (
            connectionState
        ) {
            GameRealtimeConnectionStateName.CONNECTED ->
                "En ligne"

            GameRealtimeConnectionStateName.RECONNECTING ->
                "Reconnexion"

            GameRealtimeConnectionStateName.ABSENT ->
                "Absent"

            null ->
                null
        }

    val markers =
        buildList {
            add("J${player.ordinal + 1}")
            if (
                player ==
                    dealer
            ) {
                add(
                    "D",
                )
            }

            if (
                player ==
                    taker
            ) {
                add(
                    "P",
                )
            }

            if (
                isCurrentPlayer
            ) {
                add(
                    "À jouer",
                )
            }
        }

    Surface(
        modifier = modifier.semantics {
            connectionLabel?.let { stateDescription = it }
        },

        shape =
            RoundedCornerShape(
                if (
                    compact
                ) {
                    15.dp
                } else {
                    18.dp
                },
            ),

        color =
            if (
                isCurrentPlayer
            ) {
                TablePalette.paper
            } else {
                TablePalette.seat.copy(
                    alpha =
                        0.88f,
                )
            },

        contentColor =
            if (
                isCurrentPlayer
            ) {
                TablePalette.ink
            } else {
                Color.White
            },

        border =
            if (
                isCurrentPlayer
            ) {
                BorderStroke(
                    width =
                        2.dp,

                    color =
                        TablePalette.piping,
                )
            } else {
                BorderStroke(
                    width =
                        1.dp,

                    color =
                        Color.White.copy(
                            alpha =
                                0.22f,
                        ),
                )
            },
    ) {
        Column(
            modifier =
                Modifier.padding(
                    horizontal =
                        if (
                            compact
                        ) {
                            4.dp
                        } else {
                            12.dp
                        },

                    vertical =
                        if (
                            compact
                        ) {
                            4.dp
                        } else {
                            8.dp
                        },
                ),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(
                    if (
                        compact
                    ) {
                        0.dp
                    } else {
                        2.dp
                    },
                ),
        ) {
            Text(
                text =
                    if (
                        isLocalPlayer
                    ) {
                        "Vous"
                    } else if (player.matchTeam() == localPlayer.matchTeam()) {
                        "Partenaire"
                    } else {
                        "Adversaire"
                    },

                modifier = Modifier.fillMaxWidth().testTag("table-role-${player.name}"),

                style =
                    if (
                        compact
                    ) {
                        MaterialTheme
                            .typography
                            .labelSmall
                    } else {
                        MaterialTheme
                            .typography
                            .bodyMedium
                    },

                fontWeight =
                    FontWeight.Bold,

                textAlign =
                    TextAlign.Center,
            )

            if (
                markers.isNotEmpty()
            ) {
                Text(
                    text =
                        markers.joinToString(
                            separator =
                                " • ",
                        ),

                    modifier = Modifier.fillMaxWidth().testTag("table-markers-${player.name}"),

                    style =
                        MaterialTheme
                            .typography
                            .labelSmall,

                    fontWeight =
                        if (
                            isCurrentPlayer
                        ) {
                            FontWeight.SemiBold
                        } else {
                            FontWeight.Normal
                        },

                    textAlign =
                        TextAlign.Center,
                )
            }

            if (
                connectionLabel != null &&
                (!compact || connectionState != GameRealtimeConnectionStateName.CONNECTED)
            ) {
                Text(
                    text =
                        connectionLabel,
                    modifier = Modifier.fillMaxWidth().testTag("table-connection-${player.name}"),

                    style =
                        MaterialTheme
                            .typography
                            .labelSmall,

                    fontWeight =
                        if (
                            connectionState ==
                                GameRealtimeConnectionStateName.CONNECTED
                        ) {
                            FontWeight.Normal
                        } else {
                            FontWeight.SemiBold
                        },

                    textAlign =
                        TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun PlayedCardSlot(card: PlayerCard?, player: PlayerPosition) {
    val size = BeloteCardSize.SMALL
    Box(Modifier.size(size.width, size.height)) {
        if (card != null) {
            BeloteCard(card = card, modifier = Modifier.testTag("table-card-${player.name}"), size = size)
        }
    }
}

@Composable
private fun BiddingTableStatus(turnUpCard: PlayerCard, compact: Boolean, modifier: Modifier) {
    if (compact) {
        // In a short table the turned card keeps its full size between the four seats.
        Box(modifier.testTag("bidding-table-status").semantics { stateDescription = "Carte retournée" }) {
            BeloteCard(card = turnUpCard, size = BeloteCardSize.SMALL)
        }
        return
    }
    Surface(
        modifier = modifier.testTag("bidding-table-status"),
        shape = RoundedCornerShape(20.dp),
        color = TablePalette.paper.copy(alpha = 0.96f),
        contentColor = Color(0xFF1B1B1F),
        shadowElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 14.dp,
                vertical = 10.dp,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                "Enchères",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Text("Carte retournée", style = MaterialTheme.typography.labelSmall)
            BeloteCard(card = turnUpCard, size = BeloteCardSize.SMALL, highlighted = true)
        }
    }
}

private fun PublicCurrentTrickSnapshot?.cardPlayedBy(
    player:
        PlayerPosition,
): PlayerCard? =
    this
        ?.plays
        ?.firstOrNull {
            play ->
            play.player ==
                player
        }
        ?.card

private fun PlayerPosition.offsetBy(
    offset:
        Int,
): PlayerPosition {
    val players =
        PlayerPosition.entries

    val index =
        (
            ordinal +
                offset
            ) %
            players.size

    return players[index]
}
