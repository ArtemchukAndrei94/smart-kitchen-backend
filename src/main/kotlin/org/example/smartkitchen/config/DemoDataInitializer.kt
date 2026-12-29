package org.example.smartkitchen.config

import org.example.smartkitchen.model.MealType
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
        // Завтраки
        seedRecipe(
            repository = repository,
            meal = MealType.BREAKFAST,
            title = "Яичница-глазунья",
            description = "Классическая яичница на сливочном масле — быстрый завтрак.",
            cookingTimeMinutes = 7,
            ingredients = listOf(
                RecipeIngredient("Яйца", 3.0, Unit.PIECE),
                RecipeIngredient("Масло сливочное", 10.0, Unit.GRAM),
                RecipeIngredient("Соль", 1.0, Unit.GRAM),
            ),
            steps = listOf(
                "Разогрейте сливочное масло на сковороде на среднем огне.",
                "Аккуратно разбейте яйца, посолите.",
                "Жарьте 3–4 минуты, не перемешивая, до готовности белка.",
            ),
        )
        seedRecipe(
            repository = repository,
            meal = MealType.BREAKFAST,
            title = "Бутерброды с сыром и колбасой",
            description = "Простые бутерброды на хлебе с маслом, сыром и колбасой.",
            cookingTimeMinutes = 5,
            ingredients = listOf(
                RecipeIngredient("Хлеб", 2.0, Unit.PIECE),
                RecipeIngredient("Сыр", 60.0, Unit.GRAM),
                RecipeIngredient("Колбаса", 60.0, Unit.GRAM),
                RecipeIngredient("Масло сливочное", 10.0, Unit.GRAM),
            ),
            steps = listOf(
                "Намажьте ломтики хлеба сливочным маслом.",
                "Сверху положите ломтики сыра и колбасы.",
                "Подавайте сразу или прогрейте в микроволновке 30 секунд.",
            ),
        )
        seedRecipe(
            repository = repository,
            meal = MealType.BREAKFAST,
            title = "Омлет с сыром",
            description = "Нежный омлет с молоком и расплавленным сыром.",
            cookingTimeMinutes = 10,
            ingredients = listOf(
                RecipeIngredient("Яйца", 3.0, Unit.PIECE),
                RecipeIngredient("Молоко", 50.0, Unit.MILLILITER),
                RecipeIngredient("Сыр", 50.0, Unit.GRAM),
                RecipeIngredient("Масло сливочное", 10.0, Unit.GRAM),
                RecipeIngredient("Соль", 1.0, Unit.GRAM),
            ),
            steps = listOf(
                "Взбейте яйца с молоком и солью.",
                "Растопите масло на сковороде и вылейте яичную смесь.",
                "Готовьте под крышкой 3–4 минуты, за минуту до готовности посыпьте тёртым сыром.",
            ),
        )
        seedRecipe(
            repository = repository,
            meal = MealType.BREAKFAST,
            title = "Овсяная каша с бананом",
            description = "Тёплая овсянка на молоке с кусочками банана.",
            cookingTimeMinutes = 15,
            ingredients = listOf(
                RecipeIngredient("Овсяные хлопья", 60.0, Unit.GRAM),
                RecipeIngredient("Молоко", 250.0, Unit.MILLILITER),
                RecipeIngredient("Банан", 1.0, Unit.PIECE),
                RecipeIngredient("Сахар", 5.0, Unit.GRAM),
                RecipeIngredient("Соль", 1.0, Unit.GRAM),
                RecipeIngredient("Масло сливочное", 5.0, Unit.GRAM),
            ),
            steps = listOf(
                "Доведите молоко до кипения, добавьте соль и сахар.",
                "Всыпьте овсяные хлопья и варите 5–7 минут, помешивая.",
                "Снимите с огня, добавьте масло и нарезанный банан.",
            ),
        )

        // Обеды
        seedRecipe(
            repository = repository,
            meal = MealType.LUNCH,
            title = "Куриный суп с вермишелью",
            description = "Домашний суп на курином бульоне с овощами и вермишелью.",
            cookingTimeMinutes = 60,
            ingredients = listOf(
                RecipeIngredient("Курица", 500.0, Unit.GRAM),
                RecipeIngredient("Картофель", 300.0, Unit.GRAM),
                RecipeIngredient("Морковь", 1.0, Unit.PIECE),
                RecipeIngredient("Лук", 1.0, Unit.PIECE),
                RecipeIngredient("Вермишель", 80.0, Unit.GRAM),
                RecipeIngredient("Соль", 5.0, Unit.GRAM),
            ),
            steps = listOf(
                "Залейте курицу холодной водой, доведите до кипения, снимите пену и варите 30 минут.",
                "Достаньте курицу, добавьте в бульон нарезанные картофель, морковь и лук, варите 15 минут.",
                "Положите вермишель и кусочки курицы, посолите и варите ещё 5 минут.",
            ),
        )
        seedRecipe(
            repository = repository,
            meal = MealType.LUNCH,
            title = "Борщ",
            description = "Наваристый борщ с говядиной, свёклой и капустой.",
            cookingTimeMinutes = 90,
            ingredients = listOf(
                RecipeIngredient("Говядина", 400.0, Unit.GRAM),
                RecipeIngredient("Свёкла", 2.0, Unit.PIECE),
                RecipeIngredient("Капуста", 300.0, Unit.GRAM),
                RecipeIngredient("Картофель", 300.0, Unit.GRAM),
                RecipeIngredient("Морковь", 1.0, Unit.PIECE),
                RecipeIngredient("Лук", 1.0, Unit.PIECE),
                RecipeIngredient("Томатная паста", 2.0, Unit.TABLESPOON),
                RecipeIngredient("Масло растительное", 2.0, Unit.TABLESPOON),
                RecipeIngredient("Сметана", 50.0, Unit.GRAM),
                RecipeIngredient("Соль", 5.0, Unit.GRAM),
            ),
            steps = listOf(
                "Сварите бульон из говядины (около 60 минут), достаньте мясо и нарежьте кусочками.",
                "Обжарьте лук с морковью на масле, добавьте тёртую свёклу и томатную пасту, тушите 10 минут.",
                "Положите в бульон картофель и капусту, варите 10 минут, затем добавьте зажарку и мясо, посолите и варите ещё 10 минут.",
                "Дайте настояться 15 минут и подавайте со сметаной.",
            ),
        )
        seedRecipe(
            repository = repository,
            meal = MealType.LUNCH,
            title = "Щи из свежей капусты",
            description = "Лёгкие щи из свежей капусты с картофелем и томатной пастой.",
            cookingTimeMinutes = 60,
            ingredients = listOf(
                RecipeIngredient("Капуста", 400.0, Unit.GRAM),
                RecipeIngredient("Картофель", 300.0, Unit.GRAM),
                RecipeIngredient("Морковь", 1.0, Unit.PIECE),
                RecipeIngredient("Лук", 1.0, Unit.PIECE),
                RecipeIngredient("Томатная паста", 1.0, Unit.TABLESPOON),
                RecipeIngredient("Масло растительное", 2.0, Unit.TABLESPOON),
                RecipeIngredient("Соль", 5.0, Unit.GRAM),
            ),
            steps = listOf(
                "Поставьте вариться нарезанный картофель в кастрюле с водой.",
                "Обжарьте лук с морковью на масле, добавьте томатную пасту и прогрейте 1 минуту.",
                "Через 10 минут добавьте в кастрюлю нашинкованную капусту и зажарку, посолите и варите ещё 15 минут.",
                "Дайте щам настояться 10 минут под крышкой.",
            ),
        )
        seedRecipe(
            repository = repository,
            meal = MealType.LUNCH,
            title = "Суп с фрикадельками",
            description = "Сытный суп с домашними мясными фрикадельками и вермишелью.",
            cookingTimeMinutes = 45,
            ingredients = listOf(
                RecipeIngredient("Фарш мясной", 300.0, Unit.GRAM),
                RecipeIngredient("Картофель", 300.0, Unit.GRAM),
                RecipeIngredient("Морковь", 1.0, Unit.PIECE),
                RecipeIngredient("Лук", 1.0, Unit.PIECE),
                RecipeIngredient("Вермишель", 60.0, Unit.GRAM),
                RecipeIngredient("Соль", 5.0, Unit.GRAM),
            ),
            steps = listOf(
                "Смешайте фарш с солью и половиной нарезанного лука, скатайте небольшие фрикадельки.",
                "Вскипятите воду, добавьте картофель, морковь и оставшийся лук, варите 10 минут.",
                "Опустите фрикадельки в кипящий суп и варите 10 минут.",
                "Добавьте вермишель, посолите и варите ещё 5 минут.",
            ),
        )
        seedRecipe(
            repository = repository,
            meal = MealType.LUNCH,
            title = "Грибной суп с вермишелью",
            description = "Ароматный суп из свежих грибов с картофелем и вермишелью.",
            cookingTimeMinutes = 40,
            ingredients = listOf(
                RecipeIngredient("Грибы", 300.0, Unit.GRAM),
                RecipeIngredient("Картофель", 300.0, Unit.GRAM),
                RecipeIngredient("Морковь", 1.0, Unit.PIECE),
                RecipeIngredient("Лук", 1.0, Unit.PIECE),
                RecipeIngredient("Вермишель", 60.0, Unit.GRAM),
                RecipeIngredient("Масло растительное", 2.0, Unit.TABLESPOON),
                RecipeIngredient("Соль", 5.0, Unit.GRAM),
            ),
            steps = listOf(
                "Нарежьте грибы и обжарьте вместе с луком на растительном масле 7–8 минут.",
                "В кипящую воду положите картофель и морковь, варите 10 минут.",
                "Добавьте обжаренные грибы и вермишель, посолите и варите ещё 7 минут.",
            ),
        )

        // Ужины
        seedRecipe(
            repository = repository,
            meal = MealType.DINNER,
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
        seedRecipe(
            repository = repository,
            meal = MealType.DINNER,
            title = "Паста карбонара",
            description = "Итальянская паста с беконом, яйцами и сыром.",
            cookingTimeMinutes = 25,
            ingredients = listOf(
                RecipeIngredient("Макароны", 200.0, Unit.GRAM),
                RecipeIngredient("Бекон", 150.0, Unit.GRAM),
                RecipeIngredient("Яйца", 2.0, Unit.PIECE),
                RecipeIngredient("Сыр", 60.0, Unit.GRAM),
                RecipeIngredient("Соль", 3.0, Unit.GRAM),
                RecipeIngredient("Перец чёрный молотый", 1.0, Unit.GRAM),
            ),
            steps = listOf(
                "Отварите макароны в подсоленной воде до готовности, сохраните немного воды от варки.",
                "Обжарьте бекон на сухой сковороде до хрустящей корочки.",
                "Смешайте яйца с тёртым сыром и перцем, соедините с горячими макаронами и беконом, при необходимости добавьте немного воды от варки.",
            ),
        )
        seedRecipe(
            repository = repository,
            meal = MealType.DINNER,
            title = "Тушёная капуста с сосисками",
            description = "Домашняя тушёная капуста с сосисками и томатной пастой.",
            cookingTimeMinutes = 40,
            ingredients = listOf(
                RecipeIngredient("Капуста", 600.0, Unit.GRAM),
                RecipeIngredient("Сосиски", 4.0, Unit.PIECE),
                RecipeIngredient("Лук", 1.0, Unit.PIECE),
                RecipeIngredient("Морковь", 1.0, Unit.PIECE),
                RecipeIngredient("Томатная паста", 2.0, Unit.TABLESPOON),
                RecipeIngredient("Масло растительное", 2.0, Unit.TABLESPOON),
                RecipeIngredient("Соль", 4.0, Unit.GRAM),
            ),
            steps = listOf(
                "Нашинкуйте капусту, лук и морковь нарежьте соломкой.",
                "Обжарьте лук с морковью на масле 3 минуты, добавьте капусту и тушите 15 минут под крышкой.",
                "Добавьте томатную пасту, соль и нарезанные сосиски, тушите ещё 10 минут.",
            ),
        )
        seedRecipe(
            repository = repository,
            meal = MealType.DINNER,
            title = "Простой плов",
            description = "Рассыпчатый плов с рисом, говядиной и морковью.",
            cookingTimeMinutes = 50,
            ingredients = listOf(
                RecipeIngredient("Рис", 200.0, Unit.GRAM),
                RecipeIngredient("Говядина", 300.0, Unit.GRAM),
                RecipeIngredient("Морковь", 2.0, Unit.PIECE),
                RecipeIngredient("Лук", 1.0, Unit.PIECE),
                RecipeIngredient("Масло растительное", 3.0, Unit.TABLESPOON),
                RecipeIngredient("Соль", 5.0, Unit.GRAM),
            ),
            steps = listOf(
                "Промойте рис в холодной воде до прозрачности.",
                "Обжарьте нарезанную говядину на масле до румяной корочки, добавьте лук и морковь и жарьте ещё 5 минут.",
                "Всыпьте рис, залейте горячей водой на 2 см выше уровня риса, посолите и варите на слабом огне под крышкой 20 минут.",
            ),
        )
        seedRecipe(
            repository = repository,
            meal = MealType.DINNER,
            title = "Овощное рагу",
            description = "Лёгкое овощное рагу с картофелем, кабачками и томатной пастой.",
            cookingTimeMinutes = 35,
            ingredients = listOf(
                RecipeIngredient("Картофель", 300.0, Unit.GRAM),
                RecipeIngredient("Кабачки", 1.0, Unit.PIECE),
                RecipeIngredient("Морковь", 1.0, Unit.PIECE),
                RecipeIngredient("Лук", 1.0, Unit.PIECE),
                RecipeIngredient("Помидоры", 2.0, Unit.PIECE),
                RecipeIngredient("Томатная паста", 1.0, Unit.TABLESPOON),
                RecipeIngredient("Масло растительное", 2.0, Unit.TABLESPOON),
                RecipeIngredient("Соль", 4.0, Unit.GRAM),
            ),
            steps = listOf(
                "Нарежьте все овощи крупными кубиками.",
                "Обжарьте лук с морковью на масле 3 минуты, добавьте картофель и кабачки.",
                "Положите помидоры и томатную пасту, влейте полстакана воды, посолите и тушите под крышкой 20 минут.",
            ),
        )
    }

    private fun seedRecipe(
        repository: RecipeRepository,
        meal: MealType,
        title: String,
        description: String,
        cookingTimeMinutes: Int,
        ingredients: List<RecipeIngredient>,
        steps: List<String>,
    ) {
        repository.create(
            title = title,
            description = description,
            cookingTimeMinutes = cookingTimeMinutes,
            meal = meal,
            ingredients = ingredients,
            steps = steps,
        )
    }
}
