package tech.devoo.atoutia.offline

import org.json.JSONObject
import tech.devoo.atoutia.network.game.PlayerClientSnapshotDocument
import tech.devoo.atoutia.network.game.PlayerGameCommand
import tech.devoo.atoutia.network.game.CompletedTrickSnapshot
import tech.devoo.atoutia.network.game.PlayedCardSnapshot
import tech.devoo.atoutia.network.game.PlayerCard
import tech.devoo.atoutia.network.game.CardRank
import tech.devoo.atoutia.network.game.CardSuit
import tech.devoo.atoutia.network.game.PlayerSnapshotJson
import tech.devoo.atoutia.network.room.PlayerPosition
import tech.devoo.atoutia.ui.game.GameViewState
import java.util.concurrent.atomic.AtomicBoolean

internal interface OfflineRuntime : AutoCloseable {
    /** Called from a single IO worker; never from the UI thread. */
    fun request(json: String): String
}

internal interface OfflineSaveStore {
    fun read(): String?
    fun write(save: String)
}

internal data class OfflineFrame(val revision: Int, val document: PlayerClientSnapshotDocument, val save: String, val botTable: SoloBotTable, val completedTrick: CompletedTrickSnapshot? = null) {
    companion object {
        fun parse(text: String): OfflineFrame {
            require(text.length <= 4 * 1024 * 1024) { "Offline response is too large." }
            val json = JSONObject(text)
            val revision = json.getInt("revision")
            require(revision >= 0)
            val document = PlayerSnapshotJson.parseDocument(json.getJSONObject("document").toString())
            require(document.snapshot.match.player == PlayerPosition.PLAYER_0)
            val save = json.getString("save")
            require(save.length <= 2 * 1024 * 1024)
            val table = SoloBotTable.fromPolicy(JSONObject(save).getString("botPolicy"))
            val trick = if (!json.has("completedTrick") || json.isNull("completedTrick")) null else {
                val raw = json.getJSONObject("completedTrick")
                require(raw.keys().asSequence().toSet() == setOf("dealNumber", "trickNumber", "trumpSuit", "winner", "plays"))
                val plays = raw.getJSONArray("plays")
                require(plays.length() == 4)
                CompletedTrickSnapshot(raw.get("dealNumber") as Int, raw.get("trickNumber") as Int,
                    CardSuit.valueOf(raw.getString("trumpSuit")), PlayerPosition.valueOf(raw.getString("winner")),
                    (0 until 4).map { index ->
                        val play = plays.getJSONObject(index)
                        require(play.keys().asSequence().toSet() == setOf("player", "card"))
                        val card = play.getJSONObject("card")
                        require(card.keys().asSequence().toSet() == setOf("suit", "rank"))
                        PlayedCardSnapshot(PlayerPosition.valueOf(play.getString("player")),
                            PlayerCard(CardSuit.valueOf(card.getString("suit")), CardRank.valueOf(card.getString("rank"))))
                    }).also { require(it.dealNumber <= document.snapshot.match.publicMatch.dealNumber) }
            }
            return OfflineFrame(revision, document, save, table, trick)
        }
    }
}

internal data class OfflineUpdate(val view: GameViewState, val saveFailed: Boolean, val statistics: OfflineStatistics, val botTable: SoloBotTable, val completedTrick: CompletedTrickSnapshot? = null)

/** Coordinates only the local runtime/file. It never constructs an account or HTTP API. */
internal class OfflineSoloController(
    private val runtime: OfflineRuntime,
    private val store: OfflineSaveStore,
    private val nextSeed: () -> Int,
) : AutoCloseable {
    private val closed = AtomicBoolean(false)
    private var progress: OfflineProgress? = null
    private fun loadProgress(): OfflineProgress = progress ?: OfflineProgress.decode(store.read()).also { progress = it }

    private fun execute(input: JSONObject, newGame: Boolean = false): OfflineUpdate {
        check(!closed.get()) { "Offline controller is closed." }
        val before = loadProgress()
        val frame = OfflineFrame.parse(runtime.request(input.toString()))
        check(!closed.get()) { "Offline controller was closed during the request." }
        val updated = before.accept(frame, newGame)
        progress = updated
        // A command may already have been applied: a save failure must not replay it.
        val saveFailed = try { store.write(updated.encode()); false } catch (_: Exception) { true }
        return OfflineUpdate(GameViewState(frame.revision, PlayerPosition.PLAYER_0, frame.document), saveFailed, updated.statistics, frame.botTable, frame.completedTrick)
    }

    fun resumeOrStart(newGamePolicy: String = SoloBotTable.CLASSIC.policy): OfflineUpdate {
        val save = loadProgress().engineSave
        return if (save == null) startNew(newGamePolicy) else execute(JSONObject().put("method", "restore").put("save", save))
    }

    fun startNew(botPolicy: String = SoloBotTable.CLASSIC.policy): OfflineUpdate = execute(JSONObject().put("method", "start").put("seed", nextSeed()).put("botPolicy", botPolicy), newGame = true)
    fun snapshot(): OfflineUpdate = execute(JSONObject().put("method", "snapshot"))
    fun stepBot(revision: Int): OfflineUpdate = execute(JSONObject().put("method", "bot").put("revision", revision))

    fun human(revision: Int, command: PlayerGameCommand): OfflineUpdate {
        val payload = when (command) {
            PlayerGameCommand.Pass -> JSONObject().put("type", "PASS")
            is PlayerGameCommand.Take -> JSONObject().put("type", "TAKE").put("suit", command.suit.name)
            is PlayerGameCommand.PlayCard -> JSONObject().put("type", "PLAY_CARD").put("card", JSONObject().put("suit", command.card.suit.name).put("rank", command.card.rank.name))
        }
        return execute(JSONObject().put("method", "human").put("revision", revision).put("command", payload))
    }

    override fun close() {
        if (closed.compareAndSet(false, true)) runtime.close()
    }
}
