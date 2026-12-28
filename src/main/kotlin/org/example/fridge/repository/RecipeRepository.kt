package org.example.fridge.repository

import org.example.fridge.model.Recipe
import org.example.fridge.model.RecipeIngredient
import org.springframework.stereotype.Repository
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

@Repository
class RecipeRepository {

    private val sequence = AtomicLong(0)
    private val recipes = ConcurrentHashMap<Long, Recipe>()

    fun findAll(): List<Recipe> = recipes.values.sortedBy { it.id }

    fun findById(id: Long): Recipe? = recipes[id]

    fun create(
        title: String,
        description: String,
        cookingTimeMinutes: Int,
        ingredients: List<RecipeIngredient>,
        steps: List<String>,
    ): Recipe {
        val recipe = Recipe(
            id = sequence.incrementAndGet(),
            title = title,
            description = description,
            cookingTimeMinutes = cookingTimeMinutes,
            ingredients = ingredients,
            steps = steps,
        )
        recipes[recipe.id] = recipe
        return recipe
    }
}
