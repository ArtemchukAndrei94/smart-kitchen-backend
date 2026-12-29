package org.example.smartkitchen.service

import org.example.smartkitchen.dto.CookedDishView
import org.example.smartkitchen.dto.IngredientView
import org.example.smartkitchen.dto.MissingItem
import org.example.smartkitchen.dto.RecipeRequest
import org.example.smartkitchen.dto.RecipeSummary
import org.example.smartkitchen.dto.RecipeView
import org.example.smartkitchen.dto.ShoppingListItem
import org.example.smartkitchen.dto.ShoppingListResponse
import org.example.smartkitchen.model.Dimension
import org.example.smartkitchen.model.Recipe
import org.example.smartkitchen.model.RecipeIngredient
import org.example.smartkitchen.model.canonicalQuantity
import org.example.smartkitchen.model.formatQuantity
import org.example.smartkitchen.model.normalizeName
import org.example.smartkitchen.repository.CookedDishRepository
import org.example.smartkitchen.repository.ProductRepository
import org.example.smartkitchen.repository.RecipeRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.format.DateTimeParseException

@Service
class RecipeService(
    private val recipeRepository: RecipeRepository,
    private val cookedDishRepository: CookedDishRepository,
    private val productRepository: ProductRepository,
    private val productService: ProductService,
) {

    fun listRecipes(): List<RecipeView> {
        val stock = stockByKey()
        return recipeRepository.findAll().map { toView(it, stock) }
    }

    fun getRecipe(id: Long): RecipeView {
        val recipe = recipeRepository.findById(id)
            ?: throw NotFoundException("Рецепт с id=$id не найден")
        return toView(recipe, stockByKey())
    }

    fun createRecipe(request: RecipeRequest): RecipeView {
        val title = request.title.trim()
        if (title.isEmpty()) {
            throw ValidationException("Название рецепта не должно быть пустым")
        }
        if (request.cookingTimeMinutes < 0) {
            throw ValidationException("Время приготовления не может быть отрицательным")
        }
        val meal = request.meal
            ?: throw ValidationException("Укажите приём пищи: завтрак, обед или ужин")

        val ingredients = request.ingredients.mapIndexed { index, item ->
            val name = item.name.trim()
            if (name.isEmpty()) {
                throw ValidationException("Название ингредиента №${index + 1} не должно быть пустым")
            }
            if (item.quantity.isNaN() || item.quantity.isInfinite() || item.quantity <= 0.0) {
                throw ValidationException("Количество ингредиента «$name» должно быть положительным числом")
            }
            val unit = item.unit
                ?: throw ValidationException("Укажите единицу измерения для ингредиента «$name»")
            RecipeIngredient(name, item.quantity, unit)
        }
        if (ingredients.isEmpty()) {
            throw ValidationException("Добавьте хотя бы один ингредиент")
        }

        val steps = request.steps.map { it.trim() }.filter { it.isNotEmpty() }
        if (steps.isEmpty()) {
            throw ValidationException("Добавьте хотя бы один шаг приготовления")
        }

        val created = recipeRepository.create(
            title = title,
            description = request.description.trim(),
            cookingTimeMinutes = request.cookingTimeMinutes,
            meal = meal,
            ingredients = ingredients,
            steps = steps,
        )
        return toView(created, stockByKey())
    }

    fun deleteRecipe(id: Long) {
        if (!recipeRepository.delete(id)) {
            throw NotFoundException("Рецепт с id=$id не найден")
        }
    }

    /**
     * Готовим блюдо: списываем с кухни все ингредиенты по рецепту и записываем блюдо
     * в календарь на дату [rawDate] (ГГГГ-ММ-ДД).
     * Если продуктов не хватает, бросает [ValidationException] и ничего не меняет.
     */
    @Transactional
    fun cookRecipe(id: Long, rawDate: String): CookedDishView {
        val recipe = recipeRepository.findById(id)
            ?: throw NotFoundException("Рецепт с id=$id не найден")
        val cookedOn = parseCookDate(rawDate)

        val stock = stockByKey()
        val requirements = requirementsOf(recipe)
        val missing = requirements.mapNotNull { (key, requirement) ->
            val stockBase = stock[key] ?: 0.0
            if (stockBase >= requirement.requiredBase - EPSILON) return@mapNotNull null
            val deficit = canonicalQuantity(requirement.requiredBase - stockBase, key.dimension)
            "${requirement.displayName} — ${formatQuantity(deficit.value)} ${deficit.unit.label}"
        }
        if (missing.isNotEmpty()) {
            throw ValidationException(
                "Не хватает продуктов: ${missing.joinToString(", ")}. " +
                    "Докупите их в списке покупок и попробуйте снова.",
            )
        }

        val dish = cookedDishRepository.create(recipe.id, recipe.title, cookedOn)
        // Списание идёт строго по потребности рецепта в базовых единицах — с переводом единиц продуктов.
        for ((key, requirement) in requirements) {
            productService.consume(key.normalizedName, requirement.requiredBase, key.dimension)
        }
        return CookedDishView.from(dish)
    }

    /**
     * Список покупок для выбранных рецептов: суммирует потребность в продуктах
     * и вычитает то, что уже есть на кухне (остаток учитывается один раз).
     */
    fun getShoppingList(recipeIds: List<Long>): ShoppingListResponse {
        val recipes = recipeIds.distinct().map { id ->
            recipeRepository.findById(id)
                ?: throw NotFoundException("Рецепт с id=$id не найден")
        }
        val stock = stockByKey()

        val aggregated = linkedMapOf<StockKey, AggregatedRequirement>()
        for (recipe in recipes) {
            for ((key, requirement) in requirementsOf(recipe)) {
                val existing = aggregated[key]
                if (existing == null) {
                    aggregated[key] = AggregatedRequirement(
                        displayName = requirement.displayName,
                        requiredBase = requirement.requiredBase,
                        recipeTitles = mutableListOf(recipe.title),
                    )
                } else {
                    existing.requiredBase += requirement.requiredBase
                    if (recipe.title !in existing.recipeTitles) {
                        existing.recipeTitles += recipe.title
                    }
                }
            }
        }

        val items = aggregated.mapNotNull { (key, requirement) ->
            val deficit = requirement.requiredBase - (stock[key] ?: 0.0)
            if (deficit <= EPSILON) return@mapNotNull null
            val toBuy = canonicalQuantity(deficit, key.dimension)
            ShoppingListItem(
                name = requirement.displayName,
                quantity = toBuy.value,
                unit = toBuy.unit,
                requiredBy = requirement.recipeTitles.toList(),
            )
        }

        val summaries = recipes.map { recipe ->
            val view = toView(recipe, stock)
            RecipeSummary(recipe.id, recipe.title, view.canCook, view.missing.size)
        }

        return ShoppingListResponse(items = items, recipes = summaries)
    }

    private fun toView(recipe: Recipe, stock: Map<StockKey, Double>): RecipeView {
        val requirements = requirementsOf(recipe)
        val coveredKeys = requirements
            .filter { (key, requirement) -> (stock[key] ?: 0.0) >= requirement.requiredBase - EPSILON }
            .keys

        val ingredients = recipe.ingredients.map { ingredient ->
            IngredientView(
                name = ingredient.name,
                quantity = ingredient.quantity,
                unit = ingredient.unit,
                covered = keyOf(ingredient) in coveredKeys,
            )
        }

        val missing = requirements.mapNotNull { (key, requirement) ->
            val deficit = requirement.requiredBase - (stock[key] ?: 0.0)
            if (deficit <= EPSILON) return@mapNotNull null
            val quantity = canonicalQuantity(deficit, key.dimension)
            MissingItem(name = requirement.displayName, quantity = quantity.value, unit = quantity.unit)
        }

        return RecipeView(
            id = recipe.id,
            title = recipe.title,
            description = recipe.description,
            cookingTimeMinutes = recipe.cookingTimeMinutes,
            meal = recipe.meal,
            ingredients = ingredients,
            steps = recipe.steps,
            canCook = missing.isEmpty(),
            missing = missing,
        )
    }

    /** Складывает потребность рецепта в разрезе (название, размерность) в базовых единицах. */
    private fun requirementsOf(recipe: Recipe): Map<StockKey, AggregatedRequirement> {
        val result = linkedMapOf<StockKey, AggregatedRequirement>()
        for (ingredient in recipe.ingredients) {
            val key = keyOf(ingredient)
            val base = ingredient.quantity * ingredient.unit.factor
            val existing = result[key]
            if (existing == null) {
                result[key] = AggregatedRequirement(
                    displayName = ingredient.name.trim(),
                    requiredBase = base,
                    recipeTitles = mutableListOf(),
                )
            } else {
                existing.requiredBase += base
            }
        }
        return result
    }

    private fun stockByKey(): Map<StockKey, Double> =
        productRepository.findAll()
            .groupBy { StockKey(normalizeName(it.name), it.unit.dimension) }
            .mapValues { (_, products) -> products.sumOf { it.quantity * it.unit.factor } }

    private fun keyOf(ingredient: RecipeIngredient): StockKey =
        StockKey(normalizeName(ingredient.name), ingredient.unit.dimension)

    private fun parseCookDate(rawDate: String): LocalDate {
        val text = rawDate.trim()
        if (text.isEmpty()) throw ValidationException("Укажите дату, когда приготовили блюдо")
        return try {
            LocalDate.parse(text)
        } catch (_: DateTimeParseException) {
            throw ValidationException("Дата должна быть в формате ГГГГ-ММ-ДД, например 2026-12-29")
        }
    }

    private data class StockKey(val normalizedName: String, val dimension: Dimension)

    private data class AggregatedRequirement(
        val displayName: String,
        var requiredBase: Double,
        val recipeTitles: MutableList<String>,
    )

    companion object {
        private const val EPSILON = 1e-6
    }
}
