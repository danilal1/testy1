# Руководство для контрибьюторов

Спасибо за ваш интерес к проекту Petstore API Tests! Это руководство поможет вам начать работу над проектом.

## 📋 Содержание

- [Начало работы](#начало-работы)
- [Настройка окружения](#настройка-окружения)
- [Структура проекта](#структура-проекта)
- [Стандарты кодирования](#стандарты-кодирования)
- [Процесс разработки](#процесс-разработки)
- [Добавление новых тестов](#добавление-новых-тестов)
- [Code Review](#code-review)
- [Commit Guidelines](#commit-guidelines)
- [Отчетность об ошибках](#отчетность-об-ошибках)

## 🚀 Начало работы

### Требования

- **Java**: JDK 17 или выше
- **Gradle**: 8.0+ (wrapper включен в проект)
- **Git**: последняя версия
- **IDE**: IntelliJ IDEA (рекомендуется) или любая другая с поддержкой Kotlin

### Форк и клонирование

1. Сделайте форк репозитория
2. Клонируйте ваш форк:
```bash
git clone https://github.com/YOUR_USERNAME/petstore-api-tests.git
cd petstore-api-tests
```

3. Добавьте upstream remote:
```bash
git remote add upstream https://github.com/ORIGINAL_OWNER/petstore-api-tests.git
```

## ⚙️ Настройка окружения

### Автоматическая настройка

Используйте скрипт для автоматической настройки:

```bash
./scripts/setup-env.sh
```

### Ручная настройка

1. **Установите зависимости:**
```bash
./gradlew build
```

2. **Настройте конфигурацию:**

Создайте файл `src/test/resources/config.properties`:
```properties
base.url=https://petstore.swagger.io/v2
api.key=special-key
timeout=30
retry.attempts=3
```

3. **Проверьте установку:**
```bash
./gradlew test --tests "io.petstore.tests.smoke.*"
```

### Настройка IDE

#### IntelliJ IDEA

1. Откройте проект через `File -> Open`
2. Дождитесь индексации и загрузки зависимостей
3. Установите плагины:
   - Kotlin
   - Allure
   - Gradle

4. Настройте Code Style:
   - `File -> Settings -> Editor -> Code Style -> Kotlin`
   - Импортируйте схему из `.idea/codeStyles/`

## 📁 Структура проекта

```
petstore-api-tests/
├── src/
│   ├── main/kotlin/io/petstore/
│   │   ├── client/          # HTTP клиенты
│   │   ├── config/          # Конфигурация
│   │   ├── model/           # Data классы
│   │   ├── service/         # Бизнес-логика
│   │   └── utils/           # Утилиты
│   └── test/kotlin/io/petstore/
│       ├── tests/           # Тесты
│       │   ├── pet/
│       │   ├── store/
│       │   └── user/
│       ├── builders/        # Test data builders
│       └── fixtures/        # Фикстуры
├── .github/workflows/       # GitHub Actions
├── scripts/                 # Вспомогательные скрипты
└── docs/                    # Документация
```

## 📝 Стандарты кодирования

### Kotlin Style Guide

Мы следуем [официальному Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html).

#### Основные правила:

1. **Именование:**
   - Классы: `PascalCase`
   - Функции и переменные: `camelCase`
   - Константы: `UPPER_SNAKE_CASE`
   - Тестовые методы: описательные имена с backticks

```kotlin
class PetServiceTest {
    @Test
    fun `should create pet with valid data`() {
        // test implementation
    }
}
```

2. **Форматирование:**
   - Отступы: 4 пробела
   - Максимальная длина строки: 120 символов
   - Пустая строка между методами

3. **Комментарии:**
   - KDoc для публичных API
   - Inline комментарии для сложной логики
   - TODO комментарии с issue номером

```kotlin
/**
 * Создает нового питомца в системе
 * 
 * @param pet данные питомца
 * @return созданный питомец с ID
 * @throws ApiException если запрос не удался
 */
fun createPet(pet: Pet): Pet {
    // TODO(#123): Добавить валидацию перед отправкой
    return petClient.create(pet)
}
```

### Тестовый код

1. **Структура теста (AAA):**
```kotlin
@Test
fun `should return pet by valid id`() {
    // Arrange
    val petId = 123L
    val expectedPet = PetBuilder().withId(petId).build()
    
    // Act
    val actualPet = petService.getPetById(petId)
    
    // Assert
    assertThat(actualPet).isEqualTo(expectedPet)
}
```

2. **Используйте builders для тестовых данных:**
```kotlin
val pet = PetBuilder()
    .withName("Fluffy")
    .withStatus(PetStatus.AVAILABLE)
    .build()
```

3. **Группируйте тесты:**
```kotlin
@Nested
@DisplayName("Pet Creation Tests")
inner class PetCreationTests {
    // тесты создания
}
```

## 🔄 Процесс разработки

### Workflow

1. **Создайте ветку:**
```bash
git checkout -b feature/add-new-test
# или
git checkout -b fix/bug-description
```

Префиксы веток:
- `feature/` - новая функциональность
- `fix/` - исправление бага
- `refactor/` - рефакторинг
- `docs/` - документация
- `test/` - добавление тестов

2. **Внесите изменения:**
   - Пишите чистый, читаемый код
   - Добавляйте тесты для нового функционала
   - Обновляйте документацию

3. **Запустите тесты локально:**
```bash
# Все тесты
./gradlew test

# Smoke тесты
./gradlew smokeTest

# Конкретный тест
./gradlew test --tests "io.petstore.tests.pet.PetPositiveTests"
```

4. **Проверьте code style:**
```bash
./gradlew ktlintCheck
```

5. **Зафиксируйте изменения:**
```bash
git add .
git commit -m "feat: add new pet validation test"
```

6. **Синхронизируйте с upstream:**
```bash
git fetch upstream
git rebase upstream/main
```

7. **Отправьте изменения:**
```bash
git push origin feature/add-new-test
```

8. **Создайте Pull Request**

## ➕ Добавление новых тестов

### Шаг 1: Определите тип теста

- **Smoke** - критичные базовые проверки
- **Regression** - полный набор функциональных тестов
- **Critical** - тесты критичного функционала

### Шаг 2: Создайте тестовый класс

```kotlin
package io.petstore.tests.pet

import io.petstore.BaseTest
import io.qameta.allure.*
import org.junit.jupiter.api.*

@Epic("Pet Management")
@Feature("Pet Creation")
@Tag("smoke")
class PetCreationTests : BaseTest() {
    
    @Test
    @Story("Create pet with valid data")
    @Severity(SeverityLevel.CRITICAL)
    fun `should create pet with all required fields`() {
        // Arrange
        val pet = PetBuilder()
            .withName("Buddy")
            .withStatus(PetStatus.AVAILABLE)
            .build()
        
        // Act
        val createdPet = petService.createPet(pet)
        
        // Assert
        assertAll(
            { assertThat(createdPet.id).isNotNull() },
            { assertThat(createdPet.name).isEqualTo("Buddy") },
            { assertThat(createdPet.status).isEqualTo(PetStatus.AVAILABLE) }
        )
    }
}
```

### Шаг 3: Добавьте тестовые данные

Используйте builders для создания тестовых данных:

```kotlin
// src/test/kotlin/io/petstore/builders/PetBuilder.kt
class PetBuilder {
    private var id: Long? = null
    private var name: String = "DefaultPet"
    private var status: PetStatus = PetStatus.AVAILABLE
    
    fun withId(id: Long) = apply { this.id = id }
    fun withName(name: String) = apply { this.name = name }
    fun withStatus(status: PetStatus) = apply { this.status = status }
    
    fun build() = Pet(
        id = id,
        name = name,
        status = status
    )
}
```

### Шаг 4: Добавьте Allure аннотации

```kotlin
@Epic("Pet Management")           // Высокоуровневая функциональность
@Feature("Pet CRUD Operations")   // Конкретная фича
@Story("Create Pet")              // User story
@Severity(SeverityLevel.CRITICAL) // Критичность
@Owner("team-qa")                 // Владелец
@Link("https://jira.com/TASK-123") // Ссылка на задачу
```

### Шаг 5: Запустите и проверьте

```bash
# Запустите новый тест
./gradlew test --tests "io.petstore.tests.pet.PetCreationTests"

# Сгенерируйте отчет
./gradlew allureReport
allure open build/reports/allure-report
```

## 👀 Code Review

### Чеклист для автора PR

- [ ] Код соответствует style guide
- [ ] Все тесты проходят локально
- [ ] Добавлены новые тесты для нового функционала
- [ ] Обновлена документация
- [ ] Commit messages следуют конвенции
- [ ] PR имеет понятное описание
- [ ] Нет конфликтов с main веткой

### Чеклист для ревьюера

- [ ] Код читаемый и понятный
- [ ] Тесты покрывают новый функционал
- [ ] Нет дублирования кода
- [ ] Используются правильные паттерны
- [ ] Обработаны edge cases
- [ ] Документация актуальна

### Процесс review

1. Автор создает PR с подробным описанием
2. CI/CD автоматически запускает тесты
3. Минимум 1 approve от команды
4. Автор исправляет замечания
5. После approve - merge в main

## 📝 Commit Guidelines

Мы используем [Conventional Commits](https://www.conventionalcommits.org/).

### Формат

```
<type>(<scope>): <subject>

<body>

<footer>
```

### Типы коммитов

- `feat`: новая функциональность
- `fix`: исправление бага
- `docs`: изменения в документации
- `style`: форматирование, отсутствующие точки с запятой и т.д.
- `refactor`: рефакторинг кода
- `test`: добавление тестов
- `chore`: обновление задач сборки, конфигов и т.д.

### Примеры

```bash
# Новая функциональность
git commit -m "feat(pet): add validation for pet name length"

# Исправление бага
git commit -m "fix(store): correct order status validation"

# Документация
git commit -m "docs: update API documentation for user endpoints"

# Тесты
git commit -m "test(pet): add negative tests for pet creation"

# С телом коммита
git commit -m "feat(user): add user authentication

- Implement JWT token generation
- Add token validation middleware
- Update user service tests

Closes #123"
```

### Правила

1. Используйте imperative mood ("add" не "added")
2. Не используйте точку в конце subject
3. Ограничьте subject 50 символами
4. Отделяйте subject от body пустой строкой
5. Используйте body для объяснения "что" и "почему"

## 🐛 Отчетность об ошибках

### Создание Issue

При обнаружении бага создайте issue с:

**Заголовок:** Краткое описание проблемы

**Описание:**
```markdown
## Описание
Краткое описание проблемы

## Шаги для воспроизведения
1. Шаг 1
2. Шаг 2
3. Шаг 3

## Ожидаемое поведение
Что должно происходить

## Фактическое поведение
Что происходит на самом деле

## Окружение
- OS: macOS 13.0
- Java: 17.0.5
- Gradle: 8.0

## Дополнительная информация
Логи, скриншоты, и т.д.
```

### Labels

- `bug` - баг в коде
- `enhancement` - улучшение
- `documentation` - документация
- `good first issue` - для новичков
- `help wanted` - нужна помощь

## 🎯 Best Practices

### Тестирование

1. **Один тест - одна проверка**
2. **Используйте описательные имена**
3. **Избегайте хардкода данных**
4. **Используйте fixtures для общих данных**
5. **Группируйте связанные тесты**

### Код

1. **DRY (Don't Repeat Yourself)**
2. **KISS (Keep It Simple, Stupid)**
3. **SOLID принципы**
4. **Пишите самодокументируемый код**
5. **Используйте meaningful names**

### Git

1. **Делайте маленькие, атомарные коммиты**
2. **Пишите понятные commit messages**
3. **Регулярно синхронизируйтесь с upstream**
4. **Не коммитьте секреты и credentials**

## 📚 Полезные ресурсы

- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Allure Documentation](https://docs.qameta.io/allure/)
- [REST Assured Documentation](https://rest-assured.io/)
- [AssertJ Documentation](https://assertj.github.io/doc/)

## 💬 Связь

- **Issues**: для багов и feature requests
- **Discussions**: для вопросов и обсуждений
- **Email**: team@example.com

## 📄 Лицензия

Внося вклад в проект, вы соглашаетесь с тем, что ваш код будет лицензирован под той же лицензией, что и проект.

---

Спасибо за ваш вклад! 🎉