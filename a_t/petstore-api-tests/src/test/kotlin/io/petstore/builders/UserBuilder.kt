package io.petstore.builders

import io.github.serpro69.kfaker.Faker
import io.petstore.model.User

/**
 * Builder для создания тестовых данных User
 * Использует Faker для генерации случайных данных
 */
class UserBuilder {
    private val faker = Faker()
    
    private var id: Long? = null
    private var username: String? = faker.internet.domain()
    private var firstName: String? = null
    private var lastName: String? = null
    private var email: String? = null
    private var password: String? = null
    private var phone: String? = null
    private var userStatus: Int? = null
    
    /**
     * Устанавливает ID пользователя
     */
    fun withId(id: Long) = apply { this.id = id }
    
    /**
     * Устанавливает случайный ID
     */
    fun withRandomId() = apply { this.id = faker.random.nextInt(1, 100000).toLong() }
    
    /**
     * Устанавливает username
     */
    fun withUsername(username: String) = apply { this.username = username }
    
    /**
     * Устанавливает случайный username
     */
    fun withRandomUsername() = apply { this.username = faker.internet.domain().replace(".", "_") }
    
    /**
     * Устанавливает имя
     */
    fun withFirstName(firstName: String) = apply { this.firstName = firstName }
    
    /**
     * Устанавливает случайное имя
     */
    fun withRandomFirstName() = apply { this.firstName = faker.name.firstName() }
    
    /**
     * Устанавливает фамилию
     */
    fun withLastName(lastName: String) = apply { this.lastName = lastName }
    
    /**
     * Устанавливает случайную фамилию
     */
    fun withRandomLastName() = apply { this.lastName = faker.name.lastName() }
    
    /**
     * Устанавливает email
     */
    fun withEmail(email: String) = apply { this.email = email }
    
    /**
     * Устанавливает случайный email
     */
    fun withRandomEmail() = apply { this.email = faker.internet.safeEmail() }
    
    /**
     * Устанавливает пароль
     */
    fun withPassword(password: String) = apply { this.password = password }
    
    /**
     * Устанавливает случайный пароль
     */
    fun withRandomPassword() = apply {
        this.password = faker.random.randomString(12)
    }
    
    /**
     * Устанавливает телефон
     */
    fun withPhone(phone: String) = apply { this.phone = phone }
    
    /**
     * Устанавливает случайный телефон
     */
    fun withRandomPhone() = apply { this.phone = faker.phoneNumber.phoneNumber() }
    
    /**
     * Устанавливает статус пользователя
     */
    fun withUserStatus(userStatus: Int) = apply { this.userStatus = userStatus }
    
    /**
     * Устанавливает случайный статус
     */
    fun withRandomUserStatus() = apply { this.userStatus = faker.random.nextInt(0, 10) }
    
    /**
     * Устанавливает активный статус
     */
    fun asActive() = apply { this.userStatus = 1 }
    
    /**
     * Устанавливает неактивный статус
     */
    fun asInactive() = apply { this.userStatus = 0 }
    
    /**
     * Создает минимального пользователя (только username)
     */
    fun minimal() = apply {
        this.id = null
        this.firstName = null
        this.lastName = null
        this.email = null
        this.password = null
        this.phone = null
        this.userStatus = null
    }
    
    /**
     * Создает полного пользователя со всеми полями
     */
    fun full() = apply {
        if (this.id == null) withRandomId()
        if (this.username == null) withRandomUsername()
        if (this.firstName == null) withRandomFirstName()
        if (this.lastName == null) withRandomLastName()
        if (this.email == null) withRandomEmail()
        if (this.password == null) withRandomPassword()
        if (this.phone == null) withRandomPhone()
        if (this.userStatus == null) withRandomUserStatus()
    }
    
    /**
     * Строит объект User
     */
    fun build(): User {
        return User(
            id = id,
            username = username,
            firstName = firstName,
            lastName = lastName,
            email = email,
            password = password,
            phone = phone,
            userStatus = userStatus
        )
    }
    
    companion object {
        /**
         * Создает новый builder
         */
        fun aUser() = UserBuilder()
        
        /**
         * Создает минимального пользователя
         */
        fun minimalUser() = UserBuilder().minimal().build()
        
        /**
         * Создает полного пользователя
         */
        fun fullUser() = UserBuilder().full().build()
        
        /**
         * Создает активного пользователя
         */
        fun activeUser() = UserBuilder().full().asActive().build()
        
        /**
         * Создает неактивного пользователя
         */
        fun inactiveUser() = UserBuilder().full().asInactive().build()
        
        /**
         * Создает пользователя с конкретным username
         */
        fun userWithUsername(username: String) = UserBuilder()
            .withUsername(username)
            .withRandomPassword()
            .withRandomEmail()
            .build()
        
        /**
         * Создает список пользователей
         */
        fun users(count: Int, configure: UserBuilder.() -> Unit = {}): List<User> {
            return (1..count).map {
                UserBuilder().apply(configure).build()
            }
        }
        
        /**
         * Создает пользователя для тестирования аутентификации
         */
        fun authUser(username: String = "testuser", password: String = "testpass123") = UserBuilder()
            .withUsername(username)
            .withPassword(password)
            .withRandomEmail()
            .withRandomFirstName()
            .withRandomLastName()
            .build()
    }
}