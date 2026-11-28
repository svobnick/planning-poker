package com.svobnick.planning_poker.model

data class Vote(
    val username: String,
    val vote: Float?,
    val online: Boolean = true // false when the player closed the tab or left the room
)