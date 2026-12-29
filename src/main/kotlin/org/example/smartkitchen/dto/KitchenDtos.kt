package org.example.smartkitchen.dto

import org.example.smartkitchen.model.CookedDish
import org.example.smartkitchen.model.MealType
import org.example.smartkitchen.model.Unit

/**
 * Тело запроса на создание/изменение продукта на кухне.
 * Обычный класс с изменяемыми полями и конструктором без аргументов,
 * чтобы Jackson мог десериализовать его без Kotlin-модуля.
 */
class ProductRequest {
    var name: String = ""
    var quantity: Double = 0.0
    var unit: Unit? = null
}

class ShoppingListRequest {
    var recipeIds: List<Long> = emptyList()
}

/** Отметка «куплено» для позиции списка покупок: сколько и чего добавить на кухню. */
class PurchaseRequest {
    var name: String = ""
    var quantity: Double = 0.0
    var unit: Unit? = null
}

/** Отметка «приготовили»: дата в формате ГГГГ-ММ-ДД. */
class CookRequest {
    var date: String = ""
}

class RecipeIngredientRequest {
    var name: String = ""
    var quantity: Double = 0.0
    var unit: Unit? = null
}

class RecipeRequest {
    var title: String = ""
    var description: String = ""
    var cookingTimeMinutes: Int = 0
    /** Приём пищи: BREAKFAST, LUNCH или DINNER. */
    var meal: MealType? = null
    var ingredients: List<RecipeIngredientRequest> = emptyList()
    var steps: List<String> = emptyList()
}

data class IngredientView(
    val name: String,
    val quantity: Double,
    val unit: Unit,
    val covered: Boolean,
)

data class MissingItem(
    val name: String,
    val quantity: Double,
    val unit: Unit,
)

data class RecipeView(
    val id: Long,
    val title: String,
    val description: String,
    val cookingTimeMinutes: Int,
    val meal: MealType,
    val ingredients: List<IngredientView>,
    val steps: List<String>,
    val canCook: Boolean,
    val missing: List<MissingItem>,
)

data class RecipeSummary(
    val id: Long,
    val title: String,
    val canCook: Boolean,
    val missingCount: Int,
)

data class ShoppingListItem(
    val name: String,
    val quantity: Double,
    val unit: Unit,
    val requiredBy: List<String>,
)

data class ShoppingListResponse(
    val items: List<ShoppingListItem>,
    val recipes: List<RecipeSummary>,
)

data class UnitOption(
    val code: String,
    val label: String,
    val dimension: String,
)

data class CookedDishView(
    val id: Long,
    val recipeId: Long?,
    val recipeTitle: String,
    val date: String,
) {
    companion object {
        fun from(dish: CookedDish): CookedDishView = CookedDishView(
            id = dish.id,
            recipeId = dish.recipeId,
            recipeTitle = dish.recipeTitle,
            date = dish.cookedOn.toString(),
        )
    }
}

data class ErrorResponse(val message: String)
