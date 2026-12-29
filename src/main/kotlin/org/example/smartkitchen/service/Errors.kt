package org.example.smartkitchen.service

class NotFoundException(message: String) : RuntimeException(message)

class ValidationException(message: String) : RuntimeException(message)
