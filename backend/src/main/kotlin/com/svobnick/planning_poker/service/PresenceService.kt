package com.svobnick.planning_poker.service

import com.svobnick.planning_poker.storage.RoomStorage
import jakarta.annotation.PreDestroy
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.time.Duration
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Knows which players have the room open. A player whose tabs are all closed is marked offline
 * after a short grace period (so a page refresh doesn't count as leaving), and stops blocking the round.
 */
@Service
class PresenceService(
    private val rooms: RoomStorage,
    private val roomService: RoomService,
    @Value("\${poker.leave-grace:PT15S}") private val grace: Duration,
) {
    private data class Player(val roomId: String, val userId: String)

    private val sessions = ConcurrentHashMap<String, Player>() // WebSocket session -> player
    private val scheduler = Executors.newSingleThreadScheduledExecutor()

    fun enter(sessionId: String, roomId: String, userId: String) {
        sessions.put(sessionId, Player(roomId, userId))?.let { later(it) }
        touch(roomId)
        update(Player(roomId, userId))
    }

    fun leave(sessionId: String) {
        val player = sessions.remove(sessionId) ?: return
        touch(player.roomId)
        later(player)
    }

    // A player who joined but never opened the room (closed the tab right away) is marked offline too.
    fun expect(roomId: String, userId: String) = later(Player(roomId, userId))

    fun hasPlayers(roomId: String): Boolean = sessions.values.any { it.roomId == roomId }

    private fun later(player: Player) {
        scheduler.schedule({ update(player) }, grace.toMillis(), TimeUnit.MILLISECONDS)
    }

    private fun touch(roomId: String) {
        rooms.get(roomId)?.lastActivityAt = System.currentTimeMillis()
    }

    private fun update(player: Player) {
        roomService.setOnline(player.roomId, player.userId, sessions.containsValue(player))
    }

    @PreDestroy
    fun stop() {
        scheduler.shutdownNow()
    }
}
