package com.svobnick.planning_poker.api

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

/** The whole app on a real port: REST calls from "browsers" and their WebSocket connections. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = ["poker.leave-grace=PT1M"])
class ApiIntegrationTest {

    @LocalServerPort
    var port = 0
    lateinit var http: Http

    @BeforeEach
    fun setUp() {
        http = Http(port)
    }

    private fun create(name: String) = http.post("/api/create", mapOf("username" to name)).also { assertEquals(200, it.status) }.json()
    private fun join(roomId: String, name: String) = http.post("/api/join", mapOf("roomId" to roomId, "username" to name))
    private fun vote(roomId: String, taskId: String, userId: String, card: Float) =
        http.post("/api/vote/$roomId", mapOf("taskId" to taskId, "userId" to userId, "vote" to card))

    @Test
    fun fullRound() {
        val alice = create("Alice")
        val roomId = alice["roomId"].asString()
        val taskId = alice["task"]["taskId"].asString()

        Stomp(port).use { tab ->
            val players = tab.subscribe("/task/players/$roomId")
            val results = tab.subscribe("/task/result/$roomId")
            val rounds = tab.subscribe("/task/new/$roomId")
            tab.sync(roomId, taskId, "Login page")

            val bob = join(roomId, "Bob").json()
            assertEquals(setOf("Alice", "Bob"), json.readTree(players.next()).values().map { it["username"].asString() }.toSet())

            assertEquals(200, vote(roomId, taskId, alice["userId"].asString(), 3f).status)
            assertEquals(200, vote(roomId, taskId, bob["userId"].asString(), 5f).status)

            val result = json.readTree(results.next())
            assertEquals(5f, result["average"].floatValue())
            assertEquals(2, result["votesAmount"].intValue())

            // A refreshed page gets the round with its result
            val current = http.get("/api/room/$roomId").json()
            assertEquals("Login page", current["name"].asString())
            assertEquals(2, current["result"]["votesAmount"].intValue())

            // Play again
            val next = http.post("/api/start/$roomId", taskId).json()
            assertEquals(next["taskId"], json.readTree(rounds.next())["taskId"])
            assertTrue(next["result"].isNull)
            assertTrue(next["name2votes"].values().all { it["vote"].isNull })
        }
    }

    @Test
    fun errors() {
        val alice = create("Alice")
        val roomId = alice["roomId"].asString()
        val taskId = alice["task"]["taskId"].asString()
        val userId = alice["userId"].asString()

        assertEquals(404, http.get("/api/room/nope").status)
        assertEquals(404, join("nope", "Bob").status)
        assertEquals(400, join(roomId, "  ").status)
        assertEquals(400, http.post("/api/join", "{broken").status)
        assertEquals(400, vote(roomId, taskId, userId, 4f).status)
        assertEquals(404, vote(roomId, taskId, "stranger", 3f).status)
        assertEquals(409, vote(roomId, "old-task", userId, 3f).status)

        assertEquals(200, http.post("/api/finish/$roomId", taskId).status)
        val late = vote(roomId, taskId, userId, 3f)
        assertEquals(409, late.status)
        assertEquals("The round is over", late.json()["error"].asString())
    }

    @Test
    fun twoStartPressesGiveOneRound() {
        val alice = create("Alice")
        val roomId = alice["roomId"].asString()
        val taskId = alice["task"]["taskId"].asString()
        val first = http.post("/api/start/$roomId", taskId).json()["taskId"]
        val second = http.post("/api/start/$roomId", taskId).json()["taskId"]
        assertEquals(first, second)
    }

    // The case that broke before: a team joins and votes at the same moment.
    @Test
    fun manyPlayersAtOnce() {
        val host = create("Host")
        val roomId = host["roomId"].asString()
        val taskId = host["task"]["taskId"].asString()

        Stomp(port).use { tab ->
            val results = tab.subscribe("/task/result/$roomId")
            tab.sync(roomId, taskId, "sync")

            val joins = (1..60).map { http.postAsync("/api/join", mapOf("roomId" to roomId, "username" to "p$it")) }
            val responses = CompletableFuture.allOf(*joins.toTypedArray()).thenApply { joins.map { it.join() } }.get(20, TimeUnit.SECONDS)
            assertEquals(listOf(200), responses.map { it.status }.distinct())
            val room = http.get("/api/room/$roomId").json()["name2votes"]
            assertEquals(61, room.size())

            val users = room.propertyNames().toList()
            val votes = users.map { http.postAsync("/api/vote/$roomId", mapOf("taskId" to taskId, "userId" to it, "vote" to 8f)) }
            CompletableFuture.allOf(*votes.toTypedArray()).get(20, TimeUnit.SECONDS)
            assertEquals(listOf(200), votes.map { it.join().status }.distinct())

            assertEquals(61, json.readTree(results.next())["votesAmount"].intValue())
            assertNull(results.poll(500, TimeUnit.MILLISECONDS), "the result must be sent once")
        }
    }

    @Test
    fun frontendRoutes() {
        val page = http.get("/room/some-room")
        assertEquals(200, page.status)
        assertTrue(page.body.contains("test page"))
        assertEquals(200, http.get("/").status)
        assertEquals(404, http.get("/assets/missing.js").status)
        assertEquals(404, http.get("/api/unknown").status)
    }
}
