# Руководство по тестированию Petstore API

Полное руководство по написанию, запуску и поддержке автотестов для Petstore API.

## 📋 Содержание

- [Введение](#введение)
- [Структура тестов](#структура-тестов)
- [Типы тестов](#типы-тестов)
- [Написание тестов](#написание-тестов)
- [Builders и Fixtures](#builders-и-fixtures)
- [Best Practices](#best-practices)
- [Примеры тестов](#примеры-тестов)
- [Запуск тестов](#запуск-тестов)
- [Отчеты](#отчеты)
- [Troubleshooting](#troubleshooting)

## 🎯 Введение

Этот проект использует современный стек технологий для автоматизации тестирования REST API:

- **Kotlin** - язык программирования
- **JUnit 5** - фреймворк для тестирования
- **REST Assured** - библиотека для тестирования REST API
- **Allure** - фреймворк для отчетности
- **AssertJ** - библиотека для assertions
- **Gradle** - система сборки

## 📁 Структура тестов

```
src/test/kotlin/io/petstore/
├── tests/                      # Тестовые классы
│   ├── pet/                    # Тесты для Pet API
│   │   ├── PetPositiveTests.kt
│   │   ├── PetNegativeTests.kt
│   │   └── PetPerformanceTests.kt
│   ├── store/                  # Тесты для Store API
│   │   ├── OrderPositiveTests.kt
│   │   └── OrderNegativeTests.kt
│   └── user/                   # Тесты для User API
│       ├── UserPositiveTests.kt
│       └── UserNegativeTests.kt
├── builders/                   # Test Data Builders
│   ├── PetBuilder.kt
│   ├── OrderBuilder.kt
│   └── UserBuilder.kt
├── fixtures/                   # Фикстуры и тестовые данные
│   ├── PetFixtures.kt
│   └── UserFixtures.kt
└── BaseTest.kt                # Базовый класс для тестов
```

## 🏷️ Типы тестов

### 1. Smoke Tests (@Tag("smoke"))

Критичные базовые проверки, которые должны проходить всегда:

```kotlin
@Tag("smoke")
@Test
fun `should get pet by valid id`() {
    val pet = petService.getPetById(1L)
    assertThat(pet).isNotNull()
}
```

**Когда использовать:**
- Проверка доступности API
- Базовые CRUD операции
- Критичные бизнес-сценарии

### 2. Regression Tests (@Tag("regression"))

Полный набор функциональных тестов:

```kotlin
@Tag("regression")
@Test
fun `should update pet with all fields`() {
    val pet = PetBuilder().withAllFields().build()
    val updated = petService.updatePet(pet)
    assertThat(updated).isEqualToIgnoringGivenFields(pet, "id")
}
```

**Когда использовать:**
- Полное покрытие функционала
- Edge cases
- Различные комбинации данных

### 3. Critical Tests (@Tag("critical"))

Тесты критичного функционала:

```kotlin
@Tag("critical")
@Test
fun `should not allow duplicate pet names in same category`() {
    // критичная бизнес-логика
}
```

### 4. Performance Tests (@Tag("performance"))

Тесты производительности:

```kotlin
@Tag("performance")
@Test
fun `should handle 100 concurrent requests`() {
    // performance test
}
```

## ✍️ Написание тестов

### Базовая структура теста

```kotlin
package io.petstore.tests.pet

import io.petstore.BaseTest
import io.petstore.builders.PetBuilder
import io.petstore.model.PetStatus
import io.qameta.allure.*
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.*

@Epic("Pet Management")
@Feature("Pet CRUD Operations")
class PetPositiveTests : BaseTest() {
    
    @Test
    @Story("Create Pet")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка создания питомца с валидными данными")
    fun `should create pet with valid data`() {
        // Arrange - подготовка данных
        val pet = PetBuilder()
            .withName("Buddy")
            .withStatus(PetStatus.AVAILABLE)
            .build()
        
        // Act - выполнение действия
        val createdPet = petService.createPet(pet)
        
        // Assert - проверка результата
        assertAll(
            { assertThat(createdPet.id).isNotNull() },
            { assertThat(createdPet.name).isEqualTo("Buddy") },
            { assertThat(createdPet.status).isEqualTo(PetStatus.AVAILABLE) }
        )
    }
}
```

### Allure аннотации

#### @Epic - высокоуровневая функциональность
```kotlin
@Epic("Pet Management")
@Epic("Order Processing")
@Epic("User Authentication")
```

#### @Feature - конкретная фича
```kotlin
@Feature("Pet CRUD Operations")
@Feature("Order Status Management")
@Feature("User Login")
```

#### @Story - user story
```kotlin
@Story("Create Pet")
@Story("Update Pet Status")
@Story("Delete Pet")
```

#### @Severity - критичность
```kotlin
@Severity(SeverityLevel.BLOCKER)   // Блокирующий
@Severity(SeverityLevel.CRITICAL)  // Критичный
@Severity(SeverityLevel.NORMAL)    // Обычный
@Severity(SeverityLevel.MINOR)     // Незначительный
@Severity(SeverityLevel.TRIVIAL)   // Тривиальный
```

#### Дополнительные аннотации
```kotlin
@Owner("team-qa")
@Link("https://jira.com/TASK-123")
@Issue("BUG-456")
@TmsLink("TC-789")
@Description("Подробное описание теста")
```

### Группировка тестов

#### @Nested классы
```kotlin
@DisplayName("Pet API Tests")
class PetTests : BaseTest() {
    
    @Nested
    @DisplayName("Positive Scenarios")
    inner class PositiveTests {
        @Test
        fun `should create pet`() { }
    }
    
    @Nested
    @DisplayName("Negative Scenarios")
    inner class NegativeTests {
        @Test
        fun `should fail with invalid data`() { }
    }
}
```

#### @TestInstance для shared state
```kotlin
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PetLifecycleTests : BaseTest() {
    private lateinit var testPet: Pet
    
    @BeforeAll
    fun setupTestData() {
        testPet = petService.createPet(PetBuilder().build())
    }
    
    @AfterAll
    fun cleanupTestData() {
        petService.deletePet(testPet.id!!)
    }
}
```

## 🏗️ Builders и Fixtures

### Test Data Builders

Builders позволяют создавать тестовые данные гибко и читаемо:

```kotlin
// src/test/kotlin/io/petstore/builders/PetBuilder.kt
class PetBuilder {
    private var id: Long? = null
    private var name: String = "DefaultPet"
    private var category: Category? = null
    private var photoUrls: List<String> = emptyList()
    private var tags: List<Tag> = emptyList()
    private var status: PetStatus = PetStatus.AVAILABLE
    
    fun withId(id: Long) = apply { this.id = id }
    fun withName(name: String) = apply { this.name = name }
    fun withCategory(category: Category) = apply { this.category = category }
    fun withPhotoUrls(urls: List<String>) = apply { this.photoUrls = urls }
    fun withTags(tags: List<Tag>) = apply { this.tags = tags }
    fun withStatus(status: PetStatus) = apply { this.status = status }
    
    fun withRandomData() = apply {
        this.name = "Pet_${System.currentTimeMillis()}"
        this.category = Category(1, "Dogs")
        this.photoUrls = listOf("https://example.com/photo.jpg")
        this.tags = listOf(Tag(1, "friendly"))
    }
    
    fun build() = Pet(
        id = id,
        name = name,
        category = category,
        photoUrls = photoUrls,
        tags = tags,
        status = status
    )
}
```

**Использование:**
```kotlin
// Минимальные данные
val pet = PetBuilder().build()

// Кастомизация
val pet = PetBuilder()
    .withName("Fluffy")
    .withStatus(PetStatus.SOLD)
    .build()

// Случайные данные
val pet = PetBuilder().withRandomData().build()

// Цепочка вызовов
val pet = PetBuilder()
    .withName("Max")
    .withCategory(Category(2, "Cats"))
    .withTags(listOf(Tag(1, "cute"), Tag(2, "playful")))
    .build()
```

### Fixtures

Fixtures предоставляют готовые наборы тестовых данных:

```kotlin
// src/test/kotlin/io/petstore/fixtures/PetFixtures.kt
object PetFixtures {
    
    fun validPet() = PetBuilder()
        .withName("Buddy")
        .withStatus(PetStatus.AVAILABLE)
        .withCategory(Category(1, "Dogs"))
        .build()
    
    fun petWithAllFields() = PetBuilder()
        .withName("Max")
        .withCategory(Category(1, "Dogs"))
        .withPhotoUrls(listOf("https://example.com/photo1.jpg"))
        .withTags(listOf(Tag(1, "friendly"), Tag(2, "trained")))
        .withStatus(PetStatus.AVAILABLE)
        .build()
    
    fun invalidPet() = PetBuilder()
        .withName("")  // невалидное имя
        .build()
    
    fun multiplePets(count: Int) = (1..count).map {
        PetBuilder()
            .withName("Pet_$it")
            .withRandomData()
            .build()
    }
}
```

**Использование:**
```kotlin
@Test
fun `should create pet with valid data`() {
    val pet = PetFixtures.validPet()
    val created = petService.createPet(pet)
    assertThat(created).isNotNull()
}

@Test
fun `should handle multiple pets`() {
    val pets = PetFixtures.multiplePets(10)
    pets.forEach { petService.createPet(it) }
}
```

## 🎯 Best Practices

### 1. Именование тестов

**✅ Хорошо:**
```kotlin
@Test
fun `should create pet with valid name and status`()

@Test
fun `should return 404 when pet not found`()

@Test
fun `should update pet status from available to sold`()
```

**❌ Плохо:**
```kotlin
@Test
fun test1()

@Test
fun testPet()

@Test
fun createPetTest()
```

### 2. Структура теста (AAA)

```kotlin
@Test
fun `should update pet successfully`() {
    // Arrange - подготовка
    val pet = PetBuilder().withId(1L).build()
    val updatedData = pet.copy(name = "NewName")
    
    // Act - действие
    val result = petService.updatePet(updatedData)
    
    // Assert - проверка
    assertThat(result.name).isEqualTo("NewName")
}
```

### 3. Используйте assertAll для множественных проверок

```kotlin
@Test
fun `should return complete pet data`() {
    val pet = petService.getPetById(1L)
    
    assertAll(
        { assertThat(pet.id).isEqualTo(1L) },
        { assertThat(pet.name).isNotEmpty() },
        { assertThat(pet.status).isIn(PetStatus.values()) },
        { assertThat(pet.category).isNotNull() }
    )
}
```

### 4. Обработка исключений

```kotlin
@Test
fun `should throw exception for invalid pet id`() {
    assertThrows<ApiException> {
        petService.getPetById(-1L)
    }.also { exception ->
        assertThat(exception.statusCode).isEqualTo(404)
        assertThat(exception.message).contains("Pet not found")
    }
}
```

### 5. Параметризованные тесты

```kotlin
@ParameterizedTest
@EnumSource(PetStatus::class)
fun `should create pet with any valid status`(status: PetStatus) {
    val pet = PetBuilder().withStatus(status).build()
    val created = petService.createPet(pet)
    assertThat(created.status).isEqualTo(status)
}

@ParameterizedTest
@ValueSource(strings = ["", " ", "  "])
fun `should reject pet with empty name`(name: String) {
    val pet = PetBuilder().withName(name).build()
    assertThrows<ApiException> {
        petService.createPet(pet)
    }
}

@ParameterizedTest
@CsvSource(
    "Buddy, AVAILABLE",
    "Max, PENDING",
    "Charlie, SOLD"
)
fun `should create pets with different names and statuses`(
    name: String,
    status: PetStatus
) {
    val pet = PetBuilder()
        .withName(name)
        .withStatus(status)
        .build()
    val created = petService.createPet(pet)
    assertThat(created.name).isEqualTo(name)
    assertThat(created.status).isEqualTo(status)
}
```

### 6. Cleanup после тестов

```kotlin
class PetTests : BaseTest() {
    private val createdPets = mutableListOf<Long>()
    
    @Test
    fun `should create pet`() {
        val pet = petService.createPet(PetBuilder().build())
        createdPets.add(pet.id!!)
        // test logic
    }
    
    @AfterEach
    fun cleanup() {
        createdPets.forEach { id ->
            runCatching { petService.deletePet(id) }
        }
        createdPets.clear()
    }
}
```

### 7. Использование Step для Allure

```kotlin
@Test
fun `should complete full pet lifecycle`() {
    val petId = step("Create new pet") {
        val pet = petService.createPet(PetBuilder().build())
        pet.id!!
    }
    
    step("Update pet status") {
        petService.updatePetStatus(petId, PetStatus.SOLD)
    }
    
    step("Verify pet status") {
        val pet = petService.getPetById(petId)
        assertThat(pet.status).isEqualTo(PetStatus.SOLD)
    }
    
    step("Delete pet") {
        petService.deletePet(petId)
    }
}
```

## 📝 Примеры тестов

### Positive Test

```kotlin
@Epic("Pet Management")
@Feature("Pet Creation")
@Story("Create pet with valid data")
@Severity(SeverityLevel.CRITICAL)
@Tag("smoke")
class PetCreationPositiveTest : BaseTest() {
    
    @Test
    @DisplayName("Создание питомца с минимальными данными")
    fun `should create pet with minimal data`() {
        // Arrange
        val pet = PetBuilder()
            .withName("Buddy")
            .build()
        
        // Act
        val created = petService.createPet(pet)
        
        // Assert
        assertAll(
            { assertThat(created.id).isNotNull() },
            { assertThat(created.name).isEqualTo("Buddy") },
            { assertThat(created.status).isEqualTo(PetStatus.AVAILABLE) }
        )
    }
    
    @Test
    @DisplayName("Создание питомца со всеми полями")
    fun `should create pet with all fields`() {
        // Arrange
        val pet = PetFixtures.petWithAllFields()
        
        // Act
        val created = petService.createPet(pet)
        
        // Assert
        assertThat(created)
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(pet)
    }
}
```

### Negative Test

```kotlin
@Epic("Pet Management")
@Feature("Pet Validation")
@Story("Reject invalid pet data")
@Severity(SeverityLevel.NORMAL)
@Tag("regression")
class PetCreationNegativeTest : BaseTest() {
    
    @Test
    @DisplayName("Отклонение питомца с пустым именем")
    fun `should reject pet with empty name`() {
        // Arrange
        val pet = PetBuilder()
            .withName("")
            .build()
        
        // Act & Assert
        val exception = assertThrows<ApiException> {
            petService.createPet(pet)
        }
        
        assertAll(
            { assertThat(exception.statusCode).isEqualTo(400) },
            { assertThat(exception.message).contains("name") }
        )
    }
    
    @Test
    @DisplayName("Отклонение питомца с невалидным статусом")
    fun `should reject pet with invalid status`() {
        // Arrange
        val invalidStatus = "INVALID_STATUS"
        
        // Act & Assert
        assertThrows<IllegalArgumentException> {
            PetStatus.valueOf(invalidStatus)
        }
    }
}
```

### Integration Test

```kotlin
@Epic("Pet Management")
@Feature("Pet Lifecycle")
@Story("Complete CRUD operations")
@Severity(SeverityLevel.CRITICAL)
@Tag("regression")
class PetLifecycleTest : BaseTest() {
    
    @Test
    @DisplayName("Полный жизненный цикл питомца")
    fun `should complete full pet lifecycle`() {
        // Create
        val pet = step("Create pet") {
            petService.createPet(PetBuilder().withName("Buddy").build())
        }
        
        // Read
        step("Get pet by ID") {
            val retrieved = petService.getPetById(pet.id!!)
            assertThat(retrieved.name).isEqualTo("Buddy")
        }
        
        // Update
        step("Update pet") {
            val updated = pet.copy(name = "Max")
            petService.updatePet(updated)
        }
        
        // Verify update
        step("Verify update") {
            val retrieved = petService.getPetById(pet.id!!)
            assertThat(retrieved.name).isEqualTo("Max")
        }
        
        // Delete
        step("Delete pet") {
            petService.deletePet(pet.id!!)
        }
        
        // Verify deletion
        step("Verify deletion") {
            assertThrows<ApiException> {
                petService.getPetById(pet.id!!)
            }
        }
    }
}
```

## 🚀 Запуск тестов

### Gradle команды

```bash
# Все тесты
./gradlew test

# Smoke тесты
./gradlew smokeTest

# Regression тесты
./gradlew regressionTest

# Critical тесты
./gradlew criticalTest

# Конкретный тестовый класс
./gradlew test --tests "io.petstore.tests.pet.PetPositiveTests"

# Конкретный тест
./gradlew test --tests "io.petstore.tests.pet.PetPositiveTests.should create pet with valid data"

# С параллельным выполнением
./gradlew test --parallel --max-workers=4

# С подробным выводом
./gradlew test --info

# Только failed тесты
./gradlew test --rerun-tasks
```

### Через IDE

**IntelliJ IDEA:**
1. Правый клик на тестовом классе/методе
2. Выбрать "Run 'TestName'"
3. Или использовать Ctrl+Shift+F10 (Win/Linux) / Cmd+Shift+R (Mac)

### Через Makefile

```bash
# Все тесты
make test

# Smoke тесты
make smoke

# Regression тесты
make regression

# С отчетом
make test-with-report
```

## 📊 Отчеты

### Генерация Allure отчета

```bash
# Запустить тесты и сгенерировать отчет
./gradlew test allureReport

# Открыть отчет
allure open build/reports/allure-report

# Или через Makefile
make report
```

### Структура Allure отчета

- **Overview** - общая статистика
- **Suites** - тесты по пакетам
- **Graphs** - графики и диаграммы
- **Timeline** - временная шкала выполнения
- **Behaviors** - группировка по Epic/Feature/Story
- **Packages** - группировка по пакетам
- **Categories** - категории ошибок

### Просмотр отчетов в CI/CD

**GitHub Actions:**
- Отчеты публикуются на GitHub Pages
- URL: `https://username.github.io/repository-name`

**GitLab CI:**
- Отчеты доступны в GitLab Pages
- URL: `https://username.gitlab.io/repository-name`

## 🔧 Troubleshooting

### Проблема: Тесты падают с timeout

**Решение:**
```kotlin
// Увеличить timeout в конфигурации
AppConfig.timeout = 60 // секунды

// Или для конкретного теста
@Test
@Timeout(value = 60, unit = TimeUnit.SECONDS)
fun `long running test`() { }
```

### Проблема: Flaky тесты

**Решение:**
```kotlin
// Использовать retry механизм
@RepeatedTest(3)
fun `flaky test`() { }

// Или через extension
@ExtendWith(RetryExtension::class)
@Test
fun `test with retry`() { }
```

### Проблема: Конфликты данных

**Решение:**
```kotlin
// Использовать уникальные данные
val uniqueName = "Pet_${System.currentTimeMillis()}"
val pet = PetBuilder().withName(uniqueName).build()

// Или UUID
val uniqueName = "Pet_${UUID.randomUUID()}"
```

### Проблема: Тесты не находят конфигурацию

**Решение:**
```bash
# Проверить наличие config.properties
ls src/test/resources/config.properties

# Создать если отсутствует
cp src/test/resources/config.properties.example src/test/resources/config.properties
```

### Проблема: OutOfMemoryError

**Решение:**
```bash
# Увеличить память для Gradle
export GRADLE_OPTS="-Xmx2g -XX:MaxMetaspaceSize=512m"

# Или в gradle.properties
org.gradle.jvmargs=-Xmx2g -XX:MaxMetaspaceSize=512m
```

### Проблема: Медленное выполнение тестов

**Решение:**
```bash
# Использовать параллельное выполнение
./gradlew test --parallel --max-workers=4

# Включить кэширование
./gradlew test --build-cache

# Использовать daemon
./gradlew test --daemon
```

## 📚 Дополнительные ресурсы

- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Allure Documentation](https://docs.qameta.io/allure/)
- [REST Assured Documentation](https://rest-assured.io/)
- [AssertJ Documentation](https://assertj.github.io/doc/)
- [Kotlin Test Documentation](https://kotlinlang.org/docs/jvm-test-using-junit.html)

## 💡 Советы

1. **Пишите независимые тесты** - каждый тест должен работать изолированно
2. **Используйте описательные имена** - тест должен быть понятен без чтения кода
3. **Не дублируйте код** - используйте builders и fixtures
4. **Группируйте тесты** - используйте @Nested и @Tag
5. **Добавляйте Allure аннотации** - для лучшей отчетности
6. **Cleanup после тестов** - удаляйте созданные данные
7. **Обрабатывайте flaky тесты** - используйте retry механизмы
8. **Пишите читаемые assertions** - используйте AssertJ
9. **Документируйте сложные тесты** - добавляйте комментарии
10. **Регулярно запускайте тесты** - используйте CI/CD

---

Удачного тестирования! 🚀