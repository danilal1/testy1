package io.petstore.tests.user

import io.petstore.builders.UserBuilder
import io.petstore.extensions.shouldHaveSize
import io.petstore.extensions.shouldHaveUsername
import io.petstore.service.UserService
import io.petstore.tests.BaseTest
import io.qameta.allure.Description
import io.qameta.allure.Severity
import io.qameta.allure.SeverityLevel
import io.qameta.allure.Step
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInfo

/**
 * Тесты массовых операций для User API
 */
@DisplayName("User Batch Operations Tests")
class UserBatchTests : BaseTest() {
    
    private val userService = UserService()
    
    @Test
    @Tag("smoke")
    @Tag("user")
    @Tag("batch")
    @DisplayName("Создание пользователей через массив")
    @Description("Проверяет создание нескольких пользователей через POST /user/createWithArray")
    @Severity(SeverityLevel.CRITICAL)
    fun testCreateUsersWithArray(testInfo: TestInfo) {
        // Arrange
        val timestamp = System.currentTimeMillis()
        val users = createTestUsers(3, "arrayuser_$timestamp", testInfo)
        
        // Act
        createUsersWithArray(users)
        
        // Assert
        verifyUsersCreated(users)
    }
    
    @Test
    @Tag("smoke")
    @Tag("user")
    @Tag("batch")
    @DisplayName("Создание пользователей через список")
    @Description("Проверяет создание нескольких пользователей через POST /user/createWithList")
    @Severity(SeverityLevel.CRITICAL)
    fun testCreateUsersWithList(testInfo: TestInfo) {
        // Arrange
        val timestamp = System.currentTimeMillis()
        val users = createTestUsers(3, "listuser_$timestamp", testInfo)
        
        // Act
        createUsersWithList(users)
        
        // Assert
        verifyUsersCreated(users)
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("batch")
    @DisplayName("Создание большого количества пользователей через массив")
    @Description("Проверяет создание 10 пользователей одновременно")
    @Severity(SeverityLevel.NORMAL)
    fun testCreateManyUsersWithArray(testInfo: TestInfo) {
        // Arrange
        val timestamp = System.currentTimeMillis()
        val users = createTestUsers(10, "manyarray_$timestamp", testInfo)
        
        // Act
        createUsersWithArray(users)
        
        // Assert
        verifyUsersCreated(users)
        logger.info("Successfully created {} users via array", users.size)
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("batch")
    @DisplayName("Создание большого количества пользователей через список")
    @Description("Проверяет создание 10 пользователей одновременно")
    @Severity(SeverityLevel.NORMAL)
    fun testCreateManyUsersWithList(testInfo: TestInfo) {
        // Arrange
        val timestamp = System.currentTimeMillis()
        val users = createTestUsers(10, "manylist_$timestamp", testInfo)
        
        // Act
        createUsersWithList(users)
        
        // Assert
        verifyUsersCreated(users)
        logger.info("Successfully created {} users via list", users.size)
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("batch")
    @DisplayName("Создание одного пользователя через массив")
    @Description("Проверяет граничный случай - массив с одним пользователем")
    @Severity(SeverityLevel.NORMAL)
    fun testCreateSingleUserWithArray(testInfo: TestInfo) {
        // Arrange
        val timestamp = System.currentTimeMillis()
        val users = createTestUsers(1, "singlearray_$timestamp", testInfo)
        
        // Act
        createUsersWithArray(users)
        
        // Assert
        verifyUsersCreated(users)
        logger.info("Successfully created single user via array")
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("batch")
    @DisplayName("Создание пользователей с различными данными")
    @Description("Проверяет создание пользователей с разными наборами полей")
    @Severity(SeverityLevel.NORMAL)
    fun testCreateUsersWithVariousData(testInfo: TestInfo) {
        // Arrange
        val timestamp = System.currentTimeMillis()
        val users = listOf(
            UserBuilder.aUser()
                .minimal()
                .withUsername("minimal_$timestamp")
                .build(),
            UserBuilder.aUser()
                .full()
                .withUsername("full_$timestamp")
                .build(),
            UserBuilder.aUser()
                .withUsername("partial_$timestamp")
                .withEmail("partial_$timestamp@example.com")
                .withPassword("pass123")
                .build()
        )
        
        users.forEach { testInfo.registerCleanup(it) }
        
        // Act
        createUsersWithList(users)
        
        // Assert
        verifyUsersCreated(users)
        logger.info("Successfully created users with various data")
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("batch")
    @Tag("negative")
    @DisplayName("Создание пользователей с пустым массивом")
    @Description("Проверяет что пустой массив вызывает ошибку")
    @Severity(SeverityLevel.MINOR)
    fun testCreateUsersWithEmptyArray() {
        // Arrange
        val emptyList = emptyList<io.petstore.model.User>()
        
        // Act & Assert
        org.assertj.core.api.Assertions.assertThatThrownBy { 
            userService.createUsersWithArray(emptyList) 
        }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Users list cannot be empty")
        
        logger.info("Correctly rejected empty users array")
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("batch")
    @Tag("negative")
    @DisplayName("Создание пользователей с пустым списком")
    @Description("Проверяет что пустой список вызывает ошибку")
    @Severity(SeverityLevel.MINOR)
    fun testCreateUsersWithEmptyList() {
        // Arrange
        val emptyList = emptyList<io.petstore.model.User>()
        
        // Act & Assert
        org.assertj.core.api.Assertions.assertThatThrownBy { 
            userService.createUsersWithList(emptyList) 
        }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Users list cannot be empty")
        
        logger.info("Correctly rejected empty users list")
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("batch")
    @DisplayName("Создание пользователей с дублирующимися username")
    @Description("Проверяет поведение при попытке создать пользователей с одинаковыми username")
    @Severity(SeverityLevel.NORMAL)
    fun testCreateUsersWithDuplicateUsernames(testInfo: TestInfo) {
        // Arrange
        val timestamp = System.currentTimeMillis()
        val duplicateUsername = "duplicate_$timestamp"
        
        val users = listOf(
            UserBuilder.aUser()
                .withUsername(duplicateUsername)
                .withEmail("user1@example.com")
                .build(),
            UserBuilder.aUser()
                .withUsername(duplicateUsername)
                .withEmail("user2@example.com")
                .build()
        )
        
        testInfo.registerCleanup(users[0])
        
        // Act - API может принять или отклонить
        try {
            createUsersWithList(users)
            logger.info("API accepted duplicate usernames")
        } catch (e: Exception) {
            logger.info("API rejected duplicate usernames: {}", e.message)
        }
    }
    
    // Helper methods
    
    @Step("Создание {count} тестовых пользователей с префиксом {prefix}")
    private fun createTestUsers(count: Int, prefix: String, testInfo: TestInfo): List<io.petstore.model.User> {
        val users = (1..count).map { index ->
            UserBuilder.aUser()
                .withUsername("${prefix}_$index")
                .withEmail("${prefix}_$index@example.com")
                .withPassword("testpass123")
                .withFirstName("User")
                .withLastName("$index")
                .build()
        }
        
        users.forEach { testInfo.registerCleanup(it) }
        logger.info("Created {} test users", count)
        return users
    }
    
    @Step("Создание пользователей через массив")
    private fun createUsersWithArray(users: List<io.petstore.model.User>) {
        userService.createUsersWithArray(users)
        logger.info("Created {} users via array", users.size)
    }
    
    @Step("Создание пользователей через список")
    private fun createUsersWithList(users: List<io.petstore.model.User>) {
        userService.createUsersWithList(users)
        logger.info("Created {} users via list", users.size)
    }
    
    @Step("Проверка создания пользователей")
    private fun verifyUsersCreated(users: List<io.petstore.model.User>) {
        users.forEach { user ->
            val exists = userService.userExists(user.username!!)
            assertThat(exists)
                .`as`("User ${user.username} should exist")
                .isTrue()
        }
        logger.info("Verified that all {} users were created", users.size)
    }
}