package io.petstore.model

import com.fasterxml.jackson.annotation.JsonProperty

/**
 * Стандартный ответ API для операций
 *
 * @property code Код ответа
 * @property type Тип ответа
 * @property message Сообщение ответа
 */
data class ApiResponse(
    @JsonProperty("code")
    val code: Int? = null,
    
    @JsonProperty("type")
    val type: String? = null,
    
    @JsonProperty("message")
    val message: String? = null
) {
    /**
     * Проверяет, успешен ли ответ (код 200-299)
     */
    fun isSuccess(): Boolean = code in 200..299
    
    /**
     * Проверяет, является ли ответ ошибкой клиента (код 400-499)
     */
    fun isClientError(): Boolean = code in 400..499
    
    /**
     * Проверяет, является ли ответ ошибкой сервера (код 500-599)
     */
    fun isServerError(): Boolean = code in 500..599
    
    /**
     * Проверяет, содержит ли ответ ошибку
     */
    fun isError(): Boolean = isClientError() || isServerError()
    
    companion object {
        /**
         * Создает успешный ответ
         */
        fun success(message: String = "Success", code: Int = 200) = ApiResponse(
            code = code,
            type = "success",
            message = message
        )
        
        /**
         * Создает ответ с ошибкой
         */
        fun error(message: String, code: Int = 500) = ApiResponse(
            code = code,
            type = "error",
            message = message
        )
    }
}