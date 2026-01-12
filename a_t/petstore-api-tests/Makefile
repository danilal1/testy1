.PHONY: help build test smoke regression critical clean report serve docker-build docker-test docker-clean setup install lint format check

# Цвета для вывода
GREEN  := \033[0;32m
YELLOW := \033[0;33m
RED    := \033[0;31m
NC     := \033[0m # No Color

# Переменные
GRADLE := ./gradlew
DOCKER := docker
DOCKER_COMPOSE := docker-compose
ALLURE := allure

# Помощь (по умолчанию)
help:
	@echo "$(GREEN)Petstore API Tests - Makefile Commands$(NC)"
	@echo ""
	@echo "$(YELLOW)Основные команды:$(NC)"
	@echo "  make build              - Собрать проект"
	@echo "  make test               - Запустить все тесты"
	@echo "  make smoke              - Запустить smoke тесты"
	@echo "  make regression         - Запустить regression тесты"
	@echo "  make critical           - Запустить critical тесты"
	@echo "  make clean              - Очистить build директории"
	@echo "  make report             - Сгенерировать Allure отчет"
	@echo "  make serve              - Запустить Allure сервер"
	@echo ""
	@echo "$(YELLOW)Docker команды:$(NC)"
	@echo "  make docker-build       - Собрать Docker образ"
	@echo "  make docker-test        - Запустить тесты в Docker"
	@echo "  make docker-smoke       - Запустить smoke тесты в Docker"
	@echo "  make docker-regression  - Запустить regression тесты в Docker"
	@echo "  make docker-report      - Запустить Allure сервер в Docker"
	@echo "  make docker-clean       - Очистить Docker ресурсы"
	@echo ""
	@echo "$(YELLOW)Утилиты:$(NC)"
	@echo "  make setup              - Настроить окружение"
	@echo "  make install            - Установить зависимости"
	@echo "  make lint               - Проверить code style"
	@echo "  make format             - Форматировать код"
	@echo "  make check              - Полная проверка (lint + test)"
	@echo ""

# ============================================
# Основные команды
# ============================================

# Сборка проекта
build:
	@echo "$(GREEN)Сборка проекта...$(NC)"
	$(GRADLE) clean build -x test

# Запуск всех тестов
test:
	@echo "$(GREEN)Запуск всех тестов...$(NC)"
	$(GRADLE) test --info

# Smoke тесты
smoke:
	@echo "$(GREEN)Запуск smoke тестов...$(NC)"
	$(GRADLE) smokeTest --info

# Regression тесты
regression:
	@echo "$(GREEN)Запуск regression тестов...$(NC)"
	$(GRADLE) regressionTest --info

# Critical тесты
critical:
	@echo "$(GREEN)Запуск critical тестов...$(NC)"
	$(GRADLE) criticalTest --info

# Очистка
clean:
	@echo "$(YELLOW)Очистка build директорий...$(NC)"
	$(GRADLE) clean
	rm -rf allure-results allure-report
	@echo "$(GREEN)Очистка завершена$(NC)"

# ============================================
# Allure отчеты
# ============================================

# Генерация отчета
report:
	@echo "$(GREEN)Генерация Allure отчета...$(NC)"
	@if [ -d "allure-results" ] && [ "$$(ls -A allure-results)" ]; then \
		$(ALLURE) generate allure-results --clean -o allure-report; \
		echo "$(GREEN)✓ Отчет сгенерирован в: allure-report/$(NC)"; \
	else \
		echo "$(RED)✗ Нет результатов тестов для генерации отчета$(NC)"; \
		exit 1; \
	fi

# Запуск Allure сервера
serve: report
	@echo "$(GREEN)Запуск Allure сервера...$(NC)"
	@echo "$(YELLOW)Отчет доступен на: http://localhost:8080$(NC)"
	$(ALLURE) open allure-report

# Генерация и открытие отчета
test-with-report: test report serve

# ============================================
# Docker команды
# ============================================

# Сборка Docker образа
docker-build:
	@echo "$(GREEN)Сборка Docker образа...$(NC)"
	$(DOCKER) build -t petstore-api-tests:latest .
	@echo "$(GREEN)✓ Docker образ собран$(NC)"

# Запуск тестов в Docker
docker-test:
	@echo "$(GREEN)Запуск тестов в Docker...$(NC)"
	$(DOCKER_COMPOSE) up --build tests
	@echo "$(GREEN)✓ Тесты завершены$(NC)"

# Smoke тесты в Docker
docker-smoke:
	@echo "$(GREEN)Запуск smoke тестов в Docker...$(NC)"
	$(DOCKER_COMPOSE) run --rm tests smoke

# Regression тесты в Docker
docker-regression:
	@echo "$(GREEN)Запуск regression тестов в Docker...$(NC)"
	$(DOCKER_COMPOSE) run --rm tests regression

# Critical тесты в Docker
docker-critical:
	@echo "$(GREEN)Запуск critical тестов в Docker...$(NC)"
	$(DOCKER_COMPOSE) run --rm tests critical

# Allure сервер в Docker
docker-report:
	@echo "$(GREEN)Запуск Allure сервера в Docker...$(NC)"
	@echo "$(YELLOW)Отчет доступен на: http://localhost:5050$(NC)"
	$(DOCKER_COMPOSE) --profile allure up -d allure

# Остановка Docker контейнеров
docker-stop:
	@echo "$(YELLOW)Остановка Docker контейнеров...$(NC)"
	$(DOCKER_COMPOSE) down

# Очистка Docker ресурсов
docker-clean:
	@echo "$(YELLOW)Очистка Docker ресурсов...$(NC)"
	$(DOCKER_COMPOSE) down -v --remove-orphans
	$(DOCKER) system prune -f
	@echo "$(GREEN)✓ Docker ресурсы очищены$(NC)"

# ============================================
# Утилиты
# ============================================

# Настройка окружения
setup:
	@echo "$(GREEN)Настройка окружения...$(NC)"
	@if [ -f "scripts/setup-env.sh" ]; then \
		chmod +x scripts/setup-env.sh; \
		./scripts/setup-env.sh; \
	else \
		echo "$(YELLOW)Скрипт setup-env.sh не найден$(NC)"; \
	fi

# Установка зависимостей
install:
	@echo "$(GREEN)Установка зависимостей...$(NC)"
	$(GRADLE) dependencies

# Проверка code style
lint:
	@echo "$(GREEN)Проверка code style...$(NC)"
	$(GRADLE) ktlintCheck

# Форматирование кода
format:
	@echo "$(GREEN)Форматирование кода...$(NC)"
	$(GRADLE) ktlintFormat
	@echo "$(GREEN)✓ Код отформатирован$(NC)"

# Полная проверка
check: lint test
	@echo "$(GREEN)✓ Все проверки пройдены$(NC)"

# ============================================
# CI/CD команды
# ============================================

# CI build
ci-build:
	@echo "$(GREEN)CI: Сборка проекта...$(NC)"
	$(GRADLE) clean build -x test --build-cache --parallel

# CI test
ci-test:
	@echo "$(GREEN)CI: Запуск тестов...$(NC)"
	$(GRADLE) test --build-cache --parallel --continue

# CI smoke
ci-smoke:
	@echo "$(GREEN)CI: Запуск smoke тестов...$(NC)"
	$(GRADLE) smokeTest --build-cache --continue

# CI regression
ci-regression:
	@echo "$(GREEN)CI: Запуск regression тестов...$(NC)"
	$(GRADLE) regressionTest --build-cache --continue

# CI report
ci-report:
	@echo "$(GREEN)CI: Генерация отчета...$(NC)"
	$(ALLURE) generate allure-results --clean -o allure-report

# ============================================
# Дополнительные команды
# ============================================

# Запуск конкретного теста
test-class:
	@echo "$(GREEN)Запуск теста: $(CLASS)$(NC)"
	@if [ -z "$(CLASS)" ]; then \
		echo "$(RED)Ошибка: Укажите CLASS=ClassName$(NC)"; \
		exit 1; \
	fi
	$(GRADLE) test --tests "$(CLASS)"

# Запуск тестов с тегом
test-tag:
	@echo "$(GREEN)Запуск тестов с тегом: $(TAG)$(NC)"
	@if [ -z "$(TAG)" ]; then \
		echo "$(RED)Ошибка: Укажите TAG=tagname$(NC)"; \
		exit 1; \
	fi
	$(GRADLE) test --tests "*" -Dtags=$(TAG)

# Информация о проекте
info:
	@echo "$(GREEN)Информация о проекте:$(NC)"
	@echo "  Java версия: $$(java -version 2>&1 | head -n 1)"
	@echo "  Gradle версия: $$($(GRADLE) --version | grep Gradle | head -n 1)"
	@if command -v allure >/dev/null 2>&1; then \
		echo "  Allure версия: $$($(ALLURE) --version)"; \
	else \
		echo "  Allure: $(YELLOW)не установлен$(NC)"; \
	fi
	@if command -v docker >/dev/null 2>&1; then \
		echo "  Docker версия: $$($(DOCKER) --version)"; \
	else \
		echo "  Docker: $(YELLOW)не установлен$(NC)"; \
	fi

# Проверка зависимостей
deps-check:
	@echo "$(GREEN)Проверка зависимостей...$(NC)"
	$(GRADLE) dependencyUpdates

# Обновление wrapper
wrapper-update:
	@echo "$(GREEN)Обновление Gradle wrapper...$(NC)"
	$(GRADLE) wrapper --gradle-version=latest

# Статистика тестов
stats:
	@echo "$(GREEN)Статистика тестов:$(NC)"
	@find src/test -name "*Test.kt" | wc -l | xargs echo "  Всего тестовых файлов:"
	@grep -r "@Test" src/test --include="*.kt" | wc -l | xargs echo "  Всего тестов:"
	@grep -r "@Tag(\"smoke\")" src/test --include="*.kt" | wc -l | xargs echo "  Smoke тестов:"
	@grep -r "@Tag(\"regression\")" src/test --include="*.kt" | wc -l | xargs echo "  Regression тестов:"
	@grep -r "@Tag(\"critical\")" src/test --include="*.kt" | wc -l | xargs echo "  Critical тестов:"

# Версия проекта
version:
	@echo "$(GREEN)Версия проекта:$(NC)"
	@grep "version" build.gradle.kts | head -n 1

# ============================================
# Алиасы
# ============================================

t: test
s: smoke
r: regression
c: critical
b: build
cl: clean
rep: report
srv: serve
dt: docker-test
ds: docker-smoke
dr: docker-regression