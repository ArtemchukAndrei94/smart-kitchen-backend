package org.example.smartkitchen.repository

import org.example.smartkitchen.model.CookedDish
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Repository
import java.sql.Date
import java.time.LocalDate

@Repository
class CookedDishRepository(private val jdbcTemplate: JdbcTemplate) {

    private val rowMapper = RowMapper { rs, _ ->
        CookedDish(
            id = rs.getLong("id"),
            recipeId = rs.getLong("recipe_id").takeUnless { rs.wasNull() },
            recipeTitle = rs.getString("recipe_title"),
            cookedOn = rs.getDate("cooked_on").toLocalDate(),
        )
    }

    /** Записи за период включительно, в порядке дней (внутри дня — в порядке добавления). */
    fun findBetween(from: LocalDate, to: LocalDate): List<CookedDish> =
        jdbcTemplate.query(
            "SELECT id, recipe_id, recipe_title, cooked_on FROM cooked_dishes " +
                "WHERE cooked_on >= ? AND cooked_on <= ? ORDER BY cooked_on, id",
            rowMapper,
            Date.valueOf(from),
            Date.valueOf(to),
        )

    fun create(recipeId: Long?, recipeTitle: String, cookedOn: LocalDate): CookedDish {
        val id = jdbcTemplate.insertReturningId(
            "INSERT INTO cooked_dishes (recipe_id, recipe_title, cooked_on) VALUES (?, ?, ?)",
            recipeId,
            recipeTitle,
            Date.valueOf(cookedOn),
        )
        return CookedDish(id, recipeId, recipeTitle, cookedOn)
    }
}
