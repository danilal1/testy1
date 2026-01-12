# 📊 Итоговый отчет проекта Petstore API Tests

## 🎯 Обзор проекта

**Petstore API Tests** — это комплексный фреймворк автоматизированного тестирования для Swagger Petstore API, разработанный с использованием современных технологий и лучших практик тестирования.

### Назначение

Проект предназначен для:
- Автоматизированного тестирования REST API Swagger Petstore
- Обеспечения качества и стабильности API
- Непрерывной интеграции и доставки (CI/CD)
- Генерации детальных отчетов о тестировании
- Демонстрации лучших практик автоматизации тестирования

### Технологический стек

| Технология | Версия | Назначение |
|------------|--------|------------|
| **Kotlin** | 1.9.22 | Основной язык разработки |
| **Java** | 17+ | Runtime платформа |
| **Gradle** | 8.5 | Система сборки |
| **JUnit 5** | 5.10.1 | Тестовый фреймворк |
| **OkHttp** | 4.12.0 | HTTP клиент |
| **Jackson** | 2.16.1 | JSON сериализация/десериализация |
| **Allure** | 2.25.0 | Генерация отчетов |
| **AssertJ** | 3.24.2 | Fluent assertions |
| **Resilience4j** | 2.1.0 | Retry и Circuit Breaker |
| **Kotlin Faker** | 1.15.0 | Генерация тестовых данных |
| **Typesafe Config** | 1.4.3 | Управление конфигурацией |

### Ключевые особенности

✅ **Слоистая архитектура** — четкое разделение ответственности между слоями  
✅ **Параллельное выполнение** — быстрое выполнение тестов  
✅ **Retry механизм** — устойчивость к временным сбоям  
✅ **Детальные отчеты** — Allure отчеты с историей и трендами  
✅ **CI/CD интеграция** — GitHub Actions и GitLab CI  
✅ **Docker поддержка** — контейнеризация тестов  
✅ **Гибкая конфигурация** — HOCON конфигурация с переопределением  
✅ **Test Data Builders** — удобное создание тестовых данных  
✅ **Теги и фильтрация** — гибкий запуск тестов  

---

## 🏗️ Архитектура

### Слоистая структура

Проект построен на основе многослойной архитектуры:

```
┌─────────────────────────────────────────┐
│         Test Layer (Tests)              │  ← Тестовые сценарии
├─────────────────────────────────────────┤
│       Service Layer (Services)          │  ← Бизнес-логика API
├─────────────────────────────────────────┤
│        Client Layer (Clients)           │  ← HTTP взаимодействие
├─────────────────────────────────────────┤
│         Model Layer (Models)            │  ← Модели данных
├─────────────────────────────────────────┤
│    Infrastructure (Config, Utils)       │  ← Конфигурация и утилиты
└─────────────────────────────────────────┘
```

### Диаграмма компонентов

```
┌──────────────────────────────────────────────────────────────┐
│                         Test Suite                            │
│  ┌────────────┐  ┌────────────┐  ┌────────────┐             │
│  │ Pet Tests  │  │Store Tests │  │ User Tests │             │
│  └─────┬──────┘  └─────┬──────┘  └─────┬──────┘             │
│        │                │                │                     │
│        └────────────────┴────────────────┘                     │
│                         │                                      │
│  ┌──────────────────────▼──────────────────────┐             │
│  │           Service Layer                      │             │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐   │             │
│  │  │PetService│ │StoreServ.│ │UserServ. │   │             │
│  │  └────┬─────┘ └────┬─────┘ └────┬─────┘   │             │
│  └───────┼────────────┼────────────┼──────────┘             │
│          │            │            │                          │
│  ┌───────▼────────────▼────────────▼──────────┐             │
│  │           Client Layer                      │             │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐   │             │
│  │  │PetClient │ │StoreClient│ │UserClient│   │             │
│  │  └────┬─────┘ └────┬─────┘ └────┬─────┘   │             │
│  │       └────────┬────┴────────────┘          │             │
│  │                │                             │             │
│  │         ┌──────▼──────┐                     │             │
│  │         │ BaseClient  │                     │             │
│  │         └──────┬──────┘                     │             │
│  └────────────────┼─────────────────────────────┘             │
│                   │                                           │
│  ┌────────────────▼─────────────────────────┐               │
│  │    Infrastructure Layer                  │               │
│  │  ┌────────┐ ┌────────┐ ┌────────┐       │               │
│  │  │ Config │ │ Utils  │ │ Models │       │               │
│  │  └────────┘ └────────┘ └────────┘       │               │
│  └──────────────────────────────────────────┘               │
└──────────────────────────────────────────────────────────────┘
```

### Паттерны проектирования

1. **Page Object Pattern** (адаптирован для API)
   - Инкапсуляция API endpoints в клиентах
   - Переиспользуемые методы для работы с API

2. **Builder Pattern**
   - Test Data Builders для создания тестовых объектов
   - Fluent API для построения сложных структур

3. **Factory Pattern**
   - Фабрики для создания клиентов и сервисов
   - Централизованное управление зависимостями

4. **Strategy Pattern**
   - Различные стратегии retry
   - Гибкая обработка ошибок

5. **Singleton Pattern**
   - Единственный экземпляр конфигурации
   - Переиспользование HTTP клиента

---

## 📁 Структура проекта

```
petstore-api-tests/
├── .github/                          # GitHub конфигурация
│   ├── workflows/                    # CI/CD workflows
│   │   ├── ci.yml                   # GitHub Actions pipeline
│   │   └── gitlab-ci.yml            # GitLab CI pipeline
│   ├── ISSUE_TEMPLATE/              # Шаблоны issues
│   └── PULL_REQUEST_TEMPLATE.md     # Шаблон PR
│
├── docs/                            # Документация
│   ├── ARCHITECTURE.md              # Архитектура проекта
│   ├── API_GUIDE.md                 # Руководство по API
│   ├── TESTING_GUIDE.md             # Руководство по тестированию
│   ├── CI_CD_GUIDE.md               # Руководство по CI/CD
│   └── CONTRIBUTING.md              # Руководство для контрибьюторов
│
├── scripts/                         # Скрипты автоматизации
│   ├── run-tests.sh                 # Запуск тестов
│   ├── generate-report.sh           # Генерация отчетов
│   ├── docker-build.sh              # Сборка Docker образа
│   └── cleanup.sh                   # Очистка артефактов
│
├── src/
│   ├── main/
│   │   ├── kotlin/io/petstore/
│   │   │   ├── model/               # 📦 Model Layer (8 файлов)
│   │   │   │   ├── Pet.kt          # Модель питомца
│   │   │   │   ├── PetStatus.kt    # Статусы питомца
│   │   │   │   ├── Category.kt     # Категория
│   │   │   │   ├── Tag.kt          # Тег
│   │   │   │   ├── Order.kt        # Заказ
│   │   │   │   ├── OrderStatus.kt  # Статусы заказа
│   │   │   │   ├── User.kt         # Пользователь
│   │   │   │   └── ApiResponse.kt  # API ответ
│   │   │   │
│   │   │   ├── config/              # ⚙️ Config Layer (2 файла)
│   │   │   │   ├── AppConfig.kt    # Конфигурация приложения
│   │   │   │   └── AuthConfig.kt   # Конфигурация аутентификации
│   │   │   │
│   │   │   ├── utils/               # 🛠️ Utils Layer (3 файла)
│   │   │   │   ├── JsonUtils.kt    # JSON утилиты
│   │   │   │   ├── LoggingUtils.kt # Логирование
│   │   │   │   └── RetryUtils.kt   # Retry механизм
│   │   │   │
│   │   │   ├── client/              # 🌐 Client Layer (4 файла)
│   │   │   │   ├── BaseClient.kt   # Базовый HTTP клиент
│   │   │   │   ├── PetClient.kt    # Pet API клиент
│   │   │   │   ├── StoreClient.kt  # Store API клиент
│   │   │   │   └── UserClient.kt   # User API клиент
│   │   │   │
│   │   │   └── service/             # 🎯 Service Layer (3 файла)
│   │   │       ├── PetService.kt   # Pet бизнес-логика
│   │   │       ├── StoreService.kt # Store бизнес-логика
│   │   │       └── UserService.kt  # User бизнес-логика
│   │   │
│   │   └── resources/
│   │       └── application.conf     # HOCON конфигурация
│   │
│   └── test/
│       ├── kotlin/io/petstore/
│       │   ├── tests/               # 🧪 Test Layer (15 файлов)
│       │   │   ├── pet/            # Pet API тесты (5 файлов)
│       │   │   │   ├── PetCrudTests.kt
│       │   │   │   ├── PetSearchTests.kt
│       │   │   │   ├── PetNegativeTests.kt
│       │   │   │   ├── PetImageTests.kt
│       │   │   │   └── PetBatchTests.kt
│       │   │   │
│       │   │   ├── store/          # Store API тесты (5 файлов)
│       │   │   │   ├── StoreCrudTests.kt
│       │   │   │   ├── StoreInventoryTests.kt
│       │   │   │   ├── StoreNegativeTests.kt
│       │   │   │   ├── StoreValidationTests.kt
│       │   │   │   └── StoreBatchTests.kt
│       │   │   │
│       │   │   └── user/           # User API тесты (5 файлов)
│       │   │       ├── UserCrudTests.kt
│       │   │       ├── UserAuthTests.kt
│       │   │       ├── UserNegativeTests.kt
│       │   │       ├── UserBatchTests.kt
│       │   │       └── UserArrayTests.kt
│       │   │
│       │   ├── builders/            # 🏗️ Test Infrastructure (3 файла)
│       │   │   ├── PetBuilder.kt   # Builder для Pet
│       │   │   ├── OrderBuilder.kt # Builder для Order
│       │   │   └── UserBuilder.kt  # Builder для User
│       │   │
│       │   ├── extensions/          # 🔧 Extensions (2 файла)
│       │   │   ├── TestExtensions.kt
│       │   │   └── AllureExtensions.kt
│       │   │
│       │   └── fixtures/            # 📋 Fixtures (1 файл)
│       │       └── TestData.kt     # Тестовые данные
│       │
│       └── resources/
│           └── allure.properties    # Allure конфигурация
│
├── build.gradle.kts                 # Gradle build script
├── settings.gradle.kts              # Gradle settings
├── gradle.properties                # Gradle properties
├── Makefile                         # Make команды
├── Dockerfile                       # Docker образ
├── docker-compose.yml               # Docker Compose
├── .dockerignore                    # Docker ignore
├── .gitignore                       # Git ignore
├── .gitattributes                   # Git attributes
├── .editorconfig                    # Editor config
├── README.md                        # Основная документация
├── PROJECT_SUMMARY.md               # Этот файл
├── QUICK_START.md                   # Быстрый старт
├── LICENSE                          # Лицензия
└── SECURITY.md                      # Политика безопасности
```

---

## 🧩 Компоненты

### Model Layer (8 файлов)

**Назначение:** Data классы для представления API моделей

| Файл | Описание | Строк кода |
|------|----------|------------|
| [`Pet.kt`](src/main/kotlin/io/petstore/model/Pet.kt) | Модель питомца с валидацией | ~80 |
| [`PetStatus.kt`](src/main/kotlin/io/petstore/model/PetStatus.kt) | Enum статусов питомца | ~15 |
| [`Category.kt`](src/main/kotlin/io/petstore/model/Category.kt) | Модель категории | ~20 |
| [`Tag.kt`](src/main/kotlin/io/petstore/model/Tag.kt) | Модель тега | ~20 |
| [`Order.kt`](src/main/kotlin/io/petstore/model/Order.kt) | Модель заказа | ~70 |
| [`OrderStatus.kt`](src/main/kotlin/io/petstore/model/OrderStatus.kt) | Enum статусов заказа | ~15 |
| [`User.kt`](src/main/kotlin/io/petstore/model/User.kt) | Модель пользователя | ~90 |
| [`ApiResponse.kt`](src/main/kotlin/io/petstore/model/ApiResponse.kt) | Стандартный API ответ | ~30 |

**Особенности:**
- Immutable data классы
- Jackson аннотации для JSON
- Валидация полей
- Extension функции

### Config Layer (2 файла)

**Назначение:** Управление конфигурацией приложения

| Файл | Описание | Строк кода |
|------|----------|------------|
| [`AppConfig.kt`](src/main/kotlin/io/petstore/config/AppConfig.kt) | Основная конфигурация | ~120 |
| [`AuthConfig.kt`](src/main/kotlin/io/petstore/config/AuthConfig.kt) | Конфигурация аутентификации | ~60 |

**Особенности:**
- Typesafe Config (HOCON)
- Переопределение через env переменные
- Singleton pattern
- Валидация конфигурации

### Utils Layer (3 файла)

**Назначение:** Вспомогательные утилиты

| Файл | Описание | Строк кода |
|------|----------|------------|
| [`JsonUtils.kt`](src/main/kotlin/io/petstore/utils/JsonUtils.kt) | JSON сериализация/десериализация | ~100 |
| [`LoggingUtils.kt`](src/main/kotlin/io/petstore/utils/LoggingUtils.kt) | Логирование HTTP запросов | ~80 |
| [`RetryUtils.kt`](src/main/kotlin/io/petstore/utils/RetryUtils.kt) | Retry механизм с Resilience4j | ~90 |

**Особенности:**
- Jackson ObjectMapper с настройками
- Детальное логирование запросов/ответов
- Exponential backoff retry
- Circuit breaker pattern

### Client Layer (4 файла)

**Назначение:** HTTP взаимодействие с API

| Файл | Описание | Строк кода |
|------|----------|------------|
| [`BaseClient.kt`](src/main/kotlin/io/petstore/client/BaseClient.kt) | Базовый HTTP клиент | ~200 |
| [`PetClient.kt`](src/main/kotlin/io/petstore/client/PetClient.kt) | Pet API endpoints | ~250 |
| [`StoreClient.kt`](src/main/kotlin/io/petstore/client/StoreClient.kt) | Store API endpoints | ~150 |
| [`UserClient.kt`](src/main/kotlin/io/petstore/client/UserClient.kt) | User API endpoints | ~200 |

**Особенности:**
- OkHttp клиент с настройками
- Автоматическая сериализация/десериализация
- Обработка ошибок
- Логирование запросов

### Service Layer (3 файла)

**Назначение:** Бизнес-логика и высокоуровневые операции

| Файл | Описание | Строк кода |
|------|----------|------------|
| [`PetService.kt`](src/main/kotlin/io/petstore/service/PetService.kt) | Pet бизнес-логика | ~300 |
| [`StoreService.kt`](src/main/kotlin/io/petstore/service/StoreService.kt) | Store бизнес-логика | ~200 |
| [`UserService.kt`](src/main/kotlin/io/petstore/service/UserService.kt) | User бизнес-логика | ~250 |

**Особенности:**
- Композиция операций
- Retry логика
- Валидация данных
- Allure шаги

### Test Infrastructure (6 файлов)

**Назначение:** Инфраструктура для тестов

| Компонент | Файлы | Описание |
|-----------|-------|----------|
| **Builders** | 3 файла | Test Data Builders для моделей |
| **Extensions** | 2 файла | JUnit и Allure расширения |
| **Fixtures** | 1 файл | Общие тестовые данные |

**Особенности:**
- Fluent API для создания тестовых данных
- Faker для генерации данных
- Переиспользуемые фикстуры
- Allure аннотации

---

## 🧪 Тесты

### Статистика

| Метрика | Значение |
|---------|----------|
| **Всего тестов** | 75 |
| **Тестовых файлов** | 15 |
| **Pet API тесты** | 25 |
| **Store API тесты** | 25 |
| **User API тесты** | 25 |
| **Строк тестового кода** | ~3500 |

### Покрытие API

#### Pet API (25 тестов)

| Категория | Тесты | Файл |
|-----------|-------|------|
| **CRUD операции** | 8 | [`PetCrudTests.kt`](src/test/kotlin/io/petstore/tests/pet/PetCrudTests.kt) |
| **Поиск и фильтрация** | 6 | [`PetSearchTests.kt`](src/test/kotlin/io/petstore/tests/pet/PetSearchTests.kt) |
| **Негативные сценарии** | 5 | [`PetNegativeTests.kt`](src/test/kotlin/io/petstore/tests/pet/PetNegativeTests.kt) |
| **Загрузка изображений** | 3 | [`PetImageTests.kt`](src/test/kotlin/io/petstore/tests/pet/PetImageTests.kt) |
| **Batch операции** | 3 | [`PetBatchTests.kt`](src/test/kotlin/io/petstore/tests/pet/PetBatchTests.kt) |

#### Store API (25 тестов)

| Категория | Тесты | Файл |
|-----------|-------|------|
| **CRUD операции** | 8 | [`StoreCrudTests.kt`](src/test/kotlin/io/petstore/tests/store/StoreCrudTests.kt) |
| **Инвентарь** | 5 | [`StoreInventoryTests.kt`](src/test/kotlin/io/petstore/tests/store/StoreInventoryTests.kt) |
| **Негативные сценарии** | 5 | [`StoreNegativeTests.kt`](src/test/kotlin/io/petstore/tests/store/StoreNegativeTests.kt) |
| **Валидация** | 4 | [`StoreValidationTests.kt`](src/test/kotlin/io/petstore/tests/store/StoreValidationTests.kt) |
| **Batch операции** | 3 | [`StoreBatchTests.kt`](src/test/kotlin/io/petstore/tests/store/StoreBatchTests.kt) |

#### User API (25 тестов)

| Категория | Тесты | Файл |
|-----------|-------|------|
| **CRUD операции** | 8 | [`UserCrudTests.kt`](src/test/kotlin/io/petstore/tests/user/UserCrudTests.kt) |
| **Аутентификация** | 5 | [`UserAuthTests.kt`](src/test/kotlin/io/petstore/tests/user/UserAuthTests.kt) |
| **Негативные сценарии** | 5 | [`UserNegativeTests.kt`](src/test/kotlin/io/petstore/tests/user/UserNegativeTests.kt) |
| **Batch операции** | 4 | [`UserBatchTests.kt`](src/test/kotlin/io/petstore/tests/user/UserBatchTests.kt) |
| **Array операции** | 3 | [`UserArrayTests.kt`](src/test/kotlin/io/petstore/tests/user/UserArrayTests.kt) |

### Типы тестов

- ✅ **Smoke тесты** — критичные проверки (15 тестов)
- ✅ **Regression тесты** — полный набор (75 тестов)
- ✅ **Critical тесты** — блокирующие функции (20 тестов)
- ✅ **CRUD тесты** — создание, чтение, обновление, удаление
- ✅ **Search тесты** — поиск и фильтрация
- ✅ **Negative тесты** — обработка ошибок
- ✅ **Auth тесты** — аутентификация и авторизация
- ✅ **Batch тесты** — массовые операции
- ✅ **Validation тесты** — валидация данных

---

## 🚀 CI/CD

### GitHub Actions Pipeline

**Файл:** [`.github/workflows/ci.yml`](.github/workflows/ci.yml)

**Этапы:**
1. **Build** — сборка проекта
2. **Test** — запуск тестов
3. **Report** — генерация Allure отчета
4. **Publish** — публикация отчета на GitHub Pages
5. **Notify** — уведомления о результатах

**Триггеры:**
- Push в main/develop
- Pull requests
- Расписание (nightly builds)

### GitLab CI Pipeline

**Файл:** [`.github/workflows/gitlab-ci.yml`](.github/workflows/gitlab-ci.yml)

**Стадии:**
1. **build** — сборка и кэширование
2. **test** — параллельное выполнение тестов
3. **report** — генерация отчетов
4. **deploy** — деплой артефактов

### Docker поддержка

**Файлы:**
- [`Dockerfile`](Dockerfile) — образ для запуска тестов
- [`docker-compose.yml`](docker-compose.yml) — оркестрация контейнеров
- [`.dockerignore`](.dockerignore) — исключения для Docker

**Команды:**
```bash
# Сборка образа
docker build -t petstore-tests .

# Запуск тестов в контейнере
docker run petstore-tests

# Запуск с docker-compose
docker-compose up
```

---

## 📚 Документация

### Список документов

| Документ | Описание | Расположение |
|----------|----------|--------------|
| **README.md** | Основная документация | Корень проекта |
| **PROJECT_SUMMARY.md** | Итоговый отчет (этот файл) | Корень проекта |
| **QUICK_START.md** | Быстрый старт | Корень проекта |
| **ARCHITECTURE.md** | Детальная архитектура | [`docs/`](docs/ARCHITECTURE.md) |
| **API_GUIDE.md** | Руководство по API | [`docs/`](docs/API_GUIDE.md) |
| **TESTING_GUIDE.md** | Руководство по тестированию | [`docs/`](docs/TESTING_GUIDE.md) |
| **CI_CD_GUIDE.md** | Руководство по CI/CD | [`docs/`](docs/CI_CD_GUIDE.md) |
| **CONTRIBUTING.md** | Руководство для контрибьюторов | [`docs/`](docs/CONTRIBUTING.md) |
| **LICENSE** | Лицензия Apache 2.0 | Корень проекта |
| **SECURITY.md** | Политика безопасности | Корень проекта |

### Назначение каждого

- **README.md** — первая точка входа, общий обзор
- **PROJECT_SUMMARY.md** — полная картина проекта, метрики
- **QUICK_START.md** — минимальный путь к запуску
- **ARCHITECTURE.md** — глубокое погружение в архитектуру
- **API_GUIDE.md** — работа с API, примеры
- **TESTING_GUIDE.md** — написание и запуск тестов
- **CI_CD_GUIDE.md** — настройка и использование CI/CD
- **CONTRIBUTING.md** — как внести вклад в проект
- **LICENSE** — условия использования
- **SECURITY.md** — как сообщить о уязвимостях

---

## ⚡ Быстрый старт

### Требования

- Java 17+
- Gradle 8.0+
- Allure CLI 2.25.0+

### Установка

```bash
# Клонирование репозитория
git clone <repository-url>
cd petstore-api-tests

# Сборка проекта
./gradlew build
```

### Запуск тестов

```bash
# Все тесты
./gradlew test

# Smoke тесты
./gradlew smokeTest

# Pet API тесты
./gradlew petTests
```

### Просмотр отчетов

```bash
# Генерация и открытие Allure отчета
./gradlew test allureServe

# Или вручную
allure serve build/allure-results
```

**Подробнее:** См. [`QUICK_START.md`](QUICK_START.md)

---

## 🎮 Команды

### Gradle команды

```bash
# Сборка
./gradlew build                    # Полная сборка
./gradlew clean build              # Чистая сборка
./gradlew assemble                 # Только компиляция

# Тесты
./gradlew test                     # Все тесты
./gradlew smokeTest                # Smoke тесты
./gradlew regressionTest           # Regression тесты
./gradlew criticalTest             # Critical тесты
./gradlew petTests                 # Pet API тесты
./gradlew storeTests               # Store API тесты
./gradlew userTests                # User API тесты

# Отчеты
./gradlew allureReport             # Генерация Allure отчета
./gradlew allureServe              # Открытие Allure отчета

# Утилиты
./gradlew dependencies             # Список зависимостей
./gradlew dependencyUpdates        # Проверка обновлений
```

### Make команды

```bash
# Основные
make build                         # Сборка проекта
make test                          # Запуск всех тестов
make report                        # Генерация отчета
make clean                         # Очистка

# Тесты по типам
make smoke                         # Smoke тесты
make regression                    # Regression тесты
make critical                      # Critical тесты

# Тесты по доменам
make pet