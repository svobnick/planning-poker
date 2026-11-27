package com.svobnick.planning_poker.service

import com.svobnick.planning_poker.model.Room
import com.svobnick.planning_poker.model.Task
import com.svobnick.planning_poker.model.Vote
import com.svobnick.planning_poker.model.request.ChangeTaskNameRequest
import com.svobnick.planning_poker.model.request.VoteRequest
import com.svobnick.planning_poker.storage.RoomStorage
import com.svobnick.planning_poker.storage.TaskStorage
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.jupiter.MockitoExtension
import java.util.*

@ExtendWith(MockitoExtension::class)
class TaskServiceTest {

    @Mock
    lateinit var taskStorage: TaskStorage

    @Mock
    lateinit var roomStorage: RoomStorage

    @InjectMocks
    lateinit var taskService: TaskService

    @Test
    fun createNewTask() {
        val roomId = "room1"
        val userId = "user1"
        val username = "Alice"
        val task = Task(roomId = roomId)
        
        `when`(taskStorage.save(org.mockito.kotlin.any())).thenAnswer { it.arguments[0] }

        val result = taskService.createNewTask(roomId, userId, username)

        assertNotNull(result)
        assertEquals(roomId, result.roomId)
        assertTrue(result.name2votes.containsKey(userId))
        assertEquals(username, result.name2votes[userId]?.username)
        verify(taskStorage, times(1)).save(org.mockito.kotlin.any())
    }

    @Test
    fun getTask() {
        val taskId = "task1"
        val task = Task(roomId = "room1")
        task.taskId = taskId
        
        `when`(taskStorage.findById(taskId)).thenReturn(Optional.of(task))

        val result = taskService.getTask(taskId)

        assertEquals(taskId, result.taskId)
    }

    @Test
    fun updateTaskName() {
        val taskId = "task1"
        val newName = "New Task Name"
        val task = Task(roomId = "room1")
        task.taskId = taskId
        
        `when`(taskStorage.findById(taskId)).thenReturn(Optional.of(task))
        `when`(taskStorage.save(org.mockito.kotlin.any())).thenReturn(task)

        val request = ChangeTaskNameRequest(taskId, newName)
        val result = taskService.updateTaskName(request)

        assertEquals(newName, result)
        assertEquals(newName, task.name)
    }

    @Test
    fun vote() {
        val taskId = "task1"
        val userId = "user1"
        val username = "Alice"
        val voteValue = 5.0f
        val task = Task(roomId = "room1")
        task.taskId = taskId
        
        `when`(taskStorage.findById(taskId)).thenReturn(Optional.of(task))
        `when`(taskStorage.save(org.mockito.kotlin.any())).thenReturn(task)

        val request = VoteRequest(taskId, userId, username, voteValue)
        val result = taskService.vote(request)

        assertTrue(result.name2votes.containsKey(userId))
        assertEquals(voteValue, result.name2votes[userId]?.vote)
    }

    @Test
    fun isVoteOver() {
        val votes = listOf(
            Vote("Alice", 5.0f),
            Vote("Bob", 3.0f)
        )
        assertTrue(taskService.isVoteOver(votes))

        val incompleteVotes = listOf(
            Vote("Alice", 5.0f),
            Vote("Bob", null)
        )
        assertFalse(taskService.isVoteOver(incompleteVotes))
    }

    @Test
    fun computeResult() {
        val votes = mutableMapOf(
            "user1" to Vote("Alice", 5.0f),
            "user2" to Vote("Bob", 3.0f),
            "user3" to Vote("Charlie", 5.0f)
        )
        val startAt = System.currentTimeMillis() - 1000

        val result = taskService.computeResult(votes, startAt)

        assertEquals(5.0f, result.average, 0.01f)
        assertEquals(3, result.votesAmount)
        assertTrue(result.votes2names.containsKey(5.0f))
        assertTrue(result.votes2names.containsKey(3.0f))
        assertEquals(2, result.votes2names[5.0f]?.size)
    }

    @Test
    fun startNewTaskRequest() {
        val roomId = "room1"
        val oldTaskId = "task1"
        val oldTask = Task(roomId = roomId)
        oldTask.taskId = oldTaskId
        oldTask.name2votes["user1"] = Vote("Alice", 5.0f)
        
        val room = Room()
        room.roomId = roomId

        `when`(taskStorage.findById(oldTaskId)).thenReturn(Optional.of(oldTask))
        `when`(roomStorage.findById(roomId)).thenReturn(Optional.of(room))
        `when`(roomStorage.save(org.mockito.kotlin.any())).thenReturn(room)
        `when`(taskStorage.save(org.mockito.kotlin.any())).thenAnswer {
            (it.arguments[0] as Task).also { task -> task.taskId = "task2" }
        }

        val result = taskService.startNewTaskRequest(roomId, oldTaskId)

        assertNotNull(result)
        assertEquals(roomId, result.roomId)
        assertTrue(result.name2votes.containsKey("user1"))
        assertNull(result.name2votes["user1"]?.vote) // Vote should be reset
        assertEquals("task2", result.taskId) // New task must be stored, otherwise nobody can vote on it
        assertEquals(result, room.task)
        verify(roomStorage, times(1)).save(org.mockito.kotlin.any())
    }
}
