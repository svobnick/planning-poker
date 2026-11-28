package com.svobnick.planning_poker.service

import com.svobnick.planning_poker.model.Task
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Component

/**
 * What the room page hears over WebSocket. Called under the room lock, so messages leave
 * in the same order the changes happened, and always with copies of the round's state.
 */
@Component
class RoomEvents(private val messaging: SimpMessagingTemplate) {

    fun players(task: Task) {
        messaging.convertAndSend("/task/players/${task.roomId}", LinkedHashMap(task.name2votes) as Any)
    }

    fun name(task: Task) {
        messaging.convertAndSend("/task/name/${task.roomId}", task.name)
    }

    fun result(task: Task) {
        messaging.convertAndSend("/task/result/${task.roomId}", task.result!!)
    }

    fun newRound(task: Task) {
        messaging.convertAndSend("/task/new/${task.roomId}", task.snapshot())
    }
}
