package org.example.fridge.web

import org.example.fridge.dto.CookedDishView
import org.example.fridge.service.CalendarService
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
