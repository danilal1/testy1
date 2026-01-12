#!/bin/bash

# Скрипт для запуска тестов с различными опциями
# Использование: ./scripts/run-tests.sh [OPTIONS]

set -e

# Цвета для вывода
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Переменные по умолчанию
TEST_TYPE="all"
PARALLEL=false
MAX_WORKERS=4
GENERATE_REPORT=true
OPEN_REPORT=false
VERBOSE=false
DRY_RUN=false

# Функция для вывода справки
show_help() {
    cat << EOF
${GREEN}Petstore API Tests - Test Runner${NC}

${YELLOW}Использование:${NC}
  ./scripts/run-tests.sh [OPTIONS]

${YELLOW}Опции:${NC}
  -t, --type TYPE          Тип тестов: all, smoke, regression, critical (default: all)
  -p, --parallel           Запустить тесты параллельно
  -w, --workers NUM        Количество воркеров для параллельного запуска (default: 4)
  -r, --report             Сгенерировать Allure отчет после тестов (default: true)
  -o, --open               Открыть Allure отчет в браузере
  -v, --verbose            Подробный вывод
  -d, --dry-run            Показать команду без выполнения
  -h, --help               Показать эту справку

${YELLOW}Примеры:${NC}
  # Запустить все тесты
  ./scripts/run-tests.sh

  # Запустить smoke тесты
  ./scripts/run-tests.sh -t smoke

  # Запустить regression тесты параллельно
  ./scripts/run-tests.sh -t regression -p -w 8

  # Запустить тесты и открыть отчет
  ./scripts/run-tests.sh -t smoke -o

  # Dry run для проверки команды
  ./scripts/run-tests.sh -t regression -p -d

${YELLOW}Переменные окружения:${NC}
  BASE_URL          URL API (default: https://petstore.swagger.io/v2)
  API_KEY           API ключ (default: special-key)
  TIMEOUT           Timeout в секундах (default: 30)
  RETRY_ATTEMPTS    Количество повторов (default: 3)

EOF
}

# Парсинг аргументов
while [[ $# -gt 0 ]]; do
    case $1 in
        -t|--type)
            TEST_TYPE="$2"
            shift 2
            ;;
        -p|--parallel)
            PARALLEL=true
            shift
            ;;
        -w|--workers)
            MAX_WORKERS="$2"
            shift 2
            ;;
        -r|--report)
            GENERATE_REPORT=true
            shift
            ;;
        --no-report)
            GENERATE_REPORT=false
            shift
            ;;
        -o|--open)
            OPEN_REPORT=true
            shift
            ;;
        -v|--verbose)
            VERBOSE=true
            shift
            ;;
        -d|--dry-run)
            DRY_RUN=true
            shift
            ;;
        -h|--help)
            show_help
            exit 0
            ;;
        *)
            echo -e "${RED}Неизвестная опция: $1${NC}"
            show_help
            exit 1
            ;;
    esac
done

# Функция для вывода информации
print_info() {
    echo -e "${BLUE}ℹ${NC} $1"
}

# Функция для вывода успеха
print_success() {
    echo -e "${GREEN}✓${NC} $1"
}

# Функция для вывода ошибки
print_error() {
    echo -e "${RED}✗${NC} $1"
}

# Функция для вывода предупреждения
print_warning() {
    echo -e "${YELLOW}⚠${NC} $1"
}

# Проверка наличия Gradle
check_gradle() {
    if [ ! -f "./gradlew" ]; then
        print_error "Gradle wrapper не найден!"
        exit 1
    fi
    chmod +x ./gradlew
}

# Построение команды Gradle
build_gradle_command() {
    local cmd="./gradlew"
    
    # Выбор типа тестов
    case $TEST_TYPE in
        all)
            cmd="$cmd test"
            ;;
        smoke)
            cmd="$cmd smokeTest"
            ;;
        regression)
            cmd="$cmd regressionTest"
            ;;
        critical)
            cmd="$cmd criticalTest"
            ;;
        *)
            print_error "Неизвестный тип тестов: $TEST_TYPE"
            exit 1
            ;;
    esac
    
    # Добавление опций
    cmd="$cmd --no-daemon"
    
    if [ "$PARALLEL" = true ]; then
        cmd="$cmd --parallel --max-workers=$MAX_WORKERS"
    fi
    
    if [ "$VERBOSE" = true ]; then
        cmd="$cmd --info"
    fi
    
    cmd="$cmd --continue"
    
    echo "$cmd"
}

# Запуск тестов
run_tests() {
    local cmd=$(build_gradle_command)
    
    print_info "Запуск тестов..."
    echo -e "${YELLOW}Команда:${NC} $cmd"
    echo ""
    
    if [ "$DRY_RUN" = true ]; then
        print_warning "Dry run режим - команда не будет выполнена"
        return 0
    fi
    
    # Запуск
    local start_time=$(date +%s)
    
    if eval "$cmd"; then
        local end_time=$(date +%s)
        local duration=$((end_time - start_time))
        print_success "Тесты завершены успешно за ${duration}с"
        return 0
    else
        local end_time=$(date +%s)
        local duration=$((end_time - start_time))
        print_error "Тесты завершены с ошибками за ${duration}с"
        return 1
    fi
}

# Генерация отчета
generate_report() {
    if [ "$GENERATE_REPORT" = false ]; then
        return 0
    fi
    
    print_info "Генерация Allure отчета..."
    
    if [ ! -d "allure-results" ] || [ -z "$(ls -A allure-results)" ]; then
        print_warning "Нет результатов тестов для генерации отчета"
        return 1
    fi
    
    if ! command -v allure &> /dev/null; then
        print_error "Allure не установлен!"
        print_info "Установите Allure: https://docs.qameta.io/allure/#_installing_a_commandline"
        return 1
    fi
    
    if allure generate allure-results --clean -o allure-report; then
        print_success "Отчет сгенерирован: allure-report/"
        return 0
    else
        print_error "Ошибка генерации отчета"
        return 1
    fi
}

# Открытие отчета
open_report() {
    if [ "$OPEN_REPORT" = false ]; then
        return 0
    fi
    
    if [ ! -d "allure-report" ]; then
        print_error "Отчет не найден!"
        return 1
    fi
    
    print_info "Открытие Allure отчета..."
    allure open allure-report
}

# Вывод статистики
print_stats() {
    if [ ! -d "build/test-results" ]; then
        return 0
    fi
    
    echo ""
    echo -e "${BLUE}═══════════════════════════════════════${NC}"
    echo -e "${BLUE}           Статистика тестов           ${NC}"
    echo -e "${BLUE}═══════════════════════════════════════${NC}"
    
    local total=0
    local passed=0
    local failed=0
    local skipped=0
    
    for file in build/test-results/**/TEST-*.xml; do
        if [ -f "$file" ]; then
            local t=$(grep -oP 'tests="\K[0-9]+' "$file" || echo "0")
            local f=$(grep -oP 'failures="\K[0-9]+' "$file" || echo "0")
            local s=$(grep -oP 'skipped="\K[0-9]+' "$file" || echo "0")
            
            total=$((total + t))
            failed=$((failed + f))
            skipped=$((skipped + s))
        fi
    done
    
    passed=$((total - failed - skipped))
    
    echo -e "  Всего тестов:    ${BLUE}$total${NC}"
    echo -e "  Пройдено:        ${GREEN}$passed${NC}"
    echo -e "  Провалено:       ${RED}$failed${NC}"
    echo -e "  Пропущено:       ${YELLOW}$skipped${NC}"
    echo -e "${BLUE}═══════════════════════════════════════${NC}"
    echo ""
}

# Основная функция
main() {
    echo -e "${GREEN}╔═══════════════════════════════════════╗${NC}"
    echo -e "${GREEN}║   Petstore API Tests - Test Runner   ║${NC}"
    echo -e "${GREEN}╚═══════════════════════════════════════╝${NC}"
    echo ""
    
    # Проверки
    check_gradle
    
    # Информация о запуске
    print_info "Тип тестов: ${YELLOW}$TEST_TYPE${NC}"
    print_info "Параллельный запуск: ${YELLOW}$PARALLEL${NC}"
    if [ "$PARALLEL" = true ]; then
        print_info "Количество воркеров: ${YELLOW}$MAX_WORKERS${NC}"
    fi
    print_info "Генерация отчета: ${YELLOW}$GENERATE_REPORT${NC}"
    echo ""
    
    # Запуск тестов
    local test_result=0
    run_tests || test_result=$?
    
    # Статистика
    print_stats
    
    # Генерация отчета
    if [ $test_result -eq 0 ] || [ "$GENERATE_REPORT" = true ]; then
        generate_report
    fi
    
    # Открытие отчета
    if [ $test_result -eq 0 ] && [ "$OPEN_REPORT" = true ]; then
        open_report
    fi
    
    # Итоговый результат
    echo ""
    if [ $test_result -eq 0 ]; then
        echo -e "${GREEN}╔═══════════════════════════════════════╗${NC}"
        echo -e "${GREEN}║          ✓ ТЕСТЫ ПРОЙДЕНЫ             ║${NC}"
        echo -e "${GREEN}╚═══════════════════════════════════════╝${NC}"
    else
        echo -e "${RED}╔═══════════════════════════════════════╗${NC}"
        echo -e "${RED}║        ✗ ТЕСТЫ НЕ ПРОЙДЕНЫ            ║${NC}"
        echo -e "${RED}╚═══════════════════════════════════════╝${NC}"
    fi
    
    exit $test_result
}

# Запуск
main