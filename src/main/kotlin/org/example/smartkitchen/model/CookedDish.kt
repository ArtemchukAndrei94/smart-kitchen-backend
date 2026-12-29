package org.example.smartkitchen.model

import java.time.LocalDate

/**
 * Запись календаря: какое блюдо приготовили и в какой день.
 * [recipeId] становится null, если рецепт удалили, а [recipeTitle] остаётся снимком названия.
 */
data class CookedDish(
    val id: Long,
    val recipeId: Long?,
    val recipeTitle: String,
    val cookedOn: LocalDate,
)
