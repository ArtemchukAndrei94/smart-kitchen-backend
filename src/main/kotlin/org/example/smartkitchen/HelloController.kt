package org.example.smartkitchen

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class HelloController {

    @GetMapping("/")
    fun home(): Map<String, String> = mapOf("message" to "Hello from smart-kitchen-backend!")

    @GetMapping("/api/health")
    fun health(): Map<String, String> = mapOf("status" to "UP")
}