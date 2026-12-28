package org.example.fridge.service

class NotFoundException(message: String) : RuntimeException(message)

class ValidationException(message: String) : RuntimeException(message)
