package io.petstore.config

import com.typesafe.config.ConfigFactory

/**
 * Конфигурация аутентификации
 * Поддерживает различные стратегии аутентификации (API Key, OAuth2)
 */
object AuthConfig {
    private val config = ConfigFactory.load()
    
    /**
     * Тип аутентификации (API_KEY, OAUTH2, NONE)
     */
    val authType: AuthType = AuthType.fromString(
        System.getenv("AUTH_TYPE") ?: try {
            config.getString("auth.type")
        } catch (e: Exception) {
            "NONE"
        }
    )
    
    /**
     * API Key для аутентификации
     */
    val apiKey: String = System.getenv("API_KEY") ?: try {
        config.getString("auth.apiKey")
    } catch (e: Exception) {
        ""
    }
    
    /**
     * Имя заголовка для API Key
     */
    val apiKeyHeader: String = System.getenv("API_KEY_HEADER") ?: try {
        config.getString("auth.apiKeyHeader")
    } catch (e: Exception) {
        "api_key"
    }
    
    /**
     * OAuth2 Client ID
     */
    val oauth2ClientId: String = System.getenv("OAUTH2_CLIENT_ID") ?: try {
        config.getString("auth.oauth2.clientId")
    } catch (e: Exception) {
        ""
    }
    
    /**
     * OAuth2 Client Secret
     */
    val oauth2ClientSecret: String = System.getenv("OAUTH2_CLIENT_SECRET") ?: try {
        config.getString("auth.oauth2.clientSecret")
    } catch (e: Exception) {
        ""
    }
    
    /**
     * OAuth2 Token URL
     */
    val oauth2TokenUrl: String = System.getenv("OAUTH2_TOKEN_URL") ?: try {
        config.getString("auth.oauth2.tokenUrl")
    } catch (e: Exception) {
        ""
    }
    
    /**
     * OAuth2 Scope
     */
    val oauth2Scope: String = System.getenv("OAUTH2_SCOPE") ?: try {
        config.getString("auth.oauth2.scope")
    } catch (e: Exception) {
        ""
    }
    
    /**
     * Получает стратегию аутентификации
     */
    fun getAuthStrategy(): AuthStrategy {
        return when (authType) {
            AuthType.API_KEY -> ApiKeyAuthStrategy(apiKey, apiKeyHeader)
            AuthType.OAUTH2 -> OAuth2AuthStrategy(
                clientId = oauth2ClientId,
                clientSecret = oauth2ClientSecret,
                tokenUrl = oauth2TokenUrl,
                scope = oauth2Scope
            )
            AuthType.NONE -> NoAuthStrategy()
        }
    }
}

/**
 * Типы аутентификации
 */
enum class AuthType {
    API_KEY,
    OAUTH2,
    NONE;
    
    companion object {
        fun fromString(value: String): AuthType {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: NONE
        }
    }
}

/**
 * Интерфейс стратегии аутентификации
 */
sealed interface AuthStrategy {
    /**
     * Применяет аутентификацию к заголовкам запроса
     */
    fun applyAuth(headers: MutableMap<String, String>)
    
    /**
     * Проверяет, настроена ли аутентификация
     */
    fun isConfigured(): Boolean
}

/**
 * Стратегия аутентификации через API Key
 */
data class ApiKeyAuthStrategy(
    val apiKey: String,
    val headerName: String = "api_key"
) : AuthStrategy {
    override fun applyAuth(headers: MutableMap<String, String>) {
        if (apiKey.isNotBlank()) {
            headers[headerName] = apiKey
        }
    }
    
    override fun isConfigured(): Boolean = apiKey.isNotBlank()
}

/**
 * Стратегия аутентификации через OAuth2
 */
data class OAuth2AuthStrategy(
    val clientId: String,
    val clientSecret: String,
    val tokenUrl: String,
    val scope: String = ""
) : AuthStrategy {
    @Volatile
    private var cachedToken: String? = null
    
    @Volatile
    private var tokenExpirationTime: Long = 0
    
    override fun applyAuth(headers: MutableMap<String, String>) {
        val token = getAccessToken()
        if (token.isNotBlank()) {
            headers["Authorization"] = "Bearer $token"
        }
    }
    
    override fun isConfigured(): Boolean {
        return clientId.isNotBlank() && 
               clientSecret.isNotBlank() && 
               tokenUrl.isNotBlank()
    }
    
    /**
     * Получает access token (с кешированием)
     */
    private fun getAccessToken(): String {
        if (cachedToken != null && System.currentTimeMillis() < tokenExpirationTime) {
            return cachedToken!!
        }
        
        // В реальном приложении здесь был бы запрос к OAuth2 серверу
        // Для примера возвращаем пустую строку
        return ""
    }
    
    /**
     * Обновляет access token
     */
    fun refreshToken() {
        cachedToken = null
        tokenExpirationTime = 0
    }
}

/**
 * Стратегия без аутентификации
 */
class NoAuthStrategy : AuthStrategy {
    override fun applyAuth(headers: MutableMap<String, String>) {
        // Ничего не делаем
    }
    
    override fun isConfigured(): Boolean = true
}