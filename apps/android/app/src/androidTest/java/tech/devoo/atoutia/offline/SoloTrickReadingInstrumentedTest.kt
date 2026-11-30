package tech.devoo.atoutia.offline

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.CompletableDeferred
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import tech.devoo.atoutia.network.game.*
import tech.devoo.atoutia.network.room.PlayerPosition
import tech.devoo.atoutia.ui.game.GameScreen
import tech.devoo.atoutia.ui.game.GameViewState
import tech.devoo.atoutia.ui.game.soloName
import tech.devoo.atoutia.ui.theme.AtoutiaTheme
import java.io.File
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/** Synthetic local saves and the real packaged engine; no network or account. */
@RunWith(AndroidJUnit4::class)
class SoloTrickReadingInstrumentedTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private class Store(@Volatile var value: String? = null) : OfflineSaveStore {
        override fun read() = value
        override fun write(save: String) { value = save }
    }
    private data class Prepared(val save: String, val before: GameViewState, val card: PlayerCard, val after: OfflineUpdate)
    private fun prepare(nextHuman: Boolean): Prepared {
        val store = Store()
        val controller = OfflineSoloController(AndroidOfflineRuntime(compose.activity.applicationContext), store) { 37 }
        try {
            var frame = controller.resumeOrStart()
            repeat(150) {
                val before = frame
                val actions = before.view.document.snapshot.actions
                val save = requireNotNull(store.value)
                val card = actions.legalCards.firstOrNull()
                frame = when (actions.mode) {
                    PlayerActionMode.BID -> controller.human(before.view.revision,
                        PlayerGameCommand.Take(actions.biddingActions.filterIsInstance<BiddingActionSnapshot.Take>().first().suit))
                    PlayerActionMode.PLAY_CARD -> controller.human(before.view.revision, PlayerGameCommand.PlayCard(requireNotNull(card)))
                    else -> controller.stepBot(before.view.revision)
                }
                if (actions.mode == PlayerActionMode.PLAY_CARD && before.view.document.snapshot.match.publicMatch.currentTrick?.plays?.size == 3 &&
                    (frame.view.document.snapshot.actions.mode == PlayerActionMode.PLAY_CARD) == nextHuman) {
                    return Prepared(save, before.view, requireNotNull(card), frame)
                }
            }
            error("Expected a human fourth card")
        } finally { controller.close() }
    }
    private fun landscape() {
        compose.runOnUiThread { compose.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
        compose.waitUntil(5_000) { compose.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE }
    }
    private fun waitFor(tag: String) = compose.waitUntil(10_000) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
    private fun play(card: PlayerCard) = compose.onNodeWithTag("hand-${card.rank.name}-${card.suit.name}", useUnmergedTree = true).performClick()
    private fun capture(name: String) {
        compose.waitForIdle()
        val directory = File(compose.activity.cacheDir, "visual-qa").also { check(it.exists() || it.mkdirs()) }
        val bitmap = compose.onNodeWithTag("trick-viewport").captureToImage().asAndroidBitmap()
        File(directory, name).outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    @Test fun resolvedCardsStayVisibleAndInputsWaitUntilThePresentationEnds() {
        landscape()
        val fixture = prepare(true)
        val store = Store(fixture.save)
        val gate = CompletableDeferred<Unit>()
        val duration = AtomicLong()
        val requests = AtomicInteger()
        val compact = mutableStateOf(false)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AtoutiaTheme {
                    Box(Modifier.requiredSize(if (compact.value) 640.dp else 820.dp, if (compact.value) 320.dp else 400.dp).testTag("trick-viewport")) {
                        OfflineSoloScreen(controllerFactory = {
                            val engine = AndroidOfflineRuntime(compose.activity.applicationContext)
                            OfflineSoloController(object : OfflineRuntime {
                                override fun request(json: String): String { requests.incrementAndGet(); return engine.request(json) }
                                override fun close() = engine.close()
                            }, store) { error("Restore only") }
                        }, preferences = SoloPreferences(SoloPace.RELAXED), onHome = {},
                            holdTrick = { duration.set(it); gate.await() })
                    }
                }
            }
        }
        try {
            waitFor("player-hand")
            play(fixture.card)
            waitFor("solo-trick-reveal")
            val trick = requireNotNull(fixture.after.completedTrick)
            compose.onNodeWithText(if (trick.winner == PlayerPosition.PLAYER_0) "Vous remportez le pli" else "${trick.winner.soloName()} remporte le pli").assertIsDisplayed()
            for (player in PlayerPosition.entries) compose.onNodeWithTag("table-card-${player.name}").assertIsDisplayed()
            compose.onNodeWithTag("table-trick-status").assertTextEquals("Pli ${trick.trickNumber} · 4/4")
            val saved = store.read()
            assertEquals(fixture.after.view.revision, JSONObject(requireNotNull(OfflineProgress.decode(saved).engineSave)).getJSONObject("replay").getJSONArray("history").length())
            assertEquals(SoloPace.RELAXED.trickRevealMillis, duration.get())
            capture("solo-trick-wide.png")
            compose.runOnIdle { compact.value = true }
            for (player in PlayerPosition.entries) compose.onNodeWithTag("table-card-${player.name}").assertIsDisplayed()
            capture("solo-trick-compact.png")
            val remaining = fixture.after.view.document.snapshot.match.hand.first()
            compose.onNodeWithTag("hand-${remaining.rank.name}-${remaining.suit.name}", useUnmergedTree = true).performTouchInput { click() }
            compose.onNodeWithTag("expand-player-hand").performClick()
            compose.onNodeWithTag("expanded-${remaining.rank.name}-${remaining.suit.name}", useUnmergedTree = true).performTouchInput { click() }
            compose.onNodeWithText("Fermer").performClick()
            assertEquals(saved, store.read())
            assertEquals(2, requests.get())
            gate.complete(Unit)
            compose.waitUntil(5_000) { compose.onAllNodesWithTag("solo-trick-reveal").fetchSemanticsNodes().isEmpty() }
            assertEquals(saved, store.read())
            assertEquals(2, requests.get())
            play(fixture.after.view.document.snapshot.actions.legalCards.first())
            compose.waitUntil(5_000) { requests.get() > 2 }
        } finally { gate.complete(Unit) }
    }

    @Test fun leavingDuringTheLastTrickCancelsContinuationAndRestoreDoesNotReplayTheReveal() {
        landscape()
        val fixture = prepare(false)
        assertEquals(8, requireNotNull(fixture.after.completedTrick).trickNumber)
        val store = Store(fixture.save)
        val gate = CompletableDeferred<Unit>()
        val visible = mutableStateOf(true)
        val holds = AtomicInteger()
        val requests = AtomicInteger()
        val closes = AtomicInteger()
        compose.setContent {
            AtoutiaTheme {
                Box(Modifier.requiredSize(820.dp, 400.dp).testTag("trick-viewport")) {
                    if (visible.value) OfflineSoloScreen(controllerFactory = {
                        val engine = AndroidOfflineRuntime(compose.activity.applicationContext)
                        OfflineSoloController(object : OfflineRuntime {
                            override fun request(json: String): String { requests.incrementAndGet(); return engine.request(json) }
                            override fun close() { closes.incrementAndGet(); engine.close() }
                        }, store) { error("Restore only") }
                    }, preferences = SoloPreferences(SoloPace.RELAXED), onHome = { visible.value = false },
                        holdTrick = { holds.incrementAndGet(); gate.await() })
                    else Text("Table fermée")
                }
            }
        }
        try {
            waitFor("player-hand")
            play(fixture.card)
            waitFor("solo-trick-reveal")
            compose.onNodeWithTag("bidding-pass").assertDoesNotExist()
            capture("solo-trick-deal-end.png")
            val saved = store.read()
            compose.onNodeWithTag("solo-home").assertIsEnabled().performClick()
            compose.onNodeWithText("Table fermée").assertIsDisplayed()
            gate.complete(Unit)
            compose.waitForIdle()
            assertEquals(1, closes.get())
            assertEquals(2, requests.get())
            assertEquals(saved, store.read())
            compose.runOnIdle { visible.value = true }
            waitFor("player-hand")
            compose.onNodeWithTag("solo-trick-reveal").assertDoesNotExist()
            assertEquals(1, holds.get())
            compose.onNodeWithTag("solo-home").performClick()
            compose.onNodeWithText("Table fermée").assertIsDisplayed()
            assertEquals(2, closes.get())
        } finally { gate.complete(Unit) }
    }

    @Test fun matchResultWaitsForTheLastFourCardsAndKeepsItsReplayAction() {
        landscape()
        val fixture = prepare(false)
        val terminal = fixture.after.view.let { view ->
            val match = view.document.snapshot.match
            view.copy(document = view.document.copy(snapshot = view.document.snapshot.copy(match = match.copy(
                publicMatch = match.publicMatch.copy(phase = DealPhase.FINISHED, score = PublicMatchScoreSnapshot(1000,
                    TeamPointsSnapshot(1020, 818), true, MatchTeam.TEAM_0)), hand = emptyList()))))
        }
        val reveal = mutableStateOf(fixture.after.completedTrick)
        var replays = 0
        compose.setContent { AtoutiaTheme {
            Box(Modifier.requiredSize(820.dp, 400.dp).testTag("trick-viewport")) {
                GameScreen(terminal, local = true, localTrickReveal = reveal.value, onReplay = { replays++ })
            }
        } }
        compose.onNodeWithTag("solo-trick-reveal").assertIsDisplayed()
        compose.onNodeWithTag("match-replay").assertDoesNotExist()
        capture("solo-trick-match-end.png")
        compose.runOnIdle { reveal.value = null }
        compose.onNodeWithTag("solo-trick-reveal").assertDoesNotExist()
        compose.onNodeWithTag("match-replay").assertIsDisplayed().performClick()
        assertEquals(1, replays)
    }
}
