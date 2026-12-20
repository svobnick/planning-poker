package com.svobnick.planning_poker.service

import com.svobnick.planning_poker.model.Room
import com.svobnick.planning_poker.model.Task
import com.svobnick.planning_poker.model.Vote
import com.svobnick.planning_poker.model.response.JoinRoomResponse
import com.svobnick.planning_poker.model.response.TaskResultResponse
import com.svobnick.planning_poker.storage.RoomStorage
import com.svobnick.planning_poker.utils.ResultCalculator
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.util.UUID

/**
 * Everything players do in a room. Each action runs under the room lock, so players acting
 * at the same moment can't lose each other's changes, and a round is finished exactly once.
 */
@Service
class RoomService(
    private val rooms: RoomStorage,
    private val events: RoomEvents,
    // Rooms live in memory, so a public server needs a cap against someone creating them in a loop.
    @Value("\${poker.max-rooms:1000}") private val maxRooms: Int = 1000,
) {
    fun create(username: String): JoinRoomResponse {
        val name = cleanName(username)
        if (rooms.count() >= maxRooms) {
            throw ConflictException("Too many rooms right now, try again later")
        }
        val roomId = newId()
        val userId = newId()
        val task = Task(newId(), roomId)
        task.name2votes[userId] = Vote(name, null)
        rooms.add(Room(roomId, task))
        return JoinRoomResponse(roomId, userId, task.snapshot())
    }

    fun join(roomId: String, username: String): JoinRoomResponse {
        val name = cleanName(username)
        return inRoom(roomId) { room ->
            if (room.task.name2votes.size >= MAX_PLAYERS) {
                throw ConflictException("The room is full")
            }
            val userId = newId()
            room.task.name2votes[userId] = Vote(name, null)
            events.players(room.task)
            JoinRoomResponse(roomId, userId, room.task.snapshot())
        }
    }

    fun currentTask(roomId: String): Task = inRoom(roomId) { it.task.snapshot() }

    fun rename(roomId: String, taskId: String, name: String) {
        require(name.length <= MAX_TASK_NAME) { "Task name is too long" }
        inRoom(roomId) { room ->
            val task = currentRound(room, taskId)
            task.name = name
            events.name(task)
        }
    }

    fun vote(roomId: String, taskId: String, userId: String, vote: Float) {
        require(vote in ResultCalculator.cards) { "No such card: $vote" }
        inRoom(roomId) { room ->
            val task = currentRound(room, taskId)
            if (task.result != null) {
                throw ConflictException("The round is over")
            }
            val player = task.name2votes[userId] ?: throw NotFoundException("No player $userId in the room")
            task.name2votes[userId] = player.copy(vote = vote, online = true)
            events.players(task)
            if (isVoteOver(task.name2votes.values)) {
                finish(task)
            }
        }
    }

    // Stop button. Pressing it again, or by two players at once, keeps the first result.
    fun finish(roomId: String, taskId: String): TaskResultResponse = inRoom(roomId) { room ->
        val task = currentRound(room, taskId)
        if (task.result == null) {
            finish(task)
        }
        task.result!!
    }

    // Start button. When two players press it at once, the second one gets the round the first one started.
    fun startNewRound(roomId: String, oldTaskId: String): Task = inRoom(roomId) { room ->
        if (room.task.taskId == oldTaskId) {
            val task = Task(newId(), roomId)
            room.task.name2votes.forEach { (userId, vote) -> task.name2votes[userId] = vote.copy(vote = null) }
            room.task = task
            events.newRound(task)
        }
        room.task.snapshot()
    }

    // A player opened or closed the room page. Does nothing for a room or player that is gone.
    fun setOnline(roomId: String, userId: String, online: Boolean) {
        val room = rooms.get(roomId) ?: return
        synchronized(room) {
            val task = room.task
            val player = task.name2votes[userId] ?: return
            if (player.online == online) {
                return
            }
            task.name2votes[userId] = player.copy(online = online)
            events.players(task)
            if (!online && task.result == null && isVoteOver(task.name2votes.values)) {
                finish(task)
            }
        }
    }

    // Removes the room unless someone used it after the given time. Returns true if removed.
    fun removeIfIdle(room: Room, idleSince: Long): Boolean = synchronized(room) {
        if (room.lastActivityAt >= idleSince) {
            return false
        }
        rooms.remove(room.roomId)
        true
    }

    // The round is over when everyone still in the room has voted. Players who left don't block it.
    internal fun isVoteOver(votes: Collection<Vote>): Boolean {
        val present = votes.filter { it.online }
        return present.isNotEmpty() && present.all { it.vote != null }
    }

    private fun finish(task: Task) {
        task.result = ResultCalculator.result(task)
        events.result(task)
    }

    private fun currentRound(room: Room, taskId: String): Task {
        if (room.task.taskId != taskId) {
            throw ConflictException("A new round has already started")
        }
        return room.task
    }

    private fun <T> inRoom(roomId: String, action: (Room) -> T): T {
        val room = rooms.get(roomId) ?: throw NotFoundException("Room $roomId not found")
        return synchronized(room) {
            if (rooms.get(roomId) !== room) {
                throw NotFoundException("Room $roomId not found") // removed by cleanup while we waited
            }
            action(room)
        }
    }

    private fun cleanName(username: String): String {
        val name = username.trim()
        require(name.isNotEmpty()) { "Name is empty" }
        require(name.length <= MAX_NAME) { "Name is too long" }
        return name
    }

    private fun newId() = UUID.randomUUID().toString()

    companion object {
        const val MAX_NAME = 40
        const val MAX_TASK_NAME = 1000
        const val MAX_PLAYERS = 100
    }
}
