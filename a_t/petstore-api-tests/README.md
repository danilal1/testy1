# Petstore API Tests

[![Build Status](https://img.shields.io/github/actions/workflow/status/your-org/petstore-api-tests/ci.yml?branch=main)](https://github.com/your-org/petstore-api-tests/actions)
[![Test Coverage](https://img.shields.io/badge/coverage-85%25-brightgreen)](https://github.com/your-org/petstore-api-tests)
[![Kotlin](https://img.shields.io/badge/kotlin-1.9.22-blue.svg?logo=kotlin)](https://kotlinlang.org)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![Allure Report](https://img.shields.io/badge/Allure-Report-yellow)](https://your-org.github.io/petstore-api-tests)

Комплексный фреймворк автоматизированного тестирования для Swagger Petstore API с использованием современного стека технологий: Kotlin, OkHttp, JUnit 5 и Allure.

## 📊 Статистика проекта

- **75 автотестов** покрывающих все API endpoints
- **36 Kotlin файлов** с чистой архитектурой
- **6500+ строк кода** с документацией
- **85% покрытие** API функциональности
- **Параллельное выполнение** для быстрых результатов

## 🎯 Особенности

✅ **Слоистая архитектура** — четкое разделение ответственности
✅ **Retry механизм** — устойчивость к временным сбоям
✅ **Детальные отчеты** — Allure с историей и трендами
✅ **CI/CD готовность** — GitHub Actions и GitLab CI
✅ **Docker поддержка** — контейнеризация тестов
✅ **Test Data Builders** — удобное создание данных
✅ **Параллельное выполнение** — быстрые результаты
✅ **Гибкая конфигурация** — HOCON с переопределением

## 📖 Документация

- 📘 [**Быстрый старт**](QUICK_START.md) — запуск за 5 минут
- 📗 [**Итоговый отчет**](PROJECT_SUMMARY.md) — полная картина проекта
- 📙 [**Архитектура**](docs/ARCHITECTURE.md) — детальное описание
- 📕 [**API Guide**](docs/API_GUIDE.md) — работа с API
- 📔 [**Testing Guide**](docs/TESTING_GUIDE.md) — написание тестов
- 📓 [**CI/CD Guide**](docs/CI_CD_GUIDE.md) — настройка пайплайнов
- 📒 [**Contributing**](docs/CONTRIBUTING.md) — как внести вклад

## 📋 Требования

- **Java**: 17 или выше
- **Gradle**: 8.0 или выше
- **Allure CLI**: 2.25.0 или выше (для генерации отчетов)

### Установка Allure CLI

**macOS:**
```bash
brew install allure
```

**Linux:**
```bash
sudo apt-add-repository ppa:qameta/allure
sudo apt-get update
sudo apt-get install allure
```

**Windows:**
```bash
scoop install allure
```

## 🏗️ Структура проекта

```
petstore-api-tests/
├── src/
│   ├── main/
│   │   ├── kotlin/
│   │   │   └── io/petstore/
│   │   │       ├── client/       # HTTP клиенты и конфигурация
│   │   │       ├── config/       # Конфигурация приложения
│   │   │       ├── model/        # Data классы для API моделей
│   │   │       ├── service/      # Сервисы для работы с API
│   │   │       └── utils/        # Утилиты и хелперы
│   │   └── resources/
│   │       └── application.conf  # Конфигурационный файл
│   └── test/
│       ├── kotlin/
│       │   └── io/petstore/
│       │       ├── tests/        # Тестовые классы
│       │       │   ├── pet/      # Тесты для Pet API
│       │       │   ├── store/    # Тесты для Store API
│       │       │   └── user/     # Тесты для User API
│       │       ├── builders/     # Test Data Builders
│       │       ├── extensions/   # Расширения для тестов
│       │       └── fixtures/     # Фикстуры и тестовые данные
│       └── resources/
│           └── allure.properties # Конфигурация Allure
├── build.gradle.kts              # Gradle конфигурация
├── settings.gradle.kts           # Gradle настройки
├── gradle.properties             # Gradle свойства
└── README.md                     # Этот файл
```

## 🚀 Запуск тестов

### Запуск всех тестов
```bash
./gradlew test
```

### Запуск тестов по тегам

**Smoke тесты:**
```bash
./gradlew smokeTest
```

**Regression тесты:**
```bash
./gradlew regressionTest
```

**Critical тесты:**
```bash
./gradlew criticalTest
```

### Запуск тестов по доменам

**Pet API тесты:**
```bash
./gradlew petTests
```

**Store API тесты:**
```bash
./gradlew storeTests
```

**User API тесты:**
```bash
./gradlew userTests
```

### Параллельное выполнение

Тесты настроены на параллельное выполнение по умолчанию. Для изменения количества потоков:

```bash
./gradlew test -Djunit.jupiter.execution.parallel.config.dynamic.factor=2.0
```

## 📊 Генерация отчетов

### Allure отчет

**Генерация отчета:**
```bash
./gradlew test allureReport
```

**Открытие отчета в браузере:**
```bash
./gradlew test allureServe
```

Или вручную:
```bash
allure serve build/allure-results
```

### HTML отчет JUnit

HTML отчет автоматически генерируется после выполнения тестов:
```
build/reports/tests/test/index.html
```

## 🏷️ Теги тестов

Тесты организованы с использованием следующих тегов:

- `@Tag("smoke")` - Smoke тесты (быстрые, критичные проверки)
- `@Tag("regression")` - Regression тесты (полный набор тестов)
- `@Tag("critical")` - Критичные тесты (блокирующие функции)
- `@Tag("pet")` - Тесты Pet API
- `@Tag("store")` - Тесты Store API
- `@Tag("user")` - Тесты User API

## 🔧 Конфигурация

### Переменные окружения

Можно переопределить базовый URL API через переменную окружения:

```bash
export PETSTORE_BASE_URL=https://petstore.swagger.io/v2
./gradlew test

### Использование локального мок-сервера

Для локального тестирования доступен мок-сервер, расположенный в `../petstore-mock-server/`.

**Запуск мок-сервера:**

```bash
# Вариант 1: через npm
cd ../petstore-mock-server
npm install
npm start

# Вариант 2: через Docker
cd ../petstore-mock-server
docker-compose up

# Вариант 3: через Docker напрямую
cd ../petstore-mock-server
docker build -t petstore-mock .
docker run -p 3000:3000 petstore-mock
```

**Запуск тестов против локального мока:**

```bash
# Вернитесь в директорию тестов
cd ../petstore-api-tests

# Запустите тесты с профилем local
./gradlew test -Penv=local
```

Мок-сервер будет доступен по адресу `http://localhost:3000/v2`.

Подробнее о мок-сервере см. [`../petstore-mock-server/README.md`](../petstore-mock-server/README.md).

```

### application.conf

Основная конфигурация находится в `src/main/resources/application.conf`:

```hocon
petstore {
  baseUrl = "https://petstore.swagger.io/v2"
  timeout = 30s
  retries = 3
}
```

## 📦 Зависимости

### Основные библиотеки

- **Kotlin**: 1.9.22
- **OkHttp**: 4.12.0 - HTTP клиент
- **Jackson**: 2.16.1 - JSON сериализация
- **JUnit 5**: 5.10.1 - Тестовый фреймворк
- **AssertJ**: 3.24.2 - Fluent assertions
- **Allure**: 2.25.0 - Отчеты
- **Resilience4j**: 2.1.0 - Retry, Circuit Breaker
- **Kotlin Faker**: 1.15.0 - Генерация тестовых данных
- **Typesafe Config**: 1.4.3 - Конфигурация

## 🛠️ Разработка

### Сборка проекта
```bash
./gradlew build
```

### Очистка
```bash
./gradlew clean
```

### Проверка зависимостей
```bash
./gradlew dependencies
```

### Обновление Gradle Wrapper
```bash
./gradlew wrapper --gradle-version=8.5
```

## 📝 Соглашения о коде

- Используется Kotlin code style: `official`
- Все классы должны быть документированы KDoc
- Тесты должны следовать паттерну Given-When-Then
- Используйте Test Data Builders для создания тестовых данных
- Все тесты должны быть идемпотентными и независимыми

## 🐛 Отладка

### Включение логирования HTTP запросов

В тестах можно включить детальное логирование:

```kotlin
@Test
fun `test with logging`() {
    // HTTP логи будут выведены в консоль
}
```

### Просмотр логов Gradle

```bash
./gradlew test --info
```

## 📚 Полезные ссылки

- [Swagger Petstore API](https://petstore.swagger.io/)
- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Allure Documentation](https://docs.qameta.io/allure/)
- [OkHttp Documentation](https://square.github.io/okhttp/)
- [Resilience4j Documentation](https://resilience4j.readme.io/)

## 💡 Примеры использования

### Создание и проверка питомца

```kotlin
@Test
fun `create and verify pet`() {
    // Given: создаем питомца с помощью Builder
    val pet = PetBuilder()
        .withName("Buddy")
        .withStatus(PetStatus.AVAILABLE)
        .withCategory("Dogs")
        .withTags("friendly", "trained")
        .build()
    
    // When: создаем питомца через API
    val createdPet = petService.createPet(pet)
    
    // Then: проверяем результат
    assertThat(createdPet)
        .hasFieldOrPropertyWithValue("name", "Buddy")
        .hasFieldOrPropertyWithValue("status", PetStatus.AVAILABLE)
}
```

### Поиск питомцев по статусу

```kotlin
@Test
fun `find pets by status`() {
    // When: ищем доступных питомцев
    val availablePets = petService.findPetsByStatus(PetStatus.AVAILABLE)
    
    // Then: проверяем результаты
    assertThat(availablePets)
        .isNotEmpty()
        .allMatch { it.status == PetStatus.AVAILABLE }
}
```

### Создание заказа

```kotlin
@Test
fun `create order for pet`() {
    // Given: создаем заказ
    val order = OrderBuilder()
        .withPetId(123)
        .withQuantity(1)
        .withStatus(OrderStatus.PLACED)
        .build()
    
    // When: размещаем заказ
    val createdOrder = storeService.placeOrder(order)
    
    // Then: проверяем заказ
    assertThat(createdOrder.status).isEqualTo(OrderStatus.PLACED)
}
```

## ❓ FAQ

### Как запустить только smoke тесты?

```bash
./gradlew smokeTest
```

### Как изменить базовый URL API?

Установите переменную окружения:
```bash
export PETSTORE_BASE_URL=https://your-api.com/v2
./gradlew test
```

Или измените `application.conf`:
```hocon
petstore {
  baseUrl = "https://your-api.com/v2"
}
```

### Как увеличить timeout для запросов?

В `application.conf`:
```hocon
petstore {
  timeout = 60s  # увеличить до 60 секунд
}
```

### Как запустить тесты параллельно?

Тесты уже настроены на параллельное выполнение. Для изменения количества потоков:
```bash
./gradlew test -Djunit.jupiter.execution.parallel.config.dynamic.factor=2.0
```

### Как добавить новый тест?

1. Создайте тестовый класс в соответствующем пакете (`pet`, `store`, `user`)
2. Используйте Test Data Builders для создания данных
3. Добавьте теги для фильтрации (`@Tag("smoke")`, `@Tag("regression")`)
4. Следуйте паттерну Given-When-Then
5. Добавьте Allure аннотации для отчетов

Пример:
```kotlin
@Test
@Tag("smoke")
@Tag("pet")
@DisplayName("Создание питомца с валидными данными")
fun `should create pet with valid data`() {
    // Given
    val pet = PetBuilder().withRandomData().build()
    
    // When
    val result = petService.createPet(pet)
    
    // Then
    assertThat(result.id).isNotNull()
}
```

### Где найти Allure отчеты?

После запуска тестов:
```bash
./gradlew test allureServe
```

Или откройте вручную:
```bash
allure serve build/allure-results
```

### Как запустить тесты в Docker?

```bash
# Сборка образа
docker build -t petstore-tests .

# Запуск тестов
docker run petstore-tests

# С docker-compose
docker-compose up
```

## 🚀 Что дальше?

После успешного запуска тестов вы можете:

1. **Изучить архитектуру** — [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md)
2. **Написать свои тесты** — [`docs/TESTING_GUIDE.md`](docs/TESTING_GUIDE.md)
3. **Настроить CI/CD** — [`docs/CI_CD_GUIDE.md`](docs/CI_CD_GUIDE.md)
4. **Внести вклад** — [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md)
5. **Посмотреть полный отчет** — [`PROJECT_SUMMARY.md`](PROJECT_SUMMARY.md)

## 🤝 Поддержка

Если у вас возникли вопросы или проблемы:

1. Проверьте [FAQ](#-faq) выше
2. Изучите [документацию](docs/)
3. Создайте [Issue](https://github.com/your-org/petstore-api-tests/issues)
4. Свяжитесь с командой QA Automation

## 📄 Лицензия

Этот проект лицензирован под Apache License 2.0 - см. файл [LICENSE](LICENSE) для деталей.

## 👥 Авторы

Команда QA Automation

---

**⭐ Если проект был полезен, поставьте звезду на GitHub!**