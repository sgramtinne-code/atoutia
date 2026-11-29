package tech.devoo.atoutia.network.game

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class DealSummarySnapshotTest {
    private fun document(name: String) = JSONObject(javaClass.getResource("/offline/$name.json")!!.readText()).getJSONObject("document")

    @Test fun decodesTheRealPackagedEnginesFinalAwardsAndKeepsOldSnapshotsReadable() {
        for (name in listOf("won", "lost")) {
            val json = document(name)
            val wire = json.getJSONObject("snapshot").getJSONObject("match").getJSONObject("public").getJSONObject("lastDealSummary")
            val parsed = PlayerSnapshotJson.parseDocument(json.toString()).snapshot.match.publicMatch.lastDealSummary!!
            assertEquals(wire.getInt("dealNumber"), parsed.dealNumber)
            assertEquals(wire.getString("status"), parsed.status.name)
            assertEquals(wire.getJSONObject("awardedPoints").getInt("TEAM_0"), parsed.awardedPoints.team0)
            assertEquals(wire.getJSONObject("awardedPoints").getInt("TEAM_1"), parsed.awardedPoints.team1)
            json.getJSONObject("snapshot").getJSONObject("match").getJSONObject("public").remove("lastDealSummary")
            assertNull(PlayerSnapshotJson.parseDocument(json.toString()).snapshot.match.publicMatch.lastDealSummary)
        }
        assertNull(PlayerSnapshotJson.parseDocument(document("bid").toString()).snapshot.match.publicMatch.lastDealSummary)
    }

    @Test fun rejectsInvalidSummaryFieldsWithoutRelaxingTheExistingSnapshotSchema() {
        val changes: List<(JSONObject) -> Unit> = listOf(
            { it.put("seed", 42) }, { it.put("status", "WIN") }, { it.put("dealNumber", 0) },
            { it.put("dealNumber", Int.MAX_VALUE) }, { it.put("taker", JSONObject.NULL) },
            { it.put("pendingLitigePoints", -1) }, { it.put("carriedLitigePoints", 1.5) },
            { it.put("beloteTeam", "TEAM_2") },
            { it.getJSONObject("awardedPoints").put("TEAM_0", -1) },
            { it.getJSONObject("comparisonPoints").put("TEAM_1", 2147483648L) },
        )
        for (change in changes) {
            val json = document("won")
            change(json.getJSONObject("snapshot").getJSONObject("match").getJSONObject("public").getJSONObject("lastDealSummary"))
            assertThrows(AtoutiaGameApiException::class.java) { PlayerSnapshotJson.parseDocument(json.toString()) }
        }
    }

    @Test fun acceptsAnAllPassDealWithAPreservedPendingLitige() {
        val json = document("won")
        val summary = json.getJSONObject("snapshot").getJSONObject("match").getJSONObject("public").getJSONObject("lastDealSummary")
        summary.put("status", "ALL_PASSED").put("taker", JSONObject.NULL).put("trumpSuit", JSONObject.NULL)
            .put("beloteTeam", JSONObject.NULL).put("capotTeam", JSONObject.NULL)
            .put("comparisonPoints", JSONObject().put("TEAM_0", 0).put("TEAM_1", 0))
            .put("awardedPoints", JSONObject().put("TEAM_0", 0).put("TEAM_1", 0))
            .put("carriedLitigePoints", 0).put("pendingLitigePoints", 81)
        val parsed = PlayerSnapshotJson.parseDocument(json.toString()).snapshot.match.publicMatch.lastDealSummary!!
        assertEquals(DealSummaryStatus.ALL_PASSED, parsed.status)
        assertEquals(81, parsed.pendingLitigePoints)
        assertEquals(TeamPointsSnapshot(0, 0), parsed.awardedPoints)
    }

    @Test fun negotiatesTheExtensionOnSnapshotAndCommandRequestsAndAcceptsAnOlderBackend() {
        val json = document("playing")
        json.getJSONObject("snapshot").getJSONObject("match").getJSONObject("public").remove("lastDealSummary")
        val paths = mutableListOf<String>()
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            assertEquals("1", exchange.requestHeaders.getFirst("X-Atoutia-Deal-Summary"))
            assertEquals("Bearer atk1_test", exchange.requestHeaders.getFirst("Authorization"))
            paths.add(exchange.requestURI.path)
            exchange.requestBody.use { it.readBytes() }
            val seats = JSONArray()
            tech.devoo.atoutia.network.room.PlayerPosition.entries.forEach { seats.put(JSONObject().put("player", it.name).put("occupied", true)) }
            val bytes = JSONObject().put("formatVersion", 1).put("engineVersion", "0.1.0")
                .put("sessionId", "ms1_testroom").put("revision", 4).put("phase", "IN_PROGRESS")
                .put("player", "PLAYER_0").put("seats", seats).put("game", json.getJSONObject("snapshot")).toString().toByteArray()
            exchange.responseHeaders.set("Content-Type", "application/json; charset=utf-8")
            exchange.sendResponseHeaders(200, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        try {
            val api = HttpAtoutiaGameApi("http://127.0.0.1:${server.address.port}")
            assertNull(api.getPlayerSnapshot("ms1_testroom", "atk1_test").document.snapshot.match.publicMatch.lastDealSummary)
            assertNull(api.submitCommand("ms1_testroom", 3, "0.1.0", PlayerGameCommand.Pass, "atk1_test")
                .document.snapshot.match.publicMatch.lastDealSummary)
            assertEquals(listOf("/api/v1/rooms/ms1_testroom/snapshot", "/api/v1/rooms/ms1_testroom/commands"), paths)
        } finally { server.stop(0) }
    }
}
