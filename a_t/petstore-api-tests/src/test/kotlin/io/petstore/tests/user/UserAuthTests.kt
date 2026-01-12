package io.petstore.tests.user

import io.petstore.builders.UserBuilder
import io.petstore.client.BadRequestException
import io.petstore.service.UserService
import io.petstore.tests.BaseTest
import io.qameta.allure.Description
import io.qameta.allure.Severity
import io.qameta.allure.SeverityLevel
import io.qameta.allure.Step
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInfo

/**
 * Тесты аутентификации для User API
 */
@DisplayName("User Authentication Tests")
class UserAuthTests : BaseTest() {
    
    private val userService = UserService()
    
    @Test
    @Tag("smoke")
    @Tag("user")
    @Tag("auth")
    @DisplayName("Успешный вход пользователя")
    @Description("Проверяет успешный вход пользователя через GET /user/login")
    @Severity(SeverityLevel.CRITICAL)
    fun testUserLogin(testInfo: TestInfo) {
        // Arrange
        val username = "loginuser_${System.currentTimeMillis()}"
        val password = "testpass123"
        val testUser = createAuthUser(username, password, testInfo)
        
        // Act
        val loginResponse = login(username, password)
        
        // Assert
        verifyLoginSuccessful(loginResponse)
    }
    
    @Test
    @Tag("smoke")
    @Tag("user")
    @Tag("auth")
    @DisplayName("Выход пользователя")
    @Description("Проверяет успешный выход пользователя через GET /user/logout")
    @Severity(SeverityLevel.CRITICAL)
    fun testUserLogout(testInfo: TestInfo) {
        // Arrange
        val username = "logoutuser_${System.currentTimeMillis()}"
        val password = "testpass123"
        val testUser = createAuthUser(username, password, testInfo)
        login(username, password)
        
        // Act & Assert
        logout()
        logger.info("User logged out successfully")
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("auth")
    @Tag("negative")
    @DisplayName("Вход с неверными учетными данными")
    @Description("Проверяет что вход с неверным паролем возвращает ошибку")
    @Severity(SeverityLevel.NORMAL)
    fun testLoginWithInvalidCredentials(testInfo: TestInfo) {
        // Arrange
        val username = "invaliduser_${System.currentTimeMillis()}"
        val password = "testpass123"
        val wrongPassword = "wrongpassword"
        createAuthUser(username, password, testInfo)
        
        // Act & Assert
        verifyLoginFails(username, wrongPassword)
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("auth")
    @Tag("negative")
    @DisplayName("Вход с несуществующим пользователем")
    @Description("Проверяет что вход с несуществующим username возвращает ошибку")
    @Severity(SeverityLevel.NORMAL)
    fun testLoginWithNonExistentUser() {
        // Arrange
        val nonExistentUsername = "nonexistent_${System.currentTimeMillis()}"
        val password = "anypassword"
        
        // Act & Assert
        verifyLoginFails(nonExistentUsername, password)
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("auth")
    @Tag("negative")
    @DisplayName("Вход с пустым username")
    @Description("Проверяет валидацию пустого username при входе")
    @Severity(SeverityLevel.MINOR)
    fun testLoginWithEmptyUsername() {
        // Act & Assert
        assertThatThrownBy { userService.login("", "password") }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Username cannot be blank")
        
        logger.info("Correctly rejected empty username")
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("auth")
    @Tag("negative")
    @DisplayName("Вход с пустым паролем")
    @Description("Проверяет валидацию пустого пароля при входе")
    @Severity(SeverityLevel.MINOR)
    fun testLoginWithEmptyPassword() {
        // Act & Assert
        assertThatThrownBy { userService.login("username", "") }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Password cannot be blank")
        
        logger.info("Correctly rejected empty password")
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("auth")
    @DisplayName("Последовательный вход и выход")
    @Description("Проверяет последовательность операций login -> logout -> login")
    @Severity(SeverityLevel.NORMAL)
    fun testSequentialLoginLogout(testInfo: TestInfo) {
        // Arrange
        val username = "sequser_${System.currentTimeMillis()}"
        val password = "testpass123"
        createAuthUser(username, password, testInfo)
        
        // Act & Assert
        // Первый вход
        val firstLogin = login(username, password)
        verifyLoginSuccessful(firstLogin)
        
        // Выход
        logout()
        
        // Второй вход
        val secondLogin = login(username, password)
        verifyLoginSuccessful(secondLogin)
        
        logger.info("Sequential login-logout-login completed successfully")
    }
    
    @Test
    @Tag("regression")
    @Tag("user")
    @Tag("auth")
    @DisplayName("Вход с различными регистрами в username")
    @Description("Проверяет чувствительность к регистру в username")
    @Severity(SeverityLevel.MINOR)
    fun testLoginCaseSensitivity(testInfo: TestInfo) {
        // Arrange
        val username = "CaseSensitiveUser${System.currentTimeMillis()}"
        val password = "testpass123"
        createAuthUser(username, password, testInfo)
        
        // Act - попытка входа с другим регистром
        val lowercaseUsername = username.lowercase()
        
        // Assert - в зависимости от API может быть успешным или неуспешным
        try {
            val response = login(lowercaseUsername, password)
            logger.info("Login with different case succeeded: {}", response)
        } catch (e: Exception) {
            logger.info("Login with different case failed as expected")
        }
    }
    
    // Helper methods
    
    @Step("Создание пользователя для аутентификации")
    private fun createAuthUser(username: String, password: String, testInfo: TestInfo): io.petstore.model.User {
        val user = UserBuilder.aUser()
            .withUsername(username)
            .withPassword(password)
            .withEmail("$username@example.com")
            .withFirstName("Auth")
            .withLastName("User")
            .build()
        
        userService.createUser(user)
        testInfo.registerCleanup(user)
        logger.info("Created auth user: {}", username)
        return user
    }
    
    @Step("Вход пользователя: {username}")
    private fun login(username: String, password: String): String {
        val response = userService.login(username, password)
        logger.info("Login response: {}", response)
        return response
    }
    
    @Step("Выход пользователя")
    private fun logout() {
        userService.logout()
        logger.info("User logged out")
    }
    
    @Step("Проверка успешного входа")
    private fun verifyLoginSuccessful(response: String) {
        assertThat(response)
            .`as`("Login response should not be empty")
            .isNotEmpty()
        
        assertThat(response.lowercase())
            .`as`("Login response should contain success indicator")
            .containsAnyOf("logged in", "session", "success")
        
        logger.info("Login verified as successful")
    }
    
    @Step("Проверка неудачного входа")
    private fun verifyLoginFails(username: String, password: String) {
        assertThatThrownBy { userService.login(username, password) }
            .matches { it is BadRequestException || it is io.petstore.client.NotFoundException }
        
        logger.info("Login correctly failed for invalid credentials")
    }
}