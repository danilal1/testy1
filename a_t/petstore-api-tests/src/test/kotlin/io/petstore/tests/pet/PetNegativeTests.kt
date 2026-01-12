package io.petstore.tests.pet

import io.petstore.builders.PetBuilder
import io.petstore.client.NotFoundException
import io.petstore.service.PetService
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
 * Негативные тесты для Pet API
 */
@DisplayName("Pet Negative Tests")
class PetNegativeTests : BaseTest() {
    
    private val petService = PetService()
    
    @Test
    @Tag("smoke")
    @Tag("pet")
    @Tag("negative")
    @DisplayName("Получение несуществующего питомца возвращает 404")
    @Description("Проверяет что GET /pet/{petId} возвращает 404 для несуществующего ID")
    @Severity(SeverityLevel.CRITICAL)
    fun testGetNonExistentPet() {
        // Arrange
        val nonExistentId = 999999999L
        
        // Act & Assert
        verifyPetNotFound(nonExistentId)
    }
    
    @Test
    @Tag("regression")
    @Tag("pet")
    @Tag("negative")
    @DisplayName("Создание питомца с невалидными данными")
    @Description("Проверяет что создание питомца с пустым именем вызывает ошибку")
    @Severity(SeverityLevel.NORMAL)
    fun testCreatePetWithInvalidData() {
        // Arrange
        val invalidPet = PetBuilder.aPet()
            .withName("")
            .build()
        
        // Act & Assert
        verifyInvalidPetCreation(invalidPet)
    }
    
    @Test
    @Tag("regression")
    @Tag("pet")
    @Tag("negative")
    @DisplayName("Обновление несуществующего питомца возвращает 404")
    @Description("Проверяет что PUT /pet возвращает 404 при попытке обновить несуществующего питомца")
    @Severity(SeverityLevel.NORMAL)
    fun testUpdateNonExistentPet() {
        // Arrange
        val nonExistentPet = PetBuilder.aPet()
            .withId(999999999L)
            .withName("NonExistent")
            .build()
        
        // Act & Assert
        verifyPetUpdateFails(nonExistentPet)
    }
    
    @Test
    @Tag("regression")
    @Tag("pet")
    @Tag("negative")
    @DisplayName("Удаление несуществующего питомца возвращает 404")
    @Description("Проверяет что DELETE /pet/{petId} возвращает 404 для несуществующего ID")
    @Severity(SeverityLevel.NORMAL)
    fun testDeleteNonExistentPet() {
        // Arrange
        val nonExistentId = 999999999L
        
        // Act & Assert
        verifyPetDeletionFails(nonExistentId)
    }
    
    @Test
    @Tag("regression")
    @Tag("pet")
    @Tag("negative")
    @DisplayName("Получение питомца с отрицательным ID")
    @Description("Проверяет обработку запроса с отрицательным ID питомца")
    @Severity(SeverityLevel.MINOR)
    fun testGetPetWithNegativeId() {
        // Arrange
        val negativeId = -1L
        
        // Act & Assert
        assertThatThrownBy { petService.getPetById(negativeId) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Pet ID must be positive")
        
        logger.info("Correctly rejected negative pet ID")
    }
    
    @Test
    @Tag("regression")
    @Tag("pet")
    @Tag("negative")
    @DisplayName("Получение питомца с ID = 0")
    @Description("Проверяет обработку запроса с нулевым ID питомца")
    @Severity(SeverityLevel.MINOR)
    fun testGetPetWithZeroId() {
        // Arrange
        val zeroId = 0L
        
        // Act & Assert
        assertThatThrownBy { petService.getPetById(zeroId) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Pet ID must be positive")
        
        logger.info("Correctly rejected zero pet ID")
    }
    
    @Test
    @Tag("regression")
    @Tag("pet")
    @Tag("negative")
    @DisplayName("Создание питомца с очень длинным именем")
    @Description("Проверяет валидацию длины имени питомца")
    @Severity(SeverityLevel.MINOR)
    fun testCreatePetWithTooLongName() {
        // Arrange
        val longName = "A".repeat(101) // Превышает максимум в 100 символов
        val pet = PetBuilder.aPet()
            .withName(longName)
            .build()
        
        // Act & Assert
        assertThatThrownBy { petService.addPet(pet) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("too long")
        
        logger.info("Correctly rejected pet with too long name")
    }
    
    @Test
    @Tag("regression")
    @Tag("pet")
    @Tag("negative")
    @DisplayName("Поиск питомцев с пустым списком статусов")
    @Description("Проверяет что поиск с пустым списком статусов вызывает ошибку")
    @Severity(SeverityLevel.MINOR)
    fun testFindPetsByEmptyStatusList() {
        // Act & Assert
        assertThatThrownBy { petService.findPetsByStatus(emptyList()) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Status list cannot be empty")
        
        logger.info("Correctly rejected empty status list")
    }
    
    @Test
    @Tag("regression")
    @Tag("pet")
    @Tag("negative")
    @DisplayName("Поиск питомцев с пустым списком тегов")
    @Description("Проверяет что поиск с пустым списком тегов вызывает ошибку")
    @Severity(SeverityLevel.MINOR)
    fun testFindPetsByEmptyTagsList() {
        // Act & Assert
        assertThatThrownBy { petService.findPetsByTags(emptyList()) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Tags list cannot be empty")
        
        logger.info("Correctly rejected empty tags list")
    }
    
    // Helper methods
    
    @Step("Проверка что питомец с ID {petId} не найден (404)")
    private fun verifyPetNotFound(petId: Long) {
        assertThatThrownBy { petService.getPetById(petId) }
            .isInstanceOf(NotFoundException::class.java)
        
        logger.info("Pet with ID {} correctly returned 404", petId)
    }
    
    @Step("Проверка что создание невалидного питомца вызывает ошибку")
    private fun verifyInvalidPetCreation(pet: io.petstore.model.Pet) {
        assertThatThrownBy { petService.addPet(pet) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("name cannot be blank")
        
        logger.info("Invalid pet creation correctly rejected")
    }
    
    @Step("Проверка что обновление несуществующего питомца вызывает ошибку")
    private fun verifyPetUpdateFails(pet: io.petstore.model.Pet) {
        assertThatThrownBy { petService.updatePet(pet) }
            .isInstanceOf(NotFoundException::class.java)
        
        logger.info("Update of non-existent pet correctly failed")
    }
    
    @Step("Проверка что удаление несуществующего питомца вызывает ошибку")
    private fun verifyPetDeletionFails(petId: Long) {
        assertThatThrownBy { petService.deletePet(petId) }
            .isInstanceOf(NotFoundException::class.java)
        
        logger.info("Deletion of non-existent pet correctly failed")
    }
}