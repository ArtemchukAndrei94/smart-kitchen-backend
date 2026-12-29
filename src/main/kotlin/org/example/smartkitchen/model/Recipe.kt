package org.example.smartkitchen.model

data class RecipeIngredient(
    val name: String,
    val quantity: Double,
    val unit: Unit,
)

data class Recipe(
    val id: Long,
    val title: String,
    val description: String,
    val cookingTimeMinutes: Int,
    val meal: MealType,
    val ingredients: List<RecipeIngredient>,
    val steps: List<String>,
)
