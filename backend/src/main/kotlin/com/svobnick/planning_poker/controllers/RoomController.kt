package com.svobnick.planning_poker.controllers

import com.svobnick.planning_poker.model.Task
import com.svobnick.planning_poker.model.request.CreateRoomRequest
import com.svobnick.planning_poker.model.request.JoinRoomRequest
import com.svobnick.planning_poker.model.response.JoinRoomResponse
import com.svobnick.planning_poker.service.PresenceService
import com.svobnick.planning_poker.service.RoomService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api")
class RoomController(
    private val roomService: RoomService,
    private val presence: PresenceService,
) {
    @PostMapping("/create")
    fun createNewRoom(@RequestBody request: CreateRoomRequest): JoinRoomResponse =
        roomService.create(request.username).also { presence.expect(it.roomId, it.userId) }

    @PostMapping("/join")
    fun joinToRoom(@RequestBody request: JoinRoomRequest): JoinRoomResponse =
        roomService.join(request.roomId, request.username).also { presence.expect(it.roomId, it.userId) }

    @GetMapping("/room/{roomId}")
    fun getCurrentTask(@PathVariable roomId: String): Task = roomService.currentTask(roomId)
}
