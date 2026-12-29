package org.example.smartkitchen.config

import org.example.smartkitchen.model.RecipeIngredient
import org.example.smartkitchen.model.Unit
import org.example.smartkitchen.repository.ProductRepository
import org.example.smartkitchen.repository.RecipeRepository
import org.springframework.boot.ApplicationRunner
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/** Наполняет пустые хранилища демо-данными при старте. Отключается через app.demo-data=false. */
@Configuration
@ConditionalOnProperty(name = ["app.demo-data"], havingValue = "true", matchIfMissing = true)
class DemoDataInitializer {

    @Bean
    fun seedDemoData(
        productRepository: ProductRepository,
        recipeRepository: RecipeRepository,
    ): ApplicationRunner = ApplicationRunner {
        if (productRepository.findAll().isEmpty()) {
            seedProducts(productRepository)
        }
        if (recipeRepository.findAll().isEmpty()) {
            seedRecipes(recipeRepository)
        }
    }

    private fun seedProducts(repository: ProductRepository) {
        repository.create("Яйца", 4.0, Unit.PIECE)
        repository.create("Молоко", 500.0, Unit.MILLILITER)
        repository.create("Сыр", 150.0, Unit.GRAM)
        repository.create("Помидоры", 2.0, Unit.PIECE)
        repository.create("Макароны", 400.0, Unit.GRAM)
        repository.create("Масло сливочное", 30.0, Unit.GRAM)
        repository.create("Хлеб", 3.0, Unit.PIECE)
        repository.create("Соль", 200.0, Unit.GRAM)
        repository.create("Сахар", 300.0, Unit.GRAM)
    }

    private fun seedRecipes(repository: RecipeRepository) {
        repository.create(
            title = "Омлет",
            description = "Быстрый завтрак из яиц и молока.",
            cookingTimeMinutes = 10,
            ingredients = listOf(
                RecipeIngredient("Яйца", 3.0, Unit.PIECE),
                RecipeIngredient("Молоко", 50.0, Unit.MILLILITER),
                RecipeIngredient("Масло сливочное", 10.0, Unit.GRAM),
                RecipeIngredient("Соль", 2.0, Unit.GRAM),
            ),
            steps = listOf(
                "Взбейте яйца с молоком и солью.",
                "Растопите масло на сковороде.",
                "Вылейте смесь и готовьте на среднем огне 3–4 минуты под крышкой.",
            ),
        )

        repository.create(
            title = "Паста с сыром и помидорами",
            description = "Простая паста, которая готовится из того, что есть под рукой.",
            cookingTimeMinutes = 20,
            ingredients = listOf(
                RecipeIngredient("Макароны", 200.0, Unit.GRAM),
                RecipeIngredient("Сыр", 100.0, Unit.GRAM),
                RecipeIngredient("Помидоры", 2.0, Unit.PIECE),
                RecipeIngredient("Масло сливочное", 15.0, Unit.GRAM),
                RecipeIngredient("Соль", 5.0, Unit.GRAM),
            ),
            steps = listOf(
                "Отварите макароны в подсоленной воде до готовности.",
                "Нарежьте помидоры и обжарьте на сливочном масле 3 минуты.",
                "Добавьте макароны и тёртый сыр, прогрейте до расплавления сыра.",
            ),
        )

        repository.create(
            title = "Горячие бутерброды",
            description = "Хрустящий хлеб с расплавленным сыром и помидором.",
            cookingTimeMinutes = 10,
            ingredients = listOf(
                RecipeIngredient("Хлеб", 2.0, Unit.PIECE),
                RecipeIngredient("Сыр", 80.0, Unit.GRAM),
                RecipeIngredient("Помидоры", 1.0, Unit.PIECE),
                RecipeIngredient("Масло сливочное", 10.0, Unit.GRAM),
            ),
            steps = listOf(
                "Смажьте хлеб маслом и выложите на противень.",
                "Сверху положите ломтики помидора и тёртый сыр.",
                "Запекайте 7–8 минут при 200 °C до расплавления сыра.",
            ),
        )

        repository.create(
            title = "Блины",
            description = "Тонкие домашние блины на молоке.",
            cookingTimeMinutes = 25,
            ingredients = listOf(
                RecipeIngredient("Молоко", 500.0, Unit.MILLILITER),
                RecipeIngredient("Яйца", 2.0, Unit.PIECE),
                RecipeIngredient("Мука", 200.0, Unit.GRAM),
                RecipeIngredient("Сахар", 20.0, Unit.GRAM),
                RecipeIngredient("Соль", 2.0, Unit.GRAM),
                RecipeIngredient("Масло растительное", 20.0, Unit.TABLESPOON),
            ),
            steps = listOf(
                "Взбейте яйца с сахаром и солью.",
                "Влейте молоко, добавьте муку и растительное масло, размешайте до однородности.",
                "Обжарьте блины с двух сторон на разогретой сковороде.",
            ),
        )

        repository.create(
            title = "Гречка с грибами и луком",
            description = "Сытное второе блюдо из гречки с обжаренными грибами.",
            cookingTimeMinutes = 30,
            ingredients = listOf(
                RecipeIngredient("Гречка", 150.0, Unit.GRAM),
                RecipeIngredient("Грибы", 200.0, Unit.GRAM),
                RecipeIngredient("Лук", 1.0, Unit.PIECE),
                RecipeIngredient("Масло сливочное", 20.0, Unit.GRAM),
                RecipeIngredient("Соль", 2.0, Unit.GRAM),
            ),
            steps = listOf(
                "Отварите гречку до готовности.",
                "Обжарьте мелко нарезанный лук и грибы на сливочном масле.",
                "Смешайте гречку с грибами, посолите и прогрейте 2–3 минуты.",
            ),
        )
    }
}
