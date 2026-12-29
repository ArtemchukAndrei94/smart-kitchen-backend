# AGENTS.md — Умная кухня: backend

REST API учебного приложения «Умная кухня»: Kotlin 2.4 + Spring Boot 4.2 + Spring JDBC + H2 (файловая БД), JDK 25.
Фронтенд — соседний репозиторий `../frontend` (React 19 + TypeScript + Vite, http://localhost:5173).

## Команды

JDK не в PATH — в каждой новой сессии PowerShell задавайте `JAVA_HOME`:

```powershell
$env:JAVA_HOME='C:\Users\artem\.jdks\ms-25.0.4.1'
.\gradlew.bat test       # тесты на H2 в памяти, файл данных не трогают
.\gradlew.bat bootJar    # сборка build\libs\smart-kitchen-backend-1.0-SNAPSHOT.jar
.\gradlew.bat bootRun    # запуск на :8080 из корня репозитория
```

- Gradle в PowerShell 5.1 может давать код возврата 1 из-за вывода в stderr — ориентируйтесь на `BUILD SUCCESSFUL`.
- PowerShell 5.1 искажает кириллицу в консоли; API проверяйте через `node -e "fetch('http://localhost:8080/...').then(...)"`.
- H2 Shell: `java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp <h2-2.5.252.jar из ~/.gradle/caches> org.h2.tools.Shell -url 'jdbc:h2:file:./data/smart-kitchen' -user sa -sql '...'` из корня проекта, без `-password`, по одной SQL-команде в `-sql`.

## Данные — главное

- `./data/smart-kitchen.mv.db` — реальные данные пользователя. Не удалять `data/`, не пересоздавать базу без явной просьбы.
- Живая проверка — только на временных продуктах/рецептах, после неё вернуть исходное состояние.
- После записи через API перед остановкой backend выдерживать ~2–3 с, чтобы H2 сбросил изменения на диск; после жёсткой остановки убедиться, что данные сохранились.
- `schema.sql` выполняется при каждом старте на существующей базе, поэтому изменения схемы только идемпотентные (`CREATE TABLE IF NOT EXISTS`, при необходимости `ALTER TABLE ... ADD COLUMN IF NOT EXISTS`).

## Конвенции

- Интерфейс, тексты ошибок и README — по-русски; формулировки «на кухне».
- Пакет проекта — `org.example.smartkitchen`, главный класс — `SmartKitchenApplication`, DTO — `dto/KitchenDtos.kt`.
- Jackson 3 без Kotlin-модуля: request-DTO — обычные классы с `var` и значениями по умолчанию, response-DTO — `data class`; enum передаются именами (`"GRAM"`), даты — строками `ГГГГ-ММ-ДД`.
- Приём пищи рецепта — enum `MealType` (`BREAKFAST`, `LUNCH`, `DINNER`); в `POST /api/recipes` поле `meal` обязательно, в UI подписи «Завтрак», «Обед», «Ужин».
- Названия продуктов сравниваются через `normalizeName`, единицы — через `Dimension`/`factor` (базовые: шт, г, мл); округление — `round2`, дефицит вверх — `roundUp2`.
- Ошибки: `ValidationException` → 400, `NotFoundException` → 404.
- Новый код — по образцу соседних: `model` → `repository` → `service` → `controller`, плюс тесты сервисов на H2 в памяти.

## Проверка и коммиты

- После изменений: `.\gradlew.bat test`, затем живой сценарий через API (`node -e "fetch(...)"`).
- Изменения API/поведения — отражать в `README.md`.
- Один коммит на спринт, сообщение на английском (например, `Add ...`); `.idea/misc.xml`, `workspace.xml` и прочие IDE-файлы не коммитить.
- Пользователь — ученик: объясняйте, что и зачем сделано, и предлагайте следующий шаг.
