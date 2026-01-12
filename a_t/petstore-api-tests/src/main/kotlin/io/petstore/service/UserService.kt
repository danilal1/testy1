package io.petstore.service

import io.petstore.client.UserClient
import io.petstore.model.User
import io.petstore.utils.RetryUtils
import org.slf4j.LoggerFactory

/**
 * Сервис для работы с пользователями
 * Предоставляет бизнес-логику поверх UserClient
 */
class UserService(private val userClient: UserClient = UserClient()) {
    private val logger = LoggerFactory.getLogger(UserService::class.java)
    
    /**
     * Создает пользователя с валидацией
     */
    fun createUser(user: User) {
        validateUser(user)
        
        RetryUtils.executeHttpWithRetry("createUser") {
            userClient.createUser(user)
        }
    }
    
    /**
     * Создает список пользователей из массива
     */
    fun createUsersWithArray(users: List<User>) {
        if (users.isEmpty()) {
            throw IllegalArgumentException("Users list cannot be empty")
        }
        
        users.forEach { validateUser(it) }
        
        RetryUtils.executeHttpWithRetry("createUsersWithArray") {
            userClient.createUsersWithArray(users)
        }
    }
    
    /**
     * Создает список пользователей из списка
     */
    fun createUsersWithList(users: List<User>) {
        if (users.isEmpty()) {
            throw IllegalArgumentException("Users list cannot be empty")
        }
        
        users.forEach { validateUser(it) }
        
        RetryUtils.executeHttpWithRetry("createUsersWithList") {
            userClient.createUsersWithList(users)
        }
    }
    
    /**
     * Получает пользователя по имени
     */
    fun getUserByName(username: String): User {
        validateUsername(username)
        
        return RetryUtils.executeHttpWithRetry("getUserByName") {
            userClient.getUserByName(username)
        }
    }
    
    /**
     * Обновляет пользователя
     */
    fun updateUser(username: String, user: User) {
        validateUsername(username)
        validateUser(user)
        
        RetryUtils.executeHttpWithRetry("updateUser") {
            userClient.updateUser(username, user)
        }
    }
    
    /**
     * Удаляет пользователя
     */
    fun deleteUser(username: String) {
        validateUsername(username)
        
        RetryUtils.executeHttpWithRetry("deleteUser") {
            userClient.deleteUser(username)
        }
    }
    
    /**
     * Выполняет вход пользователя
     */
    fun login(username: String, password: String): String {
        validateUsername(username)
        validatePassword(password)
        
        return RetryUtils.executeHttpWithRetry("login") {
            userClient.login(username, password)
        }
    }
    
    /**
     * Выполняет выход пользователя
     */
    fun logout() {
        RetryUtils.executeHttpWithRetry("logout") {
            userClient.logout()
        }
    }
    
    /**
     * Проверяет существование пользователя
     */
    fun userExists(username: String): Boolean {
        return try {
            getUserByName(username)
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Создает пользователя с минимальными данными
     */
    fun createSimpleUser(username: String): User {
        val user = User(username = username)
        createUser(user)
        return user
    }
    
    /**
     * Создает полного пользователя
     */
    fun createFullUser(
        username: String,
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        phone: String? = null,
        userStatus: Int = 0
    ): User {
        val user = User(
            username = username,
            firstName = firstName,
            lastName = lastName,
            email = email,
            password = password,
            phone = phone,
            userStatus = userStatus
        )
        createUser(user)
        return user
    }
    
    /**
     * Валидирует пользователя
     */
    private fun validateUser(user: User) {
        if (user.username.isNullOrBlank()) {
            throw IllegalArgumentException("Username cannot be blank")
        }
        
        if (user.username!!.length > 50) {
            throw IllegalArgumentException("Username is too long (max 50 characters)")
        }
        
        user.email?.let { email ->
            if (!email.contains("@")) {
                throw IllegalArgumentException("Invalid email format")
            }
        }
    }
    
    /**
     * Валидирует username
     */
    private fun validateUsername(username: String) {
        if (username.isBlank()) {
            throw IllegalArgumentException("Username cannot be blank")
        }
    }
    
    /**
     * Валидирует пароль
     */
    private fun validatePassword(password: String) {
        if (password.isBlank()) {
            throw IllegalArgumentException("Password cannot be blank")
        }
    }
}