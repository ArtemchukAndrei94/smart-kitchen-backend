package org.example.smartkitchen.service

import org.example.smartkitchen.dto.CookedDishView
import org.example.smartkitchen.repository.CookedDishRepository
import org.springframework.stereotype.Service
import java.time.YearMonth
import java.time.format.DateTimeParseException

@Service
class CalendarService(private val cookedDishRepository: CookedDishRepository) {

    /** Приготовленные блюда за месяц в формате ГГГГ-ММ, в порядке дней. */
    fun listMonth(month: String): List<CookedDishView> {
        val yearMonth = try {
            YearMonth.parse(month.trim())
        } catch (_: DateTimeParseException) {
            throw ValidationException("Месяц должен быть в формате ГГГГ-ММ, например 2026-12")
        }
        return cookedDishRepository
            .findBetween(yearMonth.atDay(1), yearMonth.atEndOfMonth())
            .map { CookedDishView.from(it) }
    }
}
