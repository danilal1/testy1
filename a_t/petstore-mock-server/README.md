# Petstore Mock API Server

Простой мок-сервер для локального тестирования Petstore API.

## Описание

Это легковесный Node.js Express сервер, который эмулирует базовые эндпоинты Petstore API. Данные хранятся в памяти (in-memory), что делает его идеальным для локального тестирования и разработки.

## Требования

- Node.js 14+ (или Docker)
- npm или yarn

## Установка и запуск

### Вариант 1: Запуск через npm

1. Установите зависимости:
```bash
cd petstore-mock-server
npm install
```

2. Запустите сервер:
```bash
npm start
```

3. Для разработки с автоперезагрузкой:
```bash
npm run dev
```

Сервер будет доступен по адресу: `http://localhost:3000`

### Вариант 2: Запуск через Docker

1. Соберите образ:
```bash
docker build -t petstore-mock-server .
```

2. Запустите контейнер:
```bash
docker run -p 3000:3000 petstore-mock-server
```

### Вариант 3: Запуск через Docker Compose

```bash
docker-compose up
```

Для запуска в фоновом режиме:
```bash
docker-compose up -d
```

Остановка:
```bash
docker-compose down
```

## API Endpoints

Базовый URL: `http://localhost:3000/v2`

### Pet Endpoints

| Метод | Путь | Описание |
|-------|------|----------|
| POST | `/v2/pet` | Создать нового питомца |
| GET | `/v2/pet/:petId` | Получить питомца по ID |
| PUT | `/v2/pet` | Обновить существующего питомца |
| DELETE | `/v2/pet/:petId` | Удалить питомца |
| GET | `/v2/pet/findByStatus` | Найти питомцев по статусу |
| GET | `/v2/pet/findByTags` | Найти питомцев по тегам |
| POST | `/v2/pet/:petId` | Обновить питомца (form data) |
| POST | `/v2/pet/:petId/uploadImage` | Загрузить изображение (заглушка) |

### Store Endpoints

| Метод | Путь | Описание |
|-------|------|----------|
| GET | `/v2/store/inventory` | Получить инвентарь |
| POST | `/v2/store/order` | Создать заказ |
| GET | `/v2/store/order/:orderId` | Получить заказ по ID |
| DELETE | `/v2/store/order/:orderId` | Удалить заказ |

### User Endpoints

| Метод | Путь | Описание |
|-------|------|----------|
| POST | `/v2/user` | Создать пользователя |
| GET | `/v2/user/:username` | Получить пользователя |
| PUT | `/v2/user/:username` | Обновить пользователя |
| DELETE | `/v2/user/:username` | Удалить пользователя |
| GET | `/v2/user/login` | Войти в систему |
| GET | `/v2/user/logout` | Выйти из системы |
| POST | `/v2/user/createWithArray` | Создать пользователей массивом |
| POST | `/v2/user/createWithList` | Создать пользователей списком |

## Примеры запросов

### Создать питомца

```bash
curl -X POST http://localhost:3000/v2/pet \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Buddy",
    "photoUrls": ["https://example.com/buddy.jpg"],
    "status": "available",
    "category": {"id": 1, "name": "Dogs"},
    "tags": [{"id": 1, "name": "friendly"}]
  }'
```

### Получить питомца по ID

```bash
curl http://localhost:3000/v2/pet/1
```

### Найти питомцев по статусу

```bash
curl "http://localhost:3000/v2/pet/findByStatus?status=available"
```

### Создать заказ

```bash
curl -X POST http://localhost:3000/v2/store/order \
  -H "Content-Type: application/json" \
  -d '{
    "petId": 1,
    "quantity": 1,
    "status": "placed"
  }'
```

### Создать пользователя

```bash
curl -X POST http://localhost:3000/v2/user \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "password": "password123",
    "phone": "1234567890"
  }'
```

### Войти в систему

```bash
curl "http://localhost:3000/v2/user/login?username=testuser&password=password123"
```

## Тестовые данные

При запуске сервер автоматически создает тестовые данные:

- **Питомец**: ID=1, name="Doggie", status="available"
- **Пользователь**: username="testuser", password="password123"
- **Заказ**: ID=1, petId=1, status="placed"

## Особенности

- ✅ In-memory хранилище (данные теряются при перезапуске)
- ✅ CORS включен для всех origins
- ✅ Логирование всех запросов в консоль
- ✅ Базовая валидация входных данных
- ✅ Правильные HTTP коды ответов
- ✅ Автоинкремент ID для новых сущностей
- ⚠️ Без аутентификации (заглушки)
- ⚠️ Без персистентного хранилища
- ⚠️ Загрузка изображений - заглушка

## Health Check

Проверить работоспособность сервера:

```bash
curl http://localhost:3000/health
```

## Структура проекта

```
petstore-mock-server/
├── package.json          # Зависимости и скрипты
├── server.js             # Основной файл сервера
├── routes/               # Роуты API
│   ├── pets.js          # Эндпоинты для питомцев
│   ├── store.js         # Эндпоинты для магазина
│   └── users.js         # Эндпоинты для пользователей
├── data/                 # Хранилище данных
│   └── storage.js       # In-memory storage
├── README.md            # Документация
├── Dockerfile           # Docker образ
└── docker-compose.yml   # Docker Compose конфигурация
```

## Использование с тестами

Для использования мок-сервера с тестами из `petstore-api-tests`:

1. Запустите мок-сервер:
```bash
cd petstore-mock-server
npm start
```

2. В другом терминале запустите тесты с профилем `local`:
```bash
cd petstore-api-tests
./gradlew test -Penv=local
```

## Переменные окружения

- `PORT` - порт сервера (по умолчанию: 3000)

Пример:
```bash
PORT=8080 npm start
```

## Лицензия

MIT