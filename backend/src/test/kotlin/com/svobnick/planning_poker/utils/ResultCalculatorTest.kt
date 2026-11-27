package com.svobnick.planning_poker.utils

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
}
