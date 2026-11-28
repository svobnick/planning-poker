package com.svobnick.planning_poker.controllers

import com.svobnick.planning_poker.service.ConflictException
import com.svobnick.planning_poker.service.NotFoundException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

/** Turns service errors into 404 / 409 / 400 with a short message instead of a 500. */
@RestControllerAdvice
class ApiErrors {

    @ExceptionHandler(NotFoundException::class)
    fun notFound(e: NotFoundException) = error(HttpStatus.NOT_FOUND, e)

    @ExceptionHandler(ConflictException::class)
    fun conflict(e: ConflictException) = error(HttpStatus.CONFLICT, e)

    @ExceptionHandler(IllegalArgumentException::class)
    fun badRequest(e: IllegalArgumentException) = error(HttpStatus.BAD_REQUEST, e)

    private fun error(status: HttpStatus, e: Exception): ResponseEntity<Map<String, String?>> =
        ResponseEntity.status(status).body(mapOf("error" to e.message))
}
