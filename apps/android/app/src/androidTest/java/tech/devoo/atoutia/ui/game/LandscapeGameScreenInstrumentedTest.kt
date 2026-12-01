package tech.devoo.atoutia.ui.game

import tech.devoo.atoutia.ui.theme.AtoutiaClubPalette
import android.graphics.Bitmap
import java.io.File
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.captureToImage
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToString
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import tech.devoo.atoutia.network.game.*
import tech.devoo.atoutia.network.room.PlayerPosition
import tech.devoo.atoutia.offline.SoloBotTable
import tech.devoo.atoutia.ui.theme.AtoutiaDarkColors
import tech.devoo.atoutia.ui.theme.AtoutiaLightColors
import tech.devoo.atoutia.ui.theme.AtoutiaTheme

// Pure UI fixtures: no backend, account, persisted membership or authentication storage.
@RunWith(AndroidJUnit4::class)
class LandscapeGameScreenInstrumentedTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val tableDarkTheme = mutableStateOf(false)
    private val submitted = mutableStateOf<GamePlayCardUiState>(GamePlayCardUiState.Idle)
    private val selected = mutableListOf<PlayerCard>()
    private val bids = mutableListOf<BiddingActionSnapshot>()
    private var replays = 0
    private var retries = 0
    private var histories = 0
    private var homes = 0
    private val sync = mutableStateOf(GameSyncState(connection = GameRealtimeStatus.CONNECTED))
    private val displayedSession = mutableStateOf<PlayerGameSession?>(null)

    @Before fun landscapeHost() {
        compose.runOnUiThread {
            compose.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        }
        val configuration = compose.activity.resources.configuration
        check(configuration.screenWidthDp >= 640 && configuration.screenHeightDp >= 320) {
            "Use a landscape emulator with at least 640 x 320 dp available."
        }
    }

    @Test fun allEightCardsAreVisibleBeforeAnyScroll() {
        val session = fixture()
        show(session)
        assertHandVisible(session)
        compose.onNodeWithTag("hud-own-score", useUnmergedTree = true).assertIsDisplayed().assertTextEquals("82")
        compose.onNodeWithTag("hud-opponent-score", useUnmergedTree = true).assertIsDisplayed().assertTextEquals("80")
        compose.onNodeWithText("Objectif : 1000").assertIsDisplayed()
        compose.onNodeWithText("Atout ♣\uFE0E trèfle").assertIsDisplayed()
        compose.onNodeWithText("Retour à l’accueil").assertIsDisplayed()
    }

    @Test fun activeScoresAndRolesFollowEverySeatAndUpdateWithSnapshot() {
        val initial = fixture()
        show(initial, fontScale = 1.3f)
        for (player in PlayerPosition.entries) {
            val ownTeam0 = player == PlayerPosition.PLAYER_0 || player == PlayerPosition.PLAYER_2
            val viewer = forViewer(initial, player, null)
            val snapshot = viewer.document.snapshot
            val match = snapshot.match.publicMatch
            compose.runOnIdle {
                displayedSession.value = viewer.copy(revision = 42, document = viewer.document.copy(snapshot = snapshot.copy(
                    match = snapshot.match.copy(publicMatch = match.copy(score = match.score.copy(
                        targetScore = 1500, scores = TeamPointsSnapshot(1120, 980),
                    ))),
                )))
            }
            compose.onNodeWithTag("hud-own-score", useUnmergedTree = true).assertIsDisplayed()
                .assertTextEquals(if (ownTeam0) "1120" else "980")
            compose.onNodeWithTag("hud-opponent-score", useUnmergedTree = true).assertIsDisplayed()
                .assertTextEquals(if (ownTeam0) "980" else "1120")
            compose.onNodeWithTag("hud-target").assertIsDisplayed().assertTextEquals("Objectif : 1500")
            if (player == PlayerPosition.PLAYER_0 || player == PlayerPosition.PLAYER_1) captureResult("game-teams.png")
            assertCompleteText("hud-target")
            assertCompleteText("hud-trump")
            for (tag in listOf("hud-own-score", "hud-opponent-score")) {
                assertCompleteText("$tag-label")
                assertCompleteText(tag)
            }
            for (seat in PlayerPosition.entries) {
                val sameTeam = (seat == PlayerPosition.PLAYER_0 || seat == PlayerPosition.PLAYER_2) == ownTeam0
                compose.onNodeWithTag("table-role-${seat.name}", useUnmergedTree = true).assertIsDisplayed()
                    .assertTextEquals(when { seat == player -> "Vous"; sameTeam -> "Partenaire"; else -> "Adversaire" })
                assertCompleteText("table-role-${seat.name}")
                compose.onNodeWithTag("table-markers-${seat.name}", useUnmergedTree = true)
                    .assert(SemanticsMatcher.expectValue(SemanticsProperties.Text,
                        listOf(androidx.compose.ui.text.AnnotatedString(buildString {
                            append("J${seat.ordinal + 1}")
                            if (seat == match.dealer) append(" • D")
                            if (seat == match.taker) append(" • P")
                            if (seat == match.currentTrick?.currentPlayer) append(" • À jouer")
                        }))))
            }
            assertHandVisible(initial)
            assertPlayedCardsUnobstructed(match.currentTrick!!.plays)
            if (player == PlayerPosition.PLAYER_1) captureResult("game-teams.png")
        }
        // An updated server score must replace the displayed total without a new screen.
        compose.runOnIdle { displayedSession.value = initial }
        compose.onNodeWithTag("hud-own-score", useUnmergedTree = true).assertTextEquals("82")
        compose.onNodeWithTag("hud-opponent-score", useUnmergedTree = true).assertTextEquals("80")
    }

    @Test fun stackedHudKeepsFourDigitScoresAndUnknownContractReadable() {
        val showRevision = mutableStateOf(true)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AtoutiaTheme {
                    Box(Modifier.requiredSize(360.dp, 320.dp).testTag("test-viewport")) {
                        GameHud(localPlayer = PlayerPosition.PLAYER_3, dealNumber = 12,
                            dealer = PlayerPosition.PLAYER_1, taker = null, trumpSuit = null,
                            scoreTeam0 = 1024, scoreTeam1 = 1234, targetScore = 1500, revision = 100,
                            showRevision = showRevision.value)
                    }
                }
            }
        }
        captureResult("score-stacked.png")
        compose.onNodeWithTag("hud-own-score", useUnmergedTree = true).assertIsDisplayed().assertTextEquals("1234")
        compose.onNodeWithTag("hud-opponent-score", useUnmergedTree = true).assertIsDisplayed().assertTextEquals("1024")
        compose.onNodeWithText("Atout —").assertIsDisplayed()
        compose.onNodeWithText("Donne 12 · Donneur J2 · Preneur — · R100").assertIsDisplayed()
        for (tag in listOf("hud-own-score-label", "hud-own-score", "hud-opponent-score-label", "hud-opponent-score", "hud-target", "hud-trump")) {
            assertCompleteText(tag)
        }
        captureResult("score-stacked.png")
        compose.runOnIdle { showRevision.value = false }
        compose.onNodeWithText("Donne 12 · Donneur J2 · Preneur —").assertIsDisplayed()
        compose.onNodeWithText("Donne 12 · Donneur J2 · Preneur — · R100").assertDoesNotExist()
    }

    @Test fun contractFollowsEveryViewerAndTakerWithoutMovingTheHand() {
        val initial = fixture()
        show(initial, fontScale = 1.3f)
        val handBounds = compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot()
        for (player in PlayerPosition.entries) for (taker in PlayerPosition.entries) {
            val viewer = forViewer(initial, player, null)
            val snapshot = viewer.document.snapshot
            compose.runOnIdle {
                displayedSession.value = viewer.copy(document = viewer.document.copy(snapshot = snapshot.copy(
                    match = snapshot.match.copy(publicMatch = snapshot.match.publicMatch.copy(taker = taker)),
                )))
            }
            val taking = player.ordinal % 2 == taker.ordinal % 2
            val who = when { taker == player -> "vous"; taking -> "votre partenaire"; else -> "adversaire" }
            compose.onNodeWithTag("contract-role").performScrollTo().assertIsDisplayed()
                .assertTextEquals(if (taking) "Votre équipe prend" else "Votre équipe défend")
            val roleBounds = compose.onNodeWithTag("contract-role").getUnclippedBoundsInRoot()
            val controlsBounds = compose.onNodeWithTag("game-secondary-controls").getUnclippedBoundsInRoot()
            assertTrue("Contract role must be fully readable: $roleBounds / $controlsBounds",
                roleBounds.top >= controlsBounds.top && roleBounds.bottom <= controlsBounds.bottom)
            if (player == PlayerPosition.PLAYER_0 && taker == PlayerPosition.PLAYER_2) captureResult("contract-game.png")
            compose.onNodeWithTag("contract-taker").performScrollTo().assertIsDisplayed()
                .assertTextEquals("Preneur : $who (J${taker.ordinal + 1})")
            compose.onNodeWithTag("contract-goal").performScrollTo().assertIsDisplayed().assertTextEquals(
                if (taking) "Votre équipe doit marquer plus de points que les adversaires sur cette donne."
                else "Les adversaires doivent marquer plus de points que votre équipe sur cette donne.")
            compose.onNodeWithTag("contract-tie").performScrollTo().assertIsDisplayed()
                .assertTextEquals("La Belote compte dans cette comparaison. À égalité : litige.")
            assertEquals(handBounds, compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot())
            assertHandVisible(initial)
        }
        // No stale contract while bidding, with missing public information, or after a deal/match ends.
        val unknown = initial.document.snapshot
        compose.runOnIdle {
            displayedSession.value = initial.copy(document = initial.document.copy(snapshot = unknown.copy(
                match = unknown.match.copy(publicMatch = unknown.match.publicMatch.copy(taker = null)),
            )))
        }
        compose.onNodeWithTag("contract-summary").assertDoesNotExist()
        compose.runOnIdle { displayedSession.value = fixture(PlayerActionMode.BID) }
        compose.onNodeWithTag("contract-summary").assertDoesNotExist()
        compose.runOnIdle {
            displayedSession.value = initial.copy(document = initial.document.copy(snapshot = unknown.copy(
                match = unknown.match.copy(publicMatch = unknown.match.publicMatch.copy(phase = DealPhase.FINISHED)),
            )))
        }
        compose.onNodeWithTag("contract-summary").assertDoesNotExist()
        compose.runOnIdle { displayedSession.value = fixture(PlayerActionMode.MATCH_FINISHED) }
        compose.onNodeWithTag("contract-summary").assertDoesNotExist()
    }

    @Test fun contractExplanationFitsNarrowWidthWithLargeText() {
        val taker = mutableStateOf(PlayerPosition.PLAYER_2)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AtoutiaTheme {
                    Box(Modifier.requiredSize(240.dp, 320.dp).testTag("test-viewport")) {
                        ContractSummary(PlayerPosition.PLAYER_0, taker.value)
                    }
                }
            }
        }
        for (taking in listOf(true, false)) {
            compose.runOnIdle { taker.value = if (taking) PlayerPosition.PLAYER_2 else PlayerPosition.PLAYER_3 }
            for (tag in listOf("contract-role", "contract-taker", "contract-goal", "contract-tie")) {
                val node = compose.onNodeWithTag(tag).assertIsDisplayed()
                val layouts = mutableListOf<TextLayoutResult>()
                node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
                val layout = layouts.single()
                assertTrue("Contract explanation must not overflow: $tag", !layout.hasVisualOverflow)
                assertEquals(layout.layoutInput.text.length, layout.getLineEnd(layout.lineCount - 1))
                for (line in 0 until layout.lineCount) {
                    assertTrue("Contract line clipped: $tag / $line", !layout.isLineEllipsized(line) &&
                        layout.getLineLeft(line) >= -0.5f && layout.getLineRight(line) <= layout.size.width + 0.5f)
                }
                val bounds = node.getUnclippedBoundsInRoot()
                val viewport = compose.onNodeWithTag("test-viewport").getUnclippedBoundsInRoot()
                assertTrue("Contract text outside viewport: $tag / $bounds", bounds.left >= viewport.left &&
                    bounds.right <= viewport.right && bounds.top >= viewport.top && bounds.bottom <= viewport.bottom)
            }
            captureResult(if (taking) "contract-taking.png" else "contract-defense.png")
        }
    }

    private fun assertCompleteText(tag: String) {
        val node = compose.onNodeWithTag(tag, useUnmergedTree = true).assertIsDisplayed()
        val layouts = mutableListOf<TextLayoutResult>()
        node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        val layout = layouts.single()
        // Paragraph geometry is fractional; the rendered node has integer pixel bounds.
        // Validate the complete line itself, allowing only subpixel rounding, never a clipped glyph or ellipsis.
        val lineLeft = layout.getLineLeft(0)
        val lineRight = layout.getLineRight(0)
        assertTrue("Text must be complete on one line: $tag; lines=${layout.lineCount}, " +
            "line=[$lineLeft, $lineRight], paragraphWidth=${layout.multiParagraph.width}, size=${layout.size}",
            layout.lineCount == 1 && !layout.isLineEllipsized(0) &&
                layout.getLineEnd(0) == layout.layoutInput.text.length && !layout.didOverflowHeight &&
                lineLeft >= -0.5f && lineRight <= layout.size.width + 0.5f)
        val bounds = node.getUnclippedBoundsInRoot()
        val viewport = compose.onNodeWithTag("test-viewport").getUnclippedBoundsInRoot()
        assertTrue("Text must stay inside viewport: $tag / $bounds / $viewport",
            bounds.left >= viewport.left && bounds.right <= viewport.right &&
                bounds.top >= viewport.top && bounds.bottom <= viewport.bottom)
    }

    @Test fun lastDealDialogShowsAuthoritativePointsForEverySeatAndOutcome() {
        val initial = fixture()
        show(initial, fontScale = 1.3f)
        compose.onNodeWithTag("open-deal-summary").assertDoesNotExist()
        for (status in DealSummaryStatus.entries) for (player in PlayerPosition.entries) {
            val points = when (status) {
                DealSummaryStatus.CONTRACT_MADE -> TeamPointsSnapshot(100, 62)
                DealSummaryStatus.CONTRACT_FAILED -> TeamPointsSnapshot(0, 162)
                DealSummaryStatus.LITIGE -> TeamPointsSnapshot(0, 81)
                DealSummaryStatus.ALL_PASSED -> TeamPointsSnapshot(0, 0)
            }
            val passed = status == DealSummaryStatus.ALL_PASSED
            val comparison = when (status) {
                DealSummaryStatus.CONTRACT_MADE -> TeamPointsSnapshot(100, 62)
                DealSummaryStatus.CONTRACT_FAILED -> TeamPointsSnapshot(80, 82)
                DealSummaryStatus.LITIGE -> TeamPointsSnapshot(81, 81)
                DealSummaryStatus.ALL_PASSED -> TeamPointsSnapshot(0, 0)
            }
            val summary = PublicDealSummary(1, status, if (passed) null else PlayerPosition.PLAYER_2,
                if (passed) null else CardSuit.SPADES, comparison, points, null, null, 0,
                if (status == DealSummaryStatus.LITIGE || passed) 81 else 0)
            val viewer = forViewer(initial, player, null)
            compose.runOnIdle { displayedSession.value = withSummary(viewer, summary) }
            val handBefore = compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot()
            compose.onNodeWithTag("open-deal-summary").performScrollTo().performClick()
            compose.onNodeWithTag("deal-summary-dialog").assertIsDisplayed()
            val own0 = player == PlayerPosition.PLAYER_0 || player == PlayerPosition.PLAYER_2
            val expected = when (status) {
                DealSummaryStatus.CONTRACT_MADE -> if (own0) "Votre équipe réussit le contrat" else "Les adversaires réussissent le contrat"
                DealSummaryStatus.CONTRACT_FAILED -> if (own0) "Votre équipe chute" else "Les adversaires chutent"
                DealSummaryStatus.LITIGE -> "Litige : égalité"
                DealSummaryStatus.ALL_PASSED -> "Tout le monde a passé"
            }
            compose.onNodeWithTag("deal-summary-outcome").assertIsDisplayed().assertTextEquals(expected)
            if (!passed) compose.onNodeWithTag("deal-comparison-own").performScrollTo().assertIsDisplayed()
                .assertTextEquals("Votre équipe : ${if (own0) comparison.team0 else comparison.team1}")
            compose.onNodeWithTag("deal-awarded-own").performScrollTo().assertIsDisplayed()
                .assertTextEquals("Votre équipe : +${if (own0) points.team0 else points.team1}")
            compose.onNodeWithTag("deal-awarded-opponent").performScrollTo().assertIsDisplayed()
                .assertTextEquals("Adversaires : +${if (own0) points.team1 else points.team0}")
            if (status == DealSummaryStatus.LITIGE || passed) compose.onNodeWithTag("deal-pending-litige")
                .performScrollTo().assertIsDisplayed().assertTextEquals("Litige en attente : 81 points.")
            val close = compose.onNodeWithTag("close-deal-summary").assertIsDisplayed().getUnclippedBoundsInRoot()
            val dialog = compose.onNodeWithTag("deal-summary-dialog").getUnclippedBoundsInRoot()
            assertTrue("Close must remain fully inside dialog", close.top >= dialog.top && close.bottom <= dialog.bottom && close.bottom - close.top >= 48.dp)
            if (player == PlayerPosition.PLAYER_0 && status != DealSummaryStatus.CONTRACT_FAILED) {
                compose.onNodeWithTag("deal-summary-outcome").performScrollTo()
                val name = when (status) { DealSummaryStatus.CONTRACT_MADE -> "deal-made.png"; DealSummaryStatus.LITIGE -> "deal-litige.png"; else -> "deal-passed.png" }
                val directory = File(compose.activity.cacheDir, "visual-qa").also { check(it.exists() || it.mkdirs()) }
                val bitmap = compose.onNodeWithTag("deal-summary-dialog").captureToImage().asAndroidBitmap()
                File(directory, name).outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            }
            compose.onNodeWithTag("close-deal-summary").performClick()
            compose.onNodeWithTag("deal-summary-dialog").assertDoesNotExist()
            assertEquals(handBefore, compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot())
            compose.runOnIdle { assertTrue(selected.isEmpty()); assertTrue(bids.isEmpty()) }
        }
    }

    @Test fun lastDealDialogKeepsCapotBeloteAndLitigeCarryReadableAndResetsWhenTheSummaryChanges() {
        val summary = PublicDealSummary(1, DealSummaryStatus.CONTRACT_MADE, PlayerPosition.PLAYER_2, CardSuit.CLUBS,
            TeamPointsSnapshot(272, 0), TeamPointsSnapshot(353, 0), MatchTeam.TEAM_0, MatchTeam.TEAM_0, 81, 0)
        val session = withSummary(fixture(), summary)
        show(session, fontScale = 1.3f)
        compose.onNodeWithTag("open-deal-summary").performScrollTo().performClick()
        compose.onNodeWithText("Belote : votre équipe (+20)").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Capot : votre équipe").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Ancien litige attribué : 81 points, inclus dans l’ajout au score.")
            .performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("deal-awarded-own").performScrollTo().assertTextEquals("Votre équipe : +353")
        compose.runOnIdle { displayedSession.value = withSummary(session, summary.copy(dealNumber = 2)) }
        compose.onNodeWithTag("deal-summary-dialog").assertDoesNotExist()
        compose.onNodeWithText("Bilan de la donne 2").performScrollTo().assertIsDisplayed()
        assertHandVisible(session)
        compose.runOnIdle { displayedSession.value = withSummary(fixture(PlayerActionMode.MATCH_FINISHED), summary) }
        compose.onNodeWithTag("match-result-title").performScrollTo().assertIsDisplayed().assertTextEquals("Victoire !")
        compose.onNodeWithTag("match-replay").assertIsDisplayed()
        compose.onNodeWithTag("open-deal-summary").performScrollTo().performClick()
        compose.onNodeWithTag("deal-summary-dialog").assertIsDisplayed()
        compose.onNodeWithTag("close-deal-summary").performClick()
        compose.onNodeWithTag("match-replay").assertIsDisplayed()
    }

    @Test fun forfeitDoesNotOfferACachedDealAsItsFinalResult() {
        val summary = PublicDealSummary(1, DealSummaryStatus.CONTRACT_MADE, PlayerPosition.PLAYER_2, CardSuit.CLUBS,
            TeamPointsSnapshot(100, 62), TeamPointsSnapshot(100, 62), null, null, 0, 0)
        val active = withSummary(fixture(), summary)
        val adjudication = GameRealtimeAdjudicationEvent(active.sessionId,
            GameRealtimeAdjudication.Forfeit(PlayerPosition.PLAYER_0, MatchTeam.TEAM_0, MatchTeam.TEAM_1, 1000L))
        show(active, adjudication = adjudication)
        compose.onNodeWithTag("open-deal-summary").assertDoesNotExist()
        compose.onNodeWithTag("deal-summary-dialog").assertDoesNotExist()
        compose.onNodeWithText("Défaite").performScrollTo().assertIsDisplayed()
    }

    private fun withSummary(session: PlayerGameSession, summary: PublicDealSummary): PlayerGameSession {
        val snapshot = session.document.snapshot
        return session.copy(document = session.document.copy(snapshot = snapshot.copy(match = snapshot.match.copy(
            publicMatch = snapshot.match.publicMatch.copy(dealNumber = summary.dealNumber + 1, lastDealSummary = summary),
        ))))
    }

    @Test fun largerTextKeepsCardsVisibleAndOnlyLegalIdleCardsSubmit() {
        val session = fixture()
        show(session, fontScale = 1.3f)
        assertHandVisible(session)
        val legal = session.document.snapshot.actions.legalCards.first()
        cardNode(session.document.snapshot.match.hand.first()).assertHasNoClickAction()
        cardNode(legal).performTouchInput { click(Offset(8.dp.toPx(), 28.dp.toPx())) }
        compose.runOnIdle { assertEquals(listOf(legal), selected) }
        compose.runOnIdle { submitted.value = GamePlayCardUiState.Submitting }
        cardNode(legal).assertHasNoClickAction()
        compose.onNodeWithText("Retour à l’accueil").assertIsNotEnabled()
        assertHandVisible(session)
    }

    @Test fun playedCardsStayClearOfSeatsAndStatusWithLargeText() {
        val plays = listOf(
            PlayedCardSnapshot(PlayerPosition.PLAYER_1, PlayerCard(CardSuit.SPADES, CardRank.SEVEN)),
            PlayedCardSnapshot(PlayerPosition.PLAYER_2, PlayerCard(CardSuit.SPADES, CardRank.EIGHT)),
            PlayedCardSnapshot(PlayerPosition.PLAYER_3, PlayerCard(CardSuit.SPADES, CardRank.NINE)),
            PlayedCardSnapshot(PlayerPosition.PLAYER_0, PlayerCard(CardSuit.SPADES, CardRank.TEN)),
        )
        val active = withTrick(fixture(), plays.take(3))
        val presence = GameRealtimePresence(
            sessionId = active.sessionId,
            players = emptyList(),
            connectionStates = PlayerPosition.entries.map { player ->
                GameRealtimeConnectionState(player, GameRealtimeConnectionStateName.CONNECTED, null, null)
            },
            absences = emptyList(),
            resolutions = emptyList(),
        )
        show(active, fontScale = 1.3f, presence = presence)
        assertHandVisible(active)
        assertPlayedCardsUnobstructed(plays.take(3))
        compose.onNodeWithTag("table-seat-PLAYER_0", useUnmergedTree = true)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "En ligne"))
        compose.onNodeWithText("Pli · 3/4").assertIsDisplayed()
        compose.onNodeWithTag("table-card-PLAYER_0", useUnmergedTree = true).assertDoesNotExist()

        compose.runOnIdle {
            displayedSession.value = withTrick(fixture(PlayerActionMode.MATCH_FINISHED), plays)
        }
        assertPlayedCardsUnobstructed(plays)
        compose.onNodeWithText("Pli · 4/4").assertIsDisplayed()
        compose.onNodeWithTag("match-result-title").assertIsDisplayed().assertTextEquals("Victoire !")
    }


    @Test fun feltTableKeepsFullSeatMarkersAndPresenceReadableInBothThemes() {
        val initial = fixture()
        val presence = reconnectingPresence(initial)
        show(initial, fontScale = 1.3f, presence = presence)
        val hand = compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot()
        for (dark in listOf(false, true)) {
            compose.runOnIdle { tableDarkTheme.value = dark }
            for (viewer in PlayerPosition.entries) {
                val plays = PlayerPosition.entries.filter { it != viewer }.mapIndexed { index, seat ->
                    PlayedCardSnapshot(seat, PlayerCard(CardSuit.SPADES, listOf(CardRank.SEVEN, CardRank.EIGHT, CardRank.NINE)[index]))
                }
                val viewed = forViewer(initial, viewer, null)
                val snapshot = viewed.document.snapshot
                val publicMatch = snapshot.match.publicMatch
                compose.runOnIdle {
                    displayedSession.value = viewed.copy(document = viewed.document.copy(snapshot = snapshot.copy(
                        match = snapshot.match.copy(publicMatch = publicMatch.copy(
                            dealer = viewer, taker = viewer,
                            currentTrick = PublicCurrentTrickSnapshot(viewer, plays),
                        )),
                    )))
                }
                assertPlayedCardsUnobstructed(plays)
                assertSeatTextInsideItsBadge()
                assertEquals(hand, compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot())
                if (viewer == PlayerPosition.PLAYER_0) captureResult(if (dark) "table-felt-dark.png" else "table-felt-light.png")
            }
        }
        compose.runOnIdle { assertTrue(selected.isEmpty()); assertTrue(bids.isEmpty()) }
    }

    @Test fun compactBiddingTableKeepsTurnedCardSeparateFromEverySeatAtLargeText() {
        val initial = fixture(PlayerActionMode.BID)
        show(initial, fontScale = 1.3f)
        val hand = compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot()
        for (viewer in PlayerPosition.entries) {
            val viewed = forViewer(initial, viewer, null)
            val snapshot = viewed.document.snapshot
            compose.runOnIdle {
                displayedSession.value = viewed.copy(document = viewed.document.copy(snapshot = snapshot.copy(
                    match = snapshot.match.copy(publicMatch = snapshot.match.publicMatch.copy(dealer = viewer, biddingPlayer = viewer)),
                )))
            }
            assertSeatTextInsideItsBadge()
            val card = compose.onNodeWithTag("bidding-table-status", useUnmergedTree = true).assertIsDisplayed().getUnclippedBoundsInRoot()
            assertTrue(card.right - card.left >= 53.dp && card.bottom - card.top >= 75.dp)
            for (seat in PlayerPosition.entries) {
                val bounds = compose.onNodeWithTag("table-seat-${seat.name}", useUnmergedTree = true).getUnclippedBoundsInRoot()
                assertTrue("Turned card overlaps a seat: $card / $bounds", card.isDisjointFrom(bounds))
            }
            assertEquals(hand, compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot())
            assertHandVisible(initial)
            if (viewer == PlayerPosition.PLAYER_0) captureResult("table-bidding.png")
        }
        compose.runOnIdle { assertTrue(selected.isEmpty()); assertTrue(bids.isEmpty()) }
    }


    @Test fun soloTrumpContrastStaysReadableForEverySuitAndBothThemes() {
        val initial = withTrick(fixture(), listOf(
            PlayedCardSnapshot(PlayerPosition.PLAYER_1, PlayerCard(CardSuit.SPADES, CardRank.SEVEN)),
            PlayedCardSnapshot(PlayerPosition.PLAYER_2, PlayerCard(CardSuit.SPADES, CardRank.EIGHT)),
            PlayedCardSnapshot(PlayerPosition.PLAYER_3, PlayerCard(CardSuit.SPADES, CardRank.NINE)),
        ))
        displayedSession.value = initial
        val dark = mutableStateOf(false)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AtoutiaTheme(darkTheme = dark.value) {
                    Box(Modifier.requiredSize(640.dp, 320.dp).testTag("test-viewport")) {
                        val session = requireNotNull(displayedSession.value)
                        GameScreen(session = GameViewState(session.revision, session.player, session.document), local = true,
                            onReturnToHome = {}, onPlayCard = { selected.add(it) }, onBiddingAction = { bids.add(it) })
                    }
                }
            }
        }
        val hand = compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot()
        for (night in listOf(false, true)) {
            compose.runOnIdle { dark.value = night }
            val palette = if (night) AtoutiaDarkColors else AtoutiaLightColors
            for (suit in CardSuit.entries.toList() + listOf<CardSuit?>(null)) {
                val snapshot = initial.document.snapshot
                compose.runOnIdle {
                    displayedSession.value = initial.copy(document = initial.document.copy(snapshot = snapshot.copy(
                        match = snapshot.match.copy(publicMatch = snapshot.match.publicMatch.copy(trumpSuit = suit)),
                    )))
                }
                val layouts = mutableListOf<TextLayoutResult>()
                compose.onNodeWithTag("hud-trump").assertIsDisplayed()
                    .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
                val foreground = layouts.single().layoutInput.style.color.luminance()
                val background = AtoutiaClubPalette.background.luminance()
                val ratio = (maxOf(foreground, background) + 0.05f) / (minOf(foreground, background) + 0.05f)
                assertTrue("Trump contrast must reach 4.5:1: $suit / $night / $ratio", ratio >= 4.5f)
                assertCompleteText("hud-trump")
                assertPlayedCardsUnobstructed(requireNotNull(snapshot.match.publicMatch.currentTrick).plays)
                assertEquals(hand, compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot())
                if (suit == CardSuit.CLUBS) captureResult(if (night) "table-solo-dark.png" else "table-solo-light.png")
            }
        }
        compose.runOnIdle { assertTrue(selected.isEmpty()); assertTrue(bids.isEmpty()) }
    }


    @Test fun bidActionsKeepTheirOrderAndLargeTargetsInBothThemesAndBlockDisabledTaps() {
        val player = PlayerPosition.PLAYER_0
        val actions = listOf(
            BiddingActionSnapshot.Pass(player),
            BiddingActionSnapshot.Take(player, CardSuit.DIAMONDS),
            BiddingActionSnapshot.Take(player, CardSuit.HEARTS),
            BiddingActionSnapshot.Take(player, CardSuit.SPADES),
        )
        val tags = listOf("bidding-pass", "bidding-take-DIAMONDS", "bidding-take-HEARTS", "bidding-take-SPADES")
        val enabled = mutableStateOf(true)
        val state = mutableStateOf<GameBiddingUiState>(GameBiddingUiState.Idle)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AtoutiaTheme(darkTheme = tableDarkTheme.value) {
                    Box(Modifier.requiredSize(360.dp, 320.dp).testTag("test-viewport")) {
                        Surface(Modifier.fillMaxSize()) {
                            Box(Modifier.padding(16.dp)) {
                                BiddingPanel(actions, state.value, enabled.value) { bids.add(it) }
                            }
                        }
                    }
                }
            }
        }
        for (dark in listOf(false, true)) {
            compose.runOnIdle { tableDarkTheme.value = dark }
            val viewport = compose.onNodeWithTag("test-viewport").getUnclippedBoundsInRoot()
            val bounds = tags.map { tag ->
                compose.onNodeWithTag(tag).assertIsDisplayed().getUnclippedBoundsInRoot().also {
                    assertTrue("Action target must be at least 48 dp: $tag / $it", it.right - it.left >= 48.dp && it.bottom - it.top >= 48.dp)
                    assertTrue("Action outside viewport: $tag / $it", it.left >= viewport.left && it.right <= viewport.right && it.top >= viewport.top && it.bottom <= viewport.bottom)
                }
            }
            bounds.zipWithNext().forEach { (first, next) -> assertTrue("Engine action order must be preserved", first.bottom <= next.top) }
            captureResult(if (dark) "actions-bid-dark.png" else "actions-bid-light.png")
            tags.forEach { compose.onNodeWithTag(it).performClick() }
        }
        compose.runOnIdle {
            assertEquals(actions + actions, bids)
            enabled.value = false
            state.value = GameBiddingUiState.Submitting
        }
        tags.forEach { compose.onNodeWithTag(it).assertIsNotEnabled().performTouchInput { click() } }
        compose.onNodeWithText("Validation de l’enchère…").assertIsDisplayed()
        compose.runOnIdle { assertEquals(actions + actions, bids); assertTrue(selected.isEmpty()) }
    }

    @Test fun soloHandAccessComesBeforeDetailsAndKeepsTheHandFixed() {
        displayedSession.value = fixture()
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AtoutiaTheme {
                    Box(Modifier.requiredSize(640.dp, 360.dp).testTag("test-viewport")) {
                        val session = requireNotNull(displayedSession.value)
                        GameScreen(session = GameViewState(session.revision, session.player, session.document), local = true,
                            playCardState = submitted.value, onReturnToHome = {}, onPlayCard = { selected.add(it) },
                            onBiddingAction = { bids.add(it) })
                    }
                }
            }
        }
        val hand = compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot()
        val controls = compose.onNodeWithTag("solo-header").getUnclippedBoundsInRoot()
        val button = compose.onNodeWithTag("expand-player-hand").assertIsDisplayed()
        val bounds = button.getUnclippedBoundsInRoot()
        assertTrue("Hand access must be fully visible before any scroll: $bounds / $controls", bounds.top >= controls.top && bounds.bottom <= controls.bottom)
        assertTrue(bounds.bottom - bounds.top >= 48.dp)
        captureResult("solo-actions-first.png")
        button.performClick()
        compose.onNodeWithTag("expanded-hand").assertIsDisplayed()
        compose.onNodeWithTag("expanded-hand-close").assertIsDisplayed().performClick()
        assertEquals(hand, compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot())
        compose.onNodeWithTag("solo-options").performClick()
        compose.onNodeWithTag("contract-role").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Donne 2 · Donneur J2 · Preneur J3").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Donne 2 · Donneur J2 · Preneur J3 · R12").assertDoesNotExist()
        compose.onNodeWithTag("solo-options-close").performClick()
        assertEquals(hand, compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot())
        compose.runOnIdle { submitted.value = GamePlayCardUiState.Submitting }
        compose.onNodeWithTag("expand-player-hand").assertIsNotEnabled().performTouchInput { click() }
        compose.onNodeWithTag("expanded-hand").assertDoesNotExist()
        compose.runOnIdle { submitted.value = GamePlayCardUiState.Idle; displayedSession.value = fixture(PlayerActionMode.BID) }
        compose.onNodeWithTag("expand-player-hand").assertDoesNotExist()
        compose.runOnIdle { displayedSession.value = fixture(PlayerActionMode.MATCH_FINISHED) }
        compose.onNodeWithTag("expand-player-hand").assertDoesNotExist()
        compose.runOnIdle { assertTrue(selected.isEmpty()); assertTrue(bids.isEmpty()) }
    }

    @Test fun soloOptionsAndDealSummaryKeepClubStyleWithFixedCloseAndGuardedNewGame() {
        val summary = PublicDealSummary(1, DealSummaryStatus.CONTRACT_MADE, PlayerPosition.PLAYER_2, CardSuit.SPADES,
            TeamPointsSnapshot(100, 62), TeamPointsSnapshot(100, 62), null, null, 0, 0)
        val initial = withSummary(fixture(), summary)
        val current = mutableStateOf(initial)
        val largeText = mutableStateOf(false)
        var newGames = 0
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, if (largeText.value) 2f else 1.3f)) {
                AtoutiaTheme(darkTheme = largeText.value) {
                    Box(Modifier.requiredSize(if (largeText.value) 640.dp else 820.dp, if (largeText.value) 320.dp else 400.dp).testTag("test-viewport")) {
                        val value = current.value
                        GameScreen(GameViewState(value.revision, value.player, value.document), local = true,
                            playCardState = submitted.value, onPlayCard = { selected.add(it) }, onReturnToHome = {},
                            localBotTitle = "PNJ actuels : ${SoloBotTable.MIXED.label}", localBotDetails = SoloBotTable.MIXED.description,
                            onNewLocalGame = { newGames++ })
                    }
                }
            }
        }
        fun captureDialog(tag: String, name: String) {
            val bitmap = compose.onNodeWithTag(tag).captureToImage().asAndroidBitmap()
            assertEquals(AtoutiaClubPalette.raised.toArgb(), bitmap.getPixel(bitmap.width / 2, 12))
            val directory = File(compose.activity.cacheDir, "visual-qa").also { check(it.exists() || it.mkdirs()) }
            File(directory, name).outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        }
        for ((index, enlarged) in listOf(false, true).withIndex()) {
            compose.runOnIdle { largeText.value = enlarged }
            val hand = compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot()
            compose.onNodeWithTag("solo-options").performClick()
            val titleLayout = mutableListOf<TextLayoutResult>()
            compose.onNodeWithTag("solo-options-title").assertIsDisplayed()
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(titleLayout) }
            assertEquals(if (enlarged) 2f else 1.3f, titleLayout.single().layoutInput.density.fontScale, 0.001f)
            val close = compose.onNodeWithTag("solo-options-close").assertIsDisplayed().getUnclippedBoundsInRoot()
            assertTrue(close.right - close.left >= 48.dp && close.bottom - close.top >= 48.dp)
            compose.onNodeWithTag("contract-role").performScrollTo().assertIsDisplayed().assertTextEquals("Votre équipe prend")
            captureDialog("solo-options-dialog", if (enlarged) "table-options-club-large-text.png" else "table-options-club-wide.png")
            compose.onNodeWithTag("open-deal-summary").performScrollTo().performClick()
            compose.onNodeWithTag("deal-summary-outcome").assertIsDisplayed().assertTextEquals("Votre équipe réussit le contrat")
            val outcomeLayout = mutableListOf<TextLayoutResult>()
            compose.onNodeWithTag("deal-summary-outcome").performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(outcomeLayout) }
            assertEquals(if (enlarged) 2f else 1.3f, outcomeLayout.single().layoutInput.density.fontScale, 0.001f)
            if (!enlarged) captureDialog("deal-summary-dialog", "deal-summary-club.png")
            val summaryClose = compose.onNodeWithTag("close-deal-summary").assertIsDisplayed().getUnclippedBoundsInRoot()
            compose.onNodeWithTag("deal-awarded-own").performScrollTo().assertIsDisplayed().assertTextEquals("Votre équipe : +100")
            assertEquals(summaryClose, compose.onNodeWithTag("close-deal-summary").getUnclippedBoundsInRoot())
            compose.onNodeWithTag("close-deal-summary").performClick()
            compose.onNodeWithTag("solo-deal-details").performScrollTo().assertIsDisplayed().assertTextEquals("Donne 2 · Donneur J2 · Preneur J3")
            compose.onNodeWithTag("solo-bot-details").performScrollTo().assertIsDisplayed()
                .assertTextEquals("Marcel prudent · Éloïse solidaire · Samir audacieux")
            compose.onNodeWithTag("solo-new-game").performScrollTo().assertIsDisplayed()
            if (!enlarged) captureDialog("solo-options-dialog", "table-options-club-players.png")
            assertEquals(close, compose.onNodeWithTag("solo-options-close").assertIsDisplayed().getUnclippedBoundsInRoot())
            compose.runOnIdle { submitted.value = GamePlayCardUiState.Submitting }
            compose.onNodeWithTag("solo-new-game").assertIsNotEnabled().performTouchInput { click() }
            compose.runOnIdle { assertEquals(index, newGames); submitted.value = GamePlayCardUiState.Idle }
            compose.onNodeWithTag("solo-options-close").performClick()
            assertEquals(hand, compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot())
            compose.onNodeWithTag("solo-options").performClick()
            compose.onNodeWithTag("solo-new-game").performScrollTo().performClick()
            compose.onNodeWithTag("solo-options-dialog").assertDoesNotExist()
            compose.runOnIdle { assertEquals(index + 1, newGames); assertTrue(selected.isEmpty()) }
        }
        compose.runOnIdle { current.value = withSummary(fixture(PlayerActionMode.MATCH_FINISHED), summary) }
        compose.onNodeWithTag("solo-options").performClick()
        compose.onNodeWithTag("contract-summary").assertDoesNotExist()
        compose.onNodeWithTag("solo-new-game").assertDoesNotExist()
        compose.onNodeWithTag("solo-options-close").assertIsDisplayed().performClick()
    }

    @Test fun redesignedSoloHasFullBottomCardsAndSeparatePortraitsAtBothSizes() {
        val session = fixture()
        val wide = mutableStateOf(true)
        var homeCalls = 0
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AtoutiaTheme {
                    Box(Modifier.requiredSize(if (wide.value) 820.dp else 640.dp, if (wide.value) 400.dp else 320.dp).testTag("test-viewport")) {
                        GameScreen(GameViewState(session.revision, session.player, session.document), local = true,
                            playCardState = submitted.value, onPlayCard = { selected.add(it) }, onReturnToHome = { homeCalls++ })
                    }
                }
            }
        }
        compose.runOnIdle {
            val bars = androidx.core.view.WindowCompat.getInsetsController(compose.activity.window, compose.activity.window.decorView)
            assertTrue("Dark solo scene needs light system icons", !bars.isAppearanceLightStatusBars && !bars.isAppearanceLightNavigationBars)
        }
        for (roomy in listOf(true, false)) {
            compose.runOnIdle { wide.value = roomy }
            assertHandVisible(session)
            val table = compose.onNodeWithTag("belote-table").getUnclippedBoundsInRoot()
            val rail = compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot()
            assertTrue("The entire hand belongs below the table", rail.top >= table.bottom)
            val cards = session.document.snapshot.match.hand.map { cardNode(it).getUnclippedBoundsInRoot() }
            cards.forEach { assertTrue(it.right - it.left >= 53.dp && it.bottom - it.top >= 75.dp) }
            cards.sortedBy { it.left }.zipWithNext().forEach { (a, b) -> assertTrue("Card targets must not overlap", a.right <= b.left) }
            for (player in listOf(PlayerPosition.PLAYER_1, PlayerPosition.PLAYER_2, PlayerPosition.PLAYER_3))
                compose.onNodeWithTag("table-seat-${player.name}", useUnmergedTree = true).assertIsDisplayed()
            for (tag in listOf("hud-own-score-label", "hud-opponent-score-label", "hud-own-score", "hud-opponent-score", "hud-trump", "hud-target")) assertCompleteText(tag)
            captureResult(if (roomy) "solo-redesign-wide.png" else "solo-redesign-compact.png")
        }
        val before = compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot()
        compose.onNodeWithTag("solo-options").performClick()
        compose.onNodeWithTag("solo-options-close").performClick()
        assertEquals(before, compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot())
        compose.runOnIdle { assertTrue(selected.isEmpty()); submitted.value = GamePlayCardUiState.Submitting }
        compose.onNodeWithTag("solo-home").assertIsNotEnabled().performTouchInput { click() }
        compose.onNodeWithTag("solo-options").assertIsNotEnabled().performTouchInput { click() }
        compose.runOnIdle { assertEquals(0, homeCalls); submitted.value = GamePlayCardUiState.Idle }
        for (card in session.document.snapshot.match.hand) cardNode(card).performTouchInput { click() }
        compose.runOnIdle { assertEquals(session.document.snapshot.actions.legalCards, selected) }
    }

    @Test fun soloGroupsColoursWithoutChangingLegalCardsOrTheSubmittedIdentity() {
        val original = java.util.Collections.unmodifiableList(listOf(
            PlayerCard(CardSuit.SPADES, CardRank.SEVEN), PlayerCard(CardSuit.DIAMONDS, CardRank.ACE),
            PlayerCard(CardSuit.CLUBS, CardRank.KING), PlayerCard(CardSuit.HEARTS, CardRank.TEN),
            PlayerCard(CardSuit.SPADES, CardRank.ACE), PlayerCard(CardSuit.DIAMONDS, CardRank.SEVEN),
            PlayerCard(CardSuit.HEARTS, CardRank.QUEEN), PlayerCard(CardSuit.CLUBS, CardRank.EIGHT),
        ))
        val originalCopy = original.toList()
        val legal = listOf(original[3], original[5])
        val base = fixture()
        val snapshot = base.document.snapshot
        fun state(bidding: Boolean, trump: CardSuit?): PlayerGameSession = base.copy(document = base.document.copy(snapshot = snapshot.copy(
            match = snapshot.match.copy(hand = if (bidding) original.take(5) else original, legalCards = if (bidding) emptyList() else legal,
                publicMatch = snapshot.match.publicMatch.copy(phase = if (bidding) DealPhase.BIDDING else DealPhase.PLAYING,
                    trumpSuit = trump, biddingPlayer = if (bidding) base.player else null,
                    taker = if (bidding) null else snapshot.match.publicMatch.taker,
                    currentTrick = if (bidding) null else PublicCurrentTrickSnapshot(base.player, emptyList()))),
            actions = snapshot.actions.copy(mode = if (bidding) PlayerActionMode.BID else PlayerActionMode.PLAY_CARD,
                legalCards = if (bidding) emptyList() else legal, biddingActions = emptyList()),
        )))
        val current = mutableStateOf(state(true, null))
        val wide = mutableStateOf(true)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AtoutiaTheme {
                    Box(Modifier.requiredSize(if (wide.value) 820.dp else 640.dp, if (wide.value) 400.dp else 320.dp).testTag("test-viewport")) {
                        val value = current.value
                        GameScreen(GameViewState(value.revision, value.player, value.document), local = true,
                            playCardState = submitted.value, onPlayCard = { selected.add(it) }, onReturnToHome = {})
                    }
                }
            }
        }
        fun assertVisualOrder(expected: List<PlayerCard>) {
            assertHandVisible(current.value)
            val visual = current.value.document.snapshot.match.hand.sortedBy { cardNode(it).getUnclippedBoundsInRoot().left }
            assertEquals(expected, visual)
            assertEquals(originalCopy, original)
            assertEquals(if (current.value.document.snapshot.actions.mode == PlayerActionMode.BID) emptyList<PlayerCard>() else legal,
                current.value.document.snapshot.actions.legalCards)
        }
        assertVisualOrder(listOf(original[0], original[4], original[3], original[2], original[1]))
        compose.onNodeWithTag("expand-player-hand").assertDoesNotExist()
        val expected = listOf(original[3], original[6], original[0], original[4], original[2], original[7], original[1], original[5])
        for (roomy in listOf(true, false)) {
            compose.runOnIdle { wide.value = roomy; current.value = state(false, CardSuit.HEARTS) }
            assertVisualOrder(expected)
            captureResult(if (roomy) "hand-grouped-wide.png" else "hand-grouped-compact.png")
            cardNode(original[0]).assertIsNotEnabled().performTouchInput { click() }
            compose.onNodeWithTag("expand-player-hand").performClick()
            compose.onNodeWithTag("expanded-${original[3].rank.name}-${original[3].suit.name}").assertIsDisplayed()
            val grid = compose.onNodeWithTag("expanded-hand-grid")
            // The first row of the enlarged hand follows the rail; lower rows remain reachable.
            val first = expected.take(4).map { card -> compose.onNodeWithTag("expanded-${card.rank.name}-${card.suit.name}")
                .assertIsDisplayed().getUnclippedBoundsInRoot() }
            first.zipWithNext().forEach { (left, right) -> assertTrue(left.left < right.left) }
            if (roomy) {
                compose.waitForIdle()
                val directory = File(compose.activity.cacheDir, "visual-qa").also { check(it.exists() || it.mkdirs()) }
                val bitmap = compose.onNodeWithTag("expanded-hand").captureToImage().asAndroidBitmap()
                File(directory, "hand-grouped-expanded.png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            }
            val target = original[5]
            grid.performScrollToNode(hasTestTag("expanded-${target.rank.name}-${target.suit.name}"))
            compose.onNodeWithTag("expanded-${target.rank.name}-${target.suit.name}").performClick()
            compose.onNodeWithTag("expanded-hand").assertDoesNotExist()
            compose.runOnIdle {
                assertEquals(if (roomy) 1 else 2, selected.size)
                org.junit.Assert.assertSame(target, selected.last())
            }
        }
        compose.runOnIdle { submitted.value = GamePlayCardUiState.Submitting }
        cardNode(original[3]).performTouchInput { click() }
        compose.runOnIdle { assertEquals(2, selected.size); assertEquals(originalCopy, original) }
    }

    @Test fun soloExpandedHandUsesClubColoursAndCentersSmallHandsWhileKeepingLiveActionsSafe() {
        val base = fixture()
        val snapshot = base.document.snapshot
        val original = snapshot.match.hand
        val cards = listOf(original[2], original[5], original[0], original[1], original[3], original[4], original[6], original[7])
        fun state(count: Int, playing: Boolean) = base.copy(document = base.document.copy(snapshot = snapshot.copy(
            match = snapshot.match.copy(hand = cards.take(count), legalCards = if (playing) listOf(cards[0]) else emptyList(),
                publicMatch = snapshot.match.publicMatch.copy(currentTrick = PublicCurrentTrickSnapshot(
                    if (playing) base.player else PlayerPosition.PLAYER_1, emptyList()))),
            actions = snapshot.actions.copy(mode = if (playing) PlayerActionMode.PLAY_CARD else PlayerActionMode.WAIT,
                legalCards = if (playing) listOf(cards[0]) else emptyList()),
        )))
        val current = mutableStateOf(state(1, true))
        val wide = mutableStateOf(false)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AtoutiaTheme(darkTheme = false) {
                    Box(Modifier.requiredSize(if (wide.value) 820.dp else 640.dp, if (wide.value) 400.dp else 320.dp).testTag("test-viewport")) {
                        val value = current.value
                        GameScreen(GameViewState(value.revision, value.player, value.document), local = true,
                            playCardState = submitted.value, onPlayCard = { selected.add(it) }, onReturnToHome = {})
                    }
                }
            }
        }
        for ((index, count) in listOf(1, 2, 4, 8).withIndex()) {
            compose.runOnIdle { wide.value = count == 2 || count == 8; current.value = state(count, true) }
            compose.onNodeWithTag("expand-player-hand").performClick()
            compose.onNodeWithTag("expanded-hand-count").assertIsDisplayed().assertTextEquals("$count ${if (count == 1) "carte" else "cartes"}")
            val close = compose.onNodeWithTag("expanded-hand-close").assertIsDisplayed().getUnclippedBoundsInRoot()
            assertTrue(close.bottom - close.top >= 48.dp && close.right - close.left >= 48.dp)
            compose.waitForIdle()
            val bitmap = compose.onNodeWithTag("expanded-hand").captureToImage().asAndroidBitmap()
            assertEquals("Club dialog stays dark even under the light system theme", AtoutiaClubPalette.raised.toArgb(), bitmap.getPixel(bitmap.width / 2, 12))
            if (count <= 4) {
                val grid = compose.onNodeWithTag("expanded-hand-grid").getUnclippedBoundsInRoot()
                val positions = cards.take(count).map { card -> compose.onNodeWithTag("expanded-${card.rank.name}-${card.suit.name}")
                    .assertIsDisplayed().getUnclippedBoundsInRoot() }
                val centerX = (positions.minOf { it.left } + positions.maxOf { it.right }) / 2
                val centerY = (positions.minOf { it.top } + positions.maxOf { it.bottom }) / 2
                assertTrue("Small hand is horizontally centered", kotlin.math.abs((centerX - (grid.left + grid.right) / 2).value) <= 2f)
                assertTrue("Small hand is vertically centered", kotlin.math.abs((centerY - (grid.top + grid.bottom) / 2).value) <= 2f)
                positions.forEach { assertTrue(it.left >= grid.left && it.right <= grid.right && it.top >= grid.top && it.bottom <= grid.bottom) }
            }
            if (count == 1 || count == 2) {
                val directory = File(compose.activity.cacheDir, "visual-qa").also { check(it.exists() || it.mkdirs()) }
                File(directory, if (count == 1) "hand-club-single.png" else "hand-club-pair.png").outputStream().use {
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
            }
            compose.runOnIdle { current.value = state(count, false) }
            compose.onNodeWithText("En attente de votre prochain tour.").assertIsDisplayed()
            val target = "expanded-${cards[0].rank.name}-${cards[0].suit.name}"
            compose.onNodeWithTag("expanded-hand-grid").performScrollToNode(hasTestTag(target))
            compose.onNodeWithTag(target).assertHasNoClickAction().performTouchInput { click() }
            compose.runOnIdle { assertEquals(index, selected.size); current.value = state(count, true); submitted.value = GamePlayCardUiState.Submitting }
            compose.onNodeWithTag(target).assertIsNotEnabled().performTouchInput { click() }
            compose.runOnIdle { assertEquals(index, selected.size); submitted.value = GamePlayCardUiState.Idle }
            compose.onNodeWithText("Choisissez une carte autorisée.").assertIsDisplayed()
            compose.onNodeWithTag("expanded-hand-grid").performScrollToNode(hasTestTag(target))
            assertEquals(close, compose.onNodeWithTag("expanded-hand-close").assertIsDisplayed().getUnclippedBoundsInRoot())
            compose.onNodeWithTag(target).performClick()
            compose.onNodeWithTag("expanded-hand").assertDoesNotExist()
            compose.runOnIdle { assertEquals(index + 1, selected.size); org.junit.Assert.assertSame(cards[0], selected.last()) }
        }
    }

    @Test fun redesignedSoloShowsEveryBidWithoutScrollingAndBlocksBusyActions() {
        val session = fixture(PlayerActionMode.BID)
        val state = mutableStateOf<GameBiddingUiState>(GameBiddingUiState.Idle)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AtoutiaTheme {
                    Box(Modifier.requiredSize(640.dp, 320.dp).testTag("test-viewport")) {
                        GameScreen(GameViewState(session.revision, session.player, session.document), local = true,
                            biddingState = state.value, onBiddingAction = { bids.add(it) }, onReturnToHome = {})
                    }
                }
            }
        }
        val viewport = compose.onNodeWithTag("test-viewport").getUnclippedBoundsInRoot()
        val hand = compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot()
        val tags = listOf("bidding-take-DIAMONDS", "bidding-take-HEARTS", "bidding-take-SPADES", "bidding-pass")
        val bounds = tags.map { tag ->
            val node = compose.onNodeWithTag(tag).assertIsDisplayed()
            node.getUnclippedBoundsInRoot().also {
                assertTrue(it.bottom - it.top >= 48.dp && it.right - it.left >= 48.dp)
                assertTrue("Bid fully inside viewport", it.top >= viewport.top && it.bottom <= hand.top && it.left >= viewport.left && it.right <= viewport.right)
            }
        }
        bounds.forEachIndexed { i, a -> bounds.drop(i + 1).forEach { b -> assertTrue(a.isDisjointFrom(b)) } }
        captureResult("solo-redesign-bidding.png")
        tags.forEach { compose.onNodeWithTag(it).performClick() }
        compose.runOnIdle { assertEquals(session.document.snapshot.actions.biddingActions, bids); state.value = GameBiddingUiState.Submitting }
        tags.forEach { compose.onNodeWithTag(it).assertIsNotEnabled().performTouchInput { click() } }
        compose.runOnIdle { assertEquals(4, bids.size); assertTrue(selected.isEmpty()) }
        assertEquals(hand, compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot())
    }

    @Test fun redesignedSoloResultKeepsAuthoritativeScoresAndReplayReachable() {
        displayedSession.value = fixture(PlayerActionMode.MATCH_FINISHED)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AtoutiaTheme {
                    Box(Modifier.requiredSize(640.dp, 320.dp).testTag("test-viewport")) {
                        val session = requireNotNull(displayedSession.value)
                        GameScreen(GameViewState(session.revision, session.player, session.document), local = true,
                            onReplay = { replays++ }, onHome = { homes++ }, onHistory = { histories++ })
                    }
                }
            }
        }
        compose.onNodeWithTag("player-hand").assertDoesNotExist()
        compose.onNodeWithTag("expand-player-hand").assertDoesNotExist()
        for (winner in MatchTeam.entries) {
            compose.runOnIdle {
                val session = requireNotNull(displayedSession.value)
                val snapshot = session.document.snapshot
                displayedSession.value = session.copy(document = session.document.copy(snapshot = snapshot.copy(
                    match = snapshot.match.copy(publicMatch = snapshot.match.publicMatch.copy(
                        score = snapshot.match.publicMatch.score.copy(winner = winner, scores = TeamPointsSnapshot(1042, 837)))))))
            }
            compose.onNodeWithTag("match-result-title").assertTextEquals(if (winner == MatchTeam.TEAM_0) "Victoire !" else "Défaite")
            compose.onNodeWithTag("hud-own-score", useUnmergedTree = true).assertTextEquals("1042")
            compose.onNodeWithTag("hud-opponent-score", useUnmergedTree = true).assertTextEquals("837")
            compose.onNodeWithTag("match-replay").assertIsDisplayed().performClick()
        }
        captureResult("solo-redesign-result.png")
        compose.onNodeWithText("Historique").performScrollTo().performClick()
        compose.onNodeWithText("Accueil").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(2, replays); assertEquals(1, histories); assertEquals(1, homes) }
    }

    private fun assertSeatTextInsideItsBadge() {
        val table = compose.onNodeWithTag("belote-table").getUnclippedBoundsInRoot()
        val seats = PlayerPosition.entries.map { seat ->
            val badge = compose.onNodeWithTag("table-seat-${seat.name}", useUnmergedTree = true).assertIsDisplayed().getUnclippedBoundsInRoot()
            assertTrue("Seat outside table: $badge / $table", badge.left >= table.left && badge.right <= table.right && badge.top >= table.top && badge.bottom <= table.bottom)
            for (prefix in listOf("table-role", "table-markers", "table-connection")) {
                val tag = "$prefix-${seat.name}"
                if (compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isEmpty()) continue
                val node = compose.onNodeWithTag(tag, useUnmergedTree = true).assertIsDisplayed()
                val layouts = mutableListOf<TextLayoutResult>()
                node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
                val layout = layouts.single()
                assertTrue("Seat text must be complete: $tag / $layout", !layout.didOverflowHeight &&
                    layout.getLineEnd(layout.lineCount - 1) == layout.layoutInput.text.length &&
                    (0 until layout.lineCount).all { !layout.isLineEllipsized(it) && layout.getLineLeft(it) >= -0.5f && layout.getLineRight(it) <= layout.size.width + 0.5f })
                val bounds = node.getUnclippedBoundsInRoot()
                assertTrue("Text outside its badge: $tag / $bounds / $badge", bounds.left >= badge.left && bounds.right <= badge.right && bounds.top >= badge.top && bounds.bottom <= badge.bottom)
            }
            badge
        }
        seats.forEachIndexed { index, seat ->
            for (other in seats.drop(index + 1)) assertTrue("Seats overlap: $seat / $other", seat.isDisjointFrom(other))
        }
    }

    private fun withTrick(session: PlayerGameSession, plays: List<PlayedCardSnapshot>): PlayerGameSession {
        val snapshot = session.document.snapshot
        return session.copy(document = session.document.copy(snapshot = snapshot.copy(
            match = snapshot.match.copy(publicMatch = snapshot.match.publicMatch.copy(
                currentTrick = PublicCurrentTrickSnapshot(session.player, plays),
            )),
        )))
    }

    private fun assertPlayedCardsUnobstructed(plays: List<PlayedCardSnapshot>) {
        fun bounds(tag: String): DpRect {
            val node = compose.onNodeWithTag(tag, useUnmergedTree = true)
            try {
                node.assertIsDisplayed()
            } catch (failure: AssertionError) {
                throw AssertionError("$tag / ${node.getUnclippedBoundsInRoot()}\n" +
                    compose.onRoot(useUnmergedTree = true).printToString(), failure)
            }
            return node.getUnclippedBoundsInRoot()
        }

        val table = bounds("belote-table")
        val cards = plays.map { bounds("table-card-${it.player.name}") }
        val seats = PlayerPosition.entries.map { bounds("table-seat-${it.name}") }
        val status = bounds("table-trick-status")
        cards.forEachIndexed { index, card ->
            assertTrue("Card outside table: $card / $table",
                card.left >= table.left && card.right <= table.right &&
                    card.top >= table.top && card.bottom <= table.bottom)
            assertTrue("Card must retain its full size: $card", card.right - card.left >= 53.dp && card.bottom - card.top >= 75.dp)
            for (other in cards.drop(index + 1) + seats + status) {
                assertTrue("Card overlaps another element: $card / $other", card.isDisjointFrom(other))
            }
        }
    }

    private fun DpRect.isDisjointFrom(other: DpRect) =
        right <= other.left || left >= other.right || bottom <= other.top || top >= other.bottom

    @Test fun tapsOnExposedCardIndicesNeverPlayAnOverlappingNeighbor() {
        val session = fixture()
        show(session, fontScale = 1.3f)
        assertHandVisible(session)
        val expected = mutableListOf<PlayerCard>()
        for (card in session.document.snapshot.match.hand) {
            cardNode(card).performTouchInput { click(Offset(8.dp.toPx(), 28.dp.toPx())) }
            if (card in session.document.snapshot.actions.legalCards) expected.add(card)
            compose.runOnIdle { assertEquals("Tap must belong to $card", expected, selected) }
        }
        compose.runOnIdle { submitted.value = GamePlayCardUiState.Submitting }
        val legal = session.document.snapshot.actions.legalCards.first()
        cardNode(legal).performTouchInput { click(Offset(8.dp.toPx(), 28.dp.toPx())) }
        compose.runOnIdle { assertEquals(expected, selected) }
    }

    @Test fun expandedHandShowsLargeCardsAndSubmitsOnlyTheChosenLegalCard() {
        val session = fixture()
        show(session, fontScale = 1.3f)
        compose.onNodeWithTag("expand-player-hand").performScrollTo().performClick()
        compose.onNodeWithTag("expanded-hand").assertIsDisplayed()
        compose.waitForIdle()
        val directory = File(compose.activity.cacheDir, "visual-qa").also { check(it.exists() || it.mkdirs()) }
        val bitmap = compose.onNodeWithTag("expanded-hand").captureToImage().asAndroidBitmap()
        File(directory, "hand-expanded.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
        val hand = session.document.snapshot.match.hand
        val grid = compose.onNodeWithTag("expanded-hand-grid")
        grid.performScrollToIndex(hand.lastIndex)
        compose.onNodeWithTag("expanded-${hand.last().rank.name}-${hand.last().suit.name}")
            .assertIsDisplayed()
        grid.performScrollToIndex(0)
        val unavailable = hand.first()
        compose.onNodeWithTag("expanded-${unavailable.rank.name}-${unavailable.suit.name}")
            .assertHasNoClickAction().performTouchInput { click() }
        compose.runOnIdle { assertTrue(selected.isEmpty()) }
        val legal = session.document.snapshot.actions.legalCards.first()
        grid.performScrollToIndex(hand.indexOf(legal))
        compose.onNodeWithTag("expanded-${legal.rank.name}-${legal.suit.name}")
            .assertIsDisplayed().performClick()
        compose.onNodeWithTag("expanded-hand").assertDoesNotExist()
        compose.runOnIdle { assertEquals(listOf(legal), selected); submitted.value = GamePlayCardUiState.Submitting }
        compose.onNodeWithTag("expand-player-hand").assertIsNotEnabled()
    }

    @Test fun threeRemainingCardsUseAvailableSpaceWithoutOverlapping() {
        val initial = fixture()
        val snapshot = initial.document.snapshot
        val hand = snapshot.match.hand.takeLast(3)
        val legal = snapshot.actions.legalCards.filter { it in hand }
        val session = initial.copy(document = initial.document.copy(snapshot = snapshot.copy(
            match = snapshot.match.copy(hand = hand, legalCards = legal),
            actions = snapshot.actions.copy(legalCards = legal),
        )))
        show(session, fontScale = 1.3f)
        assertHandVisible(session)
        val bounds = hand.map { cardNode(it).getUnclippedBoundsInRoot() }
        bounds.zipWithNext().forEach { (left, right) ->
            assertTrue("Remaining cards overlap: $left / $right", left.right <= right.left)
        }
    }

    @Test fun updatedSnapshotRemovesPlayedCardAndKeepsRemainingCardsPlayable() {
        val initial = fixture()
        val played = initial.document.snapshot.actions.legalCards.first()
        val snapshot = initial.document.snapshot
        val remaining = snapshot.match.hand.filter { it != played }
        val legal = snapshot.actions.legalCards.filter { it != played }
        // Next local turn after the other three players: the server supplies seven cards.
        val next = initial.copy(revision = initial.revision + 4, document = initial.document.copy(
            snapshot = snapshot.copy(
                match = snapshot.match.copy(hand = remaining, legalCards = legal,
                    publicMatch = snapshot.match.publicMatch.copy(currentTrick =
                        PublicCurrentTrickSnapshot(initial.player, emptyList()))),
                actions = snapshot.actions.copy(legalCards = legal),
            ),
        ))
        show(initial)
        cardNode(played).performTouchInput { click(Offset(8.dp.toPx(), 28.dp.toPx())) }
        compose.runOnIdle { displayedSession.value = next }
        cardNode(played).assertDoesNotExist()
        assertHandVisible(next)
        cardNode(legal.first()).performTouchInput { click(Offset(8.dp.toPx(), 28.dp.toPx())) }
        compose.runOnIdle { assertEquals(listOf(played, legal.first()), selected) }
    }

    @Test fun scrollingBidsDoesNotMoveTheHandAndPassRemainsReachable() {
        val session = fixture(PlayerActionMode.BID)
        show(session)
        assertHandVisible(session)
        val before = compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot()
        compose.onNodeWithText("Passer").performScrollTo().assertIsDisplayed().performClick()
        val after = compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot()
        assertEquals(before, after)
        assertHandVisible(session)
        compose.runOnIdle {
            assertEquals(listOf(BiddingActionSnapshot.Pass(PlayerPosition.PLAYER_0)), bids)
        }
    }

    @Test fun soloBidIsFullyVisibleBeforeScrollAndPassKeepsTheHandFixed() {
        val session = withSummary(fixture(PlayerActionMode.BID), PublicDealSummary(1, DealSummaryStatus.CONTRACT_MADE,
            PlayerPosition.PLAYER_2, CardSuit.SPADES, TeamPointsSnapshot(100, 62), TeamPointsSnapshot(100, 62), null, null, 0, 0))
        val bidsState = mutableStateOf<GameBiddingUiState>(GameBiddingUiState.Idle)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AtoutiaTheme {
                    Box(Modifier.requiredSize(640.dp, 360.dp).testTag("test-viewport")) {
                        GameScreen(
                            session = GameViewState(session.revision, session.player, session.document),
                            biddingState = bidsState.value,
                            local = true,
                            onBiddingAction = { bids.add(it) },
                            onReturnToHome = {},
                        )
                    }
                }
            }
        }
        assertHandVisible(session)
        val viewport = compose.onNodeWithTag("test-viewport").getUnclippedBoundsInRoot()
        val take = compose.onNodeWithText("Prendre à carreau")
        take.assertIsDisplayed()
        val bounds = take.getUnclippedBoundsInRoot()
        val controls = compose.onNodeWithTag("solo-bidding-controls").getUnclippedBoundsInRoot()
        assertTrue("First bid must be fully visible before scrolling: $bounds / $controls / $viewport",
            bounds.top >= controls.top && bounds.bottom <= controls.bottom &&
                bounds.left >= viewport.left && bounds.right <= viewport.right)
        take.performClick()
        compose.runOnIdle {
            assertEquals(listOf(BiddingActionSnapshot.Take(session.player, CardSuit.DIAMONDS)), bids)
            bidsState.value = GameBiddingUiState.Submitting
        }
        take.assertIsNotEnabled()
        compose.runOnIdle { bidsState.value = GameBiddingUiState.Idle }
        val before = compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot()
        compose.onNodeWithText("Passer").assertIsDisplayed().performClick()
        assertEquals(before, compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot())
        assertHandVisible(session)
        compose.runOnIdle { assertEquals(BiddingActionSnapshot.Pass(session.player), bids.last()) }
    }

    @Test fun completedMatchHidesHandAndKeepsReplayReachable() {
        submitted.value = GamePlayCardUiState.Failed("Ancienne erreur de carte")
        show(fixture(PlayerActionMode.MATCH_FINISHED))
        compose.onNodeWithTag("player-hand").assertDoesNotExist()
        compose.onNodeWithText("Ancienne erreur de carte").assertDoesNotExist()
        compose.onNodeWithText("Rejouer").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, replays) }
        compose.onNodeWithText("Historique").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithText("Accueil").performScrollTo().assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, histories); assertEquals(1, homes) }
    }

    @Test fun finishedResultUsesEachPlayersOwnTeamAndHidesStalePresence() {
        val initial = fixture(PlayerActionMode.MATCH_FINISHED)
        sync.value = GameSyncState(connection = GameRealtimeStatus.RECONNECTING)
        show(initial, fontScale = 1.3f, presence = reconnectingPresence(initial))
        for (winner in MatchTeam.entries) for (player in PlayerPosition.entries) {
            val team0 = player == PlayerPosition.PLAYER_0 || player == PlayerPosition.PLAYER_2
            val won = (winner == MatchTeam.TEAM_0) == team0
            compose.runOnIdle { displayedSession.value = forViewer(initial, player, winner) }
            compose.onNodeWithTag("match-result-title").performScrollTo()
                .assertIsDisplayed().assertTextEquals(if (won) "Victoire !" else "Défaite")
            compose.onNodeWithTag("result-own-score", useUnmergedTree = true)
                .assertIsDisplayed().assertTextEquals(if (won) "1120" else "980")
            compose.onNodeWithTag("result-opponent-score", useUnmergedTree = true)
                .assertIsDisplayed().assertTextEquals(if (won) "980" else "1120")
            for (tag in listOf("result-own-score", "result-opponent-score")) {
                val layouts = mutableListOf<TextLayoutResult>()
                val label = compose.onNodeWithTag("$tag-label", useUnmergedTree = true).assertIsDisplayed()
                label.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
                assertTrue("Score label must be complete on one line", layouts.single().lineCount == 1 && !layouts.single().hasVisualOverflow)
                val points = compose.onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()
                val controls = compose.onNodeWithTag("game-secondary-controls").getUnclippedBoundsInRoot()
                assertTrue("Score must be fully visible: $points / $controls", points.top >= controls.top && points.bottom <= controls.bottom)
            }
            compose.onNodeWithText("Reconnexion").assertDoesNotExist()
            compose.onNodeWithText("Reconnexion…").assertDoesNotExist()
            compose.onNodeWithText("Réessayer").assertDoesNotExist()
            compose.onNodeWithText("En direct").assertDoesNotExist()
            PlayerPosition.entries.forEach { seat ->
                compose.onNodeWithTag("table-seat-${seat.name}", useUnmergedTree = true)
                    .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription))
            }
            // The primary action is completely visible at 640 x 320 dp / text 1.3.
            val replay = compose.onNodeWithTag("match-replay").assertIsDisplayed().getUnclippedBoundsInRoot()
            val viewport = compose.onNodeWithTag("test-viewport").getUnclippedBoundsInRoot()
            val controls = compose.onNodeWithTag("game-secondary-controls").getUnclippedBoundsInRoot()
            assertTrue("Replay must remain fully visible: $replay / $controls / $viewport",
                replay.top >= controls.bottom &&
                    replay.left >= viewport.left && replay.right <= viewport.right &&
                    replay.top >= viewport.top && replay.bottom <= viewport.bottom && replay.bottom - replay.top >= 48.dp)
            if (winner == MatchTeam.TEAM_0 && player in listOf(PlayerPosition.PLAYER_0, PlayerPosition.PLAYER_1)) {
                captureResult(if (won) "result-win.png" else "result-loss.png")
            }
        }
    }

    @Test fun missingWinnerNeverInfersAVictoryFromTheScore() {
        val initial = fixture(PlayerActionMode.MATCH_FINISHED)
        show(forViewer(initial, PlayerPosition.PLAYER_0, null))
        compose.onNodeWithTag("match-result-title").assertIsDisplayed().assertTextEquals("Résultat final")
        compose.onNodeWithText("Victoire !").assertDoesNotExist()
        compose.onNodeWithText("Défaite").assertDoesNotExist()
    }

    @Test fun forfeitUsesTheAuthoritativeWinnerWithoutInventingATargetScore() {
        val active = fixture()
        val adjudication = GameRealtimeAdjudicationEvent(active.sessionId,
            GameRealtimeAdjudication.Forfeit(PlayerPosition.PLAYER_0, MatchTeam.TEAM_0, MatchTeam.TEAM_1, 1000L))
        show(active, fontScale = 1.3f, presence = reconnectingPresence(active), adjudication = adjudication)
        compose.onNodeWithTag("contract-summary").assertDoesNotExist()
        compose.onNodeWithText("Défaite").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Votre équipe perd par forfait.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Reconnexion").assertDoesNotExist()
        compose.onNodeWithText("À jouer", substring = true).assertDoesNotExist()
        compose.onNodeWithTag("player-hand").assertDoesNotExist()
        compose.onNodeWithTag("result-own-score", useUnmergedTree = true).assertDoesNotExist()
        compose.runOnIdle { displayedSession.value = forViewer(active, PlayerPosition.PLAYER_1, null) }
        compose.onNodeWithText("Victoire !").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("L’équipe adverse perd par forfait.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Rejouer").assertIsDisplayed()
    }

    private fun forViewer(session: PlayerGameSession, player: PlayerPosition, winner: MatchTeam?): PlayerGameSession {
        val snapshot = session.document.snapshot
        val publicMatch = snapshot.match.publicMatch
        val points = if (winner == MatchTeam.TEAM_1) TeamPointsSnapshot(publicMatch.score.scores.team1, publicMatch.score.scores.team0) else publicMatch.score.scores
        return session.copy(player = player, document = session.document.copy(snapshot = snapshot.copy(
            match = snapshot.match.copy(player = player, publicMatch = publicMatch.copy(score = publicMatch.score.copy(
                scores = points, winner = winner,
            ))), actions = snapshot.actions.copy(player = player),
        )))
    }

    private fun reconnectingPresence(session: PlayerGameSession) = GameRealtimePresence(
        sessionId = session.sessionId, players = emptyList(),
        connectionStates = PlayerPosition.entries.map {
            GameRealtimeConnectionState(it, GameRealtimeConnectionStateName.RECONNECTING, 1000L, 2000L)
        }, absences = emptyList(), resolutions = emptyList(),
    )

    private fun captureResult(name: String) {
        compose.waitForIdle()
        val directory = File(compose.activity.cacheDir, "visual-qa").also { check(it.exists() || it.mkdirs()) }
        val bitmap = compose.onNodeWithTag("test-viewport").captureToImage().asAndroidBitmap()
        File(directory, name).outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    @Test fun healthySyncHasNoPermanentRefreshButton() {
        val session = fixture()
        show(session)
        compose.onNodeWithText("En direct").assertIsDisplayed()
        compose.onNodeWithText("Actualiser la partie").assertDoesNotExist()
        compose.onNodeWithText("Réessayer").assertDoesNotExist()
        assertHandVisible(session)
    }

    @Test fun retryAppearsOnErrorAndIsDisabledDuringRefreshOrCommand() {
        val session = fixture()
        sync.value = GameSyncState(connection = GameRealtimeStatus.CONNECTED, refreshFailed = true)
        show(session)
        compose.onNodeWithText("Réessayer").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(1, retries)
            sync.value = sync.value.copy(refreshing = true)
        }
        compose.onNodeWithText("Réessayer").assertIsNotEnabled()
        compose.runOnIdle {
            sync.value = sync.value.copy(refreshing = false)
            submitted.value = GamePlayCardUiState.Submitting
        }
        compose.onNodeWithText("Réessayer").assertIsNotEnabled()
        assertHandVisible(session)
        compose.runOnIdle {
            submitted.value = GamePlayCardUiState.Idle
            sync.value = GameSyncState(connection = GameRealtimeStatus.CONNECTED)
        }
        compose.onNodeWithText("Réessayer").assertDoesNotExist()
    }

    @Test fun reconnectAndRecoveryKeepTheHandInItsFixedArea() {
        val session = fixture(PlayerActionMode.BID)
        show(session)
        val before = compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot()
        compose.onNodeWithText("Passer").performScrollTo().assertIsDisplayed()
        compose.runOnIdle { sync.value = GameSyncState(connection = GameRealtimeStatus.RECONNECTING) }
        compose.onNodeWithText("Reconnexion…").assertIsDisplayed()
        compose.onNodeWithText("Réessayer").performScrollTo().assertIsDisplayed()
        assertHandVisible(session)
        compose.runOnIdle { sync.value = GameSyncState(connection = GameRealtimeStatus.CONNECTED) }
        compose.onNodeWithText("Réessayer").assertDoesNotExist()
        compose.onNodeWithText("En direct").assertIsDisplayed()
        assertEquals(before, compose.onNodeWithTag("player-hand").getUnclippedBoundsInRoot())
    }

    private fun cardNode(card: PlayerCard) = compose.onNodeWithTag(
        "hand-${card.rank.name}-${card.suit.name}", useUnmergedTree = true,
    )

    private fun assertHandVisible(session: PlayerGameSession) {
        val viewport = compose.onNodeWithTag("test-viewport").getUnclippedBoundsInRoot()
        val hand = compose.onNodeWithTag("player-hand")
        try {
            hand.assertIsDisplayed()
        } catch (failure: AssertionError) {
            val landscape = compose.onAllNodesWithTag("game-landscape-layout").fetchSemanticsNodes().size
            val stacked = compose.onAllNodesWithTag("game-stacked-layout").fetchSemanticsNodes().size
            throw AssertionError(
                "viewport=$viewport hand=${hand.getUnclippedBoundsInRoot()} " +
                    "landscape=$landscape stacked=$stacked\n" +
                    compose.onRoot(useUnmergedTree = true).printToString(), failure,
            )
        }
        for (card in session.document.snapshot.match.hand) {
            val node = cardNode(card).assertIsDisplayed()
            val bounds = node.getUnclippedBoundsInRoot()
            assertTrue("Card exceeds viewport: $card / $bounds", bounds.left >= viewport.left &&
                bounds.right <= viewport.right && bounds.top >= viewport.top && bounds.bottom <= viewport.bottom)
        }
    }

    private fun show(
        session: PlayerGameSession,
        fontScale: Float = 1f,
        presence: GameRealtimePresence? = null,
        adjudication: GameRealtimeAdjudicationEvent? = null,
    ) {
        displayedSession.value = session
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                AtoutiaTheme(darkTheme = tableDarkTheme.value) {
                    Box(Modifier.requiredSize(640.dp, 320.dp).testTag("test-viewport")) {
                        GameScreen(
                            session = requireNotNull(displayedSession.value),
                            presence = presence,
                            adjudication = adjudication,
                            playCardState = submitted.value,
                            onPlayCard = { selected.add(it) },
                            onBiddingAction = { bids.add(it) },
                            syncState = sync.value,
                            onRefresh = { retries++ },
                            onReturnToHome = {},
                            onReplay = { replays++ },
                            onHistory = { histories++ },
                            onHome = { homes++ },
                        )
                    }
                }
            }
        }
    }

    private fun fixture(mode: PlayerActionMode = PlayerActionMode.PLAY_CARD): PlayerGameSession {
        val player = PlayerPosition.PLAYER_0
        val completed = mode == PlayerActionMode.MATCH_FINISHED
        val bidding = mode == PlayerActionMode.BID
        val hand = if (completed) emptyList() else listOf(
            PlayerCard(CardSuit.CLUBS, CardRank.SEVEN),
            PlayerCard(CardSuit.CLUBS, CardRank.EIGHT),
            PlayerCard(CardSuit.HEARTS, CardRank.NINE),
            PlayerCard(CardSuit.CLUBS, CardRank.TEN),
            PlayerCard(CardSuit.SPADES, CardRank.JACK),
            PlayerCard(CardSuit.HEARTS, CardRank.QUEEN),
            PlayerCard(CardSuit.DIAMONDS, CardRank.KING),
            PlayerCard(CardSuit.CLUBS, CardRank.ACE),
        ).let { if (bidding) it.take(5) else it }
        val legal = if (mode == PlayerActionMode.PLAY_CARD) hand.filter { it.suit == CardSuit.HEARTS } else emptyList()
        val actions: List<BiddingActionSnapshot> = if (bidding) CardSuit.entries.filter { it != CardSuit.CLUBS }
            .map { BiddingActionSnapshot.Take(player, it) } + BiddingActionSnapshot.Pass(player) else emptyList()
        val publicMatch = PublicMatchSnapshot(
            dealNumber = if (completed) 4 else 2,
            dealer = PlayerPosition.PLAYER_1,
            phase = when { completed -> DealPhase.FINISHED; bidding -> DealPhase.BIDDING; else -> DealPhase.PLAYING },
            score = PublicMatchScoreSnapshot(
                targetScore = 1000,
                scores = TeamPointsSnapshot(if (completed) 1120 else 82, if (completed) 980 else 80),
                completed = completed,
                winner = if (completed) MatchTeam.TEAM_0 else null,
            ),
            biddingPlayer = if (bidding) player else null,
            taker = if (bidding) null else PlayerPosition.PLAYER_2,
            trumpSuit = if (bidding) null else CardSuit.CLUBS,
            turnUpCard = PlayerCard(CardSuit.CLUBS, CardRank.QUEEN),
            currentTrick = if (bidding || completed) null else PublicCurrentTrickSnapshot(player,
                listOf(PlayedCardSnapshot(PlayerPosition.PLAYER_3, PlayerCard(CardSuit.HEARTS, CardRank.ACE)))),
        )
        return PlayerGameSession(
            sessionId = "ms1_0123456789abcdef0123456789abcdef",
            player = player,
            revision = 12,
            phase = if (completed) "FINISHED" else "IN_PROGRESS",
            document = PlayerClientSnapshotDocument(1, "0.1.0", PlayerClientSnapshot(
                PlayerMatchSnapshot(publicMatch, player, hand, legal),
                PlayerAvailableActions(player, mode, actions, legal),
            )),
        )
    }
}
