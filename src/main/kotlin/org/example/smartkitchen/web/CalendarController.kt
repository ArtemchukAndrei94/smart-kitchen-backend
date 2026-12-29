package org.example.smartkitchen.web

import org.example.smartkitchen.dto.CookedDishView
import org.example.smartkitchen.service.CalendarService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/calendar")
class CalendarController(private val calendarService: CalendarService) {

    @GetMapping
    fun month(@RequestParam("month") month: String): List<CookedDishView> =
        calendarService.listMonth(month)
}
