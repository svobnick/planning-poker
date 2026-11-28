package com.svobnick.planning_poker.service

import com.svobnick.planning_poker.storage.RoomStorage
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import java.time.Duration

class PresenceServiceTest {

    private val rooms = RoomStorage()
    private val roomService = RoomService(rooms, mock<RoomEvents>())
    private val presence = PresenceService(rooms, roomService, Duration.ofMillis(50))

    private val alice = roomService.create("Alice")
    private val roomId = alice.roomId
    private val bob = roomService.join(roomId, "Bob").userId
    private fun task() = roomService.currentTask(roomId)

    @AfterEach
    fun tearDown() = presence.stop()

    private fun eventually(check: () -> Boolean) {
        val until = System.currentTimeMillis() + 2000
        while (!check()) {
            assertTrue(System.currentTimeMillis() < until, "condition not reached in time")
            Thread.sleep(10)
        }
    }

    @Test
    fun playerWhoClosedTheTabStopsBlockingTheRound() {
        presence.enter("s1", roomId, alice.userId)
        presence.enter("s2", roomId, bob)
        roomService.vote(roomId, task().taskId, alice.userId, 5f)
        presence.leave("s2")

        eventually { task().result != null }
        assertFalse(task().name2votes[bob]!!.online)
    }

    @Test
    fun refreshDoesNotCountAsLeaving() {
        presence.enter("s2", roomId, bob)
        presence.leave("s2")
        presence.enter("s3", roomId, bob) // the same player is back within the grace period

        Thread.sleep(200)
        assertTrue(task().name2votes[bob]!!.online)
    }

    @Test
    fun playerWhoNeverOpenedTheRoomIsMarkedGone() {
        presence.expect(roomId, bob)
        eventually { !task().name2votes[bob]!!.online }
    }

    @Test
    fun comingBackMarksPlayerOnline() {
        presence.expect(roomId, bob)
        eventually { !task().name2votes[bob]!!.online }
        presence.enter("s2", roomId, bob)
        assertTrue(task().name2votes[bob]!!.online)
    }

    @Test
    fun enteringTouchesTheRoom() {
        val room = rooms.get(roomId)!!
        room.lastActivityAt = 0
        presence.enter("s1", roomId, alice.userId)
        assertTrue(room.lastActivityAt > 0)
    }

    @Test
    fun hasPlayers() {
        assertFalse(presence.hasPlayers(roomId))
        presence.enter("s1", roomId, alice.userId)
        assertTrue(presence.hasPlayers(roomId))
        presence.leave("s1")
        assertFalse(presence.hasPlayers(roomId))
    }
}
