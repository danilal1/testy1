package io.petstore.config

import com.typesafe.config.Config
import com.typesafe.config.ConfigFactory
import java.time.Duration

/**
 * Основная конфигурация приложения
 * Загружает настройки из application.conf с возможностью переопределения через environment variables
 * Поддерживает профили окружения: local, staging, production
 */
object AppConfig {
    private val environment: String = System.getProperty("env") 
        ?: System.getenv("ENV") 
        ?: "default"
    
    private val baseConfig: Config = ConfigFactory.load()
    
    private val config: Config = if (environment != "default" && baseConfig.hasPath(environment)) {
        println("Loading configuration for environment: $environment")
        baseConfig.getConfig(environment).withFallback(baseConfig)
    } else {
        println("Loading default configuration")
        baseConfig
    }
    
    /**
     * Базовый URL API
     */
    val baseUrl: String = getEnvOrConfig("API_BASE_URL", "petstore.baseUrl")
    
    /**
     * Версия API (по умолчанию v2)
     */
    val apiVersion: String = getEnvOrConfig("API_VERSION", "api.version", "v2")
    
    /**
     * Полный URL API с версией
     */
    val fullApiUrl: String = if (baseUrl.endsWith("/v2") || baseUrl.endsWith("/v1")) {
        baseUrl
    } else {
        "$baseUrl/$apiVersion"
    }
    
    /**
     * Таймаут подключения
     */
    val connectTimeout: Duration = Duration.ofSeconds(
        getEnvOrConfig("CONNECT_TIMEOUT", "petstore.timeout.connect", "30").toLongOrNull() ?: 30
    )
    
    /**
     * Таймаут чтения
     */
    val readTimeout: Duration = Duration.ofSeconds(
        getEnvOrConfig("READ_TIMEOUT", "petstore.timeout.read", "30").toLongOrNull() ?: 30
    )
    
    /**
     * Таймаут записи
     */
    val writeTimeout: Duration = Duration.ofSeconds(
        getEnvOrConfig("WRITE_TIMEOUT", "petstore.timeout.write", "30").toLongOrNull() ?: 30
    )
    
    /**
     * Максимальное количество попыток retry
     */
    val maxRetryAttempts: Int = getEnvOrConfig("MAX_RETRY_ATTEMPTS", "petstore.retry.maxAttempts", "3").toIntOrNull() ?: 3
    
    /**
     * Начальная задержка для retry (в миллисекундах)
     */
    val retryInitialDelay: Long = parseDuration(
        getEnvOrConfig("RETRY_INITIAL_DELAY", "petstore.retry.waitDuration", "1s")
    )
    
    /**
     * Множитель для exponential backoff
     */
    val retryMultiplier: Double = getEnvOrConfig("RETRY_MULTIPLIER", "petstore.retry.backoffMultiplier", "2.0").toDoubleOrNull() ?: 2.0
    
    /**
     * Максимальная задержка для retry (в миллисекундах)
     */
    val retryMaxDelay: Long = getEnvOrConfig("RETRY_MAX_DELAY", "retry.maxDelay", "10000").toLongOrNull() ?: 10000
    
    /**
     * Включено ли логирование запросов
     */
    val loggingEnabled: Boolean = getEnvOrConfig("LOGGING_ENABLED", "petstore.logging.enabled", "true").toBoolean()
    
    /**
     * Уровень логирования (NONE, BASIC, HEADERS, BODY)
     */
    val loggingLevel: String = getEnvOrConfig("LOGGING_LEVEL", "petstore.logging.level", "BODY")
    
    /**
     * Включено ли логирование тела запроса/ответа
     */
    val logRequestBody: Boolean = getEnvOrConfig("LOG_REQUEST_BODY", "petstore.logging.logBody", "true").toBoolean()
    
    /**
     * Включено ли логирование тела ответа
     */
    val logResponseBody: Boolean = getEnvOrConfig("LOG_RESPONSE_BODY", "petstore.logging.logBody", "true").toBoolean()
    
    /**
     * Максимальный размер тела для логирования (в байтах)
     */
    val maxBodyLogSize: Long = getEnvOrConfig("MAX_BODY_LOG_SIZE", "logging.maxBodySize", "1048576").toLongOrNull() ?: 1048576
    
    /**
     * Включен ли Circuit Breaker
     */
    val circuitBreakerEnabled: Boolean = getEnvOrConfig("CIRCUIT_BREAKER_ENABLED", "petstore.circuitBreaker.enabled", "false").toBoolean()
    
    /**
     * Порог частоты ошибок для открытия Circuit Breaker (в процентах)
     */
    val circuitBreakerFailureThreshold: Int = getEnvOrConfig("CIRCUIT_BREAKER_FAILURE_THRESHOLD", "petstore.circuitBreaker.failureRateThreshold", "50").toIntOrNull() ?: 50
    
    /**
     * Время ожидания в открытом состоянии (в секундах)
     */
    val circuitBreakerWaitDuration: Duration = Duration.ofSeconds(
        parseDuration(getEnvOrConfig("CIRCUIT_BREAKER_WAIT_DURATION", "petstore.circuitBreaker.waitDurationInOpenState", "60s")) / 1000
    )
    
    /**
     * Размер кольцевого буфера в полуоткрытом состоянии
     */
    val circuitBreakerRingBufferSize: Int = getEnvOrConfig("CIRCUIT_BREAKER_RING_BUFFER_SIZE", "petstore.circuitBreaker.slidingWindowSize", "10").toIntOrNull() ?: 10
    
    /**
     * Получает значение из environment variable или из конфига с fallback
     */
    private fun getEnvOrConfig(envKey: String, configPath: String, defaultValue: String = ""): String {
        return System.getenv(envKey) ?: try {
            config.getString(configPath)
        } catch (e: Exception) {
            defaultValue
        }
    }
    
    /**
     * Парсит duration строку (например "1s", "500ms") в миллисекунды
     */
    private fun parseDuration(durationStr: String): Long {
        return try {
            when {
                durationStr.endsWith("ms") -> durationStr.removeSuffix("ms").toLong()
                durationStr.endsWith("s") -> durationStr.removeSuffix("s").toLong() * 1000
                durationStr.endsWith("m") -> durationStr.removeSuffix("m").toLong() * 60000
                else -> durationStr.toLongOrNull() ?: 1000
            }
        } catch (e: Exception) {
            1000
        }
    }
    
    /**
     * Выводит текущую конфигурацию в лог
     */
    fun printConfig() {
        println("""
            |=== Petstore API Test Configuration ===
            |Environment: $environment
            |Base URL: $baseUrl
            |API Version: $apiVersion
            |Full API URL: $fullApiUrl
            |Connect Timeout: ${connectTimeout.seconds}s
            |Read Timeout: ${readTimeout.seconds}s
            |Write Timeout: ${writeTimeout.seconds}s
            |Max Retry Attempts: $maxRetryAttempts
            |Retry Initial Delay: ${retryInitialDelay}ms
            |Retry Multiplier: $retryMultiplier
            |Retry Max Delay: ${retryMaxDelay}ms
            |Logging Enabled: $loggingEnabled
            |Logging Level: $loggingLevel
            |Log Request Body: $logRequestBody
            |Log Response Body: $logResponseBody
            |Max Body Log Size: ${maxBodyLogSize / 1024}KB
            |Circuit Breaker Enabled: $circuitBreakerEnabled
            |Circuit Breaker Failure Threshold: $circuitBreakerFailureThreshold%
            |Circuit Breaker Wait Duration: ${circuitBreakerWaitDuration.seconds}s
            |Circuit Breaker Ring Buffer Size: $circuitBreakerRingBufferSize
            |======================================
        """.trimMargin())
    }
}