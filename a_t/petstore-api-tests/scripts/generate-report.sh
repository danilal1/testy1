#!/bin/bash

# Скрипт для генерации и открытия Allure отчетов
# Использование: ./scripts/generate-report.sh [OPTIONS]

set -e

# Цвета для вывода
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Переменные по умолчанию
OPEN_REPORT=false
SERVE_REPORT=false
PORT=8080
CLEAN=true
HISTORY=true
VERBOSE=false

# Функция для вывода справки
show_help() {
    cat << EOF
${GREEN}Petstore API Tests - Report Generator${NC}

${YELLOW}Использование:${NC}
  ./scripts/generate-report.sh [OPTIONS]

${YELLOW}Опции:${NC}
  -o, --open               Открыть отчет в браузере после генерации
  -s, --serve              Запустить Allure сервер
  -p, --port PORT          Порт для Allure сервера (default: 8080)
  -c, --clean              Очистить старый отчет перед генерацией (default: true)
  --no-clean               Не очищать старый отчет
  -h, --history            Сохранить историю отчетов (default: true)
  --no-history             Не сохранять историю
  -v, --verbose            Подробный вывод
  --help                   Показать эту справку

${YELLOW}Примеры:${NC}
  # Сгенерировать отчет
  ./scripts/generate-report.sh

  # Сгенерировать и открыть отчет
  ./scripts/generate-report.sh -o

  # Запустить Allure сервер на порту 9000
  ./scripts/generate-report.sh -s -p 9000

  # Сгенерировать без очистки старого отчета
  ./scripts/generate-report.sh --no-clean

${YELLOW}Требования:${NC}
  - Allure должен быть установлен
  - Должны быть результаты тестов в allure-results/

${YELLOW}Установка Allure:${NC}
  macOS:    brew install allure
  Linux:    https://docs.qameta.io/allure/#_installing_a_commandline
  Windows:  scoop install allure

EOF
}

# Парсинг аргументов
while [[ $# -gt 0 ]]; do
    case $1 in
        -o|--open)
            OPEN_REPORT=true
            shift
            ;;
        -s|--serve)
            SERVE_REPORT=true
            shift
            ;;
        -p|--port)
            PORT="$2"
            shift 2
            ;;
        -c|--clean)
            CLEAN=true
            shift
            ;;
        --no-clean)
            CLEAN=false
            shift
            ;;
        -h|--history)
            HISTORY=true
            shift
            ;;
        --no-history)
            HISTORY=false
            shift
            ;;
        -v|--verbose)
            VERBOSE=true
            shift
            ;;
        --help)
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

# Проверка наличия Allure
check_allure() {
    if ! command -v allure &> /dev/null; then
        print_error "Allure не установлен!"
        echo ""
        echo "Установите Allure:"
        echo "  macOS:    brew install allure"
        echo "  Linux:    https://docs.qameta.io/allure/#_installing_a_commandline"
        echo "  Windows:  scoop install allure"
        exit 1
    fi
    
    if [ "$VERBOSE" = true ]; then
        local version=$(allure --version)
        print_info "Allure версия: $version"
    fi
}

# Проверка наличия результатов тестов
check_results() {
    if [ ! -d "allure-results" ]; then
        print_error "Директория allure-results не найдена!"
        print_info "Сначала запустите тесты: ./gradlew test"
        exit 1
    fi
    
    if [ -z "$(ls -A allure-results)" ]; then
        print_error "Нет результатов тестов в allure-results/"
        print_info "Сначала запустите тесты: ./gradlew test"
        exit 1
    fi
    
    local count=$(find allure-results -type f | wc -l)
    print_info "Найдено файлов результатов: $count"
}

# Сохранение истории
save_history() {
    if [ "$HISTORY" = false ]; then
        return 0
    fi
    
    if [ -d "allure-report/history" ]; then
        print_info "Сохранение истории отчетов..."
        mkdir -p allure-results/history
        cp -r allure-report/history/* allure-results/history/ 2>/dev/null || true
        print_success "История сохранена"
    fi
}

# Генерация отчета
generate_report() {
    print_info "Генерация Allure отчета..."
    
    local cmd="allure generate allure-results"
    
    if [ "$CLEAN" = true ]; then
        cmd="$cmd --clean"
    fi
    
    cmd="$cmd -o allure-report"
    
    if [ "$VERBOSE" = true ]; then
        print_info "Команда: $cmd"
    fi
    
    if eval "$cmd"; then
        print_success "Отчет сгенерирован: allure-report/"
        return 0
    else
        print_error "Ошибка генерации отчета"
        return 1
    fi
}

# Вывод статистики отчета
print_report_stats() {
    if [ ! -f "allure-report/widgets/summary.json" ]; then
        return 0
    fi
    
    echo ""
    echo -e "${BLUE}═══════════════════════════════════════${NC}"
    echo -e "${BLUE}         Статистика отчета             ${NC}"
    echo -e "${BLUE}═══════════════════════════════════════${NC}"
    
    # Парсинг JSON (требует jq, но работает и без него)
    if command -v jq &> /dev/null; then
        local total=$(jq -r '.statistic.total' allure-report/widgets/summary.json)
        local passed=$(jq -r '.statistic.passed' allure-report/widgets/summary.json)
        local failed=$(jq -r '.statistic.failed' allure-report/widgets/summary.json)
        local broken=$(jq -r '.statistic.broken' allure-report/widgets/summary.json)
        local skipped=$(jq -r '.statistic.skipped' allure-report/widgets/summary.json)
        
        echo -e "  Всего тестов:    ${BLUE}$total${NC}"
        echo -e "  Пройдено:        ${GREEN}$passed${NC}"
        echo -e "  Провалено:       ${RED}$failed${NC}"
        echo -e "  Сломано:         ${RED}$broken${NC}"
        echo -e "  Пропущено:       ${YELLOW}$skipped${NC}"
    else
        print_warning "Установите jq для отображения статистики: brew install jq"
    fi
    
    echo -e "${BLUE}═══════════════════════════════════════${NC}"
    echo ""
}

# Открытие отчета
open_report() {
    if [ "$OPEN_REPORT" = false ]; then
        return 0
    fi
    
    print_info "Открытие отчета в браузере..."
    
    local report_path="allure-report/index.html"
    
    if [ ! -f "$report_path" ]; then
        print_error "Файл отчета не найден: $report_path"
        return 1
    fi
    
    # Определение ОС и открытие браузера
    case "$(uname -s)" in
        Darwin*)
            open "$report_path"
            ;;
        Linux*)
            xdg-open "$report_path" 2>/dev/null || sensible-browser "$report_path" 2>/dev/null
            ;;
        MINGW*|MSYS*|CYGWIN*)
            start "$report_path"
            ;;
        *)
            print_warning "Не удалось определить ОС для открытия браузера"
            print_info "Откройте вручную: file://$(pwd)/$report_path"
            return 1
            ;;
    esac
    
    print_success "Отчет открыт в браузере"
}

# Запуск Allure сервера
serve_report() {
    if [ "$SERVE_REPORT" = false ]; then
        return 0
    fi
    
    print_info "Запуск Allure сервера на порту $PORT..."
    echo ""
    echo -e "${GREEN}╔═══════════════════════════════════════╗${NC}"
    echo -e "${GREEN}║       Allure Report Server            ║${NC}"
    echo -e "${GREEN}╠═══════════════════════════════════════╣${NC}"
    echo -e "${GREEN}║  URL: http://localhost:$PORT          ║${NC}"
    echo -e "${GREEN}║  Нажмите Ctrl+C для остановки         ║${NC}"
    echo -e "${GREEN}╚═══════════════════════════════════════╝${NC}"
    echo ""
    
    allure open allure-report -p "$PORT" -h 0.0.0.0
}

# Очистка старых отчетов
cleanup_old_reports() {
    if [ "$CLEAN" = false ]; then
        return 0
    fi
    
    if [ -d "allure-report" ]; then
        print_info "Очистка старого отчета..."
        rm -rf allure-report
    fi
}

# Создание архива отчета
archive_report() {
    print_info "Создание архива отчета..."
    
    local timestamp=$(date +%Y%m%d_%H%M%S)
    local archive_name="allure-report-${timestamp}.tar.gz"
    
    if tar -czf "$archive_name" allure-report/; then
        print_success "Архив создан: $archive_name"
        
        local size=$(du -h "$archive_name" | cut -f1)
        print_info "Размер архива: $size"
    else
        print_error "Ошибка создания архива"
        return 1
    fi
}

# Основная функция
main() {
    echo -e "${GREEN}╔═══════════════════════════════════════╗${NC}"
    echo -e "${GREEN}║  Petstore API Tests - Report Generator║${NC}"
    echo -e "${GREEN}╚═══════════════════════════════════════╝${NC}"
    echo ""
    
    # Проверки
    check_allure
    check_results
    
    # Сохранение истории
    save_history
    
    # Очистка старых отчетов
    cleanup_old_reports
    
    # Генерация отчета
    if ! generate_report; then
        exit 1
    fi
    
    # Статистика
    print_report_stats
    
    # Информация о расположении
    echo -e "${BLUE}Отчет доступен:${NC}"
    echo -e "  Локально: ${YELLOW}file://$(pwd)/allure-report/index.html${NC}"
    echo ""
    
    # Открытие отчета
    open_report
    
    # Запуск сервера
    serve_report
    
    # Итог
    if [ "$SERVE_REPORT" = false ]; then
        echo ""
        echo -e "${GREEN}╔═══════════════════════════════════════╗${NC}"
        echo -e "${GREEN}║      ✓ ОТЧЕТ СГЕНЕРИРОВАН             ║${NC}"
        echo -e "${GREEN}╚═══════════════════════════════════════╝${NC}"
    fi
}

# Обработка сигналов
trap 'echo ""; print_info "Остановка сервера..."; exit 0' SIGTERM SIGINT

# Запуск
main