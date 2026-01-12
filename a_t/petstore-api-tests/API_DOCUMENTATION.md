# Petstore API Documentation

Полная документация по Petstore API для автоматизации тестирования.

## 📋 Содержание

- [Обзор](#обзор)
- [Базовая информация](#базовая-информация)
- [Аутентификация](#аутентификация)
- [Pet API](#pet-api)
- [Store API](#store-api)
- [User API](#user-api)
- [Коды ответов](#коды-ответов)
- [Модели данных](#модели-данных)
- [Rate Limiting](#rate-limiting)
- [Примеры использования](#примеры-использования)

## 🎯 Обзор

Petstore API - это RESTful API для управления интернет-магазином домашних животных. API предоставляет возможности для:

- Управления питомцами (Pet)
- Управления заказами (Store)
- Управления пользователями (User)

**Версия API:** 2.0  
**Base URL:** `https://petstore.swagger.io/v2`  
**Формат данных:** JSON  
**Протокол:** HTTPS

## 🔧 Базовая информация

### Endpoints

| Категория | Base Path | Описание |
|-----------|-----------|----------|
| Pet | `/pet` | Операции с питомцами |
| Store | `/store` | Операции с заказами |
| User | `/user` | Операции с пользователями |

### Content-Type

```
Content-Type: application/json
Accept: application/json
```

### Версионирование

API использует версионирование через URL:
```
https://petstore.swagger.io/v2/pet
```

## 🔐 Аутентификация

### API Key Authentication

Для некоторых операций требуется API ключ:

```http
GET /pet/{petId}
api_key: special-key
```

**Заголовок:**
```
api_key: special-key
```

### OAuth 2.0

Для операций с пользователями используется OAuth 2.0:

```http
Authorization: Bearer {access_token}
```

**Scopes:**
- `write:pets` - изменение питомцев
- `read:pets` - чтение информации о питомцах

## 🐾 Pet API

### 1. Создать питомца

Добавляет нового питомца в магазин.

**Endpoint:** `POST /pet`

**Request Body:**
```json
{
  "id": 0,
  "category": {
    "id": 1,
    "name": "Dogs"
  },
  "name": "Buddy",
  "photoUrls": [
    "https://example.com/photo1.jpg"
  ],
  "tags": [
    {
      "id": 1,
      "name": "friendly"
    }
  ],
  "status": "available"
}
```

**Response:** `200 OK`
```json
{
  "id": 123,
  "category": {
    "id": 1,
    "name": "Dogs"
  },
  "name": "Buddy",
  "photoUrls": [
    "https://example.com/photo1.jpg"
  ],
  "tags": [
    {
      "id": 1,
      "name": "friendly"
    }
  ],
  "status": "available"
}
```

**Коды ответов:**
- `200` - Успешно создан
- `400` - Невалидные данные
- `405` - Validation exception

**Пример использования:**
```kotlin
val pet = Pet(
    name = "Buddy",
    status = PetStatus.AVAILABLE,
    category = Category(1, "Dogs")
)
val created = petClient.createPet(pet)
```

---

### 2. Обновить питомца

Обновляет существующего питомца.

**Endpoint:** `PUT /pet`

**Request Body:**
```json
{
  "id": 123,
  "name": "Max",
  "status": "sold"
}
```

**Response:** `200 OK`
```json
{
  "id": 123,
  "name": "Max",
  "status": "sold"
}
```

**Коды ответов:**
- `200` - Успешно обновлен
- `400` - Невалидный ID
- `404` - Питомец не найден
- `405` - Validation exception

---

### 3. Получить питомца по ID

Возвращает одного питомца по ID.

**Endpoint:** `GET /pet/{petId}`

**Path Parameters:**
- `petId` (required) - ID питомца

**Headers:**
```
api_key: special-key
```

**Response:** `200 OK`
```json
{
  "id": 123,
  "name": "Buddy",
  "status": "available"
}
```

**Коды ответов:**
- `200` - Успешно
- `400` - Невалидный ID
- `404` - Питомец не найден

**Пример использования:**
```kotlin
val pet = petClient.getPetById(123L)
```

---

### 4. Найти питомцев по статусу

Возвращает питомцев с указанным статусом.

**Endpoint:** `GET /pet/findByStatus`

**Query Parameters:**
- `status` (required) - Статус для фильтрации
  - Возможные значения: `available`, `pending`, `sold`
  - Можно указать несколько: `?status=available&status=pending`

**Response:** `200 OK`
```json
[
  {
    "id": 123,
    "name": "Buddy",
    "status": "available"
  },
  {
    "id": 124,
    "name": "Max",
    "status": "available"
  }
]
```

**Коды ответов:**
- `200` - Успешно
- `400` - Невалидный статус

**Пример использования:**
```kotlin
val pets = petClient.findPetsByStatus(listOf(PetStatus.AVAILABLE))
```

---

### 5. Найти питомцев по тегам

Возвращает питомцев с указанными тегами.

**Endpoint:** `GET /pet/findByTags`

**Query Parameters:**
- `tags` (required) - Теги для фильтрации
  - Можно указать несколько: `?tags=friendly&tags=trained`

**Response:** `200 OK`
```json
[
  {
    "id": 123,
    "name": "Buddy",
    "tags": [
      {
        "id": 1,
        "name": "friendly"
      }
    ]
  }
]
```

**Коды ответов:**
- `200` - Успешно
- `400` - Невалидные теги

**⚠️ Deprecated:** Этот endpoint устарел, используйте `findByStatus`

---

### 6. Обновить питомца (form data)

Обновляет питомца используя form data.

**Endpoint:** `POST /pet/{petId}`

**Path Parameters:**
- `petId` (required) - ID питомца

**Form Data:**
- `name` (optional) - Новое имя
- `status` (optional) - Новый статус

**Response:** `200 OK`
```json
{
  "code": 200,
  "type": "unknown",
  "message": "123"
}
```

**Коды ответов:**
- `200` - Успешно
- `405` - Invalid input

---

### 7. Удалить питомца

Удаляет питомца.

**Endpoint:** `DELETE /pet/{petId}`

**Path Parameters:**
- `petId` (required) - ID питомца

**Headers:**
```
api_key: special-key
```

**Response:** `200 OK`
```json
{
  "code": 200,
  "type": "unknown",
  "message": "Pet deleted"
}
```

**Коды ответов:**
- `200` - Успешно удален
- `400` - Невалидный ID
- `404` - Питомец не найден

**Пример использования:**
```kotlin
petClient.deletePet(123L)
```

---

### 8. Загрузить изображение

Загружает изображение для питомца.

**Endpoint:** `POST /pet/{petId}/uploadImage`

**Path Parameters:**
- `petId` (required) - ID питомца

**Form Data:**
- `additionalMetadata` (optional) - Дополнительные метаданные
- `file` (required) - Файл изображения

**Response:** `200 OK`
```json
{
  "code": 200,
  "type": "unknown",
  "message": "additionalMetadata: metadata\nFile uploaded to ./image.jpg, 12345 bytes"
}
```

**Коды ответов:**
- `200` - Успешно загружено

---

## 🏪 Store API

### 1. Получить инвентарь

Возвращает количество питомцев по статусам.

**Endpoint:** `GET /store/inventory`

**Headers:**
```
api_key: special-key
```

**Response:** `200 OK`
```json
{
  "available": 10,
  "pending": 5,
  "sold": 3
}
```

**Коды ответов:**
- `200` - Успешно

**Пример использования:**
```kotlin
val inventory = storeClient.getInventory()
```

---

### 2. Создать заказ

Размещает заказ на питомца.

**Endpoint:** `POST /store/order`

**Request Body:**
```json
{
  "id": 0,
  "petId": 123,
  "quantity": 1,
  "shipDate": "2024-12-24T12:00:00.000Z",
  "status": "placed",
  "complete": false
}
```

**Response:** `200 OK`
```json
{
  "id": 456,
  "petId": 123,
  "quantity": 1,
  "shipDate": "2024-12-24T12:00:00.000Z",
  "status": "placed",
  "complete": false
}
```

**Коды ответов:**
- `200` - Успешно создан
- `400` - Невалидный заказ

**Пример использования:**
```kotlin
val order = Order(
    petId = 123L,
    quantity = 1,
    status = OrderStatus.PLACED
)
val created = storeClient.placeOrder(order)
```

---

### 3. Получить заказ по ID

Возвращает заказ по ID.

**Endpoint:** `GET /store/order/{orderId}`

**Path Parameters:**
- `orderId` (required) - ID заказа (1-10)

**Response:** `200 OK`
```json
{
  "id": 456,
  "petId": 123,
  "quantity": 1,
  "status": "placed",
  "complete": false
}
```

**Коды ответов:**
- `200` - Успешно
- `400` - Невалидный ID
- `404` - Заказ не найден

**Пример использования:**
```kotlin
val order = storeClient.getOrderById(456L)
```

---

### 4. Удалить заказ

Удаляет заказ по ID.

**Endpoint:** `DELETE /store/order/{orderId}`

**Path Parameters:**
- `orderId` (required) - ID заказа

**Response:** `200 OK`
```json
{
  "code": 200,
  "type": "unknown",
  "message": "Order deleted"
}
```

**Коды ответов:**
- `200` - Успешно удален
- `400` - Невалидный ID
- `404` - Заказ не найден

**Пример использования:**
```kotlin
storeClient.deleteOrder(456L)
```

---

## 👤 User API

### 1. Создать пользователя

Создает нового пользователя.

**Endpoint:** `POST /user`

**Request Body:**
```json
{
  "id": 0,
  "username": "john_doe",
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "password": "password123",
  "phone": "+1234567890",
  "userStatus": 1
}
```

**Response:** `200 OK`
```json
{
  "code": 200,
  "type": "unknown",
  "message": "123"
}
```

**Коды ответов:**
- `200` - Успешно создан

**Пример использования:**
```kotlin
val user = User(
    username = "john_doe",
    email = "john@example.com",
    password = "password123"
)
userClient.createUser(user)
```

---

### 2. Создать пользователей списком

Создает список пользователей.

**Endpoint:** `POST /user/createWithList`

**Request Body:**
```json
[
  {
    "username": "user1",
    "email": "user1@example.com"
  },
  {
    "username": "user2",
    "email": "user2@example.com"
  }
]
```

**Response:** `200 OK`

**Коды ответов:**
- `200` - Успешно создан

---

### 3. Получить пользователя по username

Возвращает пользователя по username.

**Endpoint:** `GET /user/{username}`

**Path Parameters:**
- `username` (required) - Username пользователя

**Response:** `200 OK`
```json
{
  "id": 123,
  "username": "john_doe",
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "phone": "+1234567890",
  "userStatus": 1
}
```

**Коды ответов:**
- `200` - Успешно
- `400` - Невалидный username
- `404` - Пользователь не найден

**Пример использования:**
```kotlin
val user = userClient.getUserByName("john_doe")
```

---

### 4. Обновить пользователя

Обновляет существующего пользователя.

**Endpoint:** `PUT /user/{username}`

**Path Parameters:**
- `username` (required) - Username пользователя

**Request Body:**
```json
{
  "firstName": "Jane",
  "lastName": "Smith",
  "email": "jane@example.com"
}
```

**Response:** `200 OK`

**Коды ответов:**
- `200` - Успешно обновлен
- `400` - Невалидный username
- `404` - Пользователь не найден

---

### 5. Удалить пользователя

Удаляет пользователя.

**Endpoint:** `DELETE /user/{username}`

**Path Parameters:**
- `username` (required) - Username пользователя

**Response:** `200 OK`

**Коды ответов:**
- `200` - Успешно удален
- `400` - Невалидный username
- `404` - Пользователь не найден

**Пример использования:**
```kotlin
userClient.deleteUser("john_doe")
```

---

### 6. Вход пользователя

Авторизует пользователя в системе.

**Endpoint:** `GET /user/login`

**Query Parameters:**
- `username` (required) - Username
- `password` (required) - Пароль

**Response:** `200 OK`
```json
{
  "code": 200,
  "type": "unknown",
  "message": "logged in user session:1234567890"
}
```

**Headers:**
```
X-Rate-Limit: 5000
X-Expires-After: 2024-12-24T12:00:00.000Z
```

**Коды ответов:**
- `200` - Успешный вход
- `400` - Невалидные credentials

**Пример использования:**
```kotlin
val response = userClient.loginUser("john_doe", "password123")
```

---

### 7. Выход пользователя

Завершает текущую сессию пользователя.

**Endpoint:** `GET /user/logout`

**Response:** `200 OK`

**Коды ответов:**
- `200` - Успешный выход

**Пример использования:**
```kotlin
userClient.logoutUser()
```

---

## 📊 Коды ответов

### Успешные ответы (2xx)

| Код | Описание |
|-----|----------|
| 200 | OK - Запрос выполнен успешно |
| 201 | Created - Ресурс создан |
| 204 | No Content - Успешно, но нет содержимого |

### Клиентские ошибки (4xx)

| Код | Описание |
|-----|----------|
| 400 | Bad Request - Невалидный запрос |
| 401 | Unauthorized - Требуется аутентификация |
| 403 | Forbidden - Доступ запрещен |
| 404 | Not Found - Ресурс не найден |
| 405 | Method Not Allowed - Метод не разрешен |
| 409 | Conflict - Конфликт данных |
| 422 | Unprocessable Entity - Невалидные данные |

### Серверные ошибки (5xx)

| Код | Описание |
|-----|----------|
| 500 | Internal Server Error - Внутренняя ошибка сервера |
| 502 | Bad Gateway - Ошибка шлюза |
| 503 | Service Unavailable - Сервис недоступен |
| 504 | Gateway Timeout - Таймаут шлюза |

### Формат ошибки

```json
{
  "code": 404,
  "type": "error",
  "message": "Pet not found"
}
```

## 📦 Модели данных

### Pet

```kotlin
data class Pet(
    val id: Long? = null,
    val category: Category? = null,
    val name: String,
    val photoUrls: List<String> = emptyList(),
    val tags: List<Tag> = emptyList(),
    val status: PetStatus = PetStatus.AVAILABLE
)
```

**Поля:**
- `id` - Уникальный идентификатор (генерируется автоматически)
- `category` - Категория питомца
- `name` - Имя питомца (обязательное)
- `photoUrls` - Список URL фотографий
- `tags` - Список тегов
- `status` - Статус питомца

**Статусы:**
- `available` - Доступен
- `pending` - В ожидании
- `sold` - Продан

---

### Category

```kotlin
data class Category(
    val id: Long? = null,
    val name: String
)
```

**Поля:**
- `id` - ID категории
- `name` - Название категории

---

### Tag

```kotlin
data class Tag(
    val id: Long? = null,
    val name: String
)
```

**Поля:**
- `id` - ID тега
- `name` - Название тега

---

### Order

```kotlin
data class Order(
    val id: Long? = null,
    val petId: Long,
    val quantity: Int = 1,
    val shipDate: String? = null,
    val status: OrderStatus = OrderStatus.PLACED,
    val complete: Boolean = false
)
```

**Поля:**
- `id` - ID заказа
- `petId` - ID питомца
- `quantity` - Количество
- `shipDate` - Дата доставки (ISO-8601)
- `status` - Статус заказа
- `complete` - Завершен ли заказ

**Статусы:**
- `placed` - Размещен
- `approved` - Одобрен
- `delivered` - Доставлен

---

### User

```kotlin
data class User(
    val id: Long? = null,
    val username: String,
    val firstName: String? = null,
    val lastName: String? = null,
    val email: String,
    val password: String,
    val phone: String? = null,
    val userStatus: Int = 0
)
```

**Поля:**
- `id` - ID пользователя
- `username` - Username (уникальный)
- `firstName` - Имя
- `lastName` - Фамилия
- `email` - Email
- `password` - Пароль
- `phone` - Телефон
- `userStatus` - Статус пользователя

---

### ApiResponse

```kotlin
data class ApiResponse(
    val code: Int,
    val type: String,
    val message: String
)
```

**Поля:**
- `code` - Код ответа
- `type` - Тип ответа
- `message` - Сообщение

---

## ⏱️ Rate Limiting

API имеет ограничения на количество запросов:

**Лимиты:**
- **Без аутентификации:** 100 запросов/час
- **С API key:** 5000 запросов/час
- **С OAuth:** 10000 запросов/час

**Headers:**
```
X-Rate-Limit-Limit: 5000
X-Rate-Limit-Remaining: 4999
X-Rate-Limit-Reset: 1640000000
```

**При превышении лимита:**
```http
HTTP/1.1 429 Too Many Requests
Retry-After: 3600

{
  "code": 429,
  "type": "error",
  "message": "Rate limit exceeded"
}
```

## 💡 Примеры использования

### Создание и получение питомца

```kotlin
// Создание
val pet = PetBuilder()
    .withName("Buddy")
    .withStatus(PetStatus.AVAILABLE)
    .build()

val created = petClient.createPet(pet)
println("Created pet with ID: ${created.id}")

// Получение
val retrieved = petClient.getPetById(created.id!!)
assertThat(retrieved.name).isEqualTo("Buddy")
```

### Поиск питомцев по статусу

```kotlin
val availablePets = petClient.findPetsByStatus(
    listOf(PetStatus.AVAILABLE)
)

availablePets.forEach { pet ->
    println("${pet.name} - ${pet.status}")
}
```

### Создание заказа

```kotlin
// Создать питомца
val pet = petClient.createPet(
    PetBuilder().withName("Max").build()
)

// Создать заказ
val order = Order(
    petId = pet.id!!,
    quantity = 1,
    status = OrderStatus.PLACED
)

val placedOrder = storeClient.placeOrder(order)
println("Order placed with ID: ${placedOrder.id}")
```

### Работа с пользователями

```kotlin
// Создание пользователя
val user = User(
    username = "john_doe",
    email = "john@example.com",
    password = "password123",
    firstName = "John",
    lastName = "Doe"
)

userClient.createUser(user)

// Вход
val loginResponse = userClient.loginUser(
    username = "john_doe",
    password = "password123"
)

// Получение пользователя
val retrievedUser = userClient.getUserByName("john_doe")
println("User: ${retrievedUser.firstName} ${retrievedUser.lastName}")

// Выход
userClient.logoutUser()
```

### Обработка ошибок

```kotlin
try {
    val pet = petClient.getPetById(999999L)
} catch (e: ApiException) {
    when (e.statusCode) {
        404 -> println("Pet not found")
        400 -> println("Invalid ID")
        else -> println("Error: ${e.message}")
    }
}
```

## 📚 Дополнительные ресурсы

- [Swagger UI](https://petstore.swagger.io/)
- [OpenAPI Specification](https://petstore.swagger.io/v2/swagger.json)
- [Postman Collection](https://www.postman.com/collections/petstore)

---

**Версия документации:** 1.0.0  
**Последнее обновление:** 2024-12-24