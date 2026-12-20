package com.svobnick.planning_poker.service

import com.svobnick.planning_poker.model.Vote
import com.svobnick.planning_poker.storage.RoomStorage
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.RepeatedTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import java.util.Collections
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class RoomServiceTest {

    private val rooms = RoomStorage()
    private val events = mock<RoomEvents>()
    private val service = RoomService(rooms, events)

    private fun room(vararg names: String): Pair<String, List<String>> {
        val created = service.create(names.first())
        val users = listOf(created.userId) + names.drop(1).map { service.join(created.roomId, it).userId }
        return created.roomId to users
    }

    private fun taskId(roomId: String) = service.currentTask(roomId).taskId

    @Nested
    inner class CreateAndJoin {
        @Test
        fun createAddsTheCreatorAsPlayer() {
            val created = service.create("  Alice ")
            assertEquals(Vote("Alice", null), created.task.name2votes[created.userId])
            assertEquals(created.task, service.currentTask(created.roomId))
        }

        @Test
        fun joinAddsPlayerAndTellsTheRoom() {
            val (roomId, users) = room("Alice", "Bob")
            assertEquals(listOf("Alice", "Bob"), service.currentTask(roomId).name2votes.values.map { it.username })
            assertEquals(2, users.toSet().size)
            verify(events).players(any())
        }

        @Test
        fun nameMustNotBeEmptyOrTooLong() {
            assertThrows<IllegalArgumentException> { service.create("   ") }
            assertThrows<IllegalArgumentException> { service.create("x".repeat(RoomService.MAX_NAME + 1)) }
            val (roomId, _) = room("Alice")
            assertThrows<IllegalArgumentException> { service.join(roomId, "") }
        }

        @Test
        fun unknownRoom() {
            assertThrows<NotFoundException> { service.join("nope", "Bob") }
            assertThrows<NotFoundException> { service.currentTask("nope") }
        }

        @Test
        fun roomLimit() {
            val limited = RoomService(RoomStorage(), events, maxRooms = 2)
            limited.create("Alice")
            limited.create("Bob")
            assertThrows<ConflictException> { limited.create("Carol") }
        }

        @Test
        fun fullRoom() {
            val (roomId, _) = room("Alice")
            repeat(RoomService.MAX_PLAYERS - 1) { service.join(roomId, "p$it") }
            assertThrows<ConflictException> { service.join(roomId, "one too many") }
        }

        @Test
        fun currentTaskIsACopy() {
            val (roomId, _) = room("Alice")
            val before = service.currentTask(roomId)
            service.join(roomId, "Bob")
            assertEquals(1, before.name2votes.size)
        }
    }

    @Nested
    inner class Voting {
        @Test
        fun lastVoteFinishesTheRound() {
            val (roomId, users) = room("Alice", "Bob")
            service.vote(roomId, taskId(roomId), users[0], 3f)
            assertNull(service.currentTask(roomId).result)

            service.vote(roomId, taskId(roomId), users[1], 5f)
            val result = service.currentTask(roomId).result!!
            assertEquals(5f, result.average)
            assertEquals(2, result.votesAmount)
            assertEquals(mapOf(3f to listOf("Alice"), 5f to listOf("Bob")), result.votes2names)
            verify(events).result(any())
        }

        @Test
        fun playerCanChangeTheirVoteBeforeTheEnd() {
            val (roomId, users) = room("Alice", "Bob")
            service.vote(roomId, taskId(roomId), users[0], 3f)
            service.vote(roomId, taskId(roomId), users[0], 8f)
            assertEquals(8f, service.currentTask(roomId).name2votes[users[0]]!!.vote)
        }

        @Test
        fun onlyCardsFromTheDeck() {
            val (roomId, users) = room("Alice")
            assertThrows<IllegalArgumentException> { service.vote(roomId, taskId(roomId), users[0], 4f) }
            assertThrows<IllegalArgumentException> { service.vote(roomId, taskId(roomId), users[0], 0f) }
        }

        @Test
        fun onlyPlayersOfTheRoom() {
            val (roomId, _) = room("Alice")
            assertThrows<NotFoundException> { service.vote(roomId, taskId(roomId), "stranger", 3f) }
            assertEquals(1, service.currentTask(roomId).name2votes.size)
        }

        @Test
        fun noVotesAfterTheRoundIsOver() {
            val (roomId, users) = room("Alice", "Bob")
            val taskId = taskId(roomId)
            service.finish(roomId, taskId)
            assertThrows<ConflictException> { service.vote(roomId, taskId, users[0], 3f) }
        }

        @Test
        fun noVotesForAnOldRound() {
            val (roomId, users) = room("Alice", "Bob")
            val oldTaskId = taskId(roomId)
            service.startNewRound(roomId, oldTaskId)
            assertThrows<ConflictException> { service.vote(roomId, oldTaskId, users[0], 3f) }
        }

        @Test
        fun votingBringsAGonePlayerBack() {
            val (roomId, users) = room("Alice", "Bob")
            service.setOnline(roomId, users[1], false)
            service.vote(roomId, taskId(roomId), users[1], 3f)
            assertTrue(service.currentTask(roomId).name2votes[users[1]]!!.online)
        }
    }

    @Nested
    inner class FinishAndStart {
        @Test
        fun stopTwiceKeepsTheFirstResult() {
            val (roomId, users) = room("Alice", "Bob")
            service.vote(roomId, taskId(roomId), users[0], 3f)
            val first = service.finish(roomId, taskId(roomId))
            val second = service.finish(roomId, taskId(roomId))
            assertSame(first, second)
            assertEquals(1, first.votesAmount)
            verify(events, times(1)).result(any())
        }

        @Test
        fun newRoundKeepsPlayersAndClearsVotes() {
            val (roomId, users) = room("Alice", "Bob")
            service.vote(roomId, taskId(roomId), users[0], 3f)
            service.setOnline(roomId, users[1], false)
            val old = service.currentTask(roomId)

            val round = service.startNewRound(roomId, old.taskId)
            assertNotEquals(old.taskId, round.taskId)
            assertNull(round.result)
            assertEquals(listOf(Vote("Alice", null), Vote("Bob", null, online = false)), round.name2votes.values.toList())
            assertEquals(round, service.currentTask(roomId))
        }

        @Test
        fun secondStartGetsTheSameNewRound() {
            val (roomId, _) = room("Alice", "Bob")
            val old = taskId(roomId)
            val first = service.startNewRound(roomId, old)
            val second = service.startNewRound(roomId, old)
            assertEquals(first.taskId, second.taskId)
            verify(events, times(1)).newRound(any())
        }

        @Test
        fun renameCurrentRoundOnly() {
            val (roomId, _) = room("Alice")
            val old = taskId(roomId)
            service.rename(roomId, old, "Login page")
            assertEquals("Login page", service.currentTask(roomId).name)
            assertThrows<IllegalArgumentException> { service.rename(roomId, old, "x".repeat(RoomService.MAX_TASK_NAME + 1)) }

            service.startNewRound(roomId, old)
            assertThrows<ConflictException> { service.rename(roomId, old, "too late") }
        }
    }

    @Nested
    inner class Presence {
        @Test
        fun goneVoterStopsBlockingTheRound() {
            val (roomId, users) = room("Alice", "Bob")
            service.vote(roomId, taskId(roomId), users[0], 8f)
            service.setOnline(roomId, users[1], false)
            assertEquals(1, service.currentTask(roomId).result!!.votesAmount)
        }

        @Test
        fun roundWhereEveryoneLeftIsNotOver() {
            val (roomId, users) = room("Alice", "Bob")
            users.forEach { service.setOnline(roomId, it, false) }
            assertNull(service.currentTask(roomId).result)
        }

        @Test
        fun nothingHappensWhenNothingChanged() {
            val (roomId, users) = room("Alice")
            service.setOnline(roomId, users[0], true)
            service.setOnline(roomId, "stranger", false)
            service.setOnline("nope", users[0], false)
            verify(events, never()).players(any())
        }

        @Test
        fun isVoteOver() {
            assertTrue(service.isVoteOver(listOf(Vote("A", 5f), Vote("B", 3f))))
            assertFalse(service.isVoteOver(listOf(Vote("A", 5f), Vote("B", null))))
            assertTrue(service.isVoteOver(listOf(Vote("A", 5f), Vote("B", null, online = false))))
            assertFalse(service.isVoteOver(listOf(Vote("B", null, online = false))))
            assertFalse(service.isVoteOver(emptyList()))
        }
    }

    @Nested
    inner class Cleanup {
        @Test
        fun removesOnlyIdleRooms() {
            val (roomId, _) = room("Alice")
            val room = rooms.get(roomId)!!
            assertFalse(service.removeIfIdle(room, room.lastActivityAt))
            assertTrue(service.removeIfIdle(room, room.lastActivityAt + 1))
            assertThrows<NotFoundException> { service.join(roomId, "Bob") }
        }
    }

    // Many players hitting the same room at the same moment, like a team voting together.
    @Nested
    inner class Parallel {
        private val pool = Executors.newFixedThreadPool(32)

        private fun together(count: Int, action: (Int) -> Unit) {
            val start = CyclicBarrier(count)
            val errors = Collections.synchronizedList(mutableListOf<Throwable>())
            (0 until count).map { i ->
                pool.submit {
                    try {
                        start.await(5, TimeUnit.SECONDS)
                        action(i)
                    } catch (e: Throwable) {
                        errors.add(e)
                    }
                }
            }.forEach { it.get(10, TimeUnit.SECONDS) }
            assertEquals(emptyList<Throwable>(), errors)
        }

        @RepeatedTest(20)
        fun everyJoinAndVoteCountsAndTheRoundEndsOnce() {
            val created = service.create("Host")
            val users = Collections.synchronizedList(mutableListOf(created.userId))
            together(30) { users.add(service.join(created.roomId, "p$it").userId) }
            assertEquals(31, service.currentTask(created.roomId).name2votes.size)

            val taskId = taskId(created.roomId)
            together(31) { service.vote(created.roomId, taskId, users[it], 5f) }

            val result = service.currentTask(created.roomId).result!!
            assertEquals(31, result.votesAmount)
            verify(events, times(1)).result(any())
        }

        @RepeatedTest(20)
        fun stopAndLastVoteAtOnceGiveOneResult() {
            val (roomId, users) = room("Alice", "Bob")
            val taskId = taskId(roomId)
            service.vote(roomId, taskId, users[0], 3f)
            var lateVote = false
            together(2) {
                if (it == 1) {
                    service.finish(roomId, taskId)
                } else try {
                    service.vote(roomId, taskId, users[1], 5f)
                } catch (_: ConflictException) {
                    lateVote = true // Stop won the race, so the vote came after the round was over
                }
            }
            verify(events, times(1)).result(any())
            assertEquals(if (lateVote) 1 else 2, service.currentTask(roomId).result!!.votesAmount)
        }

        @RepeatedTest(20)
        fun manyStartPressesGiveOneNewRound() {
            val (roomId, _) = room("Alice", "Bob")
            val old = taskId(roomId)
            val rounds = Collections.synchronizedSet(mutableSetOf<String>())
            together(10) { rounds.add(service.startNewRound(roomId, old).taskId) }
            assertEquals(1, rounds.size)
            verify(events, times(1)).newRound(any())
        }
    }
}
