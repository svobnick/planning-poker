package com.svobnick.planning_poker.utils

import com.svobnick.planning_poker.model.Task
import com.svobnick.planning_poker.model.Vote
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ResultCalculatorTest {

    private fun votes(vararg values: Float?) =
        values.mapIndexed { i, v -> "user$i" to Vote("name$i", v) }.toMap()

    @Test
    fun sameVotesGiveThatCard() {
        for (card in listOf(0.5f, 1f, 2f, 3f, 5f, 8f, 13f, 21f, 34f, 55f)) {
            assertEquals(Pair(2, card), ResultCalculator.computeResult(votes(card, card)))
        }
    }

    @Test
    fun averageRoundsUpToNextCard() {
        // 3 and 5 are neighbours, so the average sits between them and rounds up to 5
        assertEquals(Pair(2, 5f), ResultCalculator.computeResult(votes(3f, 5f)))
        // 1 and 13 are 5 cards apart, the middle is 5
        assertEquals(Pair(2, 5f), ResultCalculator.computeResult(votes(1f, 13f)))
    }

    @Test
    fun missingVotesAreIgnored() {
        assertEquals(Pair(1, 8f), ResultCalculator.computeResult(votes(8f, null)))
        assertEquals(Pair(0, 0f), ResultCalculator.computeResult(votes(null, null)))
    }

    @Test
    fun resultGroupsNamesByCard() {
        val task = Task("t1", "r1", startAt = 1000)
        task.name2votes.putAll(mapOf(
            "a" to Vote("Alice", 5f), "b" to Vote("Bob", 5f), "c" to Vote("Carol", 13f), "d" to Vote("Dan", null)
        ))
        val result = ResultCalculator.result(task, now = 61_000)
        assertEquals(8f, result.average)
        assertEquals(3, result.votesAmount)
        assertEquals(60_000, result.elapsedTime)
        assertEquals(mapOf(5f to listOf("Alice", "Bob"), 13f to listOf("Carol")), result.votes2names)
    }
}
