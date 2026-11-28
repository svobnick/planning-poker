package com.svobnick.planning_poker.service

/** The room, round or player doesn't exist (404). */
class NotFoundException(message: String) : RuntimeException(message)

/** The request is valid but too late: the round is over or a new one has started (409). */
class ConflictException(message: String) : RuntimeException(message)
