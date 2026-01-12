package io.petstore.model

import com.fasterxml.jackson.annotation.JsonProperty

/**
 * Модель пользователя магазина
 *
 * @property id Уникальный идентификатор пользователя
 * @property username Имя пользователя (логин)
 * @property firstName Имя
 * @property lastName Фамилия
 * @property email Email адрес
 * @property password Пароль
 * @property phone Номер телефона
 * @property userStatus Статус пользователя (числовой код)
 */
data class User(
    @JsonProperty("id")
    val id: Long? = null,
    
    @JsonProperty("username")
    val username: String? = null,
    
    @JsonProperty("firstName")
    val firstName: String? = null,
    
    @JsonProperty("lastName")
    val lastName: String? = null,
    
    @JsonProperty("email")
    val email: String? = null,
    
    @JsonProperty("password")
    val password: String? = null,
    
    @JsonProperty("phone")
    val phone: String? = null,
    
    @JsonProperty("userStatus")
    val userStatus: Int? = null
) {
    /**
     * Возвращает полное имя пользователя
     */
    fun fullName(): String = listOfNotNull(firstName, lastName)
        .filter { it.isNotBlank() }
        .joinToString(" ")
    
    /**
     * Проверяет, заполнены ли обязательные поля
     */
    fun hasRequiredFields(): Boolean = !username.isNullOrBlank()
    
    companion object {
        /**
         * Создает минимальный экземпляр пользователя с обязательными полями
         */
        fun minimal(username: String) = User(username = username)
        
        /**
         * Создает полный экземпляр пользователя
         */
        fun full(
            username: String,
            firstName: String,
            lastName: String,
            email: String,
            password: String,
            phone: String? = null,
            userStatus: Int = 0
        ) = User(
            username = username,
            firstName = firstName,
            lastName = lastName,
            email = email,
            password = password,
            phone = phone,
            userStatus = userStatus
        )
    }
}