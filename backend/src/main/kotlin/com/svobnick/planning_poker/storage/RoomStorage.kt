package com.svobnick.planning_poker.storage

import com.svobnick.planning_poker.model.Room
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap

/** All rooms, in memory only. */
@Component
class RoomStorage {
    private val rooms = ConcurrentHashMap<String, Room>()

    fun get(roomId: String): Room? = rooms[roomId]

    fun add(room: Room) {
        rooms[room.roomId] = room
    }

    fun all(): Collection<Room> = rooms.values

    fun count(): Int = rooms.size

    fun remove(roomId: String) {
        rooms.remove(roomId)
    }
}
