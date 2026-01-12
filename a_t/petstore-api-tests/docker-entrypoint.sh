#!/bin/bash
set -e

# Docker entrypoint скрипт для Petstore API Tests

echo "=========================================="
echo "Petstore API Tests - Docker Container"
echo "=========================================="

# Функция для вывода справки
show_help() {
    cat << EOF
Использование: docker run [OPTIONS] petstore-api-tests [COMMAND]

Команды:
  test              Запустить все тесты (по умолчанию)
  smoke             Запустить smoke тесты
  regression        Запустить regression тесты
  critical          Запустить critical тесты
  report            Сгенерировать Allure отчет
  serve             Запустить Allure сервер
  bash              Открыть bash shell
  help              Показать эту справку

Примеры:
  docker run petstore-api-tests
  docker run petstore-api-tests smoke
  docker run petstore-api-tests report
  docker run -p 8080:8080 petstore-api-tests serve

Переменные окружения:
  BASE_URL          URL API (default: https://petstore.swagger.io/v2)
  API_KEY           API ключ (default: special-key)
  TIMEOUT           Timeout в секундах (default: 30)
  RETRY_ATTEMPTS    Количество повторов (default: 3)
  PARALLEL          Параллельное выполнение (default: false)
  MAX_WORKERS       Количество воркеров (default: 4)

EOF
}

# Функция для запуска тестов
run_tests() {
    local test_type=$1
    echo "Запуск ${test_type} тестов..."
    
    case $test_type in
        smoke)
            ./gradlew smokeTest --no-daemon
            ;;
        regression)
            ./gradlew regressionTest --no-daemon
            ;;
        critical)
            ./gradlew criticalTest --no-daemon
            ;;
        *)
            ./gradlew test --no-daemon
            ;;
    esac
    
    local exit_code=$?
    echo "Тесты завершены с кодом: $exit_code"
    return $exit_code
}

# Функция для генерации отчета
generate_report() {
    echo "Генерация Allure отчета..."
    
    if [ -d "allure-results" ] && [ "$(ls -A allure-results)" ]; then
        allure generate allure-results --clean -o allure-report
        echo "✅ Отчет сгенерирован в: allure-report/"
        
        # Копируем отчет в volume если он примонтирован
        if [ -d "/reports" ]; then
            cp -r allure-report/* /reports/
            echo "✅ Отчет скопирован в: /reports/"
        fi
    else
        echo "⚠️  Нет результатов тестов для генерации отчета"
        return 1
    fi
}

# Функция для запуска Allure сервера
serve_report() {
    echo "Запуск Allure сервера..."
    
    if [ -d "allure-report" ] && [ "$(ls -A allure-report)" ]; then
        echo "📊 Allure отчет доступен на: http://localhost:8080"
        allure open allure-report -p 8080 -h 0.0.0.0
    else
        echo "⚠️  Отчет не найден. Сначала сгенерируйте отчет командой 'report'"
        return 1
    fi
}

# Функция для вывода информации об окружении
print_env_info() {
    echo "Информация об окружении:"
    echo "  Java версия: $(java -version 2>&1 | head -n 1)"
    echo "  Gradle версия: $(./gradlew --version | grep Gradle | head -n 1)"
    echo "  Allure версия: $(allure --version)"
    echo "  BASE_URL: ${BASE_URL:-https://petstore.swagger.io/v2}"
    echo "  API_KEY: ${API_KEY:-special-key}"
    echo "  TIMEOUT: ${TIMEOUT:-30}"
    echo "  RETRY_ATTEMPTS: ${RETRY_ATTEMPTS:-3}"
    echo "=========================================="
}

# Основная логика
main() {
    local command=${1:-test}
    
    print_env_info
    
    case $command in
        test|smoke|regression|critical)
            run_tests $command
            exit_code=$?
            
            # Автоматически генерируем отчет после тестов
            if [ $exit_code -eq 0 ] || [ "${GENERATE_REPORT:-true}" = "true" ]; then
                generate_report || true
            fi
            
            exit $exit_code
            ;;
        
        report)
            generate_report
            ;;
        
        serve)
            # Если отчета нет, сначала генерируем его
            if [ ! -d "allure-report" ] || [ ! "$(ls -A allure-report)" ]; then
                generate_report || exit 1
            fi
            serve_report
            ;;
        
        bash|sh)
            echo "Открытие bash shell..."
            exec /bin/bash
            ;;
        
        help|--help|-h)
            show_help
            ;;
        
        *)
            echo "❌ Неизвестная команда: $command"
            echo ""
            show_help
            exit 1
            ;;
    esac
}

# Обработка сигналов
trap 'echo "Получен сигнал завершения, останавливаем..."; exit 0' SIGTERM SIGINT

# Запуск
main "$@"