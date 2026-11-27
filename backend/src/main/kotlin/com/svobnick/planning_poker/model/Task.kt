package com.svobnick.planning_poker.model

import com.svobnick.planning_poker.model.response.TaskResultResponse

data class Task(
    var taskId: String? = null,
    val roomId: String,
    var name: String = "",
    val startAt: Long = System.currentTimeMillis(),
    val name2votes: MutableMap<String, Vote> = HashMap(), // userId -> username and vote
    var result: TaskResultResponse? = null // set when the round is over, so a refreshed page can show it
) : HasId {
    override fun id(): String? {
        return taskId
    }

    override fun setId(id: String) {
        taskId = id
    }
}