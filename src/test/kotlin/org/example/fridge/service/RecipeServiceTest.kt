package org.example.fridge.service

import org.example.fridge.model.Recipe
import org.example.fridge.model.RecipeIngredient
import org.example.fridge.model.Unit
import org.example.fridge.repository.ProductRepository
import org.example.fridge.repository.RecipeRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RecipeServiceTest {

    private val productRepository = ProductRepository()
    private val recipeRepository = RecipeRepository()
    private val service = RecipeService(recipeRepository, productRepository)

    private fun recipe(title: String, vararg ingredients: RecipeIngredient): Recipe =
        recipeRepository.create(
            title = title,
            description = "Тестовый рецепт",
            cookingTimeMinutes = 15,
            ingredients = ingredients.toList(),
            steps = listOf("Приготовить"),
        )

    @Test
    fun `recipe is cookable when stock covers all ingredients`() {
        productRepository.create("Яйца", 4.0, Unit.PIECE)
        productRepository.create("Молоко", 1.0, Unit.LITER)
        val omelette = recipe(
            "Омлет",
            RecipeIngredient("яйца", 3.0, Unit.PIECE),
            RecipeIngredient("Молоко", 500.0, Unit.MILLILITER),
        )

        val view = service.getRecipe(omelette.id)

        assertTrue(view.canCook)
        assertTrue(view.missing.isEmpty())
        assertTrue(view.ingredients.all { it.covered })
    }

    @Test
    fun `missing ingredients are computed with unit conversion`() {
        productRepository.create("Мука", 600.0, Unit.GRAM)
        productRepository.create("Молоко", 200.0, Unit.MILLILITER)
        val pancakes = recipe(
            "Блины",
            RecipeIngredient("Мука", 1.0, Unit.KILOGRAM),
            RecipeIngredient("Молоко", 500.0, Unit.MILLILITER),
        )

        val view = service.getRecipe(pancakes.id)

        assertFalse(view.canCook)
        assertEquals(2, view.missing.size)
        assertEquals("Мука", view.missing[0].name)
        assertEquals(400.0, view.missing[0].quantity)
        assertEquals(Unit.GRAM, view.missing[0].unit)
        assertEquals("Молоко", view.missing[1].name)
        assertEquals(300.0, view.missing[1].quantity)
        assertEquals(Unit.MILLILITER, view.missing[1].unit)
        assertFalse(view.ingredients[0].covered)
        assertFalse(view.ingredients[1].covered)
    }

    @Test
    fun `ingredient stored in another compatible unit is counted`() {
        productRepository.create("Молоко", 2.0, Unit.LITER)
        productRepository.create("Сахар", 500.0, Unit.GRAM)
        val cream = recipe(
            "Крем",
            RecipeIngredient("молоко", 300.0, Unit.MILLILITER),
            RecipeIngredient("сахар", 2.0, Unit.KILOGRAM),
        )

        val view = service.getRecipe(cream.id)

        assertFalse(view.canCook)
        assertEquals(1, view.missing.size)
        assertEquals("сахар", view.missing[0].name)
        assertEquals(1.5, view.missing[0].quantity)
        assertEquals(Unit.KILOGRAM, view.missing[0].unit)
        assertTrue(view.ingredients[0].covered)
        assertFalse(view.ingredients[1].covered)
    }

    @Test
    fun `stock in incompatible unit is not counted`() {
        productRepository.create("Сыр", 2.0, Unit.PIECE)
        val sandwich = recipe("Бутерброд", RecipeIngredient("Сыр", 100.0, Unit.GRAM))

        val view = service.getRecipe(sandwich.id)

        assertFalse(view.canCook)
        assertEquals(1, view.missing.size)
        assertEquals("Сыр", view.missing[0].name)
        assertEquals(100.0, view.missing[0].quantity)
        assertEquals(Unit.GRAM, view.missing[0].unit)
    }

    @Test
    fun `names are normalized when matching stock`() {
        productRepository.create("  Свёкла ", 2.0, Unit.PIECE)
        productRepository.create("МОЛОКО", 1.0, Unit.LITER)
        val salad = recipe(
            "Салат",
            RecipeIngredient("свекла", 1.0, Unit.PIECE),
            RecipeIngredient("Молоко", 200.0, Unit.MILLILITER),
        )

        val view = service.getRecipe(salad.id)

        assertTrue(view.canCook)
    }

    @Test
    fun `fully missing ingredient is reported in canonical unit`() {
        val soup = recipe(
            "Суп",
            RecipeIngredient("Вода", 2.0, Unit.LITER),
            RecipeIngredient("Картофель", 1.5, Unit.KILOGRAM),
        )

        val view = service.getRecipe(soup.id)

        assertFalse(view.canCook)
        assertEquals(2, view.missing.size)
        assertEquals("Вода", view.missing[0].name)
        assertEquals(2.0, view.missing[0].quantity)
        assertEquals(Unit.LITER, view.missing[0].unit)
        assertEquals("Картофель", view.missing[1].name)
        assertEquals(1.5, view.missing[1].quantity)
        assertEquals(Unit.KILOGRAM, view.missing[1].unit)
    }

    @Test
    fun `shopping list aggregates deficit across recipes and uses stock once`() {
        productRepository.create("Сыр", 150.0, Unit.GRAM)
        productRepository.create("Помидоры", 2.0, Unit.PIECE)
        productRepository.create("Хлеб", 3.0, Unit.PIECE)
        productRepository.create("Яйца", 4.0, Unit.PIECE)

        val pasta = recipe(
            "Паста",
            RecipeIngredient("Сыр", 100.0, Unit.GRAM),
            RecipeIngredient("Помидоры", 2.0, Unit.PIECE),
            RecipeIngredient("Яйца", 3.0, Unit.PIECE),
        )
        val toast = recipe(
            "Горячие бутерброды",
            RecipeIngredient("Сыр", 80.0, Unit.GRAM),
            RecipeIngredient("Помидоры", 1.0, Unit.PIECE),
            RecipeIngredient("Хлеб", 2.0, Unit.PIECE),
            RecipeIngredient("Яйца", 2.0, Unit.PIECE),
        )

        val response = service.getShoppingList(listOf(pasta.id, toast.id))

        val byName = response.items.associateBy { it.name }
        assertEquals(setOf("Сыр", "Помидоры", "Яйца"), byName.keys)

        val cheese = byName.getValue("Сыр")
        assertEquals(30.0, cheese.quantity)
        assertEquals(Unit.GRAM, cheese.unit)
        assertEquals(listOf("Паста", "Горячие бутерброды"), cheese.requiredBy)

        val tomatoes = byName.getValue("Помидоры")
        assertEquals(1.0, tomatoes.quantity)
        assertEquals(Unit.PIECE, tomatoes.unit)

        val eggs = byName.getValue("Яйца")
        assertEquals(1.0, eggs.quantity)
        assertEquals(Unit.PIECE, eggs.unit)

        // По отдельности каждого рецепта хватает, но на оба вместе — нет.
        assertEquals(2, response.recipes.size)
        assertTrue(response.recipes[0].canCook)
        assertTrue(response.recipes[1].canCook)
    }

    @Test
    fun `shopping list also includes missing ingredients of a single recipe`() {
        productRepository.create("Яйца", 2.0, Unit.PIECE)
        val pancakes = recipe(
            "Блины",
            RecipeIngredient("Яйца", 3.0, Unit.PIECE),
            RecipeIngredient("Мука", 200.0, Unit.GRAM),
        )

        val response = service.getShoppingList(listOf(pancakes.id))

        val byName = response.items.associateBy { it.name }
        assertEquals(setOf("Яйца", "Мука"), byName.keys)
        assertEquals(1.0, byName.getValue("Яйца").quantity)
        assertEquals(200.0, byName.getValue("Мука").quantity)
        assertFalse(response.recipes[0].canCook)
        assertEquals(2, response.recipes[0].missingCount)
    }

    @Test
    fun `shopping list fails on unknown recipe`() {
        val error = assertThrows<NotFoundException> { service.getShoppingList(listOf(999)) }
        assertTrue(error.message!!.contains("999"))
    }

    @Test
    fun `unknown recipe id throws not found`() {
        assertThrows<NotFoundException> { service.getRecipe(999) }
    }
}
