package com.svobnick.planning_poker.controllers

import com.svobnick.planning_poker.service.PresenceService
import org.springframework.context.event.EventListener
import org.springframework.messaging.handler.annotation.DestinationVariable
import org.springframework.messaging.handler.annotation.Header
import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.messaging.simp.SimpMessageHeaderAccessor
import org.springframework.stereotype.Controller
import org.springframework.web.socket.messaging.SessionDisconnectEvent

/** The room page says "enter" when it opens and "leave" when it closes; a closed tab is a disconnect. */
@Controller
class PresenceController(private val presence: PresenceService) {

    @MessageMapping("/enter/{roomId}")
    fun enter(
        @DestinationVariable roomId: String,
        @Payload userId: String,
        @Header(SimpMessageHeaderAccessor.SESSION_ID_HEADER) sessionId: String,
    ) = presence.enter(sessionId, roomId, userId)

    @MessageMapping("/leave/{roomId}")
    fun leave(@Header(SimpMessageHeaderAccessor.SESSION_ID_HEADER) sessionId: String) = presence.leave(sessionId)

    @EventListener
    fun onDisconnect(event: SessionDisconnectEvent) = presence.leave(event.sessionId)
}
