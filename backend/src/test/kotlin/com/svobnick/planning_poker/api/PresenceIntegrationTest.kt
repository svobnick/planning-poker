package com.svobnick.planning_poker.api

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort

/** Players opening and closing the room page over a real WebSocket, with a short grace period. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = ["poker.leave-grace=PT0.3S"])
class PresenceIntegrationTest {

    @LocalServerPort
    var port = 0

    private val http by lazy { Http(port) }

    private class Room(val roomId: String, val taskId: String, val alice: String, val bob: String)

    private fun room(): Room {
        val alice = http.post("/api/create", mapOf("username" to "Alice")).json()
        val roomId = alice["roomId"].asString()
        val bob = http.post("/api/join", mapOf("roomId" to roomId, "username" to "Bob")).json()
        return Room(roomId, alice["task"]["taskId"].asString(), alice["userId"].asString(), bob["userId"].asString())
    }

    private fun bobOnline(room: Room) = http.get("/api/room/${room.roomId}").json()["name2votes"][room.bob]["online"].booleanValue()

    @Test
    fun closedTabStopsBlockingTheRound() {
        val room = room()
        Stomp(port).use { aliceTab ->
            val results = aliceTab.subscribe("/task/result/${room.roomId}")
            aliceTab.send("/app/enter/${room.roomId}", room.alice)
            aliceTab.sync(room.roomId, room.taskId, "sync")

            val bobTab = Stomp(port)
            bobTab.send("/app/enter/${room.roomId}", room.bob)
            bobTab.sync(room.roomId, room.taskId, "sync")

            http.post("/api/vote/${room.roomId}", mapOf("taskId" to room.taskId, "userId" to room.alice, "vote" to 8f))
            Thread.sleep(500)
            assertTrue(bobOnline(room), "Bob is still here, so the round waits for him")

            bobTab.close()
            assertEquals(1, json.readTree(results.next())["votesAmount"].intValue())
            assertFalse(bobOnline(room))
        }
    }

    @Test
    fun refreshIsNotLeaving() {
        val room = room()
        Stomp(port).use { it.send("/app/enter/${room.roomId}", room.bob); it.sync(room.roomId, room.taskId, "sync") }
        Stomp(port).use { tab ->
            tab.send("/app/enter/${room.roomId}", room.bob)
            tab.sync(room.roomId, room.taskId, "sync")
            Thread.sleep(700)
            assertTrue(bobOnline(room))
        }
    }

    @Test
    fun leavingTheRoomPage() {
        val room = room()
        Stomp(port).use { tab ->
            tab.send("/app/enter/${room.roomId}", room.bob)
            tab.send("/app/leave/${room.roomId}", room.bob)
            tab.sync(room.roomId, room.taskId, "sync")
            Thread.sleep(700)
            assertFalse(bobOnline(room))
        }
    }
}
