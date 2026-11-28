package com.svobnick.planning_poker.model.request

data class VoteRequest(
    val taskId: String,
    val userId: String,
    val vote: Float,
    val userName: String? = null, // ignored, the name the player joined with is used
)
