package io.petstore.utils

import io.github.resilience4j.retry.Retry
import io.github.resilience4j.retry.RetryConfig
import io.github.resilience4j.retry.RetryRegistry
import io.petstore.config.AppConfig
import org.slf4j.LoggerFactory
import java.time.Duration
import java.util.function.Predicate

/**
 * Утилиты для retry механизма
 */
object RetryUtils {
    private val logger = LoggerFactory.getLogger(RetryUtils::class.java)
    
    /**
     * Создает конфигурацию retry с exponential backoff
     */
    fun createRetryConfig(
        maxAttempts: Int = AppConfig.maxRetryAttempts,
        initialDelay: Long = AppConfig.retryInitialDelay,
        multiplier: Double = AppConfig.retryMultiplier,
        maxDelay: Long = AppConfig.retryMaxDelay,
        retryOnException: Predicate<Throwable> = Predicate { true }
    ): RetryConfig {
        return RetryConfig.custom<Any>()
            .maxAttempts(maxAttempts)
            .intervalFunction { attemptNumber ->
                val delay = (initialDelay * Math.pow(multiplier, (attemptNumber - 1).toDouble())).toLong()
                minOf(delay, maxDelay)
            }
            .retryOnException(retryOnException)
            .failAfterMaxAttempts(true)
            .build()
    }
    
    /**
     * Создает конфигурацию retry для HTTP ошибок
     */
    fun createHttpRetryConfig(
        maxAttempts: Int = AppConfig.maxRetryAttempts,
        initialDelay: Long = AppConfig.retryInitialDelay,
        multiplier: Double = AppConfig.retryMultiplier,
        maxDelay: Long = AppConfig.retryMaxDelay
    ): RetryConfig {
        return createRetryConfig(
            maxAttempts = maxAttempts,
            initialDelay = initialDelay,
            multiplier = multiplier,
            maxDelay = maxDelay,
            retryOnException = Predicate { throwable ->
                // Retry на временные ошибки (5xx, timeout, connection errors)
                when {
                    throwable is java.net.SocketTimeoutException -> true
                    throwable is java.net.ConnectException -> true
                    throwable is java.io.IOException -> true
                    throwable.message?.contains("5") == true -> true // 5xx errors
                    throwable.message?.contains("timeout", ignoreCase = true) == true -> true
                    else -> false
                }
            }
        )
    }
    
    /**
     * Создает Retry instance
     */
    fun createRetry(
        name: String,
        config: RetryConfig = createRetryConfig()
    ): Retry {
        val registry = RetryRegistry.of(config)
        val retry = registry.retry(name)
        
        // Добавляем event listeners для логирования
        retry.eventPublisher
            .onRetry { event ->
                logger.warn(
                    "Retry attempt #{} for '{}' due to: {}",
                    event.numberOfRetryAttempts,
                    event.name,
                    event.lastThrowable.message
                )
            }
            .onSuccess { event ->
                if (event.numberOfRetryAttempts > 0) {
                    logger.info(
                        "Operation '{}' succeeded after {} retry attempts",
                        event.name,
                        event.numberOfRetryAttempts
                    )
                }
            }
            .onError { event ->
                logger.error(
                    "Operation '{}' failed after {} retry attempts. Last error: {}",
                    event.name,
                    event.numberOfRetryAttempts,
                    event.lastThrowable.message,
                    event.lastThrowable
                )
            }
        
        return retry
    }
    
    /**
     * Выполняет операцию с retry
     */
    fun <T> executeWithRetry(
        name: String,
        config: RetryConfig = createRetryConfig(),
        operation: () -> T
    ): T {
        val retry = createRetry(name, config)
        return Retry.decorateSupplier(retry, operation).get()
    }
    
    /**
     * Выполняет HTTP операцию с retry
     */
    fun <T> executeHttpWithRetry(
        name: String,
        maxAttempts: Int = AppConfig.maxRetryAttempts,
        operation: () -> T
    ): T {
        val config = createHttpRetryConfig(maxAttempts = maxAttempts)
        return executeWithRetry(name, config, operation)
    }
    
}

/**
 * Extension функция для добавления retry к любой функции
 */
fun <T> (() -> T).withRetry(
    name: String = "operation",
    config: RetryConfig = RetryUtils.createRetryConfig()
): T {
    return RetryUtils.executeWithRetry(name, config, this)
}

/**
 * Extension функция для добавления HTTP retry к любой функции
 */
fun <T> (() -> T).withHttpRetry(
    name: String = "http-operation",
    maxAttempts: Int = AppConfig.maxRetryAttempts
): T {
    return RetryUtils.executeHttpWithRetry(name, maxAttempts, this)
}