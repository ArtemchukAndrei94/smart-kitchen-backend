package org.example.smartkitchen.web

import org.example.smartkitchen.dto.ErrorResponse
import org.example.smartkitchen.service.NotFoundException
import org.example.smartkitchen.service.ValidationException
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(NotFoundException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleNotFound(e: NotFoundException) = ErrorResponse(e.message ?: "Не найдено")

    @ExceptionHandler(ValidationException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleValidation(e: ValidationException) = ErrorResponse(e.message ?: "Некорректные данные")
}
