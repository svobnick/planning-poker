package com.svobnick.planning_poker.service

import com.svobnick.planning_poker.storage.RoomStorage
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import java.time.Duration

class RoomCleanupTest {

    private val rooms = RoomStorage()
    private val roomService = RoomService(rooms, mock<RoomEvents>())

    private fun room(idleFor: Duration): String {
        val roomId = roomService.create("Alice").roomId
        rooms.get(roomId)!!.lastActivityAt = System.currentTimeMillis() - idleFor.toMillis()
        return roomId
    }

    @Test
    fun removesOnlyOldEmptyRooms() {
        val old = room(Duration.ofHours(7))
        val fresh = room(Duration.ofMinutes(5))
        val busy = room(Duration.ofHours(7))
        val presence = mock<PresenceService> {
            on { hasPlayers(busy) } doReturn true
        }

        RoomCleanup(rooms, roomService, presence, Duration.ofHours(6)).removeEmptyRooms()

        assertEquals(setOf(fresh, busy), rooms.all().map { it.roomId }.toSet())
        assertNull(rooms.get(old))
    }
}
