package com.svobnick.planning_poker.service

import com.svobnick.planning_poker.storage.RoomStorage
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.Duration

/** Removes rooms that nobody has open and nobody has entered for a while, so memory doesn't grow forever. */
@Component
class RoomCleanup(
    private val rooms: RoomStorage,
    private val roomService: RoomService,
    private val presence: PresenceService,
    @Value("\${poker.room-ttl:PT6H}") private val ttl: Duration,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(fixedDelayString = "\${poker.cleanup-interval:PT10M}")
    fun removeEmptyRooms() {
        val idleSince = System.currentTimeMillis() - ttl.toMillis()
        val removed = rooms.all()
            .filter { !presence.hasPlayers(it.roomId) }
            .count { roomService.removeIfIdle(it, idleSince) }
        if (removed > 0) {
            log.info("Removed {} empty rooms", removed)
        }
    }
}
