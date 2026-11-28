package com.svobnick.planning_poker.model

import com.svobnick.planning_poker.model.response.TaskResultResponse

/** One round of voting. Changed only under the room lock; send snapshot() to clients. */
data class Task(
    val taskId: String,
    val roomId: String,
    var name: String = "",
    val startAt: Long = System.currentTimeMillis(),
    val name2votes: MutableMap<String, Vote> = LinkedHashMap(), // userId -> username and vote
    var result: TaskResultResponse? = null // set when the round is over, so a refreshed page can show it
) {
    fun snapshot(): Task = copy(name2votes = LinkedHashMap(name2votes))
}
