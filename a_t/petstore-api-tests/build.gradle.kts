plugins {
    kotlin("jvm") version "1.9.22"
    id("io.qameta.allure") version "2.11.2"
}

group = "io.petstore"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    // Kotlin
    implementation(kotlin("stdlib"))
    implementation(kotlin("reflect"))
    
    // HTTP Client
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    
    // JSON Processing
    implementation("com.fasterxml.jackson.core:jackson-databind:2.16.1")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.16.1")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.16.1")
    
    // Configuration
    implementation("com.typesafe:config:1.4.3")
    
    // Resilience
    implementation("io.github.resilience4j:resilience4j-retry:2.1.0")
    implementation("io.github.resilience4j:resilience4j-circuitbreaker:2.1.0")
    implementation("io.github.resilience4j:resilience4j-ratelimiter:2.1.0")
    
    // Logging
    implementation("io.github.microutils:kotlin-logging-jvm:3.0.5")
    implementation("ch.qos.logback:logback-classic:1.4.14")
    
    // Testing
    testImplementation("org.junit.jupiter:junit-jupiter-api:5.10.1")
    testImplementation("org.junit.jupiter:junit-jupiter-params:5.10.1")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.10.1")
    
    // Assertions
    testImplementation("org.assertj:assertj-core:3.24.2")
    
    // Allure
    testImplementation("io.qameta.allure:allure-junit5:2.25.0")
    testImplementation("io.qameta.allure:allure-okhttp3:2.25.0")
    
    // Test Data Generation
    testImplementation("io.github.serpro69:kotlin-faker:1.15.0")
    
    // Mocking (optional, for future use)
    testImplementation("io.mockk:mockk:1.13.9")
}

tasks.test {
    useJUnitPlatform {
        // Включить все теги по умолчанию
        includeTags("smoke", "regression", "critical", "pet", "store", "user")
    }
    
    // Параллельное выполнение тестов
    systemProperty("junit.jupiter.execution.parallel.enabled", "true")
    systemProperty("junit.jupiter.execution.parallel.mode.default", "concurrent")
    systemProperty("junit.jupiter.execution.parallel.mode.classes.default", "concurrent")
    systemProperty("junit.jupiter.execution.parallel.config.strategy", "dynamic")
    systemProperty("junit.jupiter.execution.parallel.config.dynamic.factor", "1.0")
    
    // Настройки для Allure
    systemProperty("allure.results.directory", "${project.layout.buildDirectory.get()}/allure-results")
    
    // Логирование
    testLogging {
        events("passed", "skipped", "failed")
        showStandardStreams = false
        showExceptions = true
        showCauses = true
        showStackTraces = true
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
    
    // Повторный запуск упавших тестов
    maxParallelForks = Runtime.getRuntime().availableProcessors()
    
    // Отчеты
    reports {
        html.required.set(true)
        junitXml.required.set(true)
    }
}

// Задачи для запуска тестов по тегам
tasks.register<Test>("smokeTest") {
    group = "verification"
    description = "Runs smoke tests"
    useJUnitPlatform {
        includeTags("smoke")
    }
}

tasks.register<Test>("regressionTest") {
    group = "verification"
    description = "Runs regression tests"
    useJUnitPlatform {
        includeTags("regression")
    }
}

tasks.register<Test>("criticalTest") {
    group = "verification"
    description = "Runs critical tests"
    useJUnitPlatform {
        includeTags("critical")
    }
}

tasks.register<Test>("petTests") {
    group = "verification"
    description = "Runs pet-related tests"
    useJUnitPlatform {
        includeTags("pet")
    }
}

tasks.register<Test>("storeTests") {
    group = "verification"
    description = "Runs store-related tests"
    useJUnitPlatform {
        includeTags("store")
    }
}

tasks.register<Test>("userTests") {
    group = "verification"
    description = "Runs user-related tests"
    useJUnitPlatform {
        includeTags("user")
    }
}

// Конфигурация Allure
allure {
    version.set("2.25.0")
}

kotlin {
    jvmToolchain(17)
    
    compilerOptions {
        freeCompilerArgs.add("-Xjsr305=strict")
        freeCompilerArgs.add("-opt-in=kotlin.RequiresOptIn")
    }
}

// Настройка кодировки
tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs = listOf(
            "-Xjsr305=strict",
            "-opt-in=kotlin.RequiresOptIn"
        )
    }
}