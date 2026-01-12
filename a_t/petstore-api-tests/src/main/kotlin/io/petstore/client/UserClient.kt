package io.petstore.client

import io.petstore.model.User
import org.slf4j.LoggerFactory

/**
 * Клиент для работы с User API
 * Предоставляет методы для управления пользователями магазина
 */
class UserClient(private val baseClient: BaseClient = BaseClient()) {
    private val logger = LoggerFactory.getLogger(UserClient::class.java)
    
    /**
     * Создает нового пользователя
     *
     * @param user Данные пользователя
     */
    fun createUser(user: User) {
        logger.info("Creating user: {}", user.username)
        baseClient.post<Unit>("user", user)
    }
    
    /**
     * Создает список пользователей из массива
     *
     * @param users Список пользователей для создания
     */
    fun createUsersWithArray(users: List<User>) {
        logger.info("Creating {} users with array", users.size)
        baseClient.post<Unit>("user/createWithArray", users)
    }
    
    /**
     * Создает список пользователей из списка
     *
     * @param users Список пользователей для создания
     */
    fun createUsersWithList(users: List<User>) {
        logger.info("Creating {} users with list", users.size)
        baseClient.post<Unit>("user/createWithList", users)
    }
    
    /**
     * Получает пользователя по имени
     *
     * @param username Имя пользователя
     * @return Данные пользователя
     * @throws NotFoundException если пользователь не найден
     */
    fun getUserByName(username: String): User {
        logger.info("Getting user by username: {}", username)
        return baseClient.get("user/$username")
    }
    
    /**
     * Обновляет пользователя
     *
     * @param username Имя пользователя для обновления
     * @param user Обновленные данные пользователя
     */
    fun updateUser(username: String, user: User) {
        logger.info("Updating user: {}", username)
        baseClient.put<Unit>("user/$username", user)
    }
    
    /**
     * Удаляет пользователя
     *
     * @param username Имя пользователя для удаления
     */
    fun deleteUser(username: String) {
        logger.info("Deleting user: {}", username)
        baseClient.deleteVoid("user/$username")
    }
    
    /**
     * Выполняет вход пользователя в систему
     *
     * @param username Имя пользователя
     * @param password Пароль
     * @return Сообщение с информацией о сессии
     */
    fun login(username: String, password: String): String {
        logger.info("Logging in user: {}", username)
        val response: Map<String, Any> = baseClient.get(
            "user/login",
            queryParams = mapOf(
                "username" to username,
                "password" to password
            )
        )
        return response["message"] as? String ?: "Login successful"
    }
    
    /**
     * Выполняет выход пользователя из системы
     */
    fun logout() {
        logger.info("Logging out current user")
        baseClient.get<Unit>("user/logout")
    }
    
    /**
     * Проверяет существование пользователя
     *
     * @param username Имя пользователя
     * @return true если пользователь существует, false в противном случае
     */
    fun userExists(username: String): Boolean {
        return try {
            getUserByName(username)
            true
        } catch (e: NotFoundException) {
            false
        }
    }
    
    /**
     * Создает пользователя с минимальными данными
     *
     * @param username Имя пользователя
     * @return Созданный пользователь
     */
    fun createSimpleUser(username: String): User {
        val user = User.minimal(username)
        createUser(user)
        return user
    }
    
    /**
     * Создает полного пользователя со всеми данными
     *
     * @param username Имя пользователя
     * @param firstName Имя
     * @param lastName Фамилия
     * @param email Email
     * @param password Пароль
     * @param phone Телефон (опционально)
     * @param userStatus Статус пользователя (по умолчанию 0)
     * @return Созданный пользователь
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
        val user = User.full(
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
     * Обновляет пользователя по его username из объекта User
     *
     * @param user Пользователь с обновленными данными
     */
    fun updateUser(user: User) {
        if (user.username.isNullOrBlank()) {
            throw IllegalArgumentException("Username cannot be null or blank")
        }
        updateUser(user.username, user)
    }
    
    /**
     * Создает нескольких пользователей
     *
     * @param count Количество пользователей для создания
     * @param prefix Префикс для имен пользователей
     * @return Список созданных пользователей
     */
    fun createMultipleUsers(count: Int, prefix: String = "user"): List<User> {
        val users = (1..count).map { index ->
            User.minimal("$prefix$index")
        }
        createUsersWithList(users)
        return users
    }
    
    /**
     * Выполняет вход и возвращает информацию о сессии
     *
     * @param user Пользователь для входа
     * @return Сообщение с информацией о сессии
     */
    fun loginUser(user: User): String {
        if (user.username.isNullOrBlank() || user.password.isNullOrBlank()) {
            throw IllegalArgumentException("Username and password are required for login")
        }
        return login(user.username, user.password)
    }
}