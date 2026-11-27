package com.svobnick.planning_poker.controllers

import tools.jackson.databind.json.JsonMapper
import com.svobnick.planning_poker.model.Task
import com.svobnick.planning_poker.model.request.VoteRequest
import com.svobnick.planning_poker.model.response.TaskResultResponse
import com.svobnick.planning_poker.service.TaskService
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.http.MediaType
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.test.context.junit.jupiter.SpringExtension
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@ExtendWith(SpringExtension::class)
@WebMvcTest(TaskController::class)
class TaskControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockitoBean
    lateinit var taskService: TaskService

    @MockitoBean
    lateinit var messaging: SimpMessagingTemplate

    @Autowired
    lateinit var objectMapper: JsonMapper

    @Test
    fun vote() {
        val roomId = "room1"
        val request = VoteRequest("task1", "user1", "Alice", 5.0f)
        val task = Task(roomId = "room1")
        
        `when`(taskService.vote(org.mockito.kotlin.any())).thenReturn(task)
        `when`(taskService.isVoteOver(org.mockito.kotlin.any())).thenReturn(false)

        mockMvc.perform(post("/api/vote/$roomId")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk)

        org.mockito.Mockito.verify(messaging).convertAndSend(
            org.mockito.kotlin.eq("/task/players/room1"),
            org.mockito.kotlin.any<Any>()
        )
    }

    @Test
    fun vote_finishesTask() {
        val roomId = "room1"
        val request = VoteRequest("task1", "user1", "Alice", 5.0f)
        val task = Task(roomId = "room1")
        val result = TaskResultResponse(5.0f, 1000, 1, mutableMapOf())

        `when`(taskService.vote(org.mockito.kotlin.any())).thenReturn(task)
        `when`(taskService.isVoteOver(org.mockito.kotlin.any())).thenReturn(true)
        `when`(taskService.computeResult(org.mockito.kotlin.any(), org.mockito.kotlin.any())).thenReturn(result)

        mockMvc.perform(post("/api/vote/$roomId")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk)

        // Verify players update is sent
        org.mockito.Mockito.verify(messaging).convertAndSend(
            org.mockito.kotlin.eq("/task/players/room1"),
            org.mockito.kotlin.any<Any>()
        )

        // Verify result is sent because vote is over
        org.mockito.Mockito.verify(messaging).convertAndSend(
            org.mockito.kotlin.eq("/task/result/room1"),
            org.mockito.kotlin.any<TaskResultResponse>()
        )
    }

    @Test
    fun finishVote() {
        val roomId = "room1"
        val taskId = "task1"
        val task = Task(roomId = "room1")
        val result = TaskResultResponse(5.0f, 1000, 1, mutableMapOf())

        `when`(taskService.getTask(taskId)).thenReturn(task)
        `when`(taskService.computeResult(org.mockito.kotlin.any(), org.mockito.kotlin.any())).thenReturn(result)

        mockMvc.perform(post("/api/finish/$roomId")
            .contentType(MediaType.APPLICATION_JSON)
            .content(taskId)) // Body is just the string taskId
            .andExpect(status().isOk)

        org.mockito.Mockito.verify(messaging).convertAndSend(
            org.mockito.kotlin.eq("/task/result/room1"),
            org.mockito.kotlin.any<TaskResultResponse>()
        )
    }

    @Test
    fun startVote() {
        val roomId = "room1"
        val taskId = "task1"
        val newTask = Task(roomId = "room1")

        `when`(taskService.startNewTaskRequest(roomId, taskId)).thenReturn(newTask)

        mockMvc.perform(post("/api/start/$roomId")
            .contentType(MediaType.APPLICATION_JSON)
            .content(taskId)) // Body is just the string taskId
            .andExpect(status().isOk)

        org.mockito.Mockito.verify(messaging).convertAndSend(
            org.mockito.kotlin.eq("/task/new/room1"),
            org.mockito.kotlin.any<Task>()
        )
    }
}
