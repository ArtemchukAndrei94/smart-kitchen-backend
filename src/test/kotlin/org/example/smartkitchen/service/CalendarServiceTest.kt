package org.example.smartkitchen.service

import org.example.smartkitchen.repository.CookedDishRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.core.io.ClassPathResource
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.datasource.DriverManagerDataSource
import org.springframework.jdbc.datasource.init.ScriptUtils
import java.time.LocalDate
import java.util.UUID

class CalendarServiceTest {

    private lateinit var repository: CookedDishRepository
    private lateinit var service: CalendarService

    @BeforeEach
    fun setUp() {
        val dataSource = DriverManagerDataSource(
            "jdbc:h2:mem:calendar-${UUID.randomUUID()};DB_CLOSE_DELAY=-1",
            "sa",
            "",
        )
        dataSource.connection.use { connection ->
            ScriptUtils.executeSqlScript(connection, ClassPathResource("schema.sql"))
        }
        repository = CookedDishRepository(JdbcTemplate(dataSource))
        service = CalendarService(repository)
    }

    @Test
    fun `month includes only its own days, sorted by date`() {
        repository.create(null, "Ноябрьский суп", LocalDate.of(2026, 11, 30))
        repository.create(null, "Омлет", LocalDate.of(2026, 12, 31))
        repository.create(null, "Блины", LocalDate.of(2026, 12, 1))
        repository.create(null, "Тост", LocalDate.of(2026, 12, 15))
        repository.create(null, "Новогодний салат", LocalDate.of(2027, 1, 1))

        val december = service.listMonth("2026-12")

        assertEquals(listOf("Блины", "Тост", "Омлет"), december.map { it.recipeTitle })
        assertEquals(listOf("2026-12-01", "2026-12-15", "2026-12-31"), december.map { it.date })
        assertTrue(december.all { it.recipeId == null })
    }

    @Test
    fun `dishes of one day keep the order they were added`() {
        repository.create(null, "Омлет", LocalDate.of(2026, 12, 29))
        repository.create(null, "Салат", LocalDate.of(2026, 12, 29))

        assertEquals(listOf("Омлет", "Салат"), service.listMonth("2026-12").map { it.recipeTitle })
    }

    @Test
    fun `month is trimmed and must be in year-month format`() {
        repository.create(null, "Омлет", LocalDate.of(2026, 12, 29))

        assertEquals(1, service.listMonth(" 2026-12 ").size)
        assertThrows<ValidationException> { service.listMonth("2026-13") }
        assertThrows<ValidationException> { service.listMonth("2026-1") }
        assertThrows<ValidationException> { service.listMonth("декабрь") }
        assertThrows<ValidationException> { service.listMonth("") }
    }
}
