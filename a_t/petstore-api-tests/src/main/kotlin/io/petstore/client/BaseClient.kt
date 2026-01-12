package io.petstore.client

import io.petstore.config.AppConfig
import io.petstore.config.AuthConfig
import io.petstore.utils.JsonUtils
import io.petstore.utils.LoggingInterceptor
import okhttp3.*
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.slf4j.LoggerFactory
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Базовый HTTP клиент для всех API запросов
 * Предоставляет настроенный OkHttpClient с interceptors, retry механизмом и обработкой ошибок
 */
open class BaseClient {
    private val logger = LoggerFactory.getLogger(BaseClient::class.java)
    
    /**
     * Настроенный OkHttpClient
     */
    val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(AppConfig.connectTimeout.seconds, TimeUnit.SECONDS)
            .readTimeout(AppConfig.readTimeout.seconds, TimeUnit.SECONDS)
            .writeTimeout(AppConfig.writeTimeout.seconds, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor())
            .apply {
                if (AppConfig.loggingEnabled) {
                    addInterceptor(
                        LoggingInterceptor(
                            logRequestBody = AppConfig.logRequestBody,
                            logResponseBody = AppConfig.logResponseBody,
                            maxBodySize = AppConfig.maxBodyLogSize
                        )
                    )
                }
            }
            .build()
    }
    
    /**
     * Базовый URL API
     */
    protected val baseUrl: String = AppConfig.fullApiUrl
    
    /**
     * ObjectMapper для сериализации/десериализации
     */
    protected val objectMapper = JsonUtils.objectMapper
    
    /**
     * Выполняет GET запрос
     */
    internal inline fun <reified T> get(
        path: String,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): T {
        val url = buildUrl(path, queryParams)
        val request = buildRequest(url, headers)
        
        return executeRequest(request)
    }
    
    /**
     * Выполняет POST запрос
     */
    internal inline fun <reified T> post(
        path: String,
        body: Any? = null,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): T {
        val url = buildUrl(path, queryParams)
        val requestBody = createRequestBody(body)
        val request = buildRequest(url, headers, "POST", requestBody)
        
        return executeRequest(request)
    }
    
    /**
     * Выполняет PUT запрос
     */
    internal inline fun <reified T> put(
        path: String,
        body: Any? = null,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): T {
        val url = buildUrl(path, queryParams)
        val requestBody = createRequestBody(body)
        val request = buildRequest(url, headers, "PUT", requestBody)
        
        return executeRequest(request)
    }
    
    /**
     * Выполняет DELETE запрос
     */
    internal inline fun <reified T> delete(
        path: String,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): T {
        val url = buildUrl(path, queryParams)
        val request = buildRequest(url, headers, "DELETE")
        
        return executeRequest(request)
    }
    
    /**
     * Выполняет DELETE запрос без возвращаемого значения
     */
    internal fun deleteVoid(
        path: String,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ) {
        val url = buildUrl(path, queryParams)
        val request = buildRequest(url, headers, "DELETE")
        
        executeRequestVoid(request)
    }
    
    /**
     * Загружает файл
     */
    internal inline fun <reified T> uploadFile(
        path: String,
        file: File,
        additionalFields: Map<String, String> = emptyMap(),
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ): T {
        val url = buildUrl(path, queryParams)
        val requestBody = createMultipartBody(file, additionalFields)
        val request = buildRequest(url, headers, "POST", requestBody)
        
        return executeRequest(request)
    }
    
    /**
     * Строит URL с query параметрами
     */
    internal fun buildUrl(path: String, queryParams: Map<String, String>): HttpUrl {
        val fullUrl = "$baseUrl/$path"
        val urlBuilder = fullUrl.toHttpUrlOrNull()?.newBuilder()
            ?: throw IllegalArgumentException("Invalid URL: $fullUrl")
        
        queryParams.forEach { (key, value) ->
            urlBuilder.addQueryParameter(key, value)
        }
        
        return urlBuilder.build()
    }
    
    /**
     * Создает Request
     */
    internal fun buildRequest(
        url: HttpUrl,
        headers: Map<String, String>,
        method: String = "GET",
        body: RequestBody? = null
    ): Request {
        val requestBuilder = Request.Builder()
            .url(url)
            .method(method, body)
        
        headers.forEach { (key, value) ->
            requestBuilder.addHeader(key, value)
        }
        
        return requestBuilder.build()
    }
    
    /**
     * Создает RequestBody из объекта
     */
    internal fun createRequestBody(body: Any?): RequestBody {
        if (body == null) {
            return "".toRequestBody("application/json".toMediaType())
        }
        
        val json = if (body is String) body else JsonUtils.toJson(body)
        return json.toRequestBody("application/json".toMediaType())
    }
    
    /**
     * Создает multipart RequestBody для загрузки файла
     */
    internal fun createMultipartBody(file: File, additionalFields: Map<String, String>): RequestBody {
        val builder = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
        
        // Добавляем дополнительные поля
        additionalFields.forEach { (key, value) ->
            builder.addFormDataPart(key, value)
        }
        
        // Добавляем файл
        val mediaType = "application/octet-stream".toMediaType()
        builder.addFormDataPart(
            "file",
            file.name,
            file.readBytes().toRequestBody(mediaType)
        )
        
        return builder.build()
    }
    
    /**
     * Выполняет запрос и возвращает десериализованный ответ
     */
    internal inline fun <reified T> executeRequest(request: Request): T {
        try {
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    handleErrorResponse(response)
                }
                
                val responseBody = response.body?.string()
                    ?: throw ApiException("Empty response body", response.code)
                
                // Если ожидается Unit, возвращаем Unit
                if (T::class == Unit::class) {
                    return Unit as T
                }
                
                return JsonUtils.fromJson(responseBody)
            }
        } catch (e: IOException) {
            logger.error("Network error during request execution", e)
            throw NetworkException("Network error: ${e.message}", e)
        } catch (e: ApiException) {
            throw e
        } catch (e: Exception) {
            logger.error("Unexpected error during request execution", e)
            throw ApiException("Unexpected error: ${e.message}", cause = e)
        }
    }
    
    /**
     * Выполняет запрос без возвращаемого значения
     */
    internal fun executeRequestVoid(request: Request) {
        try {
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    handleErrorResponse(response)
                }
            }
        } catch (e: IOException) {
            logger.error("Network error during request execution", e)
            throw NetworkException("Network error: ${e.message}", e)
        } catch (e: ApiException) {
            throw e
        } catch (e: Exception) {
            logger.error("Unexpected error during request execution", e)
            throw ApiException("Unexpected error: ${e.message}", cause = e)
        }
    }
    
    /**
     * Обрабатывает ошибочный ответ
     */
    internal fun handleErrorResponse(response: Response): Nothing {
        val errorBody = response.body?.string() ?: "No error details"
        val statusCode = response.code
        
        logger.error("API error: {} - {}", statusCode, errorBody)
        
        throw when (statusCode) {
            400 -> BadRequestException("Bad request: $errorBody", statusCode, errorBody)
            401 -> UnauthorizedException("Unauthorized: $errorBody", statusCode, errorBody)
            403 -> ForbiddenException("Forbidden: $errorBody", statusCode, errorBody)
            404 -> NotFoundException("Not found: $errorBody", statusCode, errorBody)
            405 -> MethodNotAllowedException("Method not allowed: $errorBody", statusCode, errorBody)
            409 -> ConflictException("Conflict: $errorBody", statusCode, errorBody)
            422 -> UnprocessableEntityException("Unprocessable entity: $errorBody", statusCode, errorBody)
            in 500..599 -> ServerException("Server error: $errorBody", statusCode, errorBody)
            else -> ApiException("API error: $errorBody", statusCode, errorBody)
        }
    }
    
    /**
     * Interceptor для добавления аутентификации
     */
    private inner class AuthInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val originalRequest = chain.request()
            val headers = mutableMapOf<String, String>()
            
            // Применяем стратегию аутентификации
            AuthConfig.getAuthStrategy().applyAuth(headers)
            
            val requestBuilder = originalRequest.newBuilder()
            headers.forEach { (key, value) ->
                requestBuilder.addHeader(key, value)
            }
            
            return chain.proceed(requestBuilder.build())
        }
    }
}

/**
 * Базовое исключение API
 */
open class ApiException(
    message: String,
    val statusCode: Int? = null,
    val responseBody: String? = null,
    cause: Throwable? = null
) : RuntimeException(message, cause)

/**
 * Исключение сетевой ошибки
 */
class NetworkException(message: String, cause: Throwable? = null) : ApiException(message, cause = cause)

/**
 * Исключение 400 Bad Request
 */
class BadRequestException(message: String, statusCode: Int, responseBody: String) : 
    ApiException(message, statusCode, responseBody)

/**
 * Исключение 401 Unauthorized
 */
class UnauthorizedException(message: String, statusCode: Int, responseBody: String) : 
    ApiException(message, statusCode, responseBody)

/**
 * Исключение 403 Forbidden
 */
class ForbiddenException(message: String, statusCode: Int, responseBody: String) : 
    ApiException(message, statusCode, responseBody)

/**
 * Исключение 404 Not Found
 */
class NotFoundException(message: String, statusCode: Int, responseBody: String) : 
    ApiException(message, statusCode, responseBody)

/**
 * Исключение 405 Method Not Allowed
 */
class MethodNotAllowedException(message: String, statusCode: Int, responseBody: String) : 
    ApiException(message, statusCode, responseBody)

/**
 * Исключение 409 Conflict
 */
class ConflictException(message: String, statusCode: Int, responseBody: String) : 
    ApiException(message, statusCode, responseBody)

/**
 * Исключение 422 Unprocessable Entity
 */
class UnprocessableEntityException(message: String, statusCode: Int, responseBody: String) : 
    ApiException(message, statusCode, responseBody)

/**
 * Исключение 5xx Server Error
 */
class ServerException(message: String, statusCode: Int, responseBody: String) : 
    ApiException(message, statusCode, responseBody)