package com.svobnick.planning_poker.controllers

import tools.jackson.databind.json.JsonMapper
import com.svobnick.planning_poker.model.Task
import com.svobnick.planning_poker.model.request.CreateRoomRequest
import com.svobnick.planning_poker.model.request.JoinRoomRequest
import com.svobnick.planning_poker.model.response.JoinRoomResponse
import com.svobnick.planning_poker.service.RoomService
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
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@ExtendWith(SpringExtension::class)
@WebMvcTest(RoomController::class)
class RoomControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockitoBean
    lateinit var roomService: RoomService

    @MockitoBean
    lateinit var messaging: SimpMessagingTemplate

    @Autowired
    lateinit var objectMapper: JsonMapper

    @Test
    fun createNewRoom() {
        val request = CreateRoomRequest("Alice")
        val response = JoinRoomResponse("room1", "user1", Task(roomId = "room1"))

        `when`(roomService.createNewRoom(org.mockito.kotlin.any())).thenReturn(response)

        mockMvc.perform(post("/api/create")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.roomId").value("room1"))
            .andExpect(jsonPath("$.userId").value("user1"))
    }

    @Test
    fun joinToRoom() {
        val request = JoinRoomRequest("room1", "Bob")
        val response = JoinRoomResponse("room1", "user2", Task(roomId = "room1"))

        `when`(roomService.joinToRoom(org.mockito.kotlin.any())).thenReturn(response)

        mockMvc.perform(post("/api/join")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.roomId").value("room1"))
            .andExpect(jsonPath("$.userId").value("user2"))

        org.mockito.Mockito.verify(messaging).convertAndSend(
            org.mockito.kotlin.eq("/task/players/room1"),
            org.mockito.kotlin.any<Any>()
        )
    }
}