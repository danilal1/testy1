
# Petstore API Testing Architecture
## Production-Ready Автотестирование на Kotlin + Gradle + JUnit 5

> **Версия документа**: 1.0
> **Дата**: 2024-12-24
> **Статус**: Production-Ready

---

## 📋 Содержание

1. [Обзор архитектуры](#обзор-архитектуры)
2. [Стек технологий](#стек-технологий)
3. [Структура проекта](#структура-проекта)
4. [Слоистая архитектура](#слоистая-архитектура)
5. [Паттерны проектирования](#паттерны-проектирования)
6. [Управление тестовыми данными](#управление-тестовыми-данными)
7. [Конфигурация и окружения](#конфигурация-и-окружения)
8. [CI/CD интеграция](#cicd-интеграция)
9. [Best Practices](#best-practices)
10. [Примеры кода](#примеры-кода)

---

## 🎯 Обзор архитектуры

Архитектура построена на принципах **Clean Architecture** и **SOLID**, обеспечивая:
- **Масштабируемость**: легко добавлять новые тесты и эндпоинты
- **Поддерживаемость**: четкое разделение ответственности между слоями
- **Тестируемость**: каждый компонент может быть протестирован изолированно
- **Расширяемость**: простое добавление новых функций без изменения существующего кода

### Архитектурная диаграмма

```mermaid
graph TB
    subgraph "Test Layer"
        T1[Smoke Tests]
        T2[Regression Tests]
        T3[Integration Tests]
        T4[Contract Tests]
    end
    
    subgraph "Service Layer"
        S1[PetService]
        S2[StoreService]
        S3[UserService]
    end
    
    subgraph "Client Layer"
        C1[PetClient]
        C2[StoreClient]
        C3[UserClient]
        HTTP[HttpClientFactory]
    end
    
    subgraph "Model Layer"
        M1[Pet Models]
        M2[Store Models]
        M3[User Models]
        M4[Common Models]
    end
    
    subgraph "Infrastructure"
        I1[Configuration]
        I2[Logging]
        I3[Retry Policy]
        I4[Auth Strategy]
    end
    
    subgraph "Test Data"
        TD1[Builders]
        TD2[Factories]
        TD3[Fixtures]
        TD4[Cleanup]
    end
    
    subgraph "Utilities"
        U1[Assertions]
        U2[Matchers]
        U3[Validators]
        U4[Reporters]
    end
    
    T1 --> S1
    T2 --> S2
    T3 --> S3
    T4 --> S1
    
    S1 --> C1
    S2 --> C2
    S3 --> C3
    
    C1 --> HTTP
    C2 --> HTTP
    C3 --> HTTP
    
    C1 --> M1
    C2 --> M2
    C3 --> M3
    
    HTTP --> I1
    HTTP --> I2
    HTTP --> I3
    HTTP --> I4
    
    T1 --> TD1
    T2 --> TD2
    T3 --> TD3
    
    T1 --> U1
    T2 --> U2
    T3 --> U3
    
    style T1 fill:#e1f5ff
    style T2 fill:#e1f5ff
    style T3 fill:#e1f5ff
    style T4 fill:#e1f5ff
```

---

## 🛠 Стек технологий

### Основные библиотеки

| Компонент | Библиотека | Версия | Обоснование |
|-----------|-----------|--------|-------------|
| **HTTP Client** | OkHttp | 4.12.0 | Стабильный, производительный, богатый функционал для interceptors |
| **Serialization** | Jackson | 2.16.0 | Де-факто стандарт для JSON в JVM, отличная поддержка Kotlin |
| **Testing Framework** | JUnit 5 | 5.10.1 | Требование задачи, современный API, параллельное выполнение |
| **Assertions** | AssertJ | 3.24.2 | Fluent API, читаемые ошибки, богатый набор матчеров |
| **Logging** | SLF4J + Logback | 2.0.9 / 1.4.14 | Стандарт логирования в JVM, гибкая конфигурация |
| **Reporting** | Allure | 2.25.0 | Красивые отчеты, интеграция с CI/CD, скриншоты и attachments |
| **Configuration** | Typesafe Config | 1.4.3 | HOCON формат, переопределение через env vars, type-safe |
| **Faker** | Kotlin Faker | 1.15.0 | Генерация реалистичных тестовых данных |
| **Retry** | Resilience4j | 2.1.0 | Retry, circuit breaker, rate limiter для flaky tests |

### Gradle плагины

```kotlin
plugins {
    kotlin("jvm") version "1.9.21"
    id("io.qameta.allure") version "2.11.2"
    id("org.jlleitschuh.gradle.ktlint") version "12.0.3"
    id("io.gitlab.arturbosch.detekt") version "1.23.4"
}
```

---

## 📁 Структура проекта

```
petstore-api-tests/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── .gitignore
├── README.md
│
├── src/
│   ├── main/
│   │   ├── kotlin/
│   │   │   └── com/petstore/api/
│   │   │       │
│   │   │       ├── client/                    # API Client Layer
│   │   │       │   ├── base/
│   │   │       │   │   ├── BaseClient.kt
│   │   │       │   │   ├── HttpClientFactory.kt
│   │   │       │   │   └── RequestBuilder.kt
│   │   │       │   ├── pet/
│   │   │       │   │   └── PetClient.kt
│   │   │       │   ├── store/
│   │   │       │   │   └── StoreClient.kt
│   │   │       │   └── user/
│   │   │       │       └── UserClient.kt
│   │   │       │
│   │   │       ├── model/                     # Model Layer
│   │   │       │   ├── pet/
│   │   │       │   │   ├── Pet.kt
│   │   │       │   │   ├── Category.kt
│   │   │       │   │   ├── Tag.kt
│   │   │       │   │   └── PetStatus.kt
│   │   │       │   ├── store/
│   │   │       │   │   ├── Order.kt
│   │   │       │   │   └── OrderStatus.kt
│   │   │       │   ├── user/
│   │   │       │   │   └── User.kt
│   │   │       │   └── common/
│   │   │       │       ├── ApiResponse.kt
│   │   │       │       └── ErrorResponse.kt
│   │   │       │
│   │   │       ├── service/                   # Service Layer
│   │   │       │   ├── pet/
│   │   │       │   │   └── PetService.kt
│   │   │       │   ├── store/
│   │   │       │   │   └── StoreService.kt
│   │   │       │   └── user/
│   │   │       │       └── UserService.kt
│   │   │       │
│   │   │       ├── config/                    # Configuration
│   │   │       │   ├── ApiConfig.kt
│   │   │       │   ├── Environment.kt
│   │   │       │   └── TestConfig.kt
│   │   │       │
│   │   │       ├── auth/                      # Authentication
│   │   │       │   ├── AuthStrategy.kt
│   │   │       │   ├── ApiKeyAuth.kt
│   │   │       │   └── OAuth2Auth.kt
│   │   │       │
│   │   │       ├── interceptor/               # HTTP Interceptors
│   │   │       │   ├── LoggingInterceptor.kt
│   │   │       │   ├── AuthInterceptor.kt
│   │   │       │   └── RetryInterceptor.kt
│   │   │       │
│   │   │       └── util/                      # Utilities
│   │   │           ├── JsonUtil.kt
│   │   │           ├── DateUtil.kt
│   │   │           └── RandomUtil.kt
│   │   │
│   │   └── resources/
│   │       ├── application.conf               # Основная конфигурация
│   │       ├── logback.xml                    # Конфигурация логирования
│   │       └── allure.properties              # Конфигурация Allure
│   │
│   └── test/
│       ├── kotlin/
│       │   └── com/petstore/api/
│       │       │
│       │       ├── tests/                     # Test Layer
│       │       │   ├── pet/
│       │       │   │   ├── PetCrudTests.kt
│       │       │   │   ├── PetSearchTests.kt
│       │       │   │   └── PetImageUploadTests.kt
│       │       │   ├── store/
│       │       │   │   ├── OrderTests.kt
│       │       │   │   └── InventoryTests.kt
│       │       │   └── user/
│       │       │       ├── UserCrudTests.kt
│       │       │       └── UserAuthTests.kt
│       │       │
│       │       ├── builders/                  # Test Data Builders
│       │       │   ├── PetBuilder.kt
│       │       │   ├── OrderBuilder.kt
│       │       │   └── UserBuilder.kt
│       │       │
│       │       ├── factories/                 # Test Data Factories
│       │       │   ├── PetFactory.kt
│       │       │   ├── OrderFactory.kt
│       │       │   └── UserFactory.kt
│       │       │
│       │       ├── fixtures/                  # Test Fixtures
│       │       │   ├── PetFixtures.kt
│       │       │   ├── OrderFixtures.kt
│       │       │   └── UserFixtures.kt
│       │       │
│       │       ├── assertions/                # Custom Assertions
│       │       │   ├── PetAssertions.kt
│       │       │   ├── OrderAssertions.kt
│       │       │   └── UserAssertions.kt
│       │       │
│       │       ├── matchers/                  # Custom Matchers
│       │       │   ├── ResponseMatchers.kt
│       │       │   └── ValidationMatchers.kt
│       │       │
│       │       ├── extensions/                # JUnit Extensions
│       │       │   ├── TestDataCleanupExtension.kt
│       │       │   ├── AllureExtension.kt
│       │       │   └── RetryExtension.kt
│       │       │
│       │       └── base/                      # Base Test Classes
│       │           ├── BaseTest.kt
│       │           ├── BaseApiTest.kt
│       │           └── TestTags.kt
│       │
│       └── resources/
│           ├── test.conf                      # Тестовая конфигурация
│           ├── junit-platform.properties      # JUnit конфигурация
│           └── test-data/                     # Статические тестовые данные
│               ├── valid-pet.json
│               ├── invalid-pet.json
│               └── sample-image.jpg
│
├── .github/
│   └── workflows/
│       └── api-tests.yml                      # GitHub Actions workflow
│
└── docker/
    └── docker-compose.yml                     # Для локального запуска (опционально)
```

---

## 🏗 Слоистая архитектура

### 1. API Client Layer

**Ответственность**: Низкоуровневая работа с HTTP, формирование запросов, обработка ответов.

#### BaseClient.kt
```kotlin
abstract class BaseClient(
    private val httpClient: OkHttpClient,
    private val baseUrl: String,
    private val objectMapper: ObjectMapper
) {
    protected fun <T> executeRequest(
        request: Request,
        responseType: Class<T>
    ): ApiResult<T> {
        return try {
            httpClient.newCall(request).execute().use { response ->
                when {
                    response.isSuccessful -> {
                        val body = response.body?.string()
                        val data = objectMapper.readValue(body, responseType)
                        ApiResult.Success(data, response.code)
                    }
                    else -> {
                        val error = parseError(response)
                        ApiResult.Error(error, response.code)
                    }
                }
            }
        } catch (e: Exception) {
            ApiResult.Exception(e)
        }
    }
}
```

#### PetClient.kt
```kotlin
class PetClient(
    httpClient: OkHttpClient,
    baseUrl: String,
    objectMapper: ObjectMapper
) : BaseClient(httpClient, baseUrl, objectMapper) {
    
    fun createPet(pet: Pet): ApiResult<Pet> {
        val request = RequestBuilder()
            .url("$baseUrl/pet")
            .post(pet)
            .build()
        return executeRequest(request, Pet::class.java)
    }
    
    fun getPetById(petId: Long): ApiResult<Pet> {
        val request = RequestBuilder()
            .url("$baseUrl/pet/$petId")
            .get()
            .build()
        return executeRequest(request, Pet::class.java)
    }
    
    fun updatePet(pet: Pet): ApiResult<Pet> {
        val request = RequestBuilder()
            .url("$baseUrl/pet")
            .put(pet)
            .build()
        return executeRequest(request, Pet::class.java)
    }
    
    fun deletePet(petId: Long, apiKey: String? = null): ApiResult<Unit> {
        val request = RequestBuilder()
            .url("$baseUrl/pet/$petId")
            .delete()
            .apply { apiKey?.let { header("api_key", it) } }
            .build()
        return executeRequest(request, Unit::class.java)
    }
    
    fun findPetsByStatus(statuses: List<PetStatus>): ApiResult<List<Pet>> {
        val statusParams = statuses.joinToString(",") { it.value }
        val request = RequestBuilder()
            .url("$baseUrl/pet/findByStatus")
            .queryParam("status", statusParams)
            .get()
            .build()
        return executeRequest(request, Array<Pet>::class.java)
            .map { it.toList() }
    }
    
    fun findPetsByTags(tags: List<String>): ApiResult<List<Pet>> {
        val request = RequestBuilder()
            .url("$baseUrl/pet/findByTags")
            .queryParams("tags", tags)
            .get()
            .build()
        return executeRequest(request, Array<Pet>::class.java)
            .map { it.toList() }
    }
    
    fun uploadImage(
        petId: Long,
        imageFile: File,
        additionalMetadata: String? = null
    ): ApiResult<ApiResponse> {
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file",
                imageFile.name,
                imageFile.asRequestBody("image/*".toMediaType())
            )
            .apply {
                additionalMetadata?.let {
                    addFormDataPart("additionalMetadata", it)
                }
            }
            .build()
            
        val request = Request.Builder()
            .url("$baseUrl/pet/$petId/uploadImage")
            .post(requestBody)
            .build()
            
        return executeRequest(request, ApiResponse::class.java)
    }
}
```

### 2. Model Layer

**Ответственность**: Data classes для всех API entities, валидация данных.

#### Pet.kt
```kotlin
@JsonIgnoreProperties(ignoreUnknown = true)
data class Pet(
    @JsonProperty("id")
    val id: Long? = null,
    
    @JsonProperty("category")
    val category: Category? = null,
    
    @JsonProperty("name")
    val name: String,
    
    @JsonProperty("photoUrls")
    val photoUrls: List<String>,
    
    @JsonProperty("tags")
    val tags: List<Tag>? = null,
    
    @JsonProperty("status")
    val status: PetStatus? = null
) {
    init {
        require(name.isNotBlank()) { "Pet name cannot be blank" }
        require(photoUrls.isNotEmpty()) { "Pet must have at least one photo URL" }
    }
}

data class Category(
    @JsonProperty("id")
    val id: Long? = null,
    
    @JsonProperty("name")
    val name: String
)

data class Tag(
    @JsonProperty("id")
    val id: Long? = null,
    
    @JsonProperty("name")
    val name: String
)

enum class PetStatus(val value: String) {
    @JsonProperty("available")
    AVAILABLE("available"),
    
    @JsonProperty("pending")
    PENDING("pending"),
    
    @JsonProperty("sold")
    SOLD("sold");
    
    companion object {
        fun fromValue(value: String): PetStatus {
            return values().find { it.value == value }
                ?: throw IllegalArgumentException("Unknown status: $value")
        }
    }
}
```

#### Order.kt
```kotlin
@JsonIgnoreProperties(ignoreUnknown = true)
data class Order(
    @JsonProperty("id")
    val id: Long? = null,
    
    @JsonProperty("petId")
    val petId: Long,
    
    @JsonProperty("quantity")
    val quantity: Int = 1,
    
    @JsonProperty("shipDate")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ")
    val shipDate: Date? = null,
    
    @JsonProperty("status")
    val status: OrderStatus? = null,
    
    @JsonProperty("complete")
    val complete: Boolean = false
) {
    init {
        require(quantity > 0) { "Order quantity must be positive" }
    }
}

enum class OrderStatus(val value: String) {
    @JsonProperty("placed")
    PLACED("placed"),
    
    @JsonProperty("approved")
    APPROVED("approved"),
    
    @JsonProperty("delivered")
    DELIVERED("delivered")
}
```

#### User.kt
```kotlin
@JsonIgnoreProperties(ignoreUnknown = true)
data class User(
    @JsonProperty("id")
    val id: Long? = null,
    
    @JsonProperty("username")
    val username: String,
    
    @JsonProperty("firstName")
    val firstName: String? = null,
    
    @JsonProperty("lastName")
    val lastName: String? = null,
    
    @JsonProperty("email")
    val email: String? = null,
    
    @JsonProperty("password")
    val password: String? = null,
    
    @JsonProperty("phone")
    val phone: String? = null,
    
    @JsonProperty("userStatus")
    val userStatus: Int? = null
) {
    init {
        require(username.isNotBlank()) { "Username cannot be blank" }
        email?.let {
            require(it.matches(Regex("^[A-Za-z0-9+_.-]+@(.+)$"))) {
                "Invalid email format"
            }
        }
    }
}
```

### 3. Service Layer

**Ответственность**: Бизнес-логика, композиция вызовов клиентов, обработка результатов.

#### PetService.kt
```kotlin
class PetService(
    private val petClient: PetClient,
    private val config: ApiConfig
) {
    private val logger = LoggerFactory.getLogger(PetService::class.java)
    
    /**
     * Создает питомца и возвращает его с присвоенным ID
     */
    fun createPet(pet: Pet): Pet {
        logger.info("Creating pet: ${pet.name}")
        
        return when (val result = petClient.createPet(pet)) {
            is ApiResult.Success -> {
                logger.info("Pet created successfully with ID: ${result.data.id}")
                result.data
            }
            is ApiResult.Error -> {
                logger.error("Failed to create pet: ${result.error}")
                throw ApiException("Failed to create pet", result.statusCode, result.error)
            }
            is ApiResult.Exception -> {
                logger.error("Exception while creating pet", result.exception)
                throw result.exception
            }
        }
    }
    
    /**
     * Получает питомца по ID с retry логикой
     */
    fun getPetById(petId: Long): Pet {
        logger.info("Getting pet by ID: $petId")
        
        val retryConfig = RetryConfig.custom<Pet>()
            .maxAttempts(config.retryAttempts)
            .waitDuration(Duration.ofMillis(config.retryDelayMs))
            .retryOnResult { it == null }
            .build()
            
        val retry = Retry.of("getPetById", retryConfig)
        
        return retry.executeSupplier {
            when (val result = petClient.getPetById(petId)) {
                is ApiResult.Success -> result.data
                is ApiResult.Error -> {
                    if (result.statusCode == 404) {
                        throw PetNotFoundException("Pet with ID $petId not found")
                    }
                    throw ApiException("Failed to get pet", result.statusCode, result.error)
                }
                is ApiResult.Exception -> throw result.exception
            }
        }
    }
    
    /**
     * Обновляет питомца
     */
    fun updatePet(pet: Pet): Pet {
        logger.info("Updating pet: ${pet.id}")
        
        return when (val result = petClient.updatePet(pet)) {
            is ApiResult.Success -> {
                logger.info("Pet updated successfully")
                result.data
            }
            is ApiResult.Error -> {
                logger.error("Failed to update pet: ${result.error}")
                throw ApiException("Failed to update pet", result.statusCode, result.error)
            }
            is ApiResult.Exception -> {
                logger.error("Exception while updating pet", result.exception)
                throw result.exception
            }
        }
    }
    
    /**
     * Удаляет питомца
     */
    fun deletePet(petId: Long, apiKey: String? = config.apiKey) {
        logger.info("Deleting pet: $petId")
        
        when (val result = petClient.deletePet(petId, apiKey)) {
            is ApiResult.Success -> {
                logger.info("Pet deleted successfully")
            }
            is ApiResult.Error -> {
                if (result.statusCode == 404) {
                    logger.warn("Pet $petId not found, considering as deleted")
                } else {
                    throw ApiException("Failed to delete pet", result.statusCode, result.error)
                }
            }
            is ApiResult.Exception -> throw result.exception
        }
    }
    
    /**
     * Ищет питомцев по статусу
     */
    fun findPetsByStatus(vararg statuses: PetStatus): List<Pet> {
        logger.info("Finding pets by status: ${statuses.joinToString()}")
        
        return when (val result = petClient.findPetsByStatus(statuses.toList())) {
            is ApiResult.Success -> {
                logger.info("Found ${result.data.size} pets")
                result.data
            }
            is ApiResult.Error -> {
                logger.error("Failed to find pets: ${result.error}")
                throw ApiException("Failed to find pets", result.statusCode, result.error)
            }
            is ApiResult.Exception -> throw result.exception
        }
    }
    
    /**
     * Полный жизненный цикл питомца: создание -> обновление -> удаление
     */
    fun petLifecycle(pet: Pet, updatedName: String): PetLifecycleResult {
        val created = createPet(pet)
        val updated = updatePet(created.copy(name = updatedName))
        deletePet(updated.id!!)
        
        return PetLifecycleResult(
            created = created,
            updated = updated,
            deleted = true
        )
    }
}

data class PetLifecycleResult(
    val created: Pet,
    val updated: Pet,
    val deleted: Boolean
)
```

### 4. Test Layer

**Ответственность**: Тестовые сценарии, использование сервисов, assertions.

#### PetCrudTests.kt
```kotlin
@DisplayName("Pet CRUD Operations Tests")
@Tag("pet")
@Tag("crud")
class PetCrudTests : BaseApiTest() {
    
    private lateinit var petService: PetService
    private val createdPetIds = mutableListOf<Long>()
    
    @BeforeEach
    fun setup() {
        petService = PetService(petClient, config)
    }
    
    @AfterEach
    fun cleanup() {
        createdPetIds.forEach { petId ->
            runCatching { petService.deletePet(petId) }
        }
        createdPetIds.clear()
    }
    
    @Test
    @DisplayName("Создание питомца с валидными данными")
    @Tag("smoke")
    @Severity(SeverityLevel.BLOCKER)
    @Story("Pet Creation")
    fun `should create pet with valid data`() {
        // Given
        val pet = PetBuilder()
            .withName("Fluffy")
            .withStatus(PetStatus.AVAILABLE)
            .withPhotoUrls("https://example.com/photo1.jpg")
            .withCategory("Dogs")
            .withTags("friendly", "vaccinated")
            .build()
        
        // When
        val createdPet = petService.createPet(pet)
        createdPetIds.add(createdPet.id!!)
        
        // Then
        assertThat(createdPet)
            .hasId()
            .hasName("Fluffy")
            .hasStatus(PetStatus.AVAILABLE)
            .hasCategoryName("Dogs")
            .hasTagNames("friendly", "vaccinated")
    }
    
    @Test
    @DisplayName("Получение питомца по ID")
    @Tag("smoke")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Pet Retrieval")
    fun `should get pet by id`() {
        // Given
        val pet = PetFactory.createRandomPet()
        val createdPet = petService.createPet(pet)
        createdPetIds.add(createdPet.id!!)
        
        // When
        val retrievedPet = petService.getPetById(createdPet.id!!)
        
        // Then
        assertThat(retrievedPet)
            .isEqualToIgnoringGivenFields(createdPet)
            .hasId(createdPet.id)
    }
    
    @Test
    @DisplayName("Обновление существующего питомца")
    @Tag("regression")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Pet Update")
    fun `should update existing pet`() {
        // Given
        val originalPet = PetFactory.createRandomPet()
        val createdPet = petService.createPet(originalPet)
        createdPetIds.add(createdPet.id!!)
        
        val updatedPet = createdPet.copy(
            name = "Updated Name",
            status = PetStatus.SOLD
        )
        
        // When
        val result = petService.updatePet(updatedPet)
        
        // Then
        assertThat(result)
            .hasId(createdPet.id)
            .hasName("Updated Name")
            .hasStatus(PetStatus.SOLD)
    }
    
    @Test
    @DisplayName("Удаление питомца")
    @Tag("smoke")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Pet Deletion")
    fun `should delete pet`() {
        // Given
        val pet = PetFactory.createRandomPet()
        val createdPet = petService.createPet(pet)
        
        // When
        petService.deletePet(createdPet.id!!)
        
        // Then
        assertThatThrownBy {
            petService.getPetById(createdPet.id!!)
        }.isInstanceOf(PetNotFoundException::class.java)
    }
    
    @Test
    @DisplayName("Попытка получить несуществующего питомца")
    @Tag("regression")
    @Severity(SeverityLevel.NORMAL)
    @Story("Pet Retrieval")
    fun `should return 404 for non-existent pet`() {
        // Given
        val nonExistentId = 999999999L
        
        // When & Then
        assertThatThrownBy {
            petService.getPetById(nonExistentId)
        }
            .isInstanceOf(PetNotFoundException::class.java)
            .hasMessageContaining("not found")
    }
    
    @ParameterizedTest
    @EnumSource(PetStatus::class)
    @DisplayName("Создание питомца с различными статусами")
    @Tag("regression")
    @Severity(SeverityLevel.NORMAL)
    @Story("Pet Creation")
    fun `should create pet with different statuses`(status: PetStatus) {
        // Given
        val pet = PetBuilder()
            .withRandomName()
            .withStatus(status)
            .build()
        
        // When
        val createdPet = petService.createPet(pet)
        createdPetIds.add(createdPet.id!!)
        
        // Then
        assertThat(createdPet).

hasStatus(status)
    }
    
    @Test
    @DisplayName("Полный жизненный цикл питомца")
    @Tag("integration")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Pet Lifecycle")
    fun `should complete full pet lifecycle`() {
        // Given
        val pet = PetFactory.createRandomPet()
        
        // When
        val result = petService.petLifecycle(pet, "Updated Pet Name")
        
        // Then
        assertThat(result.created).hasId()
        assertThat(result.updated).hasName("Updated Pet Name")
        assertThat(result.deleted).isTrue()
    }
}
```

---

## 🎨 Паттерны проектирования

### 1. Builder Pattern (Создание тестовых данных)

```kotlin
class PetBuilder {
    private var id: Long? = null
    private var name: String = "DefaultPet"
    private var photoUrls: List<String> = listOf("https://example.com/default.jpg")
    private var category: Category? = null
    private var tags: List<Tag>? = null
    private var status: PetStatus? = PetStatus.AVAILABLE
    
    fun withId(id: Long) = apply { this.id = id }
    
    fun withName(name: String) = apply { this.name = name }
    
    fun withRandomName() = apply {
        this.name = Faker().animal.name()
    }
    
    fun withPhotoUrls(vararg urls: String) = apply {
        this.photoUrls = urls.toList()
    }
    
    fun withCategory(categoryName: String, categoryId: Long? = null) = apply {
        this.category = Category(id = categoryId, name = categoryName)
    }
    
    fun withTags(vararg tagNames: String) = apply {
        this.tags = tagNames.mapIndexed { index, name ->
            Tag(id = index.toLong(), name = name)
        }
    }
    
    fun withStatus(status: PetStatus) = apply {
        this.status = status
    }
    
    fun build(): Pet {
        return Pet(
            id = id,
            name = name,
            photoUrls = photoUrls,
            category = category,
            tags = tags,
            status = status
        )
    }
}

// Использование
val pet = PetBuilder()
    .withRandomName()
    .withStatus(PetStatus.AVAILABLE)
    .withCategory("Dogs")
    .withTags("friendly", "vaccinated")
    .build()
```

### 2. Factory Pattern (Создание клиентов и сервисов)

```kotlin
object ClientFactory {
    private val objectMapper: ObjectMapper by lazy {
        ObjectMapper().apply {
            registerKotlinModule()
            configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            setSerializationInclusion(JsonInclude.Include.NON_NULL)
        }
    }
    
    private fun createHttpClient(config: ApiConfig): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(config.connectTimeout, TimeUnit.SECONDS)
            .readTimeout(config.readTimeout, TimeUnit.SECONDS)
            .writeTimeout(config.writeTimeout, TimeUnit.SECONDS)
            .addInterceptor(LoggingInterceptor())
            .addInterceptor(AuthInterceptor(config.authStrategy))
            .addInterceptor(RetryInterceptor(config.retryAttempts))
            .build()
    }
    
    fun createPetClient(config: ApiConfig): PetClient {
        val httpClient = createHttpClient(config)
        return PetClient(httpClient, config.baseUrl, objectMapper)
    }
    
    fun createStoreClient(config: ApiConfig): StoreClient {
        val httpClient = createHttpClient(config)
        return StoreClient(httpClient, config.baseUrl, objectMapper)
    }
    
    fun createUserClient(config: ApiConfig): UserClient {
        val httpClient = createHttpClient(config)
        return UserClient(httpClient, config.baseUrl, objectMapper)
    }
}

object ServiceFactory {
    fun createPetService(config: ApiConfig): PetService {
        val client = ClientFactory.createPetClient(config)
        return PetService(client, config)
    }
    
    fun createStoreService(config: ApiConfig): StoreService {
        val client = ClientFactory.createStoreClient(config)
        return StoreService(client, config)
    }
    
    fun createUserService(config: ApiConfig): UserService {
        val client = ClientFactory.createUserClient(config)
        return UserService(client, config)
    }
}
```

### 3. Strategy Pattern (Аутентификация)

```kotlin
interface AuthStrategy {
    fun authenticate(request: Request.Builder): Request.Builder
}

class ApiKeyAuthStrategy(private val apiKey: String) : AuthStrategy {
    override fun authenticate(request: Request.Builder): Request.Builder {
        return request.header("api_key", apiKey)
    }
}

class OAuth2AuthStrategy(private val token: String) : AuthStrategy {
    override fun authenticate(request: Request.Builder): Request.Builder {
        return request.header("Authorization", "Bearer $token")
    }
}

class NoAuthStrategy : AuthStrategy {
    override fun authenticate(request: Request.Builder): Request.Builder {
        return request
    }
}

class AuthInterceptor(private val authStrategy: AuthStrategy) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val authenticatedRequest = authStrategy
            .authenticate(originalRequest.newBuilder())
            .build()
        return chain.proceed(authenticatedRequest)
    }
}
```

### 4. Page Object Pattern для API (Endpoint Pattern)

```kotlin
interface PetEndpoint {
    fun createPet(pet: Pet): ApiResult<Pet>
    fun getPetById(petId: Long): ApiResult<Pet>
    fun updatePet(pet: Pet): ApiResult<Pet>
    fun deletePet(petId: Long, apiKey: String?): ApiResult<Unit>
    fun findByStatus(statuses: List<PetStatus>): ApiResult<List<Pet>>
    fun findByTags(tags: List<String>): ApiResult<List<Pet>>
    fun uploadImage(petId: Long, file: File, metadata: String?): ApiResult<ApiResponse>
}

class PetClient(...) : BaseClient(...), PetEndpoint {
    // Реализация методов
}
```

### 5. Fluent Assertions Pattern

```kotlin
class PetAssert(private val actual: Pet) : AbstractObjectAssert<PetAssert, Pet>(actual, PetAssert::class.java) {
    
    companion object {
        fun assertThat(actual: Pet): PetAssert {
            return PetAssert(actual)
        }
    }
    
    fun hasId(): PetAssert {
        isNotNull
        if (actual.id == null) {
            failWithMessage("Expected pet to have an ID but was null")
        }
        return this
    }
    
    fun hasId(expectedId: Long): PetAssert {
        isNotNull
        if (actual.id != expectedId) {
            failWithMessage("Expected pet ID to be <%s> but was <%s>", expectedId, actual.id)
        }
        return this
    }
    
    fun hasName(expectedName: String): PetAssert {
        isNotNull
        if (actual.name != expectedName) {
            failWithMessage("Expected pet name to be <%s> but was <%s>", expectedName, actual.name)
        }
        return this
    }
    
    fun hasStatus(expectedStatus: PetStatus): PetAssert {
        isNotNull
        if (actual.status != expectedStatus) {
            failWithMessage("Expected pet status to be <%s> but was <%s>", expectedStatus, actual.status)
        }
        return this
    }
    
    fun hasCategoryName(expectedCategoryName: String): PetAssert {
        isNotNull
        if (actual.category?.name != expectedCategoryName) {
            failWithMessage(
                "Expected pet category name to be <%s> but was <%s>",
                expectedCategoryName,
                actual.category?.name
            )
        }
        return this
    }
    
    fun hasTagNames(vararg expectedTagNames: String): PetAssert {
        isNotNull
        val actualTagNames = actual.tags?.map { it.name } ?: emptyList()
        val expectedList = expectedTagNames.toList()
        
        if (!actualTagNames.containsAll(expectedList)) {
            failWithMessage(
                "Expected pet to have tags <%s> but had <%s>",
                expectedList,
                actualTagNames
            )
        }
        return this
    }
}

// Использование
assertThat(pet)
    .hasId()
    .hasName("Fluffy")
    .hasStatus(PetStatus.AVAILABLE)
    .hasCategoryName("Dogs")
```

---

## 🗄 Управление тестовыми данными

### Стратегия управления данными

```mermaid
graph LR
    A[Test Start] --> B{Data Strategy}
    B -->|Builder| C[Custom Data]
    B -->|Factory| D[Random Data]
    B -->|Fixture| E[Predefined Data]
    
    C --> F[Execute Test]
    D --> F
    E --> F
    
    F --> G[Cleanup]
    G --> H{Cleanup Strategy}
    H -->|AfterEach| I[Delete Created]
    H -->|AfterAll| J[Batch Delete]
    H -->|Extension| K[Auto Cleanup]
    
    I --> L[Test End]
    J --> L
    K --> L
```

### 1. Test Data Builders

```kotlin
// PetBuilder.kt - уже показан выше

class OrderBuilder {
    private var id: Long? = null
    private var petId: Long = 1L
    private var quantity: Int = 1
    private var shipDate: Date? = Date()
    private var status: OrderStatus? = OrderStatus.PLACED
    private var complete: Boolean = false
    
    fun withPetId(petId: Long) = apply { this.petId = petId }
    fun withQuantity(quantity: Int) = apply { this.quantity = quantity }
    fun withStatus(status: OrderStatus) = apply { this.status = status }
    fun withComplete(complete: Boolean) = apply { this.complete = complete }
    
    fun build() = Order(
        id = id,
        petId = petId,
        quantity = quantity,
        shipDate = shipDate,
        status = status,
        complete = complete
    )
}

class UserBuilder {
    private var id: Long? = null
    private var username: String = "user${System.currentTimeMillis()}"
    private var firstName: String? = null
    private var lastName: String? = null
    private var email: String? = null
    private var password: String? = null
    private var phone: String? = null
    private var userStatus: Int? = null
    
    fun withUsername(username: String) = apply { this.username = username }
    fun withEmail(email: String) = apply { this.email = email }
    fun withPassword(password: String) = apply { this.password = password }
    fun withFullName(firstName: String, lastName: String) = apply {
        this.firstName = firstName
        this.lastName = lastName
    }
    
    fun build() = User(
        id = id,
        username = username,
        firstName = firstName,
        lastName = lastName,
        email = email,
        password = password,
        phone = phone,
        userStatus = userStatus
    )
}
```

### 2. Test Data Factories

```kotlin
object PetFactory {
    private val faker = Faker()
    
    fun createRandomPet(): Pet {
        return PetBuilder()
            .withName(faker.animal.name())
            .withPhotoUrls(faker.internet.image())
            .withCategory(faker.animal.type())
            .withTags(faker.lorem.words(3).joinToString())
            .withStatus(PetStatus.values().random())
            .build()
    }
    
    fun createAvailablePet(): Pet {
        return createRandomPet().copy(status = PetStatus.AVAILABLE)
    }
    
    fun createPetWithCategory(categoryName: String): Pet {
        return PetBuilder()
            .withRandomName()
            .withCategory(categoryName)
            .build()
    }
    
    fun createMultiplePets(count: Int): List<Pet> {
        return (1..count).map { createRandomPet() }
    }
}

object OrderFactory {
    fun createRandomOrder(petId: Long): Order {
        return OrderBuilder()
            .withPetId(petId)
            .withQuantity((1..10).random())
            .withStatus(OrderStatus.values().random())
            .build()
    }
    
    fun createPlacedOrder(petId: Long): Order {
        return createRandomOrder(petId).copy(status = OrderStatus.PLACED)
    }
}

object UserFactory {
    private val faker = Faker()
    
    fun createRandomUser(): User {
        return UserBuilder()
            .withUsername("user_${System.currentTimeMillis()}")
            .withEmail(faker.internet.email())
            .withPassword(faker.internet.password())
            .withFullName(faker.name.firstName(), faker.name.lastName())
            .build()
    }
    
    fun createMultipleUsers(count: Int): List<User> {
        return (1..count).map { createRandomUser() }
    }
}
```

### 3. Test Fixtures

```kotlin
object PetFixtures {
    val VALID_PET = Pet(
        id = null,
        name = "Buddy",
        photoUrls = listOf("https://example.com/buddy.jpg"),
        category = Category(id = 1, name = "Dogs"),
        tags = listOf(Tag(id = 1, name = "friendly")),
        status = PetStatus.AVAILABLE
    )
    
    val INVALID_PET_NO_NAME = Pet(
        id = null,
        name = "",
        photoUrls = listOf("https://example.com/photo.jpg"),
        status = PetStatus.AVAILABLE
    )
    
    val INVALID_PET_NO_PHOTOS = Pet(
        id = null,
        name = "Test",
        photoUrls = emptyList(),
        status = PetStatus.AVAILABLE
    )
}
```

### 4. Cleanup Extension

```kotlin
class TestDataCleanupExtension : AfterEachCallback, AfterAllCallback {
    companion object {
        private val createdResources = ConcurrentHashMap<String, MutableList<TestResource>>()
    }
    
    override fun afterEach(context: ExtensionContext) {
        val testId = context.uniqueId
        createdResources[testId]?.forEach { resource ->
            runCatching { resource.cleanup() }
                .onFailure { logger.warn("Failed to cleanup resource: ${resource.id}", it) }
        }
        createdResources.remove(testId)
    }
    
    override fun afterAll(context: ExtensionContext) {
        createdResources.clear()
    }
    
    fun registerForCleanup(context: ExtensionContext, resource: TestResource) {
        createdResources.computeIfAbsent(context.uniqueId) { mutableListOf() }
            .add(resource)
    }
}

interface TestResource {
    val id: String
    fun cleanup()
}

data class PetResource(
    override val id: String,
    private val petService: PetService
) : TestResource {
    override fun cleanup() {
        petService.deletePet(id.toLong())
    }
}
```

---

## ⚙️ Конфигурация и окружения

### application.conf (HOCON формат)

```hocon
api {
  environments {
    dev {
      baseUrl = "https://petstore.swagger.io/v2"
      baseUrl = ${?DEV_BASE_URL}
      
      timeout {
        connect = 10
        read = 30
        write = 30
      }
      
      retry {
        attempts = 3
        delayMs = 1000
      }
      
      auth {
        type = "api_key"
        apiKey = "special-key"
        apiKey = ${?API_KEY}
      }
    }
    
    staging {
      baseUrl = "https://staging-petstore.example.com/v2"
      baseUrl = ${?STAGING_BASE_URL}
      
      timeout {
        connect = 15
        read = 45
        write = 45
      }
      
      retry {
        attempts = 5
        delayMs = 2000
      }
      
      auth {
        type = "oauth2"
        token = ${?OAUTH_TOKEN}
      }
    }
    
    prod {
      baseUrl = "https://prod-petstore.example.com/v2"
      baseUrl = ${?PROD_BASE_URL}
      
      timeout {
        connect = 20
        read = 60
        write = 60
      }
      
      retry {
        attempts = 5
        delayMs = 3000
      }
      
      auth {
        type = "oauth2"
        token = ${?OAUTH_TOKEN}
      }
    }
  }
  
  # Активное окружение
  activeEnvironment = "dev"
  activeEnvironment = ${?ENVIRONMENT}
}

logging {
  level = "INFO"
  level = ${?LOG_LEVEL}
  
  logRequests = true
  logResponses = true
  logHeaders = false
  logBody = true
}

allure {
  resultsDirectory = "build/allure-results"
  reportDirectory = "build/allure-report"
}
```

### ApiConfig.kt

```kotlin
data class ApiConfig(
    val baseUrl: String,
    val connectTimeout: Long,
    val readTimeout: Long,
    val writeTimeout: Long,
    val retryAttempts: Int,
    val retryDelayMs: Long,
    val authStrategy: AuthStrategy,
    val apiKey: String? = null
) {
    companion object {
        fun fromEnvironment(env: String = System.getenv("ENVIRONMENT") ?: "dev"): ApiConfig {
            val config = ConfigFactory.load()
            val envConfig = config.getConfig("api.environments.$env")
            
            val authType = envConfig.getString("auth.type")
            val authStrategy = when (authType) {
                "api_key" -> ApiKeyAuthStrategy(
                    envConfig.getString("auth.apiKey")
                )
                "oauth2" -> OAuth2AuthStrategy(
                    envConfig.getString("auth.token")
                )
                else -> NoAuthStrategy()
            }
            
            return ApiConfig(
                baseUrl = envConfig.getString("baseUrl"),
                connectTimeout = envConfig.getLong("timeout.connect"),
                readTimeout = envConfig.getLong("timeout.read"),
                writeTimeout = envConfig.getLong("timeout.write"),
                retryAttempts = envConfig.getInt("retry.attempts"),
                retryDelayMs = envConfig.getLong("retry.delayMs"),
                authStrategy = authStrategy,
                apiKey = if (authType == "api_key") envConfig.getString("auth.apiKey") else null
            )
        }
    }
}

enum class Environment {
    DEV, STAGING, PROD;
    
    companion object {
        fun current(): Environment {
            val envName = System.getenv("ENVIRONMENT") ?: "DEV"
            return valueOf(envName.uppercase())
        }
    }
}
```

### junit-platform.properties

```properties
# Параллельное выполнение
junit.jupiter.execution.parallel.enabled=true
junit.jupiter.execution.parallel.mode.default=concurrent
junit.jupiter.execution.parallel.mode.classes.default=concurrent
junit.jupiter.execution.parallel.config.strategy=dynamic
junit.jupiter.execution.parallel.config.dynamic.factor=1.0

# Порядок выполнения
junit.jupiter.testmethod.order.default=org.junit.jupiter.api.MethodOrderer$Random

# Lifecycle
junit.jupiter.testinstance.lifecycle.default=per_class

# Extensions auto-detection
junit.jupiter.extensions.autodetection.enabled=true

# Display names
junit.jupiter.displayname.generator.default=org.junit.jupiter.api.DisplayNameGenerator$ReplaceUnderscores
```

---

## 🚀 CI/CD интеграция

### GitHub Actions Workflow

```yaml
name: Petstore API Tests

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main, develop ]
  schedule:
    - cron: '0 2 * * *'  # Ежедневно в 2:00 UTC
  workflow_dispatch:
    inputs:
      environment:
        description: 'Environment to test'
        required: true
        default: 'dev'
        type: choice
        options:
          - dev
          - staging
          - prod
      test_tags:
        description: 'Test tags to run (comma-separated)'
        required: false
        default: 'smoke'

jobs:
  api-tests:
    runs-on: ubuntu-latest
    strategy:
      matrix:
        test-suite: [smoke, regression, integration]
      fail-fast: false
    
    steps:
      - name: Checkout code
        uses: actions/checkout@v4
      
      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          cache: 'gradle'
      
      - name: Grant execute permission for gradlew
        run: chmod +x gradlew
      
      - name: Run ${{ matrix.test-suite }} tests
        env:
          ENVIRONMENT: ${{ github.event.inputs.environment || 'dev' }}
          API_KEY: ${{ secrets.PETSTORE_API_KEY }}
          LOG_LEVEL: INFO
        run: |
          ./gradlew clean test \
            --tests "*" \
            -Dtest.tags=${{ matrix.test-suite }} \
            --continue
      
      - name: Generate Allure Report
        if: always()
        run: ./gradlew allureReport
      
      - name: Upload Allure Results
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: allure-results-${{ matrix.test-suite }}
          path: build/allure-results
          retention-days: 30
      
      - name: Upload Allure Report
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: allure-report-${{ matrix.test-suite }}
          path: build/allure-report
          retention-days: 30
      
      - name: Publish Test Results
        if: always()
        uses: EnricoMi/publish-unit-test-result-action@v2
        with:
          files: build/test-results/**/*.xml
          check_name: Test Results - ${{ matrix.test-suite }}
      
      - name: Comment PR with results
        if: github.event_name == 'pull_request' && always()
        uses: actions/github-script@v7
        with:
          script: |
            const fs = require('fs');
            const testResults = fs.readFileSync('build/test-results/test/TEST-*.xml', 'utf8');
            // Parse and comment results
  
  publish-report:
    needs: api-tests
    runs-on: ubuntu-latest
    if: always()
    
    steps:
      - name: Download all artifacts
        uses: actions/download-artifact@v4
        with:
          path: allure-results
      
      - name: Merge Allure Results
        run: |
          mkdir -p merged-results
          find allure-results -name "*.json" -exec cp {} merged-results/ \;
      
      - name: Generate Combined Report
        uses: simple-elf/allure-report-action@master
        with:
          allure_results: merged-results
          allure_history: allure-history
          keep_reports: 20
      
      - name: Deploy to GitHub Pages
        uses: peaceiris/actions-gh-pages@v3
        with:
          github_token: ${{ secrets.GITHUB_TOKEN }}
          publish_dir: allure-history
          destination_dir: reports
```

### GitLab CI

```yaml
stages:
  - test
  - report
  - deploy

variables:
  GRADLE_OPTS: "-Dorg.gradle.daemon=false"
  ENVIRONMENT: "dev"

.test_template:
  stage: test
  image: gradle:8.5-jdk17
  before_script:
    - export GRADLE_USER_HOME=`pwd`/.gradle
  cache:
    key: ${CI_COMMIT_REF_SLUG}
    paths:
      - .gradle/wrapper
      - .gradle/caches
  artifacts:
    when: always
    paths:
      - build/allure-results/
      - build/test-results/
      - build/reports/
    reports:
      junit: build/test-results/test/TEST-*.xml
    expire_in: 30 days

smoke_tests:
  extends: .test_template
  script:
    - ./gradlew clean test -Dtest.tags=smoke
  only:
    - merge_requests
    - main
    - develop

regression_tests:
  extends: .test_template
  script:
    - ./gradlew clean test -Dtest.tags=regression
  only:
    - main
    - develop
  when: manual

integration_tests:
  extends: .test_template
  script:
    - ./gradlew clean test -Dtest.tags=integration
  only:
    - schedules

allure_report:
  stage: report
  image: frankescobar/allure-docker:2.13.8
  script:
    - allure generate build/allure-results -o build/allure-report
  artifacts:
    paths:
      - build/allure-report/
    expire_in: 30 days
  dependencies:
    - smoke_tests
    - regression_tests
  when: always

pages:
  stage: deploy
  script:
    - mkdir -p public
    - cp -r build/allure-report/* public/
  artifacts:
    paths:
      - public
  only:
    - main
  dependencies:
    - allure_report
```

---

## ✅ Best Practices

### 1. Независимость тестов

```kotlin
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class IndependentTests : BaseApiTest() {
    
    // ❌ ПЛОХО: Тесты зависят друг от друга
    private var createdPetId: Long? = null
    
    @Test
    @Order(1)
    fun createPet() {
        val pet = petService.createPet(PetFactory.createRandomPet())
        createdPetId = pet.id
    }
    
    @Test
    @Order(2)
    fun updatePet() {
        // Зависит от createPet
        val pet = petService.getPetById(createdPetId!!)
        // ...
    }
    
    // ✅ ХОРОШО: Каждый тест независим
    @Test
    fun `should create and update pet independently`() {
        // Создаем данные внутри теста
        val pet = petService.createPet(PetFactory.createRandomPet())
        
        // Выполняем действия
        val updated = petService.updatePet(pet.copy(name = "New Name"))
        
        // Проверяем
        assertThat(updated).hasName("New Name")
        
        // Cleanup
        petService.deletePet(pet.id!!)
    }
}
```

### 2. Параллельное выполнение

```kotlin
@Execution(ExecutionMode.CONCURRENT)
@Tag("parallel")
class ParallelTests : BaseApiTest() {
    
    @RepeatedTest(10)
    @DisplayName("Concurrent pet creation")
    fun `should handle concurrent pet creation`() {
        val pet = PetFactory.createRandomPet()
        val created = petService.createPet(pet)
        
        assertThat(created).hasId()
        
        // Cleanup
        petService.deletePet(created.id!!)
    }
}
```

### 3. Retry механизм для Flaky Tests

```kotlin
@ExtendWith(RetryExtension::class)
class FlakyTests : BaseApiTest() {
    
    @Test
    @RetryOnFailure(maxAttempts = 3, delayMs = 1000)
    @DisplayName("Flaky test with retry")
    fun `should retry on failure`() {
        // Тест, который может быть нестабильным
        val pets = petService.findPetsByStatus(PetStatus.AVAILABLE)
        assertThat(pets).isNotEmpty()
    }
}

class RetryExtension : TestExecutionExceptionHandler {
    override fun handleTestExecutionException(
        context: ExtensionContext,
        throwable: Throwable
    ) {
        val annotation = context.requiredTestMethod
            .getAnnotation(RetryOnFailure::class.java)
        
        if (annotation != null) {
            val attempts = context.getStore(NAMESPACE)
                .getOrDefault("attempts", Int::class.java, 0) as Int
            
            if (attempts < annotation.maxAttempts) {
                context.getStore(NAMESPACE).put("attempts", attempts + 1)
                Thread.sleep(annotation.delayMs)
                // Retry logic
            } else {
                throw throwable
            }
        } else {
            throw throwable
        }
    }
    
    companion object {
        private val NAMESPACE = ExtensionContext.Namespace.create(RetryExtension::class.java)
    }
}

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class RetryOnFailure(
    val maxAttempts: Int = 3,
    val delayMs: Long = 1000
)
```

### 4. Test Tags для группировки

```kotlin
object TestTags {
    const val SMOKE = "smoke"
    const val REGRESSION = "regression"
    const val INTEGRATION = "integration"
    const val SLOW = "slow"
    const val FAST = "fast"
    const val PET = "pet"
    const val STORE = "store"
    const val USER = "user"
    const val CRUD = "crud"
    const val SEARCH = "search"
}

@Tag(TestTags.SMOKE)
@Tag(TestTags.FAST)
@Tag(TestTags.PET)
class PetSmokeTests : BaseApiTest() {
    // Smoke tests
}

@Tag(TestTags.REGRESSION)
@Tag(TestTags.SLOW)
@Tag(TestTags.INTEGRATION)
class PetIntegrationTests : BaseApiTest() {
    // Integration tests
}

// Запуск через Gradle:
// ./gradlew test --tests "*" -Dtest.tags="smoke"
// ./gradlew test --tests "*" -Dtest.tags="smoke & pet"
// ./gradlew test --tests "*" -Dtest.tags="regression | integration"
```

### 5. Data-Driven Testing

```kotlin
class Data
DrivenTests : BaseApiTest() {
    
    @ParameterizedTest
    @CsvSource(
        "Buddy, Dogs, available",
        "Whiskers, Cats, pending",
        "Goldie, Fish, sold"
    )
    @DisplayName("Create pets with different data")
    fun `should create pets with various data`(
        name: String,
        category: String,
        status: String
    ) {
        val pet = PetBuilder()
            .withName(name)
            .withCategory(category)
            .withStatus(PetStatus.fromValue(status))
            .build()
        
        val created = petService.createPet(pet)
        
        assertThat(created)
            .hasName(name)
            .hasCategoryName(category)
            .hasStatus(PetStatus.fromValue(status))
        
        petService.deletePet(created.id!!)
    }
    
    @ParameterizedTest
    @MethodSource("providePetData")
    @DisplayName("Create pets from method source")
    fun `should create pets from complex data`(petData: PetTestData) {
        val pet = PetBuilder()
            .withName(petData.name)
            .withCategory(petData.category)
            .withTags(*petData.tags.toTypedArray())
            .build()
        
        val created = petService.createPet(pet)
        assertThat(created).hasId()
        
        petService.deletePet(created.id!!)
    }
    
    companion object {
        @JvmStatic
        fun providePetData() = listOf(
            PetTestData("Max", "Dogs", listOf("friendly", "trained")),
            PetTestData("Luna", "Cats", listOf("indoor", "playful")),
            PetTestData("Charlie", "Birds", listOf("singing", "colorful"))
        )
    }
}

data class PetTestData(
    val name: String,
    val category: String,
    val tags: List<String>
)
```

### 6. Логирование и отчетность

```kotlin
class LoggingInterceptor : Interceptor {
    private val logger = LoggerFactory.getLogger(LoggingInterceptor::class.java)
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        
        // Log request
        logger.info("→ ${request.method} ${request.url}")
        request.headers.forEach { (name, value) ->
            if (name.lowercase() != "authorization") {
                logger.debug("  $name: $value")
            }
        }
        
        request.body?.let { body ->
            val buffer = Buffer()
            body.writeTo(buffer)
            logger.debug("  Body: ${buffer.readUtf8()}")
        }
        
        val startTime = System.currentTimeMillis()
        val response = chain.proceed(request)
        val duration = System.currentTimeMillis() - startTime
        
        // Log response
        logger.info("← ${response.code} ${request.url} (${duration}ms)")
        
        // Attach to Allure
        Allure.addAttachment(
            "Request",
            "text/plain",
            "${request.method} ${request.url}\n${request.headers}",
            ".txt"
        )
        
        val responseBody = response.body?.string() ?: ""
        Allure.addAttachment(
            "Response",
            "application/json",
            responseBody,
            ".json"
        )
        
        return response.newBuilder()
            .body(responseBody.toResponseBody(response.body?.contentType()))
            .build()
    }
}
```

### 7. Обработка ошибок

```kotlin
sealed class ApiResult<out T> {
    data class Success<T>(val data: T, val statusCode: Int) : ApiResult<T>()
    data class Error(val error: ErrorResponse, val statusCode: Int) : ApiResult<Nothing>()
    data class Exception(val exception: Throwable) : ApiResult<Nothing>()
    
    fun <R> map(transform: (T) -> R): ApiResult<R> {
        return when (this) {
            is Success -> Success(transform(data), statusCode)
            is Error -> this
            is Exception -> this
        }
    }
    
    fun getOrThrow(): T {
        return when (this) {
            is Success -> data
            is Error -> throw ApiException("API Error", statusCode, error)
            is Exception -> throw exception
        }
    }
    
    fun getOrNull(): T? {
        return when (this) {
            is Success -> data
            else -> null
        }
    }
}

data class ErrorResponse(
    val code: Int,
    val type: String,
    val message: String
)

class ApiException(
    message: String,
    val statusCode: Int,
    val errorResponse: ErrorResponse? = null
) : RuntimeException(message)

class PetNotFoundException(message: String) : RuntimeException(message)
```

---

## 📝 Примеры кода

### Полный пример теста с лучшими практиками

```kotlin
@DisplayName("Pet Search Functionality Tests")
@Tag(TestTags.REGRESSION)
@Tag(TestTags.PET)
@Tag(TestTags.SEARCH)
@ExtendWith(TestDataCleanupExtension::class)
class PetSearchTests : BaseApiTest() {
    
    private lateinit var petService: PetService
    private val testPets = mutableListOf<Pet>()
    
    @BeforeEach
    fun setup() {
        petService = ServiceFactory.createPetService(config)
    }
    
    @AfterEach
    fun cleanup() {
        testPets.forEach { pet ->
            runCatching { petService.deletePet(pet.id!!) }
        }
        testPets.clear()
    }
    
    @Test
    @DisplayName("Поиск питомцев по статусу AVAILABLE")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Pet Search")
    @Description("Проверяет, что API возвращает только питомцев со статусом AVAILABLE")
    fun `should find pets by available status`() {
        // Given: Создаем тестовые данные
        val availablePets = (1..3).map {
            PetBuilder()
                .withRandomName()
                .withStatus(PetStatus.AVAILABLE)
                .build()
        }
        
        val soldPets = (1..2).map {
            PetBuilder()
                .withRandomName()
                .withStatus(PetStatus.SOLD)
                .build()
        }
        
        testPets.addAll(availablePets.map { petService.createPet(it) })
        testPets.addAll(soldPets.map { petService.createPet(it) })
        
        // When: Ищем питомцев по статусу
        val foundPets = petService.findPetsByStatus(PetStatus.AVAILABLE)
        
        // Then: Проверяем результаты
        assertThat(foundPets)
            .isNotEmpty
            .allMatch { it.status == PetStatus.AVAILABLE }
            .extracting("id")
            .containsAll(testPets.filter { it.status == PetStatus.AVAILABLE }.map { it.id })
        
        Allure.step("Verify found ${foundPets.size} available pets")
    }
    
    @Test
    @DisplayName("Поиск питомцев по нескольким статусам")
    @Severity(SeverityLevel.NORMAL)
    @Story("Pet Search")
    fun `should find pets by multiple statuses`() {
        // Given
        val pets = listOf(
            PetBuilder().withRandomName().withStatus(PetStatus.AVAILABLE).build(),
            PetBuilder().withRandomName().withStatus(PetStatus.PENDING).build(),
            PetBuilder().withRandomName().withStatus(PetStatus.SOLD).build()
        )
        
        testPets.addAll(pets.map { petService.createPet(it) })
        
        // When
        val foundPets = petService.findPetsByStatus(
            PetStatus.AVAILABLE,
            PetStatus.PENDING
        )
        
        // Then
        assertThat(foundPets)
            .isNotEmpty
            .allMatch { it.status in listOf(PetStatus.AVAILABLE, PetStatus.PENDING) }
    }
    
    @Test
    @DisplayName("Поиск питомцев по тегам")
    @Severity(SeverityLevel.NORMAL)
    @Story("Pet Search")
    @Issue("PET-123")
    fun `should find pets by tags`() {
        // Given
        val taggedPet = PetBuilder()
            .withRandomName()
            .withTags("friendly", "vaccinated", "trained")
            .build()
        
        val createdPet = petService.createPet(taggedPet)
        testPets.add(createdPet)
        
        // When
        val foundPets = petClient.findPetsByTags(listOf("friendly", "vaccinated"))
        
        // Then
        assertThat(foundPets)
            .isInstanceOf(ApiResult.Success::class.java)
        
        val pets = (foundPets as ApiResult.Success).data
        assertThat(pets)
            .isNotEmpty
            .anyMatch { pet ->
                pet.tags?.any { it.name in listOf("friendly", "vaccinated") } == true
            }
    }
    
    @RepeatedTest(5)
    @DisplayName("Стабильность поиска при повторных запросах")
    @Tag(TestTags.SLOW)
    fun `should return consistent results on repeated searches`(repetitionInfo: RepetitionInfo) {
        // Given
        if (repetitionInfo.currentRepetition == 1) {
            val pet = PetFactory.createAvailablePet()
            testPets.add(petService.createPet(pet))
        }
        
        // When
        val foundPets = petService.findPetsByStatus(PetStatus.AVAILABLE)
        
        // Then
        assertThat(foundPets)
            .isNotEmpty
            .allMatch { it.status == PetStatus.AVAILABLE }
        
        Allure.step("Repetition ${repetitionInfo.currentRepetition} of ${repetitionInfo.totalRepetitions}")
    }
}
```

### Пример интеграционного теста

```kotlin
@DisplayName("Pet Store Integration Tests")
@Tag(TestTags.INTEGRATION)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PetStoreIntegrationTests : BaseApiTest() {
    
    private lateinit var petService: PetService
    private lateinit var storeService: StoreService
    
    @BeforeAll
    fun setupServices() {
        petService = ServiceFactory.createPetService(config)
        storeService = ServiceFactory.createStoreService(config)
    }
    
    @Test
    @DisplayName("Полный сценарий: создание питомца и заказа")
    @Severity(SeverityLevel.BLOCKER)
    @Story("E2E Workflow")
    fun `should complete full pet purchase workflow`() {
        var createdPet: Pet? = null
        var createdOrder: Order? = null
        
        try {
            // Step 1: Создаем питомца
            Allure.step("Create a new pet") {
                val pet = PetBuilder()
                    .withName("Buddy")
                    .withStatus(PetStatus.AVAILABLE)
                    .withCategory("Dogs")
                    .build()
                
                createdPet = petService.createPet(pet)
                assertThat(createdPet).hasId().hasStatus(PetStatus.AVAILABLE)
            }
            
            // Step 2: Проверяем, что питомец доступен
            Allure.step("Verify pet is available") {
                val availablePets = petService.findPetsByStatus(PetStatus.AVAILABLE)
                assertThat(availablePets)
                    .extracting("id")
                    .contains(createdPet!!.id)
            }
            
            // Step 3: Создаем заказ на питомца
            Allure.step("Place an order for the pet") {
                val order = OrderBuilder()
                    .withPetId(createdPet!!.id!!)
                    .withQuantity(1)
                    .withStatus(OrderStatus.PLACED)
                    .build()
                
                createdOrder = storeService.placeOrder(order)
                assertThat(createdOrder)
                    .isNotNull
                    .extracting("petId", "status")
                    .containsExactly(createdPet!!.id, OrderStatus.PLACED)
            }
            
            // Step 4: Обновляем статус питомца на SOLD
            Allure.step("Update pet status to sold") {
                val updatedPet = petService.updatePet(
                    createdPet!!.copy(status = PetStatus.SOLD)
                )
                assertThat(updatedPet).hasStatus(PetStatus.SOLD)
            }
            
            // Step 5: Проверяем заказ
            Allure.step("Verify order details") {
                val retrievedOrder = storeService.getOrderById(createdOrder!!.id!!)
                assertThat(retrievedOrder)
                    .isNotNull
                    .extracting("id", "petId")
                    .containsExactly(createdOrder!!.id, createdPet!!.id)
            }
            
            // Step 6: Проверяем инвентарь
            Allure.step("Check inventory") {
                val inventory = storeService.getInventory()
                assertThat(inventory)
                    .containsKey("sold")
                    .extracting("sold")
                    .matches { (it as Int) > 0 }
            }
            
        } finally {
            // Cleanup
            createdOrder?.let { storeService.deleteOrder(it.id!!) }
            createdPet?.let { petService.deletePet(it.id!!) }
        }
    }
}
```

### Пример контрактного теста

```kotlin
@DisplayName("Pet API Contract Tests")
@Tag(TestTags.SMOKE)
@Tag("contract")
class PetContractTests : BaseApiTest() {
    
    @Test
    @DisplayName("Pet response должен соответствовать схеме")
    @Severity(SeverityLevel.BLOCKER)
    fun `should match pet response schema`() {
        // Given
        val pet = PetFactory.createRandomPet()
        val created = petService.createPet(pet)
        
        try {
            // When
            val retrieved = petService.getPetById(created.id!!)
            
            // Then: Проверяем структуру ответа
            assertThat(retrieved)
                .hasFieldOrProperty("id")
                .hasFieldOrProperty("name")
                .hasFieldOrProperty("photoUrls")
                .hasFieldOrProperty("status")
            
            // Проверяем типы полей
            assertThat(retrieved.id).isInstanceOf(Long::class.java)
            assertThat(retrieved.name).isInstanceOf(String::class.java)
            assertThat(retrieved.photoUrls).isInstanceOf(List::class.java)
            assertThat(retrieved.status).isInstanceOf(PetStatus::class.java)
            
            // Проверяем обязательные поля
            assertThat(retrieved.name).isNotBlank()
            assertThat(retrieved.photoUrls).isNotEmpty()
            
        } finally {
            petService.deletePet(created.id!!)
        }
    }
    
    @Test
    @DisplayName("API должен возвращать корректные HTTP статусы")
    @Severity(SeverityLevel.CRITICAL)
    fun `should return correct http status codes`() {
        // 200 OK для успешного GET
        val pet = petService.createPet(PetFactory.createRandomPet())
        val getResult = petClient.getPetById(pet.id!!)
        assertThat(getResult).isInstanceOf(ApiResult.Success::class.java)
        assertThat((getResult as ApiResult.Success).statusCode).isEqualTo(200)
        
        // 404 Not Found для несуществующего ресурса
        val notFoundResult = petClient.getPetById(999999999L)
        assertThat(notFoundResult).isInstanceOf(ApiResult.Error::class.java)
        assertThat((notFoundResult as ApiResult.Error).statusCode).isEqualTo(404)
        
        // Cleanup
        petService.deletePet(pet.id!!)
    }
}
```

---

## 🏗 Gradle Build Configuration

### build.gradle.kts

```kotlin
import io.qameta.allure.gradle.AllureExtension

plugins {
    kotlin("jvm") version "1.9.21"
    id("io.qameta.allure") version "2.11.2"
    id("org.jlleitschuh.gradle.ktlint") version "12.0.3"
    id("io.gitlab.arturbosch.detekt") version "1.23.4"
}

group = "com.petstore.api"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    // Kotlin
    implementation(kotlin("stdlib"))
    implementation(kotlin("reflect"))
    
    // HTTP Client
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    
    // JSON
    implementation("com.fasterxml.jackson.core:jackson-databind:2.16.0")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.16.0")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.16.0")
    
    // Configuration
    implementation("com.typesafe:config:1.4.3")
    
    // Logging
    implementation("org.slf4j:slf4j-api:2.0.9")
    implementation("ch.qos.logback:logback-classic:1.4.14")
    
    // Resilience
    implementation("io.github.resilience4j:resilience4j-retry:2.1.0")
    implementation("io.github.resilience4j:resilience4j-circuitbreaker:2.1.0")
    
    // Test Data
    testImplementation("io.github.serpro69:kotlin-faker:1.15.0")
    
    // Testing
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.1")
    testImplementation("org.junit.jupiter:junit-jupiter-params:5.10.1")
    
    // Assertions
    testImplementation("org.assertj:assertj-core:3.24.2")
    
    // Allure
    testImplementation("io.qameta.allure:allure-junit5:2.25.0")
    testImplementation("io.qameta.allure:allure-okhttp3:2.25.0")
    
    // Mocking (если потребуется)
    testImplementation("io.mockk:mockk:1.13.8")
}

tasks.test {
    useJUnitPlatform {
        // Фильтрация по тегам
        val tags = System.getProperty("test.tags")
        if (tags != null) {
            includeTags(tags)
        }
        
        // Исключение медленных тестов по умолчанию
        excludeTags("slow")
    }
    
    // Параллельное выполнение
    systemProperty("junit.jupiter.execution.parallel.enabled", "true")
    systemProperty("junit.jupiter.execution.parallel.mode.default", "concurrent")
    
    // Отчеты
    reports {
        html.required.set(true)
        junitXml.required.set(true)
    }
    
    // Allure
    systemProperty("allure.results.directory", "${project.buildDir}/allure-results")
    
    // Логирование
    testLogging {
        events("passed", "skipped", "failed")
        showStandardStreams = false
        showExceptions = true
        showCauses = true
        showStackTraces = true
    }
    
    // Fail fast
    failFast = false
    
    // Максимальное количество параллельных тестов
    maxParallelForks = Runtime.getRuntime().availableProcessors()
}

configure<AllureExtension> {
    version.set("2.25.0")
    adapter {
        frameworks {
            junit5 {
                adapterVersion.set("2.25.0")
            }
        }
    }
}

ktlint {
    version.set("1.0.1")
    verbose.set(true)
    android.set(false)
    outputToConsole.set(true)
    ignoreFailures.set(false)
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom("$projectDir/config/detekt.yml")
}

// Дополнительные задачи
tasks.register("smokeTests") {
    group = "verification"
    description = "Run smoke tests"
    dependsOn("test")
    doFirst {
        System.setProperty("test.tags", "smoke")
    }
}

tasks.register("regressionTests") {
    group = "verification"
    description = "Run regression tests"
    dependsOn("test")
    doFirst {
        System.setProperty("test.tags", "regression")
    }
}

tasks.register("integrationTests") {
    group = "verification"
    description = "Run integration tests"
    dependsOn("test")
    doFirst {
        System.setProperty("test.tags", "integration")
    }
}

kotlin {
    jvmToolchain(17)
}
```

---

## 📊 Метрики и мониторинг

### Ключевые метрики для отслеживания

1. **Test Execution Metrics**
   - Общее количество тестов
   - Процент успешных/неуспешных тестов
   - Время выполнения тестов
   - Flaky tests rate

2. **API Performance Metrics**
   - Среднее время ответа API
   - P95/P99 latency
   - Количество timeout'ов
   - Количество retry попыток

3. **Coverage Metrics**
   - Покрытие эндпоинтов
   - Покрытие HTTP методов
   - Покрытие статус-кодов
   - Покрытие граничных случаев

### Пример сбора метрик

```kotlin
object TestMetrics {
    private val metrics = ConcurrentHashMap<String, MetricData>()
    
    fun recordTestExecution(testName: String, duration: Long, success: Boolean) {
        metrics.compute(testName) { _, existing ->
            val current = existing ?: MetricData()
            current.copy(
                executions = current.executions + 1,
                totalDuration = current.totalDuration + duration,
                failures = if (success) current.failures else current.failures + 1
            )
        }
    }
    
    fun recordApiCall(endpoint: String, duration: Long, statusCode: Int) {
        // Запись метрик API вызовов
    }
    
    fun generateReport(): String {
        return metrics.entries.joinToString("\n") { (name, data) ->
            val avgDuration = data.totalDuration / data.executions
            val successRate = ((data.executions - data.failures) * 100.0 / data.executions)
            "$name: avg=${avgDuration}ms, success=${successRate}%"
        }
    }
}

data class MetricData(
    val executions: Int = 0,
    val totalDuration: Long = 0,
    val failures: Int = 0
)
```

---

## 🎓 Заключение

### Преимущества архитектуры

1. **Масштабируемость**
   - Легко добавлять новые тесты и эндпоинты
   - Поддержка сотен и тысяч тестов
   - Параллельное выполнение

2. **Поддерживаемость**
   - Четкое разделение ответственности
   - DRY принцип
   - Переиспользование кода

3. **Надежность**
   - Retry механизмы
   - Обработка ошибок
   - Независимость тестов

4. **Гибкость**
   - Поддержка множества окружений
   - Различные стратегии аутентификации
   - Конфигурируемость

### Следующие шаги

1. **Реализация базовой структуры**
   - Создать проект с Gradle
   - Настроить зависимости
   - Реализовать базовые классы

2. **Разработка клиентов**
   - Реализовать PetClient, StoreClient, UserClient
   - Добавить interceptors
   - Настроить сериализацию

3. **Создание тестов**
   - Написать smoke тесты
   - Добавить regression тесты
   - Реализовать integration тесты

4. **Настройка CI/CD**
   - Настроить GitHub Actions / GitLab CI
   - Интегрировать Allure reporting
   - Настроить автоматический запуск

5. **Оптимизация**
   - Профилирование производительности
   - Оптимизация параллельного выполнения
   - Улучшение отчетности

---

## 📚 Дополнительные ресурсы

- [Petstore API Swagger](https://petstore.swagger.io/)
- [JUnit 5 Documentation](https://junit.org/junit5/docs/current/user-guide/)
- [OkHttp Documentation](https://square.github.io/okhttp/)
- [Allure Framework](https://docs.qameta.io/allure/)
- [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html)
- [REST API Testing Best Practices](https://www.ministryoftesting.com/dojo/lessons/api-testing-best-practices)

---

**Документ подготовлен**: 2024-12-24  
**Версия**: 1.0  
**Статус**: Production-Ready ✅