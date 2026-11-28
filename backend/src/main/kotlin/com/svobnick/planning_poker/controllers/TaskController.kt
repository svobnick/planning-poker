package com.svobnick.planning_poker.controllers

import com.svobnick.planning_poker.model.Task
import com.svobnick.planning_poker.model.request.ChangeTaskNameRequest
import com.svobnick.planning_poker.model.request.VoteRequest
import com.svobnick.planning_poker.model.response.TaskResultResponse
import com.svobnick.planning_poker.service.RoomService
import org.springframework.messaging.handler.annotation.DestinationVariable
import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseBody

@Controller
@RequestMapping("/api")
class TaskController(private val roomService: RoomService) {

    @MessageMapping("/change-name/{roomId}")
    fun change(@DestinationVariable roomId: String, @Payload request: ChangeTaskNameRequest) {
        roomService.rename(roomId, request.taskId, request.taskname)
    }

    @PostMapping("/vote/{roomId}")
    @ResponseBody
    fun vote(@PathVariable roomId: String, @RequestBody request: VoteRequest) {
        roomService.vote(roomId, request.taskId, request.userId, request.vote)
    }

    @PostMapping("/finish/{roomId}")
    @ResponseBody
    fun finishVote(@PathVariable roomId: String, @RequestBody taskId: String): TaskResultResponse =
        roomService.finish(roomId, taskId)

    @PostMapping("/start/{roomId}")
    @ResponseBody
    fun startVote(@PathVariable roomId: String, @RequestBody taskId: String): Task =
        roomService.startNewRound(roomId, taskId)
}
