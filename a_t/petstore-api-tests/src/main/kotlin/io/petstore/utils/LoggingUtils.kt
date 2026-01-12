package io.petstore.utils

import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.slf4j.LoggerFactory
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets

/**
 * Утилиты для логирования HTTP запросов и ответов
 */
object LoggingUtils {
    private val logger = LoggerFactory.getLogger(LoggingUtils::class.java)
    
    /**
     * Форматирует HTTP запрос для логирования
     */
    fun formatRequest(request: Request, includeBody: Boolean = true, maxBodySize: Long = 1024 * 1024): String {
        val sb = StringBuilder()
        sb.appendLine("╔═══════════════════════════════════════════════════════════════")
        sb.appendLine("║ HTTP REQUEST")
        sb.appendLine("╠═══════════════════════════════════════════════════════════════")
        sb.appendLine("║ ${request.method} ${request.url}")
        sb.appendLine("╠═══════════════════════════════════════════════════════════════")
        sb.appendLine("║ Headers:")
        
        request.headers.forEach { (name, value) ->
            // Маскируем чувствительные данные
            val maskedValue = if (name.equals("Authorization", ignoreCase = true) || 
                                   name.equals("api_key", ignoreCase = true)) {
                "***MASKED***"
            } else {
                value
            }
            sb.appendLine("║   $name: $maskedValue")
        }
        
        if (includeBody && request.body != null) {
            sb.appendLine("╠═══════════════════════════════════════════════════════════════")
            sb.appendLine("║ Body:")
            try {
                val buffer = Buffer()
                request.body!!.writeTo(buffer)
                val contentType = request.body!!.contentType()
                val charset = contentType?.charset(StandardCharsets.UTF_8) ?: StandardCharsets.UTF_8
                
                val bodyString = if (buffer.size <= maxBodySize) {
                    buffer.readString(charset)
                } else {
                    "${buffer.readString(maxBodySize, charset)}... [TRUNCATED ${buffer.size - maxBodySize} bytes]"
                }
                
                // Форматируем JSON если это JSON
                val formattedBody = if (contentType?.toString()?.contains("json") == true && 
                                       JsonUtils.isValidJson(bodyString)) {
                    JsonUtils.formatJson(bodyString)
                } else {
                    bodyString
                }
                
                formattedBody.lines().forEach { line ->
                    sb.appendLine("║   $line")
                }
            } catch (e: Exception) {
                sb.appendLine("║   [Failed to read body: ${e.message}]")
            }
        }
        
        sb.appendLine("╚═══════════════════════════════════════════════════════════════")
        return sb.toString()
    }
    
    /**
     * Форматирует HTTP ответ для логирования
     */
    fun formatResponse(response: Response, includeBody: Boolean = true, maxBodySize: Long = 1024 * 1024): String {
        val sb = StringBuilder()
        sb.appendLine("╔═══════════════════════════════════════════════════════════════")
        sb.appendLine("║ HTTP RESPONSE")
        sb.appendLine("╠═══════════════════════════════════════════════════════════════")
        sb.appendLine("║ ${response.code} ${response.message}")
        sb.appendLine("║ ${response.request.method} ${response.request.url}")
        sb.appendLine("╠═══════════════════════════════════════════════════════════════")
        sb.appendLine("║ Headers:")
        
        response.headers.forEach { (name, value) ->
            sb.appendLine("║   $name: $value")
        }
        
        if (includeBody && response.body != null) {
            sb.appendLine("╠═══════════════════════════════════════════════════════════════")
            sb.appendLine("║ Body:")
            try {
                val source = response.body!!.source()
                source.request(Long.MAX_VALUE)
                val buffer = source.buffer
                
                val contentType = response.body!!.contentType()
                val charset = contentType?.charset(StandardCharsets.UTF_8) ?: StandardCharsets.UTF_8
                
                val bodyString = if (buffer.size <= maxBodySize) {
                    buffer.clone().readString(charset)
                } else {
                    "${buffer.clone().readString(maxBodySize, charset)}... [TRUNCATED ${buffer.size - maxBodySize} bytes]"
                }
                
                // Форматируем JSON если это JSON
                val formattedBody = if (contentType?.toString()?.contains("json") == true && 
                                       JsonUtils.isValidJson(bodyString)) {
                    JsonUtils.formatJson(bodyString)
                } else {
                    bodyString
                }
                
                formattedBody.lines().forEach { line ->
                    sb.appendLine("║   $line")
                }
            } catch (e: Exception) {
                sb.appendLine("║   [Failed to read body: ${e.message}]")
            }
        }
        
        sb.appendLine("╚═══════════════════════════════════════════════════════════════")
        return sb.toString()
    }
    
    /**
     * Логирует HTTP запрос
     */
    fun logRequest(request: Request, includeBody: Boolean = true, maxBodySize: Long = 1024 * 1024) {
        if (logger.isDebugEnabled) {
            logger.debug("\n{}", formatRequest(request, includeBody, maxBodySize))
        }
    }
    
    /**
     * Логирует HTTP ответ
     */
    fun logResponse(response: Response, includeBody: Boolean = true, maxBodySize: Long = 1024 * 1024) {
        if (logger.isDebugEnabled) {
            logger.debug("\n{}", formatResponse(response, includeBody, maxBodySize))
        }
    }
}

/**
 * Interceptor для логирования HTTP запросов и ответов
 */
class LoggingInterceptor(
    private val logRequestBody: Boolean = true,
    private val logResponseBody: Boolean = true,
    private val maxBodySize: Long = 1024 * 1024
) : Interceptor {
    private val logger = LoggerFactory.getLogger(LoggingInterceptor::class.java)
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        
        // Логируем запрос
        if (logger.isDebugEnabled) {
            LoggingUtils.logRequest(request, logRequestBody, maxBodySize)
        }
        
        val startTime = System.currentTimeMillis()
        val response: Response
        
        try {
            response = chain.proceed(request)
        } catch (e: Exception) {
            logger.error("Request failed: ${request.method} ${request.url}", e)
            throw e
        }
        
        val duration = System.currentTimeMillis() - startTime
        
        // Логируем ответ
        if (logger.isDebugEnabled) {
            logger.debug("Request took ${duration}ms")
            
            // Клонируем response body для логирования
            val responseBody = response.body
            val source = responseBody?.source()
            source?.request(Long.MAX_VALUE)
            val buffer = source?.buffer
            
            val contentType = responseBody?.contentType()
            val charset = contentType?.charset(StandardCharsets.UTF_8) ?: StandardCharsets.UTF_8
            
            val bodyString = buffer?.clone()?.readString(charset) ?: ""
            
            // Создаем новый response с клонированным body
            val newResponseBody = bodyString.toResponseBody(contentType)
            val newResponse = response.newBuilder()
                .body(newResponseBody)
                .build()
            
            LoggingUtils.logResponse(newResponse, logResponseBody, maxBodySize)
            
            return newResponse
        }
        
        return response
    }
}