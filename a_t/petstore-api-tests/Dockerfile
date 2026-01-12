# Multi-stage Dockerfile для Petstore API Tests

# ============================================
# Stage 1: Build
# ============================================
FROM gradle:8.5-jdk17 AS builder

# Метаданные
LABEL maintainer="qa-team@example.com"
LABEL description="Petstore API Tests - Build Stage"

# Рабочая директория
WORKDIR /app

# Копируем gradle wrapper и конфигурацию
COPY gradle/ gradle/
COPY gradlew .
COPY gradle.properties .
COPY settings.gradle.kts .
COPY build.gradle.kts .

# Загружаем зависимости (кэшируется если не изменились)
RUN ./gradlew dependencies --no-daemon

# Копируем исходный код
COPY src/ src/

# Собираем проект
RUN ./gradlew clean build -x test --no-daemon

# ============================================
# Stage 2: Test Runner
# ============================================
FROM gradle:8.5-jdk17 AS test-runner

# Метаданные
LABEL maintainer="qa-team@example.com"
LABEL description="Petstore API Tests - Test Runner"
LABEL version="1.0.0"

# Установка дополнительных инструментов
RUN apt-get update && apt-get install -y \
    curl \
    wget \
    unzip \
    && rm -rf /var/lib/apt/lists/*

# Установка Allure
ENV ALLURE_VERSION=2.24.0
RUN wget -q https://github.com/allure-framework/allure2/releases/download/${ALLURE_VERSION}/allure-${ALLURE_VERSION}.zip && \
    unzip -q allure-${ALLURE_VERSION}.zip -d /opt/ && \
    ln -s /opt/allure-${ALLURE_VERSION}/bin/allure /usr/bin/allure && \
    rm allure-${ALLURE_VERSION}.zip

# Рабочая директория
WORKDIR /app

# Копируем из builder stage
COPY --from=builder /app/ /app/

# Создаем директории для отчетов
RUN mkdir -p /app/allure-results /app/allure-report /app/build/reports

# Переменные окружения
ENV GRADLE_OPTS="-Dorg.gradle.daemon=false -Dorg.gradle.caching=true"
ENV JAVA_OPTS="-Xmx2g -XX:MaxMetaspaceSize=512m"

# Healthcheck
HEALTHCHECK --interval=30s --timeout=10s --start-period=5s --retries=3 \
    CMD curl -f http://localhost:8080/health || exit 1

# Entrypoint скрипт
COPY docker-entrypoint.sh /usr/local/bin/
RUN chmod +x /usr/local/bin/docker-entrypoint.sh

# Volumes для отчетов
VOLUME ["/app/allure-results", "/app/allure-report", "/app/build/reports"]

# Expose порт для Allure сервера (опционально)
EXPOSE 8080

# Entrypoint
ENTRYPOINT ["docker-entrypoint.sh"]

# Команда по умолчанию - запуск всех тестов
CMD ["test"]

# ============================================
# Stage 3: Allure Report Server (опционально)
# ============================================
FROM nginx:alpine AS allure-server

# Метаданные
LABEL maintainer="qa-team@example.com"
LABEL description="Petstore API Tests - Allure Report Server"

# Копируем Allure отчеты
COPY --from=test-runner /app/allure-report /usr/share/nginx/html

# Конфигурация nginx
COPY nginx.conf /etc/nginx/nginx.conf

# Expose порт
EXPOSE 80

# Команда запуска
CMD ["nginx", "-g", "daemon off;"]