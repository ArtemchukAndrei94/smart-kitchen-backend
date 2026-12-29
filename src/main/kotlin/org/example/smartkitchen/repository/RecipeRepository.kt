package org.example.smartkitchen.repository

import org.example.smartkitchen.model.MealType
import org.example.smartkitchen.model.Recipe
import org.example.smartkitchen.model.RecipeIngredient
import org.example.smartkitchen.model.Unit
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Repository
class RecipeRepository(private val jdbcTemplate: JdbcTemplate) {

    private val recipeMapper = RowMapper { rs, _ ->
        Recipe(
            id = rs.getLong("id"),
            title = rs.getString("title"),
            description = rs.getString("description"),
            cookingTimeMinutes = rs.getInt("cooking_time_minutes"),
            meal = MealType.valueOf(rs.getString("meal")),
            ingredients = emptyList(),
            steps = emptyList(),
        )
    }

    private val ingredientMapper = RowMapper { rs, _ ->
        RecipeIngredient(
            name = rs.getString("name"),
            quantity = rs.getDouble("quantity"),
            unit = Unit.valueOf(rs.getString("unit")),
        )
    }

    fun findAll(): List<Recipe> =
        jdbcTemplate.query(
            "SELECT id, title, description, cooking_time_minutes, meal FROM recipes ORDER BY id",
            recipeMapper,
        ).map { withDetails(it) }

    fun findById(id: Long): Recipe? =
        jdbcTemplate.query(
            "SELECT id, title, description, cooking_time_minutes, meal FROM recipes WHERE id = ?",
            recipeMapper,
            id,
        ).firstOrNull()?.let { withDetails(it) }

    @Transactional
    fun create(
        title: String,
        description: String,
        cookingTimeMinutes: Int,
        meal: MealType,
        ingredients: List<RecipeIngredient>,
        steps: List<String>,
    ): Recipe {
        val id = jdbcTemplate.insertReturningId(
            "INSERT INTO recipes (title, description, cooking_time_minutes, meal) VALUES (?, ?, ?, ?)",
            title,
            description,
            cookingTimeMinutes,
            meal.name,
        )
        ingredients.forEachIndexed { index, ingredient ->
            jdbcTemplate.update(
                "INSERT INTO recipe_ingredients (recipe_id, position, name, quantity, unit) VALUES (?, ?, ?, ?, ?)",
                id,
                index,
                ingredient.name,
                ingredient.quantity,
                ingredient.unit.name,
            )
        }
        steps.forEachIndexed { index, step ->
            jdbcTemplate.update(
                "INSERT INTO recipe_steps (recipe_id, position, step_text) VALUES (?, ?, ?)",
                id,
                index,
                step,
            )
        }
        return Recipe(id, title, description, cookingTimeMinutes, meal, ingredients, steps)
    }

    /** Ингредиенты и шаги удаляются каскадно (ON DELETE CASCADE в schema.sql). */
    fun delete(id: Long): Boolean =
        jdbcTemplate.update("DELETE FROM recipes WHERE id = ?", id) > 0

    private fun withDetails(recipe: Recipe): Recipe = recipe.copy(
        ingredients = ingredientsOf(recipe.id),
        steps = stepsOf(recipe.id),
    )

    private fun ingredientsOf(recipeId: Long): List<RecipeIngredient> =
        jdbcTemplate.query(
            "SELECT name, quantity, unit FROM recipe_ingredients WHERE recipe_id = ? ORDER BY position",
            ingredientMapper,
            recipeId,
        )

    private fun stepsOf(recipeId: Long): List<String> =
        jdbcTemplate.queryForList(
            "SELECT step_text FROM recipe_steps WHERE recipe_id = ? ORDER BY position",
            String::class.java,
            recipeId,
        ).filterNotNull()
}
