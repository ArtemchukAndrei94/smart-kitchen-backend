# Умная кухня — backend

REST API приложения «Умная кухня»: что есть на кухне, что можно приготовить, чего не хватает и что докупить.  
Стек: **Kotlin 2.4 + Spring Boot 4.2 + Spring JDBC + H2 (файловая БД)**, Java toolchain 25.

## Запуск

```powershell
$env:JAVA_HOME='C:\Users\artem\.jdks\ms-25.0.4.1'
.\gradlew.bat bootRun
```

- API доступно на http://localhost:8080
- Консоль H2: http://localhost:8080/h2-console  
  JDBC URL: `jdbc:h2:file:./data/smart-kitchen`, пользователь `sa`, пароль пустой.
- Данные хранятся в `./data/smart-kitchen.mv.db` и переживают перезапуск. Каталог `data/` не коммитится (см. `.gitignore`).
- Чтобы начать с чистой базы, остановите приложение и удалите каталог `data/` — при следующем старте демо-данные создадутся заново.
- Отключить демо-данные: `app.demo-data=false` в `application.properties`.

## API

| Метод | Путь | Назначение |
|---|---|---|
| GET | `/api/products` | продукты на кухне |
| POST | `/api/products` | добавить продукт `{name, quantity, unit}` |
| PUT | `/api/products/{id}` | изменить продукт |
| DELETE | `/api/products/{id}` | удалить продукт |
| GET | `/api/recipes` | рецепты с признаками `covered`, `canCook` и списком `missing` |
| GET | `/api/recipes/{id}` | один рецепт |
| POST | `/api/recipes` | создать свой рецепт `{title, description, cookingTimeMinutes, ingredients:[{name, quantity, unit}], steps:[...]}` |
| DELETE | `/api/recipes/{id}` | удалить рецепт (ингредиенты и шаги удаляются каскадно) |
| POST | `/api/shopping-list` | что докупить для `{recipeIds:[...]}` |
| POST | `/api/shopping-list/purchase` | отметить позицию купленной `{name, quantity, unit}` и добавить её на кухню |
| GET | `/api/units` | справочник единиц измерения |
| GET | `/api/health` | проверка доступности |

## База данных

Схема создаётся при старте из `src/main/resources/schema.sql` (`CREATE TABLE IF NOT EXISTS`):

- `products` — продукты на кухне;
- `recipes` — рецепты;
- `recipe_ingredients` — ингредиенты рецепта (с порядком `position`, `ON DELETE CASCADE`);
- `recipe_steps` — шаги приготовления (с порядком `position`, `ON DELETE CASCADE`).

Доступ к БД — через `JdbcTemplate` в репозиториях `org.example.fridge.repository`.

## Покупки

`POST /api/shopping-list/purchase` добавляет купленный продукт на кухню:

- если уже есть продукт с тем же названием (без учёта регистра, пробелов и «ё/е») и той же размерностью (штуки / масса / объём), количество прибавляется к нему с переводом единиц (например, 1 кг + 200 г → 1,2 кг);
- если подходящего продукта нет (в том числе если тот же продукт есть в другой размерности, например «Сыр» в штуках, а куплен в граммах), создаётся новый продукт.

Количество и единицу в запросе можно менять под реальную покупку: если по рецепту нужно 150 г, а куплена упаковка 1 кг, на кухню добавится 1 кг. Если куплено меньше дефицита, остаток останется в списке покупок.

Дефицит в списке покупок округляется вверх до сотых, чтобы купленного по списку хватило полностью и позиция сразу исчезала из списка.

## Тесты

```powershell
.\gradlew.bat test
```

Сервисные тесты поднимают собственную H2-базу в памяти и не затрагивают файл в `./data`.
