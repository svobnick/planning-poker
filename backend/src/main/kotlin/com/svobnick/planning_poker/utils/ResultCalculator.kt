package com.svobnick.planning_poker.utils

import com.svobnick.planning_poker.model.Task
import com.svobnick.planning_poker.model.Vote
import com.svobnick.planning_poker.model.response.TaskResultResponse
import kotlin.math.ceil

object ResultCalculator {
    val cards = listOf(0.5f, 1f, 2f, 3f, 5f, 8f, 13f, 21f, 34f, 55f)

    fun result(task: Task, now: Long = System.currentTimeMillis()): TaskResultResponse {
        val (votesAmount, average) = computeResult(task.name2votes)
        val votes2names = task.name2votes.values
            .filter { it.vote != null }
            .groupBy({ it.vote!! }, { it.username })
            .mapValues { it.value.toMutableList() }
        return TaskResultResponse(average, now - task.startAt, votesAmount, votes2names)
    }

    /**
     * Averages votes by their card position (not by raw value, so one 55 doesn't
     * outweigh everything) and rounds up to the nearest card.
     */
    internal fun computeResult(votes: Map<String, Vote>): Pair<Int, Float> {
        val indexes = votes.values.mapNotNull { it.vote }.map { vote ->
            cards.indexOf(vote).also { require(it >= 0) { "Unknown card: $vote" } }
        }
        if (indexes.isEmpty()) {
            return Pair(0, 0f)
        }
        val averageIndex = ceil(indexes.average()).toInt()
        return Pair(indexes.size, cards[averageIndex])
    }
}
