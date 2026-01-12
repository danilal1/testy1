package io.petstore.utils

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import org.slf4j.LoggerFactory

/**
 * Утилиты для работы с JSON
 */
object JsonUtils {
    internal val logger = LoggerFactory.getLogger(JsonUtils::class.java)
    
    /**
     * Настроенный ObjectMapper для сериализации/десериализации
     */
    val objectMapper: ObjectMapper = jacksonObjectMapper().apply {
        // Регистрируем модуль для работы с Java Time API
        registerModule(JavaTimeModule())
        
        // Настройки сериализации
        configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
        configure(SerializationFeature.INDENT_OUTPUT, false)
        configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false)
        
        // Настройки десериализации
        configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true)
        configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true)
        
        // Не включать null значения в JSON
        setSerializationInclusion(JsonInclude.Include.NON_NULL)
    }
    
    /**
     * ObjectMapper для pretty print
     */
    val prettyMapper: ObjectMapper = objectMapper.copy().apply {
        configure(SerializationFeature.INDENT_OUTPUT, true)
    }
    
    /**
     * Сериализует объект в JSON строку
     */
    fun <T> toJson(obj: T): String {
        return try {
            objectMapper.writeValueAsString(obj)
        } catch (e: Exception) {
            logger.error("Failed to serialize object to JSON", e)
            throw JsonSerializationException("Failed to serialize object to JSON: ${e.message}", e)
        }
    }
    
    /**
     * Сериализует объект в JSON строку с форматированием
     */
    fun <T> toPrettyJson(obj: T): String {
        return try {
            prettyMapper.writeValueAsString(obj)
        } catch (e: Exception) {
            logger.error("Failed to serialize object to pretty JSON", e)
            throw JsonSerializationException("Failed to serialize object to pretty JSON: ${e.message}", e)
        }
    }
    
    /**
     * Десериализует JSON строку в объект
     */
    inline fun <reified T> fromJson(json: String): T {
        return try {
            objectMapper.readValue(json)
        } catch (e: Exception) {
            LoggerFactory.getLogger(JsonUtils::class.java).error("Failed to deserialize JSON to ${T::class.simpleName}", e)
            throw JsonDeserializationException("Failed to deserialize JSON to ${T::class.simpleName}: ${e.message}", e)
        }
    }
    
    /**
     * Десериализует JSON строку в объект с указанным классом
     */
    fun <T> fromJson(json: String, clazz: Class<T>): T {
        return try {
            objectMapper.readValue(json, clazz)
        } catch (e: Exception) {
            logger.error("Failed to deserialize JSON to ${clazz.simpleName}", e)
            throw JsonDeserializationException("Failed to deserialize JSON to ${clazz.simpleName}: ${e.message}", e)
        }
    }
    
    /**
     * Конвертирует объект в Map
     */
    fun <T> toMap(obj: T): Map<String, Any?> {
        return try {
            objectMapper.convertValue(obj, Map::class.java) as Map<String, Any?>
        } catch (e: Exception) {
            logger.error("Failed to convert object to Map", e)
            throw JsonSerializationException("Failed to convert object to Map: ${e.message}", e)
        }
    }
    
    /**
     * Конвертирует Map в объект
     */
    inline fun <reified T> fromMap(map: Map<String, Any?>): T {
        return try {
            objectMapper.convertValue(map, T::class.java)
        } catch (e: Exception) {
            LoggerFactory.getLogger(JsonUtils::class.java).error("Failed to convert Map to ${T::class.simpleName}", e)
            throw JsonDeserializationException("Failed to convert Map to ${T::class.simpleName}: ${e.message}", e)
        }
    }
    
    /**
     * Сравнивает два JSON объекта
     * @return true если объекты эквивалентны
     */
    fun <T> areEqual(obj1: T, obj2: T): Boolean {
        return try {
            val json1 = objectMapper.writeValueAsString(obj1)
            val json2 = objectMapper.writeValueAsString(obj2)
            
            val tree1 = objectMapper.readTree(json1)
            val tree2 = objectMapper.readTree(json2)
            
            tree1 == tree2
        } catch (e: Exception) {
            logger.error("Failed to compare JSON objects", e)
            false
        }
    }
    
    /**
     * Сравнивает JSON строки
     * @return true если JSON эквивалентны
     */
    fun areJsonStringsEqual(json1: String, json2: String): Boolean {
        return try {
            val tree1 = objectMapper.readTree(json1)
            val tree2 = objectMapper.readTree(json2)
            tree1 == tree2
        } catch (e: Exception) {
            logger.error("Failed to compare JSON strings", e)
            false
        }
    }
    
    /**
     * Проверяет, является ли строка валидным JSON
     */
    fun isValidJson(json: String): Boolean {
        return try {
            objectMapper.readTree(json)
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Форматирует JSON строку (делает pretty print)
     */
    fun formatJson(json: String): String {
        return try {
            val tree = objectMapper.readTree(json)
            prettyMapper.writeValueAsString(tree)
        } catch (e: Exception) {
            logger.error("Failed to format JSON", e)
            json
        }
    }
    
    /**
     * Минифицирует JSON строку (убирает форматирование)
     */
    fun minifyJson(json: String): String {
        return try {
            val tree = objectMapper.readTree(json)
            objectMapper.writeValueAsString(tree)
        } catch (e: Exception) {
            logger.error("Failed to minify JSON", e)
            json
        }
    }
}

/**
 * Исключение при сериализации JSON
 */
class JsonSerializationException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

/**
 * Исключение при десериализации JSON
 */
class JsonDeserializationException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)