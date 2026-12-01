package tech.devoo.atoutia.offline

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import tech.devoo.atoutia.network.game.BiddingActionSnapshot
import tech.devoo.atoutia.network.game.PlayerActionMode
import tech.devoo.atoutia.network.game.PlayerCard
import tech.devoo.atoutia.network.game.CardRank
import tech.devoo.atoutia.network.game.CardSuit
import tech.devoo.atoutia.network.game.PlayerGameCommand
import tech.devoo.atoutia.ui.theme.AtoutiaTheme
import tech.devoo.atoutia.ui.theme.AtoutiaClubPalette
import java.io.File
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.roundToInt

/** All disk writes are confined to this test's cache directory; no accounts or backend. */
@RunWith(AndroidJUnit4::class)
class SoloSettingsTutorialInstrumentedTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun landscape() {
        compose.runOnUiThread { compose.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
        compose.waitUntil(5_000) { compose.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE }
    }

    private fun waitForTag(tag: String) {
        compose.waitUntil(5_000) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun waitForSelected(tag: String) {
        compose.waitUntil(5_000) { compose.onAllNodes(hasTestTag(tag) and isSelected()).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun settingsSaveAtomicallyRetryFailuresAndReloadWithoutStartingAnyGame() {
        landscape()
        val directory = File(compose.activity.cacheDir, "settings-test-${System.nanoTime()}").also { check(it.mkdirs()) }
        val file = File(directory, "preferences.json")
        val writesFail = AtomicBoolean(false)
        val readsFail = AtomicBoolean(true)
        val starts = AtomicInteger()
        val visible = mutableStateOf(true)
        compose.setContent {
            AtoutiaTheme {
                if (visible.value) GameModeHost(
                    controllerFactory = { starts.incrementAndGet(); error("Settings must not start a runtime") },
                    preferencesLoader = { if (readsFail.get()) throw IOException("Read unavailable"); SoloPreferences.decode(AndroidOfflineSaveStore(file).read()) },
                    preferencesWriter = { if (writesFail.get()) throw IOException("Write unavailable"); AndroidOfflineSaveStore(file).write(it.encode()) },
                    onlineContent = { starts.incrementAndGet(); error("Settings must not start online") },
                )
            }
        }
        try {
            compose.onNodeWithText("Paramètres").assertIsDisplayed().performClick()
            compose.waitUntil(5_000) { compose.onAllNodesWithText("Les réglages solo n’ont pas pu être chargés.").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("Les réglages solo n’ont pas pu être chargés.").assertIsDisplayed()
            assertFalse(file.exists())
            readsFail.set(false)
            compose.onNodeWithText("Réessayer").performClick()
            waitForTag("solo-settings")
            compose.onNodeWithTag("solo-pace-NORMAL").performScrollTo().assertIsSelected()
            writesFail.set(true)
            compose.onNodeWithTag("solo-pace-RELAXED").performScrollTo().performClick()
            waitForTag("solo-settings-error")
            compose.onNodeWithTag("solo-settings-error").performScrollTo().assertIsDisplayed()
            compose.onNodeWithTag("solo-pace-NORMAL").performScrollTo().assertIsSelected()
            assertFalse(file.exists())
            writesFail.set(false)
            compose.onNodeWithTag("solo-pace-RELAXED").performScrollTo().performClick()
            waitForSelected("solo-pace-RELAXED")
            compose.onNodeWithTag("solo-confirm-cards").performScrollTo().performClick()
            compose.waitUntil(5_000) { SoloPreferences.decode(AndroidOfflineSaveStore(file).read()).confirmCards }
            val expected = SoloPreferences(SoloPace.RELAXED, true)
            assertEquals(expected, SoloPreferences.decode(AndroidOfflineSaveStore(file).read()))
            compose.onNodeWithText("Retour à l’accueil").assertIsDisplayed().performClick()
            compose.onNodeWithText("Paramètres").performClick()
            waitForTag("solo-settings")
            compose.onNodeWithTag("solo-pace-RELAXED").performScrollTo().assertIsSelected()
            compose.onNodeWithTag("solo-confirm-cards").performScrollTo().assertIsOn()
            // A later failed write must preserve both the committed file and selected value.
            writesFail.set(true)
            compose.onNodeWithTag("solo-pace-FAST").performScrollTo().performClick()
            waitForTag("solo-settings-error")
            compose.onNodeWithTag("solo-settings-error").performScrollTo().assertIsDisplayed()
            assertEquals(expected, SoloPreferences.decode(AndroidOfflineSaveStore(file).read()))
            assertEquals(0, starts.get())
        } finally {
            compose.runOnIdle { visible.value = false }
            directory.deleteRecursively()
        }
    }

    @Test fun tutorialTraversesAllLessonsWithoutReadingOrChangingASavedGame() {
        landscape()
        val starts = AtomicInteger()
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AtoutiaTheme {
                    Box(Modifier.requiredSize(640.dp, 320.dp).testTag("learning-viewport")) {
                        GameModeHost(
                            controllerFactory = { starts.incrementAndGet(); error("No game in the tutorial") },
                            statisticsLoader = { error("No statistics read in the tutorial") },
                            preferencesLoader = { error("No preferences read in the tutorial") },
                            preferencesWriter = { error("No preferences write in the tutorial") },
                            onlineContent = { starts.incrementAndGet(); error("No online services in the tutorial") },
                        )
                    }
                }
            }
        }
        val viewport = compose.onNodeWithTag("learning-viewport").getUnclippedBoundsInRoot()
        for (label in listOf("Solo hors ligne", "Jouer en ligne", "Statistiques solo", "Paramètres", "Tutoriel")) {
            val bounds = compose.onNodeWithText(label).assertIsDisplayed().getUnclippedBoundsInRoot()
            assertTrue("Menu choice must be fully visible: $label", bounds.left >= viewport.left && bounds.right <= viewport.right && bounds.top >= viewport.top && bounds.bottom <= viewport.bottom)
        }
        compose.onNodeWithText("Tutoriel").performClick()
        for ((index, lesson) in beloteLessons.withIndex()) {
            compose.onNodeWithTag("tutorial-title").performScrollTo().assertTextEquals(lesson.title)
            compose.onNodeWithTag("tutorial-next").performScrollTo().assertIsNotEnabled()
            compose.onNodeWithTag("tutorial-answer-${(lesson.correct + 1) % 3}").performScrollTo().performClick()
            compose.onNodeWithTag("tutorial-feedback").performScrollTo().assertTextContains("Essaie encore.", substring = true)
            compose.onNodeWithTag("tutorial-next").performScrollTo().assertIsNotEnabled()
            compose.onNodeWithTag("tutorial-answer-${lesson.correct}").performScrollTo().performClick()
            compose.onNodeWithTag("tutorial-next").performScrollTo().assertIsEnabled().performClick()
            if (index == beloteLessons.lastIndex) compose.onNodeWithTag("game-mode-menu").assertIsDisplayed()
        }
        assertEquals(0, starts.get())
        compose.onNodeWithText("Tutoriel").performClick()
        compose.onNodeWithTag("tutorial-title").assertTextEquals(beloteLessons.first().title)
        compose.onNodeWithText("Retour à l’accueil").assertIsDisplayed().performClick()
        compose.onNodeWithTag("game-mode-menu").assertIsDisplayed()
    }

    @Test fun openingSettingsOverOnlineContentPreservesTheExistingScreen() {
        landscape()
        val starts = AtomicInteger()
        val closes = AtomicInteger()
        compose.setContent {
            AtoutiaTheme {
                GameModeHost(initialMode = "ONLINE", controllerFactory = { error("No solo runtime") },
                    onlineContent = { actions ->
                        val instance = remember { starts.incrementAndGet() }
                        DisposableEffect(Unit) { onDispose { closes.incrementAndGet() } }
                        Button(onClick = actions.openSoloSettings) { Text("Online instance $instance") }
                    })
            }
        }
        compose.onNodeWithText("Online instance 1").performClick()
        waitForTag("solo-settings")
        compose.onNodeWithTag("solo-settings").assertIsDisplayed()
        compose.onNodeWithText("Retour à l’accueil").assertIsDisplayed().performClick()
        compose.onNodeWithText("Online instance 1").assertIsDisplayed()
        assertEquals(1, starts.get())
        assertEquals(0, closes.get())
    }

    @Test fun confirmingAndCancellingACardKeepsTheSavedGameUntilTheSingleAcceptedMove() = checkCardPlay(true)
    @Test fun defaultCardPlaySubmitsDirectlyWithoutAConfirmation() = checkCardPlay(false)

    private fun captureSettings(name: String) {
        compose.waitForIdle()
        val directory = File(compose.activity.cacheDir, "visual-qa").also { check(it.exists() || it.mkdirs()) }
        val bitmap = compose.onNodeWithTag("settings-viewport").captureToImage().asAndroidBitmap()
        File(directory, name).outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    @Test fun clubSettingsKeepReturnFixedAndAllChoicesReachableWithLargeText() {
        landscape()
        val scenario = mutableIntStateOf(0)
        val preferences = mutableStateOf(SoloPreferences())
        var changes = 0
        var homes = 0
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, if (scenario.intValue == 2) 2f else 1.3f)) {
                AtoutiaTheme(darkTheme = scenario.intValue == 1) {
                    Box(Modifier.requiredSize(if (scenario.intValue == 0) 820.dp else 640.dp, if (scenario.intValue == 0) 400.dp else 320.dp)
                        .testTag("settings-viewport")) {
                        key(scenario.intValue) {
                            SoloSettingsContent(preferences.value, false, false,
                                { preferences.value = it; changes++ }, { homes++ })
                        }
                    }
                }
            }
        }
        val names = listOf("settings-club-wide.png", "settings-club-compact.png", "settings-club-large-text.png")
        val tags = SoloBotTable.entries.map { "solo-bots-${it.name}" } + SoloPace.entries.map { "solo-pace-${it.name}" } + "solo-confirm-cards"
        for (index in 0..2) {
            compose.runOnIdle { scenario.intValue = index }
            val viewport = compose.onNodeWithTag("settings-viewport").getUnclippedBoundsInRoot()
            val header = compose.onNodeWithTag("settings-header").getUnclippedBoundsInRoot()
            val home = compose.onNodeWithTag("settings-home").assertIsDisplayed().getUnclippedBoundsInRoot()
            assertTrue(home.top >= viewport.top && home.bottom <= viewport.bottom && home.left >= viewport.left && home.right <= viewport.right)
            assertTrue(home.bottom - home.top >= 48.dp)
            if (index == 2) {
                val selected = compose.onNodeWithTag("solo-bots-MIXED").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
                assertTrue("A real choice must be visible immediately at font 200%", selected.height >= 48f * compose.activity.resources.displayMetrics.density)
                compose.onNodeWithTag("solo-bots-MIXED-label", useUnmergedTree = true).assertIsDisplayed()
            }
            captureSettings(names[index])
            for (tag in tags) {
                val choice = compose.onNodeWithTag(tag).performScrollTo().assertIsDisplayed().assertHasClickAction()
                val bounds = choice.getUnclippedBoundsInRoot()
                assertTrue("Large choice target: $tag", bounds.right - bounds.left >= 48.dp && bounds.bottom - bounds.top >= 48.dp)
                assertEquals(header, compose.onNodeWithTag("settings-header").getUnclippedBoundsInRoot())
                assertEquals(home, compose.onNodeWithTag("settings-home").assertIsDisplayed().getUnclippedBoundsInRoot())
                if (tag != "solo-confirm-cards") {
                    val layouts = mutableListOf<TextLayoutResult>()
                    compose.onNodeWithTag("$tag-label", useUnmergedTree = true)
                        .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
                    val layout = layouts.single()
                    assertFalse("Complete label: $tag", layout.didOverflowHeight)
                    assertEquals(layout.layoutInput.text.length, layout.getLineEnd(layout.lineCount - 1))
                    assertTrue((0 until layout.lineCount).all { !layout.isLineEllipsized(it) })
                }
            }
        }
        compose.runOnIdle { assertEquals(0, changes); assertEquals(0, homes) }
        compose.onNodeWithTag("solo-confirm-cards").performClick().assertIsOn()
        compose.onNodeWithTag("settings-home").performClick()
        compose.runOnIdle { assertEquals(1, changes); assertEquals(1, homes); assertTrue(preferences.value.confirmCards) }
    }

    @Test fun wholeSettingRowsBlockPendingWritesAndKeepPreviousValuesAfterFailure() {
        landscape()
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val fail = AtomicBoolean(true)
        val writes = AtomicInteger()
        val homes = AtomicInteger()
        val persisted = mutableListOf<SoloPreferences>()
        val visible = mutableStateOf(true)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AtoutiaTheme {
                    Box(Modifier.requiredSize(640.dp, 360.dp).testTag("settings-viewport")) {
                        if (visible.value) SoloSettingsScreen(SoloPreferences(), save = { next ->
                            if (writes.incrementAndGet() == 1) {
                                entered.countDown()
                                check(release.await(20, TimeUnit.SECONDS))
                            }
                            if (fail.get()) throw IOException("Synthetic write failure")
                            synchronized(persisted) { persisted.add(next) }
                        }, onHome = { homes.incrementAndGet() })
                    }
                }
            }
        }
        try {
            compose.onNodeWithTag("solo-bots-CAREFUL").performScrollTo().performClick()
            compose.waitUntil(5_000) { entered.count == 0L }
            compose.onNodeWithText("Enregistrement…").assertIsDisplayed()
            compose.onNodeWithTag("solo-bots-MIXED").assertIsSelected()
            compose.onNodeWithTag("solo-bots-CAREFUL").assertIsNotSelected()
            compose.onNodeWithTag("settings-home").assertIsNotEnabled().performTouchInput { click() }
            compose.onNodeWithTag("solo-bots-BOLD").performScrollTo().assertIsNotEnabled().performTouchInput { click() }
            compose.onNodeWithTag("solo-confirm-cards").performScrollTo().assertIsNotEnabled().performTouchInput { click() }
            compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
            assertEquals(1, writes.get())
            assertEquals(0, homes.get())
            release.countDown()
            waitForTag("solo-settings-error")
            compose.onNodeWithText("Modification non enregistrée").assertIsDisplayed()
            compose.onNodeWithTag("solo-settings-error").performScrollTo().assertIsDisplayed()
            compose.onNodeWithTag("solo-bots-MIXED").assertIsSelected()
            compose.onNodeWithTag("solo-confirm-cards").assertIsOff()
            assertTrue(synchronized(persisted) { persisted.isEmpty() })
            captureSettings("settings-club-save-error.png")
            fail.set(false)
            compose.onNodeWithTag("solo-bots-CAREFUL").performScrollTo().performClick()
            waitForSelected("solo-bots-CAREFUL")
            compose.onNodeWithTag("solo-settings-error").assertDoesNotExist()
            assertEquals(2, writes.get())
            assertEquals(listOf(SoloPreferences(botTable = SoloBotTable.CAREFUL)), synchronized(persisted) { persisted.toList() })
            compose.onNodeWithTag("settings-home").assertIsEnabled().performClick()
            assertEquals(1, homes.get())
        } finally {
            release.countDown()
            compose.runOnIdle { visible.value = false }
        }
    }

    private fun captureTutorial(name: String) {
        compose.waitForIdle()
        val directory = File(compose.activity.cacheDir, "visual-qa").also { check(it.exists() || it.mkdirs()) }
        val bitmap = compose.onNodeWithTag("tutorial-viewport").captureToImage().asAndroidBitmap()
        File(directory, name).outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    @Test fun clubTutorialKeepsReturnFixedAndCompleteAnswersReachableAtLargeText() {
        landscape()
        val scenario = mutableIntStateOf(0)
        val homes = AtomicInteger()
        compose.setContent {
            val index = scenario.intValue
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, if (index == 2) 2f else 1.3f)) {
                AtoutiaTheme(darkTheme = index == 1) {
                    Box(Modifier.requiredSize(if (index == 0) 820.dp else 640.dp, if (index == 0) 400.dp else 320.dp)
                        .testTag("tutorial-viewport")) {
                        key(index) { BeloteTutorialScreen(onHome = { homes.incrementAndGet() }) }
                    }
                }
            }
        }
        val names = listOf("tutorial-club-wide.png", "tutorial-club-compact.png", "tutorial-club-large-text.png")
        for (index in 0..2) {
            compose.runOnIdle { scenario.intValue = index }
            val viewport = compose.onNodeWithTag("tutorial-viewport").getUnclippedBoundsInRoot()
            val header = compose.onNodeWithTag("club-reading-header").getUnclippedBoundsInRoot()
            val back = compose.onNodeWithTag("club-reading-back").assertIsDisplayed().getUnclippedBoundsInRoot()
            assertTrue(back.left >= viewport.left && back.right <= viewport.right && back.top >= viewport.top && back.bottom <= viewport.bottom)
            assertTrue(back.right - back.left >= 48.dp && back.bottom - back.top >= 48.dp)
            compose.onNodeWithTag("tutorial-title").assertIsDisplayed().assertTextEquals(beloteLessons.first().title)
            captureTutorial(names[index])
            compose.onNodeWithTag("tutorial-previous").performScrollTo().assertIsNotEnabled()
            for (choice in 0..2) {
                val node = compose.onNodeWithTag("tutorial-answer-$choice").performScrollTo().assertIsDisplayed().assertHasClickAction()
                val bounds = node.getUnclippedBoundsInRoot()
                assertTrue(bounds.right - bounds.left >= 48.dp && bounds.bottom - bounds.top >= 48.dp)
                val layouts = mutableListOf<TextLayoutResult>()
                compose.onNodeWithTag("tutorial-answer-$choice-label", useUnmergedTree = true)
                    .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
                val layout = layouts.single()
                assertFalse(layout.didOverflowHeight)
                assertEquals(layout.layoutInput.text.length, layout.getLineEnd(layout.lineCount - 1))
                assertTrue((0 until layout.lineCount).all { !layout.isLineEllipsized(it) })
            }
            compose.onNodeWithTag("tutorial-answer-1").performScrollTo().performClick().assertIsSelected()
            compose.onNodeWithTag("tutorial-feedback").performScrollTo().assertTextContains("Essaie encore.", substring = true)
            compose.onNodeWithTag("tutorial-next").performScrollTo().assertIsNotEnabled()
            if (index == 0) captureTutorial("tutorial-club-feedback.png")
            compose.onNodeWithTag("tutorial-answer-0").performScrollTo().performClick().assertIsSelected()
            compose.onNodeWithTag("tutorial-answer-1").assertIsNotSelected()
            compose.onNodeWithTag("tutorial-next").performScrollTo().assertIsEnabled().performClick()
            compose.onNodeWithTag("tutorial-title").performScrollTo().assertTextEquals(beloteLessons[1].title)
            compose.onNodeWithTag("tutorial-next").performScrollTo().assertIsNotEnabled()
            compose.onNodeWithTag("tutorial-answer-0").assertIsNotSelected()
            compose.onNodeWithTag("tutorial-previous").performScrollTo().assertIsEnabled().performClick()
            compose.onNodeWithTag("tutorial-title").performScrollTo().assertTextEquals(beloteLessons.first().title)
            compose.onNodeWithTag("tutorial-next").performScrollTo().assertIsNotEnabled()
            assertEquals(header, compose.onNodeWithTag("club-reading-header").getUnclippedBoundsInRoot())
            assertEquals(back, compose.onNodeWithTag("club-reading-back").assertIsDisplayed().getUnclippedBoundsInRoot())
        }
        assertEquals(0, homes.get())
        compose.onNodeWithTag("club-reading-back").performClick()
        assertEquals(1, homes.get())
    }

    @Test fun tutorialRestoresItsLessonAndAnswerAndTeachesTheProductionSoloAction() {
        landscape()
        val services = AtomicInteger()
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 1.3f)) {
                AtoutiaTheme {
                    Box(Modifier.requiredSize(820.dp, 400.dp).testTag("tutorial-viewport")) {
                        GameModeHost(initialMode = "LEARN", onlineEnabled = false,
                            controllerFactory = { services.incrementAndGet(); error("No tutorial runtime") },
                            statisticsLoader = { services.incrementAndGet(); error("No tutorial statistics") },
                            preferencesLoader = { services.incrementAndGet(); error("No tutorial preferences") },
                            preferencesWriter = { services.incrementAndGet(); error("No tutorial writes") },
                            onlineContent = { services.incrementAndGet(); error("No tutorial network") })
                    }
                }
            }
        }
        for (index in 0..1) {
            compose.onNodeWithTag("tutorial-answer-${beloteLessons[index].correct}").performScrollTo().performClick()
            compose.onNodeWithTag("tutorial-next").performScrollTo().performClick()
        }
        compose.onNodeWithTag("tutorial-answer-0").performScrollTo().performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithTag("tutorial-title").performScrollTo().assertTextEquals(beloteLessons[2].title)
        compose.onNodeWithTag("tutorial-answer-0").performScrollTo().assertIsSelected()
        compose.onNodeWithTag("tutorial-next").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithTag("tutorial-answer-2").performScrollTo().performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithTag("tutorial-answer-2").performScrollTo().assertIsSelected()
        compose.onNodeWithTag("tutorial-next").performScrollTo().assertIsEnabled().performClick()
        for (index in 3..beloteLessons.lastIndex) {
            compose.onNodeWithTag("tutorial-title").performScrollTo().assertTextEquals(beloteLessons[index].title)
            if (index == beloteLessons.lastIndex) {
                compose.onNodeWithTag("tutorial-lesson-text").assertTextContains("Jouer en solo", substring = true)
                compose.onNodeWithTag("tutorial-answer-0").performScrollTo().assertTextContains("Toucher Jouer en solo")
                captureTutorial("tutorial-club-last.png")
            }
            compose.onNodeWithTag("tutorial-answer-${beloteLessons[index].correct}").performScrollTo().performClick()
            compose.onNodeWithTag("tutorial-next").performScrollTo().assertIsEnabled().performClick()
        }
        compose.onNodeWithTag("game-mode-menu").assertIsDisplayed()
        compose.onNodeWithText("Jouer en solo").assertIsDisplayed()
        assertEquals(0, services.get())
        compose.onNodeWithText("Tutoriel").performClick()
        compose.onNodeWithTag("tutorial-title").assertTextEquals(beloteLessons.first().title)
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithTag("game-mode-menu").assertIsDisplayed()
        assertEquals(0, services.get())
    }

    @Test fun clubConfirmationsKeepReadableCardsFixedActionsAndSafeDismissalAtLargeText() {
        landscape()
        val cardMode = mutableStateOf(true)
        val scale = mutableStateOf(1.3f)
        val visible = mutableStateOf(false)
        val busy = mutableStateOf(false)
        var confirmations = 0
        var dismissals = 0
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, scale.value)) {
                AtoutiaTheme(darkTheme = scale.value == 2f) {
                    if (visible.value) {
                        val confirm = { confirmations++; visible.value = false }
                        val dismiss = { dismissals++; visible.value = false }
                        if (cardMode.value) SoloCardConfirmation(PlayerCard(CardSuit.HEARTS, CardRank.ACE), busy.value, confirm, dismiss)
                        else SoloNewGameConfirmation("Variés", busy.value, confirm, dismiss)
                    }
                }
            }
        }
        val cases = listOf(true to 1.3f, true to 2f, false to 1.3f, false to 2f)
        for ((index, case) in cases.withIndex()) {
            compose.runOnIdle { cardMode.value = case.first; scale.value = case.second; visible.value = true; busy.value = false }
            val tag = if (case.first) "solo-card-confirmation" else "solo-new-game-confirmation"
            val panel = compose.onNodeWithTag(tag).assertIsDisplayed().getUnclippedBoundsInRoot()
            val titleLayouts = mutableListOf<TextLayoutResult>()
            compose.onNodeWithTag("solo-confirmation-title").assertIsDisplayed()
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(titleLayouts) }
            val title = titleLayouts.single()
            assertEquals(case.second, title.layoutInput.density.fontScale, 0.001f)
            assertFalse(title.didOverflowWidth || title.didOverflowHeight)
            val bitmap = compose.onNodeWithTag(tag).captureToImage().asAndroidBitmap()
            assertEquals(AtoutiaClubPalette.raised.toArgb(), bitmap.getPixel(bitmap.width / 2, 12))
            val directory = File(compose.activity.cacheDir, "visual-qa").also { check(it.exists() || it.mkdirs()) }
            val filename = "confirmation-${if (case.first) "card" else "new-game"}-${if (case.second == 2f) "large-text" else "club"}.png"
            File(directory, filename).outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            val minimumPixels = (48 * compose.activity.resources.displayMetrics.density).roundToInt()
            val actions = listOf("solo-confirmation-confirm", "solo-confirmation-cancel").map { action ->
                compose.onNodeWithTag(action).assertIsDisplayed().getUnclippedBoundsInRoot().also {
                    // Compare the rasterized target, rather than subtracting rounded dp coordinates.
                    val pixels = compose.onNodeWithTag(action).fetchSemanticsNode().boundsInRoot
                    assertTrue("48 dp target: case=$case action=$action pixels=$pixels minimum=$minimumPixels dp=$it",
                        pixels.width >= minimumPixels && pixels.height >= minimumPixels)
                    assertTrue(it.left >= panel.left && it.right <= panel.right && it.top >= panel.top && it.bottom <= panel.bottom)
                }
            }
            assertTrue(actions[0].bottom <= actions[1].top)
            if (case.first) {
                val preview = compose.onNodeWithTag("solo-confirmation-card").assertIsDisplayed()
                    .assertContentDescriptionEquals("As de cœur").assertHasNoClickAction()
                val bounds = preview.getUnclippedBoundsInRoot()
                assertTrue(bounds.left >= panel.left && bounds.right <= panel.right && bounds.top >= panel.top && bounds.bottom <= panel.bottom)
                preview.performTouchInput { click() }
                compose.runOnIdle { assertEquals(index, confirmations); assertEquals(index * 2, dismissals) }
            }
            if (!case.first) {
                compose.onNodeWithTag("solo-new-game-statistics").performScrollTo().assertIsDisplayed()
                    .assertTextEquals("Les statistiques sont conservées.")
                compose.onNodeWithTag("solo-new-game-bots").performScrollTo().assertIsDisplayed().assertTextEquals("PNJ choisis : Variés.")
                assertEquals(actions[0], compose.onNodeWithTag("solo-confirmation-confirm").getUnclippedBoundsInRoot())
                assertEquals(actions[1], compose.onNodeWithTag("solo-confirmation-cancel").getUnclippedBoundsInRoot())
            }
            compose.runOnIdle { busy.value = true }
            compose.onNodeWithTag("solo-confirmation-confirm").assertIsNotEnabled().performTouchInput { click() }
            compose.runOnIdle { assertEquals(index, confirmations) }
            compose.onNodeWithTag("solo-confirmation-cancel").assertIsDisplayed().performClick()
            compose.onNodeWithTag(tag).assertDoesNotExist()
            compose.runOnIdle { assertEquals(index * 2 + 1, dismissals); busy.value = false; visible.value = true }
            compose.onNodeWithTag("solo-confirmation-confirm").performClick()
            compose.onNodeWithTag(tag).assertDoesNotExist()
            compose.runOnIdle { assertEquals(index + 1, confirmations); visible.value = true }
            compose.onNodeWithTag(tag).assertIsDisplayed()
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.isRoot())
                .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
                .perform(androidx.test.espresso.action.ViewActions.pressKey(android.view.KeyEvent.KEYCODE_BACK))
            compose.onNodeWithTag(tag).assertDoesNotExist()
            compose.runOnIdle { assertEquals(index * 2 + 2, dismissals); assertEquals(index + 1, confirmations) }
        }
    }

    private fun checkCardPlay(confirm: Boolean) {
        landscape()
        val context = compose.activity.applicationContext
        val directory = File(context.cacheDir, "confirm-test-${System.nanoTime()}").also { check(it.mkdirs()) }
        val store = AndroidOfflineSaveStore(File(directory, "solo.json"))
        val settings = AndroidOfflineSaveStore(File(directory, "preferences.json"))
        settings.write(SoloPreferences(SoloPace.RELAXED, confirm).encode())
        val preparing = OfflineSoloController(AndroidOfflineRuntime(context), store) { 37 }
        val initial = try {
            var current = preparing.resumeOrStart()
            val take = current.view.document.snapshot.actions.biddingActions.filterIsInstance<BiddingActionSnapshot.Take>().first()
            current = preparing.human(current.view.revision, PlayerGameCommand.Take(take.suit))
            while (current.view.document.snapshot.actions.mode == PlayerActionMode.WAIT) current = preparing.stepBot(current.view.revision)
            check(current.view.document.snapshot.actions.mode == PlayerActionMode.PLAY_CARD)
            current
        } finally { preparing.close() }
        val card = initial.view.document.snapshot.actions.legalCards.first()
        val before = store.read()
        val humanMoves = AtomicInteger()
        val visible = mutableStateOf(true)
        compose.setContent {
            AtoutiaTheme {
                if (visible.value) GameModeHost(initialMode = "SOLO", controllerFactory = {
                    val runtime = AndroidOfflineRuntime(context)
                    OfflineSoloController(object : OfflineRuntime {
                        override fun request(json: String): String {
                            if (JSONObject(json).getString("method") == "human") humanMoves.incrementAndGet()
                            return runtime.request(json)
                        }
                        override fun close() = runtime.close()
                    }, store) { error("Must restore the existing match") }
                }, preferencesLoader = { SoloPreferences.decode(settings.read()) }, onlineContent = { error("No online services") })
            }
        }
        fun node(card: PlayerCard) = compose.onNodeWithTag("hand-${card.rank.name}-${card.suit.name}", useUnmergedTree = true)
        try {
            compose.waitUntil(20_000) { compose.onAllNodesWithTag("player-hand").fetchSemanticsNodes().isNotEmpty() }
            node(card).assertIsDisplayed().performTouchInput { click(Offset(8.dp.toPx(), 28.dp.toPx())) }
            if (confirm) {
                compose.onNodeWithTag("solo-card-confirmation").assertIsDisplayed()
                assertEquals(before, store.read())
                assertEquals(0, humanMoves.get())
                compose.onNodeWithText("Annuler").performClick()
                assertEquals(before, store.read())
                assertEquals(0, humanMoves.get())
                node(card).performTouchInput { click(Offset(8.dp.toPx(), 28.dp.toPx())) }
                compose.onNodeWithText("Jouer la carte").performClick()
            }
            compose.waitUntil(10_000) { humanMoves.get() == 1 && store.read() != before }
            compose.onNodeWithTag("solo-card-confirmation").assertDoesNotExist()
            node(card).assertDoesNotExist()
            assertEquals(1, humanMoves.get())
        } finally {
            compose.runOnIdle { visible.value = false }
            directory.deleteRecursively()
        }
    }
}
