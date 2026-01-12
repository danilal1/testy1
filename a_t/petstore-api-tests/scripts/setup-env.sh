#!/bin/bash

# Скрипт для настройки окружения для Petstore API Tests
# Использование: ./scripts/setup-env.sh

set -e

# Цвета для вывода
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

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

# Функция для вывода заголовка
print_header() {
    echo ""
    echo -e "${GREEN}╔═══════════════════════════════════════╗${NC}"
    echo -e "${GREEN}║  $1${NC}"
    echo -e "${GREEN}╚═══════════════════════════════════════╝${NC}"
    echo ""
}

# Проверка ОС
detect_os() {
    case "$(uname -s)" in
        Darwin*)
            OS="macOS"
            PACKAGE_MANAGER="brew"
            ;;
        Linux*)
            OS="Linux"
            if command -v apt-get &> /dev/null; then
                PACKAGE_MANAGER="apt"
            elif command -v yum &> /dev/null; then
                PACKAGE_MANAGER="yum"
            elif command -v dnf &> /dev/null; then
                PACKAGE_MANAGER="dnf"
            else
                PACKAGE_MANAGER="unknown"
            fi
            ;;
        MINGW*|MSYS*|CYGWIN*)
            OS="Windows"
            PACKAGE_MANAGER="choco"
            ;;
        *)
            OS="Unknown"
            PACKAGE_MANAGER="unknown"
            ;;
    esac
    
    print_info "Операционная система: $OS"
    print_info "Менеджер пакетов: $PACKAGE_MANAGER"
}

# Проверка Java
check_java() {
    print_header "Проверка Java"
    
    if command -v java &> /dev/null; then
        local version=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2)
        print_success "Java установлена: $version"
        
        # Проверка версии
        local major_version=$(echo "$version" | cut -d'.' -f1)
        if [ "$major_version" -ge 17 ]; then
            print_success "Версия Java подходит (требуется >= 17)"
        else
            print_warning "Требуется Java 17 или выше, установлена: $version"
            return 1
        fi
    else
        print_error "Java не установлена"
        print_info "Установите Java 17 или выше:"
        case $OS in
            macOS)
                echo "  brew install openjdk@17"
                ;;
            Linux)
                echo "  sudo apt install openjdk-17-jdk  # Ubuntu/Debian"
                echo "  sudo yum install java-17-openjdk  # CentOS/RHEL"
                ;;
            Windows)
                echo "  choco install openjdk17"
                ;;
        esac
        return 1
    fi
}

# Проверка Gradle
check_gradle() {
    print_header "Проверка Gradle"
    
    if [ -f "./gradlew" ]; then
        chmod +x ./gradlew
        local version=$(./gradlew --version | grep Gradle | head -n 1)
        print_success "Gradle wrapper найден: $version"
    else
        print_error "Gradle wrapper не найден"
        print_info "Инициализируйте Gradle wrapper: gradle wrapper"
        return 1
    fi
}

# Проверка Allure
check_allure() {
    print_header "Проверка Allure"
    
    if command -v allure &> /dev/null; then
        local version=$(allure --version)
        print_success "Allure установлен: $version"
    else
        print_warning "Allure не установлен"
        print_info "Установите Allure для генерации отчетов:"
        case $OS in
            macOS)
                echo "  brew install allure"
                ;;
            Linux)
                echo "  Скачайте с: https://github.com/allure-framework/allure2/releases"
                ;;
            Windows)
                echo "  scoop install allure"
                ;;
        esac
        
        read -p "Установить Allure сейчас? (y/n) " -n 1 -r
        echo
        if [[ $REPLY =~ ^[Yy]$ ]]; then
            install_allure
        fi
    fi
}

# Установка Allure
install_allure() {
    case $OS in
        macOS)
            if command -v brew &> /dev/null; then
                print_info "Установка Allure через Homebrew..."
                brew install allure
                print_success "Allure установлен"
            else
                print_error "Homebrew не установлен"
            fi
            ;;
        Linux)
            print_info "Установка Allure..."
            local version="2.24.0"
            wget -q https://github.com/allure-framework/allure2/releases/download/${version}/allure-${version}.zip
            unzip -q allure-${version}.zip
            sudo mv allure-${version} /opt/
            sudo ln -s /opt/allure-${version}/bin/allure /usr/bin/allure
            rm allure-${version}.zip
            print_success "Allure установлен"
            ;;
        *)
            print_warning "Автоматическая установка не поддерживается для $OS"
            ;;
    esac
}

# Проверка Docker
check_docker() {
    print_header "Проверка Docker"
    
    if command -v docker &> /dev/null; then
        local version=$(docker --version)
        print_success "Docker установлен: $version"
        
        # Проверка Docker Compose
        if command -v docker-compose &> /dev/null; then
            local compose_version=$(docker-compose --version)
            print_success "Docker Compose установлен: $compose_version"
        else
            print_warning "Docker Compose не установлен"
        fi
    else
        print_warning "Docker не установлен (опционально)"
        print_info "Установите Docker для запуска тестов в контейнерах:"
        echo "  https://docs.docker.com/get-docker/"
    fi
}

# Проверка Git
check_git() {
    print_header "Проверка Git"
    
    if command -v git &> /dev/null; then
        local version=$(git --version)
        print_success "Git установлен: $version"
    else
        print_error "Git не установлен"
        return 1
    fi
}

# Создание конфигурационных файлов
setup_config() {
    print_header "Настройка конфигурации"
    
    local config_dir="src/test/resources"
    local config_file="$config_dir/config.properties"
    
    if [ ! -d "$config_dir" ]; then
        mkdir -p "$config_dir"
        print_success "Создана директория: $config_dir"
    fi
    
    if [ -f "$config_file" ]; then
        print_info "Конфигурационный файл уже существует: $config_file"
    else
        print_info "Создание конфигурационного файла..."
        cat > "$config_file" << EOF
# Petstore API Configuration

# API Settings
base.url=https://petstore.swagger.io/v2
api.key=special-key

# Timeouts (in seconds)
timeout=30
connection.timeout=10
read.timeout=30

# Retry Settings
retry.attempts=3
retry.delay=1000

# Logging
log.level=INFO
log.requests=true
log.responses=true

# Test Settings
parallel.execution=false
max.workers=4
EOF
        print_success "Создан файл: $config_file"
    fi
}

# Установка зависимостей
install_dependencies() {
    print_header "Установка зависимостей"
    
    print_info "Загрузка зависимостей Gradle..."
    if ./gradlew dependencies --no-daemon; then
        print_success "Зависимости установлены"
    else
        print_error "Ошибка установки зависимостей"
        return 1
    fi
}

# Сборка проекта
build_project() {
    print_header "Сборка проекта"
    
    print_info "Сборка проекта..."
    if ./gradlew clean build -x test --no-daemon; then
        print_success "Проект собран успешно"
    else
        print_error "Ошибка сборки проекта"
        return 1
    fi
}

# Создание директорий
create_directories() {
    print_header "Создание директорий"
    
    local dirs=(
        "allure-results"
        "allure-report"
        "build/reports"
        "logs"
    )
    
    for dir in "${dirs[@]}"; do
        if [ ! -d "$dir" ]; then
            mkdir -p "$dir"
            print_success "Создана директория: $dir"
        else
            print_info "Директория уже существует: $dir"
        fi
    done
}

# Настройка прав доступа
setup_permissions() {
    print_header "Настройка прав доступа"
    
    # Делаем скрипты исполняемыми
    if [ -d "scripts" ]; then
        chmod +x scripts/*.sh
        print_success "Установлены права на выполнение для скриптов"
    fi
    
    # Gradle wrapper
    if [ -f "gradlew" ]; then
        chmod +x gradlew
        print_success "Установлены права на выполнение для gradlew"
    fi
    
    # Docker entrypoint
    if [ -f "docker-entrypoint.sh" ]; then
        chmod +x docker-entrypoint.sh
        print_success "Установлены права на выполнение для docker-entrypoint.sh"
    fi
}

# Проверка окружения
verify_setup() {
    print_header "Проверка окружения"
    
    print_info "Запуск smoke тестов для проверки..."
    if ./gradlew smokeTest --no-daemon 2>/dev/null; then
        print_success "Smoke тесты прошли успешно"
        return 0
    else
        print_warning "Smoke тесты не прошли (это нормально, если API недоступен)"
        return 0
    fi
}

# Вывод итоговой информации
print_summary() {
    print_header "Итоговая информация"
    
    echo -e "${GREEN}Окружение настроено!${NC}"
    echo ""
    echo "Доступные команды:"
    echo ""
    echo "  ${YELLOW}Запуск тестов:${NC}"
    echo "    make test              # Все тесты"
    echo "    make smoke             # Smoke тесты"
    echo "    make regression        # Regression тесты"
    echo "    ./scripts/run-tests.sh # С опциями"
    echo ""
    echo "  ${YELLOW}Отчеты:${NC}"
    echo "    make report            # Сгенерировать отчет"
    echo "    make serve             # Запустить Allure сервер"
    echo "    ./scripts/generate-report.sh -o"
    echo ""
    echo "  ${YELLOW}Docker:${NC}"
    echo "    make docker-test       # Тесты в Docker"
    echo "    docker-compose up      # Запустить все сервисы"
    echo ""
    echo "  ${YELLOW}Справка:${NC}"
    echo "    make help              # Все команды Makefile"
    echo "    ./scripts/run-tests.sh --help"
    echo ""
    echo "Документация:"
    echo "  README.md              # Основная документация"
    echo "  TESTING_GUIDE.md       # Руководство по тестированию"
    echo "  API_DOCUMENTATION.md   # Документация API"
    echo "  CONTRIBUTING.md        # Руководство для контрибьюторов"
    echo ""
}

# Основная функция
main() {
    echo -e "${GREEN}╔═══════════════════════════════════════╗${NC}"
    echo -e "${GREEN}║  Petstore API Tests - Setup Script   ║${NC}"
    echo -e "${GREEN}╚═══════════════════════════════════════╝${NC}"
    
    # Определение ОС
    detect_os
    
    # Проверки
    local checks_passed=true
    
    check_git || checks_passed=false
    check_java || checks_passed=false
    check_gradle || checks_passed=false
    check_allure
    check_docker
    
    if [ "$checks_passed" = false ]; then
        echo ""
        print_error "Некоторые обязательные компоненты не установлены"
        print_info "Установите недостающие компоненты и запустите скрипт снова"
        exit 1
    fi
    
    # Настройка
    create_directories
    setup_config
    setup_permissions
    install_dependencies
    build_project
    
    # Проверка
    verify_setup
    
    # Итог
    echo ""
    print_summary
    
    echo ""
    echo -e "${GREEN}╔═══════════════════════════════════════╗${NC}"
    echo -e "${GREEN}║     ✓ НАСТРОЙКА ЗАВЕРШЕНА             ║${NC}"
    echo -e "${GREEN}╚═══════════════════════════════════════╝${NC}"
}

# Запуск
main