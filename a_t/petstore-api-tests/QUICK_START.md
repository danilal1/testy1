# ⚡ Быстрый старт

Это руководство поможет вам запустить тесты Petstore API за 5 минут.

## 📋 Минимальные требования

Убедитесь, что у вас установлено:

- ☑️ **Java 17+** — проверьте: `java -version`
- ☑️ **Gradle** — проверьте: `gradle --version`
- ☑️ **Git** — проверьте: `git --version`
- ☑️ **Node.js 18+** (для локального мок-сервера) — проверьте: `node --version`

## 🌐 Окружения для тестирования

Проект поддерживает тестирование на разных окружениях:

- **По умолчанию** — реальный Petstore API (https://petstore.swagger.io/v2)
- **Локальное** (`-Denv=local`) — локальный мок-сервер (http://localhost:3000)
- **Staging** (`-Denv=staging`) — staging окружение
- **Production** (`-Denv=production`) — production окружение

## 🚀 Быстрый запуск (реальный API)

### Шаг 1: Клонирование репозитория

```bash
git clone <repository-url>
cd petstore-api-tests
```

### Шаг 2: Запуск тестов

```bash
gradle test
```

### Шаг 3: Просмотр результатов

Откройте HTML отчет в браузере:
```bash
open build/reports/tests/test/index.html
```

Или на Linux:
```bash
xdg-open build/reports/tests/test/index.html
```

На Windows:
```bash
start build/reports/tests/test/index.html
```

## 🏠 Запуск с локальным мок-сервером

Для локального тестирования необходимо запустить мок-сервер:

### Терминал 1: Запуск мок-сервера

```bash
cd ../petstore-mock-server
npm install
npm start
```

Мок-сервер запустится на http://localhost:3000

### Терминал 2: Запуск тестов

```bash
cd petstore-api-tests
gradle test -Denv=local
```

> **Важно:** Параметр `-Denv=local` обязателен для работы с локальным мок-сервером!

## 🎯 Примеры команд запуска

### Запуск против реального API (по умолчанию)

```bash
# Все тесты
gradle test

# Smoke тесты (быстрые, критичные)
gradle smokeTest

# Regression тесты
gradle regressionTest

# Critical тесты
gradle criticalTest
```

### Запуск против локального мок-сервера

```bash
# Все тесты
gradle test -Denv=local

# Smoke тесты
gradle smokeTest -Denv=local

# Regression тесты
gradle regressionTest -Denv=local
```

### Запуск тестов по доменам

```bash
# Тесты Pet API
gradle petTests -Denv=local

# Тесты Store API
gradle storeTests -Denv=local

# Тесты User API
gradle userTests -Denv=local
```

### Запуск на других окружениях

```bash
# Staging окружение
gradle test -Denv=staging

# Production окружение
gradle test -Denv=production
```

## 📊 Просмотр Allure отчетов

Для более детальных отчетов с историей и трендами:

### Установка Allure CLI (опционально)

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

### Генерация и просмотр Allure отчета

```bash
# Против реального API
gradle test allureServe

# Против локального мока
gradle test -Denv=local allureServe
```

Эта команда:
1. Запустит все тесты
2. Сгенерирует Allure отчет
3. Автоматически откроет его в браузере

## 🐳 Запуск в Docker (опционально)

Если у вас установлен Docker:

```bash
# Сборка образа
docker build -t petstore-tests .

# Запуск тестов
docker run petstore-tests

# Или с docker-compose
docker-compose up
```

## 🔧 Настройка (опционально)

### Изменение базового URL API

Если нужно протестировать другой экземпляр API:

```bash
export PETSTORE_BASE_URL=https://your-api.com/v2
gradle test
```

### Изменение количества параллельных потоков

```bash
gradle test -Djunit.jupiter.execution.parallel.config.dynamic.factor=2.0
```

### Комбинирование параметров

```bash
# Локальный мок с параллельным выполнением
gradle test -Denv=local -Djunit.jupiter.execution.parallel.config.dynamic.factor=2.0

# Staging с Allure отчетом
gradle test -Denv=staging allureServe
```

## ✅ Проверка установки

Убедитесь, что все работает:

```bash
# Проверка Java
java -version
# Должно показать: java version "17" или выше

# Проверка Gradle
gradle --version
# Должно показать: Gradle 8.5 или выше

# Проверка Node.js (для мок-сервера)
node --version
# Должно показать: v18.0.0 или выше

# Запуск smoke тестов против реального API
gradle smokeTest
# Должно пройти успешно
```

## 🎓 Следующие шаги

Теперь, когда тесты запущены, вы можете:

1. **📖 Изучить полную документацию**
   - [`README.md`](README.md) — основная документация
   - [`PROJECT_SUMMARY.md`](PROJECT_SUMMARY.md) — полный обзор проекта

2. **🏗️ Понять архитектуру**
   - [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — детальная архитектура
   - [`docs/API_GUIDE.md`](docs/API_GUIDE.md) — работа с API

3. **✍️ Написать свои тесты**
   - [`docs/TESTING_GUIDE.md`](docs/TESTING_GUIDE.md) — руководство по тестированию
   - Изучите существующие тесты в `src/test/kotlin/io/petstore/tests/`

4. **🔄 Настроить CI/CD**
   - [`docs/CI_CD_GUIDE.md`](docs/CI_CD_GUIDE.md) — настройка пайплайнов
   - `.github/workflows/ci.yml` — GitHub Actions
   - `.github/workflows/gitlab-ci.yml` — GitLab CI

5. **🤝 Внести вклад**
   - [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md) — руководство для контрибьюторов

## 🆘 Возникли проблемы?

### Ошибка: "Java version is too old"

Установите Java 17 или выше:
- **macOS:** `brew install openjdk@17`
- **Linux:** `sudo apt install openjdk-17-jdk`
- **Windows:** Скачайте с [adoptium.net](https://adoptium.net/)

### Ошибка: "Connection refused"

**Для реального API:**
```bash
curl https://petstore.swagger.io/v2/pet/1
```
Если не работает, API временно недоступен. Попробуйте позже или используйте локальный мок.

**Для локального мока:**
1. Убедитесь, что мок-сервер запущен: `cd ../petstore-mock-server && npm start`
2. Проверьте доступность: `curl http://localhost:3000/pet/1`
3. Используйте параметр `-Denv=local` при запуске тестов

### Ошибка: "Gradle not found"

Установите Gradle:
- **macOS:** `brew install gradle`
- **Linux:** `sudo apt install gradle`
- **Windows:** Скачайте с [gradle.org](https://gradle.org/install/)

### Тесты падают

1. **Проверьте окружение:**
   - Для реального API: проверьте подключение к интернету
   - Для локального мока: убедитесь, что мок-сервер запущен

2. **Проверьте параметры:**
   - Используете `-Denv=local`? Мок-сервер должен быть запущен
   - Без параметров? Проверьте доступность реального API

3. **Запустите smoke тесты:**
   ```bash
   gradle smokeTest
   # или
   gradle smokeTest -Denv=local
   ```

4. **Проверьте логи:** `build/reports/tests/test/`

### Нужна помощь?

- 📖 Проверьте [FAQ в README](README.md#-faq)
- 🐛 Создайте [Issue на GitHub](https://github.com/your-org/petstore-api-tests/issues)
- 💬 Свяжитесь с командой QA Automation

## 📈 Что дальше?

После успешного запуска:

```bash
# Запустите все типы тестов
gradle test                    # Все тесты (реальный API)
gradle test -Denv=local        # Все тесты (локальный мок)
gradle smokeTest               # Smoke тесты
gradle regressionTest          # Regression тесты
gradle criticalTest            # Critical тесты

# Запустите тесты по доменам
gradle petTests -Denv=local    # Pet API тесты
gradle storeTests -Denv=local  # Store API тесты
gradle userTests -Denv=local   # User API тесты

# Изучите отчеты
gradle test allureServe        # Allure отчет (реальный API)
gradle test -Denv=local allureServe  # Allure отчет (локальный мок)

# Запустите в Docker
docker-compose up              # Docker окружение
```

---

**🎉 Поздравляем! Вы успешно запустили тесты Petstore API!**

Теперь изучите [полную документацию](README.md) для более глубокого понимания проекта.