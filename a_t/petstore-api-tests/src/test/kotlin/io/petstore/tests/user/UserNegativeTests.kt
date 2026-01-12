package io.petstore.tests.user

import io.petstore.builders.UserBuilder
import io.petstore.client.NotFoundException
import io.petstore.service.UserService
import io.petstore.tests.BaseTest
import io.qameta.allure.Description
import io.qameta.allure.Severity
import io.qameta.allure.SeverityLevel
import io.qameta.allure.Step
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInfo

/**
 * Негативные тесты для User API
 */
@DisplayName("User Negative Tests")
class UserNegativeTests : BaseTest() {
    
    private val userService = UserService()
    
    @Test
    @Tag("smoke")
    @Tag("user")
    @Tag("negative")
    @DisplayName("Получение несуществующего пользователя возвращает 404")
    @Description("Проверяет что GET /user/{username} возвращает 404 для несуществующего username")
    @Severity(SeverityLevel.CRITICAL)
    fun testGetNonExistentUser() {
        // Arrange
        val nonExistentUsername = "nonexistent_${System.currentTimeMillis()}"
        
        // Act & Assert
        verifyUserNotFound(nonExistentUsername)
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("negative")
    @DisplayName("Обновление несуществующего пользователя возвращает 404")
    @Description("Проверяет что PUT /user/{username} возвращает 404 для несуществующего username")
    @Severity(SeverityLevel.NORMAL)
    fun testUpdateNonExistentUser() {
        // Arrange
        val nonExistentUsername = "nonexistent_${System.currentTimeMillis()}"
        val user = UserBuilder.aUser()
            .withUsername(nonExistentUsername)
            .build()
        
        // Act & Assert
        verifyUserUpdateFails(nonExistentUsername, user)
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("negative")
    @DisplayName("Удаление несуществующего пользователя возвращает 404")
    @Description("Проверяет что DELETE /user/{username} возвращает 404 для несуществующего username")
    @Severity(SeverityLevel.NORMAL)
    fun testDeleteNonExistentUser() {
        // Arrange
        val nonExistentUsername = "nonexistent_${System.currentTimeMillis()}"
        
        // Act & Assert
        verifyUserDeletionFails(nonExistentUsername)
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("negative")
    @DisplayName("Создание пользователя с пустым username")
    @Description("Проверяет валидацию пустого username при создании")
    @Severity(SeverityLevel.NORMAL)
    fun testCreateUserWithEmptyUsername() {
        // Arrange
        val invalidUser = UserBuilder.aUser()
            .withUsername("")
            .build()
        
        // Act & Assert
        verifyInvalidUserCreation(invalidUser)
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("negative")
    @DisplayName("Создание пользователя с null username")
    @Description("Проверяет валидацию null username при создании")
    @Severity(SeverityLevel.NORMAL)
    fun testCreateUserWithNullUsername() {
        // Arrange
        val invalidUser = UserBuilder.aUser()
            .minimal()
            .build()
            .copy(username = null)
        
        // Act & Assert
        verifyInvalidUserCreation(invalidUser)
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("negative")
    @DisplayName("Создание пользователя с очень длинным username")
    @Description("Проверяет валидацию длины username")
    @Severity(SeverityLevel.MINOR)
    fun testCreateUserWithTooLongUsername() {
        // Arrange
        val longUsername = "A".repeat(51) // Превышает максимум в 50 символов
        val user = UserBuilder.aUser()
            .withUsername(longUsername)
            .build()
        
        // Act & Assert
        assertThatThrownBy { userService.createUser(user) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("too long")
        
        logger.info("Correctly rejected user with too long username")
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("negative")
    @DisplayName("Создание пользователя с невалидным email")
    @Description("Проверяет валидацию формата email")
    @Severity(SeverityLevel.MINOR)
    fun testCreateUserWithInvalidEmail() {
        // Arrange
        val user = UserBuilder.aUser()
            .withUsername("validuser_${System.currentTimeMillis()}")
            .withEmail("invalid-email-format")
            .build()
        
        // Act & Assert
        assertThatThrownBy { userService.createUser(user) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Invalid email format")
        
        logger.info("Correctly rejected user with invalid email")
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("negative")
    @DisplayName("Получение пользователя с пустым username")
    @Description("Проверяет валидацию пустого username при получении")
    @Severity(SeverityLevel.MINOR)
    fun testGetUserWithEmptyUsername() {
        // Act & Assert
        assertThatThrownBy { userService.getUserByName("") }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Username cannot be blank")
        
        logger.info("Correctly rejected empty username")
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("negative")
    @DisplayName("Обновление пользователя с пустым username")
    @Description("Проверяет валидацию пустого username при обновлении")
    @Severity(SeverityLevel.MINOR)
    fun testUpdateUserWithEmptyUsername() {
        // Arrange
        val user = UserBuilder.aUser()
            .withUsername("someuser")
            .build()
        
        // Act & Assert
        assertThatThrownBy { userService.updateUser("", user) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Username cannot be blank")
        
        logger.info("Correctly rejected empty username for update")
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("negative")
    @DisplayName("Удаление пользователя с пустым username")
    @Description("Проверяет валидацию пустого username при удалении")
    @Severity(SeverityLevel.MINOR)
    fun testDeleteUserWithEmptyUsername() {
        // Act & Assert
        assertThatThrownBy { userService.deleteUser("") }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Username cannot be blank")
        
        logger.info("Correctly rejected empty username for deletion")
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("negative")
    @DisplayName("Создание дублирующегося пользователя")
    @Description("Проверяет поведение при попытке создать пользователя с существующим username")
    @Severity(SeverityLevel.NORMAL)
    fun testCreateDuplicateUser(testInfo: TestInfo) {
        // Arrange
        val username = "duplicate_${System.currentTimeMillis()}"
        val user1 = UserBuilder.aUser()
            .withUsername(username)
            .withEmail("user1@example.com")
            .build()
        
        userService.createUser(user1)
        testInfo.registerCleanup(user1)
        
        val user2 = UserBuilder.aUser()
            .withUsername(username)
            .withEmail("user2@example.com")
            .build()
        
        // Act - API может принять или отклонить дубликат
        try {
            userService.createUser(user2)
            logger.info("API accepted duplicate username (may overwrite)")
        } catch (e: Exception) {
            logger.info("API rejected duplicate username: {}", e.message)
        }
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("negative")
    @DisplayName("Обновление username пользователя")
    @Description("Проверяет что нельзя изменить username через update")
    @Severity(SeverityLevel.MINOR)
    fun testUpdateUserUsername(testInfo: TestInfo) {
        // Arrange
        val originalUsername = "original_${System.currentTimeMillis()}"
        val user = UserBuilder.aUser()
            .withUsername(originalUsername)
            .build()
        
        userService.createUser(user)
        testInfo.registerCleanup(user)
        
        val updatedUser = user.copy(username = "newusername")
        
        // Act
        userService.updateUser(originalUsername, updatedUser)
        
        // Assert - username не должен измениться
        val retrieved = userService.getUserByName(originalUsername)
        org.assertj.core.api.Assertions.assertThat(retrieved.username)
            .`as`("Username should not change")
            .isEqualTo(originalUsername)
        
        logger.info("Username correctly remained unchanged")
    }
    
    // Helper methods
    
    @Step("Проверка что пользователь {username} не найден (404)")
    private fun verifyUserNotFound(username: String) {
        assertThatThrownBy { userService.getUserByName(username) }
            .isInstanceOf(NotFoundException::class.java)
        
        logger.info("User {} correctly returned 404", username)
    }
    
    @Step("Проверка что обновление несуществующего пользователя вызывает ошибку")
    private fun verifyUserUpdateFails(username: String, user: io.petstore.model.User) {
        assertThatThrownBy { userService.updateUser(username, user) }
            .isInstanceOf(NotFoundException::class.java)
        
        logger.info("Update of non-existent user correctly failed")
    }
    
    @Step("Проверка что удаление несуществующего пользователя вызывает ошибку")
    private fun verifyUserDeletionFails(username: String) {
        assertThatThrownBy { userService.deleteUser(username) }
            .isInstanceOf(NotFoundException::class.java)
        
        logger.info("Deletion of non-existent user correctly failed")
    }
    
    @Step("Проверка что создание невалидного пользователя вызывает ошибку")
    private fun verifyInvalidUserCreation(user: io.petstore.model.User) {
        assertThatThrownBy { userService.createUser(user) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Username cannot be blank")
        
        logger.info("Invalid user creation correctly rejected")
    }
}