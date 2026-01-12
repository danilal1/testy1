package io.petstore.tests.user

import io.petstore.builders.UserBuilder
import io.petstore.extensions.*
import io.petstore.service.UserService
import io.petstore.tests.BaseTest
import io.qameta.allure.Description
import io.qameta.allure.Severity
import io.qameta.allure.SeverityLevel
import io.qameta.allure.Step
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInfo

/**
 * Тесты CRUD операций для User API
 */
@DisplayName("User CRUD Operations Tests")
class UserCrudTests : BaseTest() {
    
    private val userService = UserService()
    
    @Test
    @Tag("smoke")
    @Tag("user")
    @Tag("crud")
    @DisplayName("Создание пользователя")
    @Description("Проверяет успешное создание пользователя через POST /user")
    @Severity(SeverityLevel.CRITICAL)
    fun testCreateUser(testInfo: TestInfo) {
        // Arrange
        val testUser = createTestUser("testuser_${System.currentTimeMillis()}")
        
        // Act
        createUserWithCleanup(testUser, testInfo)
        
        // Assert
        verifyUserCreated(testUser.username!!)
    }
    
    @Test
    @Tag("smoke")
    @Tag("user")
    @Tag("crud")
    @DisplayName("Получение пользователя по username")
    @Description("Проверяет успешное получение пользователя через GET /user/{username}")
    @Severity(SeverityLevel.CRITICAL)
    fun testGetUserByName(testInfo: TestInfo) {
        // Arrange
        val testUser = createTestUser("getuser_${System.currentTimeMillis()}")
        createUserWithCleanup(testUser, testInfo)
        
        // Act
        val retrievedUser = getUserByName(testUser.username!!)
        
        // Assert
        verifyUsersAreEqual(retrievedUser, testUser)
    }
    
    @Test
    @Tag("smoke")
    @Tag("user")
    @Tag("crud")
    @DisplayName("Обновление пользователя")
    @Description("Проверяет успешное обновление пользователя через PUT /user/{username}")
    @Severity(SeverityLevel.CRITICAL)
    fun testUpdateUser(testInfo: TestInfo) {
        // Arrange
        val testUser = createTestUser("updateuser_${System.currentTimeMillis()}")
        createUserWithCleanup(testUser, testInfo)
        
        val updatedUserData = testUser.copy(
            firstName = "UpdatedFirstName",
            lastName = "UpdatedLastName",
            email = "updated@example.com"
        )
        
        // Act
        updateUser(testUser.username!!, updatedUserData)
        
        // Assert
        verifyUserUpdated(testUser.username!!, updatedUserData)
    }
    
    @Test
    @Tag("smoke")
    @Tag("user")
    @Tag("crud")
    @DisplayName("Удаление пользователя")
    @Description("Проверяет успешное удаление пользователя через DELETE /user/{username}")
    @Severity(SeverityLevel.CRITICAL)
    fun testDeleteUser(testInfo: TestInfo) {
        // Arrange
        val testUser = createTestUser("deleteuser_${System.currentTimeMillis()}")
        userService.createUser(testUser)
        
        // Act
        deleteUser(testUser.username!!)
        
        // Assert
        verifyUserDeleted(testUser.username!!)
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("crud")
    @DisplayName("Создание пользователя с минимальными данными")
    @Description("Проверяет создание пользователя только с username")
    @Severity(SeverityLevel.NORMAL)
    fun testCreateUserWithMinimalData(testInfo: TestInfo) {
        // Arrange
        val minimalUser = UserBuilder.aUser()
            .minimal()
            .withUsername("minimaluser_${System.currentTimeMillis()}")
            .build()
        
        // Act
        createUserWithCleanup(minimalUser, testInfo)
        
        // Assert
        val retrievedUser = getUserByName(minimalUser.username!!)
        retrievedUser.shouldHaveUsername(minimalUser.username!!)
        logger.info("Successfully created user with minimal data")
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("crud")
    @DisplayName("Создание пользователя со всеми полями")
    @Description("Проверяет создание пользователя со всеми возможными полями")
    @Severity(SeverityLevel.NORMAL)
    fun testCreateUserWithFullData(testInfo: TestInfo) {
        // Arrange
        val fullUser = UserBuilder.aUser()
            .full()
            .withUsername("fulluser_${System.currentTimeMillis()}")
            .withFirstName("John")
            .withLastName("Doe")
            .withEmail("john.doe@example.com")
            .withPassword("securepass123")
            .withPhone("+1234567890")
            .asActive()
            .build()
        
        // Act
        createUserWithCleanup(fullUser, testInfo)
        
        // Assert
        val retrievedUser = getUserByName(fullUser.username!!)
        softly {
            retrievedUser.shouldHaveUsername(fullUser.username!!)
            retrievedUser.shouldHaveFirstName(fullUser.firstName!!)
            retrievedUser.shouldHaveLastName(fullUser.lastName!!)
            retrievedUser.shouldHaveEmail(fullUser.email!!)
            retrievedUser.shouldHavePhone(fullUser.phone!!)
            retrievedUser.shouldBeActive()
        }
        logger.info("Successfully created user with full data")
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("crud")
    @DisplayName("Обновление email пользователя")
    @Description("Проверяет обновление только email пользователя")
    @Severity(SeverityLevel.NORMAL)
    fun testUpdateUserEmail(testInfo: TestInfo) {
        // Arrange
        val testUser = createTestUser("emailuser_${System.currentTimeMillis()}")
        createUserWithCleanup(testUser, testInfo)
        
        val newEmail = "newemail@example.com"
        val updatedUser = testUser.copy(email = newEmail)
        
        // Act
        updateUser(testUser.username!!, updatedUser)
        
        // Assert
        val retrievedUser = getUserByName(testUser.username!!)
        retrievedUser.shouldHaveEmail(newEmail)
        logger.info("Successfully updated user email")
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("crud")
    @DisplayName("Обновление статуса пользователя")
    @Description("Проверяет изменение userStatus")
    @Severity(SeverityLevel.NORMAL)
    fun testUpdateUserStatus(testInfo: TestInfo) {
        // Arrange
        val testUser = createTestUser("statususer_${System.currentTimeMillis()}")
        createUserWithCleanup(testUser, testInfo)
        
        val updatedUser = testUser.copy(userStatus = 5)
        
        // Act
        updateUser(testUser.username!!, updatedUser)
        
        // Assert
        val retrievedUser = getUserByName(testUser.username!!)
        retrievedUser.shouldHaveUserStatus(5)
        logger.info("Successfully updated user status")
    }
    
    // Helper methods
    
    @Step("Создание тестового пользователя с username {username}")
    private fun createTestUser(username: String) = UserBuilder.aUser()
        .withUsername(username)
        .withFirstName("Test")
        .withLastName("User")
        .withEmail("$username@example.com")
        .withPassword("testpass123")
        .withPhone("+1234567890")
        .asActive()
        .build()
    
    @Step("Создание пользователя с автоматической очисткой")
    private fun createUserWithCleanup(user: io.petstore.model.User, testInfo: TestInfo) {
        userService.createUser(user)
        testInfo.registerCleanup(user)
        logger.info("Created user: {}", user.username)
    }
    
    @Step("Получение пользователя по username: {username}")
    private fun getUserByName(username: String) = userService.getUserByName(username)
    
    @Step("Обновление пользователя {username}")
    private fun updateUser(username: String, user: io.petstore.model.User) = 
        userService.updateUser(username, user)
    
    @Step("Удаление пользователя {username}")
    private fun deleteUser(username: String) = userService.deleteUser(username)
    
    @Step("Проверка создания пользователя")
    private fun verifyUserCreated(username: String) {
        val exists = userService.userExists(username)
        org.assertj.core.api.Assertions.assertThat(exists)
            .`as`("User should exist after creation")
            .isTrue()
        logger.info("User created successfully: {}", username)
    }
    
    @Step("Проверка равенства пользователей")
    private fun verifyUsersAreEqual(actual: io.petstore.model.User, expected: io.petstore.model.User) {
        actual.shouldBeEqualTo(expected, ignoreId = true, ignorePassword = true)
        logger.info("Users are equal")
    }
    
    @Step("Проверка обновления пользователя")
    private fun verifyUserUpdated(username: String, expected: io.petstore.model.User) {
        val updated = getUserByName(username)
        softly {
            updated.shouldHaveFirstName(expected.firstName!!)
            updated.shouldHaveLastName(expected.lastName!!)
            updated.shouldHaveEmail(expected.email!!)
        }
        logger.info("User updated successfully")
    }
    
    @Step("Проверка удаления пользователя")
    private fun verifyUserDeleted(username: String) {
        val exists = userService.userExists(username)
        org.assertj.core.api.Assertions.assertThat(exists)
            .`as`("User should not exist after deletion")
            .isFalse()
        logger.info("User deleted successfully")
    }
}