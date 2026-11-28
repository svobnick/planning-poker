package com.svobnick.planning_poker.model

/**
 * A room and its current round. The room object is also the lock: everything that reads or
 * changes the round does it inside synchronized(room) (see RoomService).
 */
class Room(
    val roomId: String,
    var task: Task,
) {
    val createdAt: Long = System.currentTimeMillis()

    // When someone last entered or left the room; empty rooms are removed some time after it.
    @Volatile
    var lastActivityAt: Long = createdAt
}
