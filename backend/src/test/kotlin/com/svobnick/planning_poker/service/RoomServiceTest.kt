package com.svobnick.planning_poker.service

import com.svobnick.planning_poker.model.Room
import com.svobnick.planning_poker.model.Task
import com.svobnick.planning_poker.model.request.CreateRoomRequest
import com.svobnick.planning_poker.model.request.JoinRoomRequest
import com.svobnick.planning_poker.storage.RoomStorage
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension
import java.util.*

@ExtendWith(MockitoExtension::class)
class RoomServiceTest {

    @Mock
    lateinit var taskService: TaskService

    @Mock
    lateinit var roomStorage: RoomStorage

    @InjectMocks
    lateinit var roomService: RoomService

    @Test
    fun createNewRoom() {
        val username = "Alice"
        val request = CreateRoomRequest(username)
        val room = Room()
        room.roomId = "room1"
        val task = Task(roomId = room.roomId!!)

        `when`(roomStorage.save(org.mockito.kotlin.any())).thenReturn(room)
        `when`(taskService.createNewTask(org.mockito.kotlin.eq(room.roomId!!), org.mockito.kotlin.any(), org.mockito.kotlin.eq(username)))
            .thenReturn(task)

        val result = roomService.createNewRoom(request)

        assertNotNull(result)
        assertEquals(room.roomId, result.roomId)
        assertNotNull(result.userId)
        assertEquals(task, result.task)
    }

    @Test
    fun joinToRoom() {
        val roomId = "room1"
        val username = "Bob"
        val request = JoinRoomRequest(roomId, username)
        val room = Room()
        room.roomId = roomId
        val task = Task(roomId = roomId)
        task.taskId = "task1"
        room.task = task

        `when`(roomStorage.findById(roomId)).thenReturn(Optional.of(room))
        `when`(taskService.getTask(task.taskId!!)).thenReturn(task)

        val result = roomService.joinToRoom(request)

        assertNotNull(result)
        assertEquals(roomId, result.roomId)
        assertNotNull(result.userId)
        assertEquals(task, result.task)
        assertTrue(task.name2votes.containsKey(result.userId))
        assertEquals(username, task.name2votes[result.userId]?.username)
    }

    @Test
    fun joinToRoom_rejoin_createsNewUser() {
        val roomId = "room1"
        val username = "Bob"
        val request = JoinRoomRequest(roomId, username)
        val room = Room()
        room.roomId = roomId
        val task = Task(roomId = roomId)
        task.taskId = "task1"
        room.task = task

        `when`(roomStorage.findById(roomId)).thenReturn(Optional.of(room))
        `when`(taskService.getTask(task.taskId!!)).thenReturn(task)

        // First join
        val result1 = roomService.joinToRoom(request)
        
        // Second join (simulate rejoin)
        val result2 = roomService.joinToRoom(request)

        assertNotEquals(result1.userId, result2.userId)
        assertTrue(task.name2votes.containsKey(result1.userId))
        assertTrue(task.name2votes.containsKey(result2.userId))
        assertEquals(2, task.name2votes.size)
    }
}
