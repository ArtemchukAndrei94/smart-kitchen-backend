package org.example.smartkitchen.service

import org.example.smartkitchen.dto.PurchaseRequest
import org.example.smartkitchen.dto.RecipeIngredientRequest
import org.example.smartkitchen.dto.RecipeRequest
import org.example.smartkitchen.model.MealType
import org.example.smartkitchen.model.Recipe
import org.example.smartkitchen.model.RecipeIngredient
import org.example.smartkitchen.model.Unit
import org.example.smartkitchen.repository.CookedDishRepository
import org.example.smartkitchen.repository.ProductRepository
import org.example.smartkitchen.repository.RecipeRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.core.io.ClassPathResource
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.datasource.DriverManagerDataSource
import org.springframework.jdbc.datasource.init.ScriptUtils
import java.util.UUID

class RecipeServiceTest {

    private lateinit var productRepository: ProductRepository
    private lateinit var recipeRepository: RecipeRepository
    private lateinit var cookedDishRepository: CookedDishRepository
    private lateinit var productService: ProductService
    private lateinit var calendarService: CalendarService
    private lateinit var service: RecipeService

    @BeforeEach
    fun setUp() {
        // У каждого теста своя H2-база в памяти: она живёт только пока открыто соединение.
        val dataSource = DriverManagerDataSource(
            "jdbc:h2:mem:recipes-${UUID.randomUUID()};DB_CLOSE_DELAY=-1",
            "sa",
            "",
        )
        dataSource.connection.use { connection ->
            ScriptUtils.executeSqlScript(connection, ClassPathResource("schema.sql"))
        }
        val jdbcTemplate = JdbcTemplate(dataSource)
        productRepository = ProductRepository(jdbcTemplate)
        recipeRepository = RecipeRepository(jdbcTemplate)
        cookedDishRepository = CookedDishRepository(jdbcTemplate)
        productService = ProductService(productRepository)
        calendarService = CalendarService(cookedDishRepository)
        service = RecipeService(recipeRepository, cookedDishRepository, productRepository, productService)
    }

    private fun purchaseRequest(name: String, quantity: Double, unit: Unit?) = PurchaseRequest().apply {
        this.name = name
        this.quantity = quantity
        this.unit = unit
    }

    private fun recipe(title: String, vararg ingredients: RecipeIngredient): Recipe =
        recipeRepository.create(
            title = title,
            description = "Тестовый рецепт",
            cookingTimeMinutes = 15,
            meal = MealType.DINNER,
            ingredients = ingredients.toList(),
            steps = listOf("Приготовить"),
        )

    private fun ingredientRequest(
        name: String,
        quantity: Double,
        unit: Unit?,
    ): RecipeIngredientRequest = RecipeIngredientRequest().apply {
        this.name = name
        this.quantity = quantity
        this.unit = unit
    }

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

    @Test
    fun `custom recipe can be created and is immediately checked against stock`() {
        productRepository.create("Картофель", 1.0, Unit.KILOGRAM)
        productRepository.create("Молоко", 200.0, Unit.MILLILITER)

        val request = RecipeRequest().apply {
            title = "  Картофельное пюре  "
            description = " Простое пюре "
            cookingTimeMinutes = 30
            meal = MealType.DINNER
            ingredients = listOf(
                ingredientRequest(" картофель ", 1.0, Unit.KILOGRAM),
                ingredientRequest("Молоко", 300.0, Unit.MILLILITER),
                ingredientRequest("Масло сливочное", 20.0, Unit.GRAM),
            )
            steps = listOf("  Отварите картофель  ", "", "Разомните с молоком и маслом")
        }

        val created = service.createRecipe(request)

        assertEquals("Картофельное пюре", created.title)
        assertEquals("Простое пюре", created.description)
        assertEquals(30, created.cookingTimeMinutes)
        assertEquals(MealType.DINNER, created.meal)
        assertEquals(MealType.DINNER, service.getRecipe(created.id).meal)
        assertEquals(listOf("Отварите картофель", "Разомните с молоком и маслом"), created.steps)
        assertFalse(created.canCook)
        assertEquals(2, created.missing.size)

        val missingByName = created.missing.associateBy { it.name }
        assertEquals(100.0, missingByName.getValue("Молоко").quantity)
        assertEquals(Unit.MILLILITER, missingByName.getValue("Молоко").unit)
        assertEquals(20.0, missingByName.getValue("Масло сливочное").quantity)
        assertEquals(Unit.GRAM, missingByName.getValue("Масло сливочное").unit)
        assertTrue(created.ingredients.first { it.name == "картофель" }.covered)

        assertTrue(service.listRecipes().any { it.id == created.id })
    }

    @Test
    fun `custom recipe validation rejects bad input`() {
        fun validRequest(block: RecipeRequest.() -> kotlin.Unit = {}): RecipeRequest = RecipeRequest().apply {
            title = "Тест"
            cookingTimeMinutes = 10
            meal = MealType.BREAKFAST
            ingredients = listOf(ingredientRequest("Яйца", 2.0, Unit.PIECE))
            steps = listOf("Приготовить")
            block()
        }

        assertThrows<ValidationException> { service.createRecipe(validRequest { title = "   " }) }
        assertThrows<ValidationException> { service.createRecipe(validRequest { cookingTimeMinutes = -1 }) }
        assertThrows<ValidationException> { service.createRecipe(validRequest { meal = null }) }
        assertThrows<ValidationException> { service.createRecipe(validRequest { ingredients = emptyList() }) }
        assertThrows<ValidationException> {
            service.createRecipe(validRequest { ingredients = listOf(ingredientRequest(" ", 1.0, Unit.PIECE)) })
        }
        assertThrows<ValidationException> {
            service.createRecipe(validRequest { ingredients = listOf(ingredientRequest("Яйца", 0.0, Unit.PIECE)) })
        }
        assertThrows<ValidationException> {
            service.createRecipe(validRequest { ingredients = listOf(ingredientRequest("Яйца", 2.0, null)) })
        }
        assertThrows<ValidationException> { service.createRecipe(validRequest { steps = listOf("  ", "") }) }
    }

    @Test
    fun `recipe can be deleted with its ingredients and steps`() {
        val created = service.createRecipe(
            RecipeRequest().apply {
                title = "Тост"
                cookingTimeMinutes = 5
                meal = MealType.BREAKFAST
                ingredients = listOf(ingredientRequest("Хлеб", 1.0, Unit.PIECE))
                steps = listOf("Подсушите хлеб")
            },
        )

        service.deleteRecipe(created.id)

        assertThrows<NotFoundException> { service.getRecipe(created.id) }
        assertTrue(service.listRecipes().none { it.id == created.id })
        assertTrue(recipeRepository.findById(created.id) == null)
    }

    @Test
    fun `deleting unknown recipe throws not found`() {
        assertThrows<NotFoundException> { service.deleteRecipe(999) }
    }

    @Test
    fun `bought items from shopping list are added to stock and disappear from the list`() {
        productRepository.create("Мука", 995.0, Unit.GRAM)
        val pancakes = recipe(
            "Блины",
            RecipeIngredient("Мука", 1.0, Unit.KILOGRAM),
            RecipeIngredient("Молоко", 500.0, Unit.MILLILITER),
        )

        val before = service.getShoppingList(listOf(pancakes.id))
        val flour = before.items.first { it.name == "Мука" }
        val milk = before.items.first { it.name == "Молоко" }
        assertEquals(5.0, flour.quantity)
        assertEquals(Unit.GRAM, flour.unit)
        assertEquals(500.0, milk.quantity)
        assertEquals(Unit.MILLILITER, milk.unit)

        // Мука уже есть на кухне — количество прибавится к ней, молоко станет новым продуктом.
        productService.purchase(purchaseRequest(flour.name, flour.quantity, flour.unit))
        productService.purchase(purchaseRequest(milk.name, milk.quantity, milk.unit))

        val after = service.getShoppingList(listOf(pancakes.id))
        assertTrue(after.items.isEmpty())
        assertTrue(after.recipes.single().canCook)

        val products = productRepository.findAll()
        assertEquals(2, products.size)
        val flourProduct = products.single { it.name == "Мука" }
        assertEquals(1000.0, flourProduct.quantity)
        assertEquals(Unit.GRAM, flourProduct.unit)
        val milkProduct = products.single { it.name == "Молоко" }
        assertEquals(500.0, milkProduct.quantity)
        assertEquals(Unit.MILLILITER, milkProduct.unit)
    }

    @Test
    fun `buying more than the deficit adds the whole purchased amount to stock`() {
        val porridge = recipe("Гречка", RecipeIngredient("Гречка", 150.0, Unit.GRAM))

        val needed = service.getShoppingList(listOf(porridge.id)).items.single()
        assertEquals(150.0, needed.quantity)
        assertEquals(Unit.GRAM, needed.unit)

        // В магазине гречка продаётся упаковкой 1 кг — покупаем больше, чем нужно по рецепту.
        productService.purchase(purchaseRequest(needed.name, 1.0, Unit.KILOGRAM))

        val products = productRepository.findAll()
        assertEquals(1, products.size)
        assertEquals("Гречка", products.single().name)
        assertEquals(1.0, products.single().quantity)
        assertEquals(Unit.KILOGRAM, products.single().unit)
        assertTrue(service.getShoppingList(listOf(porridge.id)).items.isEmpty())
        assertTrue(service.getRecipe(porridge.id).canCook)
    }

    @Test
    fun `buying less than the deficit leaves the remainder in the shopping list`() {
        val porridge = recipe("Гречка", RecipeIngredient("Гречка", 150.0, Unit.GRAM))

        productService.purchase(purchaseRequest("Гречка", 100.0, Unit.GRAM))

        val remaining = service.getShoppingList(listOf(porridge.id)).items.single()
        assertEquals("Гречка", remaining.name)
        assertEquals(50.0, remaining.quantity)
        assertEquals(Unit.GRAM, remaining.unit)
        assertFalse(service.getRecipe(porridge.id).canCook)
        assertEquals(100.0, productRepository.findAll().single().quantity)
    }

    @Test
    fun `cooking deducts ingredients from stock and records dish in calendar on chosen date`() {
        productRepository.create("Яйца", 10.0, Unit.PIECE)
        productRepository.create("Молоко", 1.0, Unit.LITER)
        productRepository.create("Масло сливочное", 50.0, Unit.GRAM)
        val omelette = recipe(
            "Омлет",
            RecipeIngredient("Яйца", 3.0, Unit.PIECE),
            RecipeIngredient("Молоко", 500.0, Unit.MILLILITER),
            RecipeIngredient("Масло сливочное", 20.0, Unit.GRAM),
        )

        val cooked = service.cookRecipe(omelette.id, "2026-12-28")

        assertEquals(omelette.id, cooked.recipeId)
        assertEquals("Омлет", cooked.recipeTitle)
        assertEquals("2026-12-28", cooked.date)

        val products = productRepository.findAll().associateBy { it.name }
        assertEquals(7.0, products.getValue("Яйца").quantity)
        assertEquals(Unit.PIECE, products.getValue("Яйца").unit)
        // Молоко лежало в литрах — списалось 0,5 л, осталось 0,5 л; единица хранения не поменялась.
        assertEquals(0.5, products.getValue("Молоко").quantity)
        assertEquals(Unit.LITER, products.getValue("Молоко").unit)
        assertEquals(30.0, products.getValue("Масло сливочное").quantity)

        val december = calendarService.listMonth("2026-12")
        assertEquals(listOf(cooked), december)
        assertTrue(calendarService.listMonth("2026-11").isEmpty())
    }

    @Test
    fun `cooking uses up matching products in different units and removes empty ones`() {
        productRepository.create("Молоко", 1.0, Unit.LITER)
        productRepository.create("Молоко", 500.0, Unit.MILLILITER)
        productRepository.create("Сахар", 100.0, Unit.GRAM)
        val porridge = recipe(
            "Молочная каша",
            RecipeIngredient("молоко", 1300.0, Unit.MILLILITER),
            RecipeIngredient("Сахар", 20.0, Unit.GRAM),
        )

        service.cookRecipe(porridge.id, "2026-12-29")

        val products = productRepository.findAll()
        assertEquals(2, products.size)
        // Литровая позиция закончилась и удалена, от полулитровой осталось 200 мл.
        val milk = products.single { it.name == "Молоко" }
        assertEquals(200.0, milk.quantity)
        assertEquals(Unit.MILLILITER, milk.unit)
        assertEquals(80.0, products.single { it.name == "Сахар" }.quantity)
    }

    @Test
    fun `cooking is rejected when stock is not enough and changes nothing`() {
        productRepository.create("Молоко", 200.0, Unit.MILLILITER)
        val porridge = recipe(
            "Каша",
            RecipeIngredient("Молоко", 500.0, Unit.MILLILITER),
            RecipeIngredient("Соль", 2.0, Unit.GRAM),
        )

        val error = assertThrows<ValidationException> { service.cookRecipe(porridge.id, "2026-12-29") }

        assertTrue(error.message!!.contains("Молоко — 300 мл"), error.message)
        assertTrue(error.message!!.contains("Соль — 2 г"), error.message)
        val products = productRepository.findAll()
        assertEquals(1, products.size)
        assertEquals(200.0, products.single().quantity)
        assertTrue(calendarService.listMonth("2026-12").isEmpty())
    }

    @Test
    fun `cooking validates date and recipe existence`() {
        productRepository.create("Яйца", 5.0, Unit.PIECE)
        val omelette = recipe("Омлет", RecipeIngredient("Яйца", 2.0, Unit.PIECE))

        assertThrows<NotFoundException> { service.cookRecipe(999, "2026-12-29") }
        assertThrows<ValidationException> { service.cookRecipe(omelette.id, "") }
        assertThrows<ValidationException> { service.cookRecipe(omelette.id, "29.12.2026") }
        assertThrows<ValidationException> { service.cookRecipe(omelette.id, "2026-02-30") }
        assertTrue(calendarService.listMonth("2026-12").isEmpty())
        assertEquals(5.0, productRepository.findAll().single().quantity)
    }

    @Test
    fun `the same dish can be cooked again only while there is enough stock`() {
        productRepository.create("Яйца", 5.0, Unit.PIECE)
        val omelette = recipe("Омлет", RecipeIngredient("Яйца", 3.0, Unit.PIECE))

        service.cookRecipe(omelette.id, "2026-12-27")
        val error = assertThrows<ValidationException> { service.cookRecipe(omelette.id, "2026-12-28") }

        assertTrue(error.message!!.contains("Яйца — 1 шт"), error.message)
        assertEquals(2.0, productRepository.findAll().single().quantity)
        val december = calendarService.listMonth("2026-12")
        assertEquals(1, december.size)
        assertEquals("2026-12-27", december.single().date)
        assertFalse(service.getRecipe(omelette.id).canCook)
    }

    @Test
    fun `calendar keeps cooked dish after its recipe is deleted`() {
        productRepository.create("Хлеб", 3.0, Unit.PIECE)
        val toast = recipe("Тост", RecipeIngredient("Хлеб", 1.0, Unit.PIECE))
        service.cookRecipe(toast.id, "2026-12-29")

        service.deleteRecipe(toast.id)

        val kept = calendarService.listMonth("2026-12").single()
        assertEquals("Тост", kept.recipeTitle)
        assertNull(kept.recipeId)
        assertEquals(2.0, productRepository.findAll().single().quantity)
    }

    @Test
    fun `shopping list rounds deficit up so the bought amount covers it completely`() {
        productRepository.create("Мука", 998.99, Unit.GRAM)
        val pancakes = recipe("Блины", RecipeIngredient("Мука", 1.0, Unit.KILOGRAM))

        val flour = service.getShoppingList(listOf(pancakes.id)).items.single()
        assertEquals(1.01, flour.quantity)
        assertEquals(Unit.GRAM, flour.unit)

        productService.purchase(purchaseRequest(flour.name, flour.quantity, flour.unit))

        assertTrue(service.getShoppingList(listOf(pancakes.id)).items.isEmpty())
    }
}
