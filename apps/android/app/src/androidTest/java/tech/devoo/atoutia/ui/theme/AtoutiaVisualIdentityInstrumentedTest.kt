package tech.devoo.atoutia.ui.theme

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import tech.devoo.atoutia.network.game.CardRank
import tech.devoo.atoutia.network.game.CardSuit
import tech.devoo.atoutia.network.game.PlayerCard
import tech.devoo.atoutia.offline.AtoutiaHomeScreen
import tech.devoo.atoutia.ui.game.BeloteCard
import tech.devoo.atoutia.ui.game.BeloteCardSize
import java.io.File

/** Menu and card fixtures only. No account, saved game, GPU, backend or real invitation. */
@RunWith(AndroidJUnit4::class)
class AtoutiaVisualIdentityInstrumentedTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    @Before fun landscape() {
        compose.runOnUiThread { compose.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
        compose.waitUntil(5_000) { compose.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE }
    }
    @Composable private fun Viewport(dark: Boolean, scale: Float, content: @Composable () -> Unit) {
        val density = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(density.density, scale)) {
            AtoutiaTheme(darkTheme = dark) {
                Box(Modifier.requiredSize(640.dp, 320.dp).testTag("visual-viewport")) { content() }
            }
        }
    }
    private fun capture(name: String) {
        compose.waitForIdle()
        val directory = File(compose.activity.cacheDir, "visual-qa").also { check(it.exists() || it.mkdirs()) }
        val bitmap = compose.onNodeWithTag("visual-viewport").captureToImage().asAndroidBitmap()
        File(directory, name).outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }
    @Test fun darkMenuKeepsEveryChoiceVisibleAndLargeAtIncreasedFontSize() {
        val selected = mutableListOf<String>()
        val dark = mutableStateOf(true)
        compose.setContent { Viewport(dark.value, 1.3f) { AtoutiaHomeScreen { selected.add(it) } } }
        val viewport = compose.onNodeWithTag("visual-viewport").getUnclippedBoundsInRoot()
        val modes = listOf("SOLO", "ONLINE", "STATS", "SETTINGS", "LEARN")
        val tags = listOf("home-solo", "home-online", "home-STATS", "home-SETTINGS", "home-LEARN")
        capture("home-dark.png")
        for (tag in tags) {
            val node = compose.onNodeWithTag(tag).assertIsDisplayed().assertHasClickAction()
            val bounds = node.getUnclippedBoundsInRoot()
            assertTrue("Choice outside viewport: $tag, $bounds", bounds.left >= viewport.left && bounds.right <= viewport.right && bounds.top >= viewport.top && bounds.bottom <= viewport.bottom)
            assertTrue("Touch target below 48 dp: $tag", bounds.right - bounds.left >= 48.dp && bounds.bottom - bounds.top >= 48.dp)
            node.performClick()
        }
        compose.runOnIdle { assertEquals(modes, selected); dark.value = false }
        capture("home-light.png")
    }
    @Test fun lightMenuPreservesTwoTimesSystemTextAndEveryChoiceRemainsReachable() {
        val selected = mutableListOf<String>()
        compose.setContent { Viewport(false, 2f) { AtoutiaHomeScreen { selected.add(it) } } }
        val viewport = compose.onNodeWithTag("visual-viewport").getUnclippedBoundsInRoot()
        for (tag in listOf("home-solo", "home-online")) {
            val bounds = compose.onNodeWithTag(tag).assertIsDisplayed().getUnclippedBoundsInRoot()
            assertTrue("Main choice must be visible at font 2: $tag, $bounds", bounds.top >= viewport.top && bounds.bottom <= viewport.bottom)
        }
        capture("home-large-text.png")
        val tags = listOf("home-solo", "home-online", "home-STATS", "home-SETTINGS", "home-LEARN")
        for (tag in tags) compose.onNodeWithTag(tag).performScrollTo().assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(listOf("SOLO", "ONLINE", "STATS", "SETTINGS", "LEARN"), selected) }
    }
    @Test fun paperCardsKeepSpokenRanksAndUnavailableCardsCannotSubmit() {
        var plays = 0
        compose.setContent { Viewport(true, 1.3f) {
            Surface(Modifier.fillMaxSize()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Cartes lisibles · jeu classique")
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        for (suit in CardSuit.entries) BeloteCard(PlayerCard(suit = suit, rank = CardRank.ACE), size = BeloteCardSize.LARGE)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        BeloteCard(PlayerCard(suit = CardSuit.HEARTS, rank = CardRank.KING), modifier = Modifier.testTag("selected-card"),
                            highlighted = true, onClick = { plays++ })
                        BeloteCard(PlayerCard(suit = CardSuit.SPADES, rank = CardRank.QUEEN), modifier = Modifier.testTag("unavailable-card"),
                            enabled = false, onClick = { plays++ })
                    }
                }
            }
        } }
        capture("cards-dark.png")
        compose.onNodeWithTag("selected-card").assertContentDescriptionEquals("Roi de cœur").assertHasClickAction().performClick()
        compose.onNodeWithTag("unavailable-card").assertContentDescriptionEquals("Dame de pique").assertIsNotEnabled().performTouchInput { click() }
        compose.runOnIdle { assertEquals(1, plays) }
    }
    @Test fun soloHomeKeepsItsPrimaryActionVisibleAndUtilitiesReachableInBothThemesAndLargeText() {
        val selected = mutableListOf<String>()
        val dark = mutableStateOf(true)
        val scale = mutableStateOf(1.3f)
        compose.setContent { Viewport(dark.value, scale.value) {
            AtoutiaHomeScreen(onlineEnabled = false) { selected.add(it) }
        } }
        val captures = listOf("home-solo-dark.png", "home-solo-light.png", "home-solo-large-text.png")
        for ((index, name) in captures.withIndex()) {
            compose.runOnIdle { dark.value = index == 0; scale.value = if (index == 2) 2f else 1.3f }
            compose.onNodeWithTag("home-solo").performScrollTo()
            compose.onNodeWithText("Jouer en solo").assertIsDisplayed()
            compose.onNodeWithTag("home-online").assertDoesNotExist()
            val viewport = compose.onNodeWithTag("visual-viewport").getUnclippedBoundsInRoot()
            val primary = compose.onNodeWithTag("home-solo").getUnclippedBoundsInRoot()
            assertTrue("Primary solo action must fit: $primary", primary.top >= viewport.top && primary.bottom <= viewport.bottom)
            capture(name)
            for (tag in listOf("home-solo", "home-STATS", "home-SETTINGS", "home-LEARN")) {
                val node = compose.onNodeWithTag(tag).performScrollTo().assertIsDisplayed().assertHasClickAction()
                val bounds = node.getUnclippedBoundsInRoot()
                assertTrue("Touch target below 48 dp: $tag", bounds.right - bounds.left >= 48.dp && bounds.bottom - bounds.top >= 48.dp)
                node.performClick()
            }
        }
        compose.runOnIdle { assertEquals(List(3) { listOf("SOLO", "STATS", "SETTINGS", "LEARN") }.flatten(), selected) }
    }

    @Test fun clubHomeKeepsItsWideLayoutReadableAndRestoresSystemIconsWhenLeaving() {
        val club = mutableStateOf(true)
        val dark = mutableStateOf(false)
        val bars = androidx.core.view.WindowCompat.getInsetsController(compose.activity.window, compose.activity.window.decorView)
        val oldStatus = bars.isAppearanceLightStatusBars
        val oldNavigation = bars.isAppearanceLightNavigationBars
        var selections = 0
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AtoutiaTheme(darkTheme = dark.value) {
                    Box(Modifier.requiredSize(820.dp, 400.dp).testTag("visual-viewport")) {
                        if (club.value) AtoutiaHomeScreen(onlineEnabled = false) { selections++ }
                        else Surface(Modifier.fillMaxSize()) { Text("Écran de lecture") }
                    }
                }
            }
        }
        for (night in listOf(false, true)) {
            compose.runOnIdle { dark.value = night }
            val viewport = compose.onNodeWithTag("visual-viewport").getUnclippedBoundsInRoot()
            for (tag in listOf("home-solo", "home-STATS", "home-SETTINGS", "home-LEARN")) {
                val bounds = compose.onNodeWithTag(tag).assertIsDisplayed().getUnclippedBoundsInRoot()
                assertTrue("Every choice fits the wide menu: $tag / $bounds", bounds.left >= viewport.left && bounds.right <= viewport.right && bounds.top >= viewport.top && bounds.bottom <= viewport.bottom)
                assertTrue(bounds.bottom - bounds.top >= 48.dp && bounds.right - bounds.left >= 48.dp)
            }
            for ((tag, background) in listOf("club-wordmark" to AtoutiaClubPalette.background, "club-play-label" to AtoutiaClubPalette.gold)) {
                val layouts = mutableListOf<TextLayoutResult>()
                compose.onNodeWithTag(tag, useUnmergedTree = true).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
                val layout = layouts.single()
                assertFalse(layout.didOverflowHeight)
                assertEquals(layout.layoutInput.text.length, layout.getLineEnd(layout.lineCount - 1))
                assertTrue((0 until layout.lineCount).all { !layout.isLineEllipsized(it) })
                val foreground = layout.layoutInput.style.color.luminance()
                val backdrop = background.luminance()
                assertTrue("Club text contrast must reach 4.5:1", (maxOf(foreground, backdrop) + 0.05f) / (minOf(foreground, backdrop) + 0.05f) >= 4.5f)
            }
            compose.runOnIdle { assertFalse(bars.isAppearanceLightStatusBars); assertFalse(bars.isAppearanceLightNavigationBars); assertEquals(0, selections) }
            if (!night) capture("home-club-wide.png")
        }
        compose.runOnIdle { club.value = false }
        compose.onNodeWithText("Écran de lecture").assertIsDisplayed()
        compose.runOnIdle { assertEquals(oldStatus, bars.isAppearanceLightStatusBars); assertEquals(oldNavigation, bars.isAppearanceLightNavigationBars); club.value = true }
        compose.onNodeWithTag("home-solo").assertIsDisplayed()
        compose.runOnIdle { assertFalse(bars.isAppearanceLightStatusBars); assertFalse(bars.isAppearanceLightNavigationBars); assertEquals(0, selections) }
    }

}
