package io.petstore.tests.pet

import io.petstore.builders.PetBuilder
import io.petstore.extensions.*
import io.petstore.model.PetStatus
import io.petstore.service.PetService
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
 * Тесты CRUD операций для Pet API
 */
@DisplayName("Pet CRUD Operations Tests")
class PetCrudTests : BaseTest() {
    
    private val petService = PetService()
    
    @Test
    @Tag("smoke")
    @Tag("pet")
    @Tag("crud")
    @DisplayName("Создание питомца с валидными данными")
    @Description("Проверяет успешное создание питомца через POST /pet с валидными данными")
    @Severity(SeverityLevel.CRITICAL)
    fun testCreatePet(testInfo: TestInfo) {
        // Arrange
        val testPet = createTestPet("Buddy")
        
        // Act
        val createdPet = createPetWithCleanup(testPet, testInfo)
        
        // Assert
        verifyPetCreated(createdPet, testPet)
    }
    
    @Test
    @Tag("smoke")
    @Tag("pet")
    @Tag("crud")
    @DisplayName("Получение питомца по ID")
    @Description("Проверяет успешное получение питомца через GET /pet/{petId}")
    @Severity(SeverityLevel.CRITICAL)
    fun testGetPetById(testInfo: TestInfo) {
        // Arrange
        val testPet = createTestPet("Max")
        val createdPet = createPetWithCleanup(testPet, testInfo)
        
        // Act
        val retrievedPet = getPetById(createdPet.id!!)
        
        // Assert
        verifyPetsAreEqual(retrievedPet, createdPet)
    }
    
    @Test
    @Tag("smoke")
    @Tag("pet")
    @Tag("crud")
    @DisplayName("Обновление питомца")
    @Description("Проверяет успешное обновление питомца через PUT /pet")
    @Severity(SeverityLevel.CRITICAL)
    fun testUpdatePet(testInfo: TestInfo) {
        // Arrange
        val testPet = createTestPet("Charlie")
        val createdPet = createPetWithCleanup(testPet, testInfo)
        
        val updatedPetData = createdPet.copy(
            name = "Charlie Updated",
            status = PetStatus.SOLD
        )
        
        // Act
        val updatedPet = updatePet(updatedPetData)
        
        // Assert
        verifyPetUpdated(updatedPet, updatedPetData)
    }
    
    @Test
    @Tag("smoke")
    @Tag("pet")
    @Tag("crud")
    @DisplayName("Удаление питомца")
    @Description("Проверяет успешное удаление питомца через DELETE /pet/{petId}")
    @Severity(SeverityLevel.CRITICAL)
    fun testDeletePet(testInfo: TestInfo) {
        // Arrange
        val testPet = createTestPet("Rocky")
        val createdPet = petService.addPet(testPet)
        
        // Act
        deletePet(createdPet.id!!)
        
        // Assert
        verifyPetDeleted(createdPet.id!!)
    }
    
    @Test
    @Tag("regression")
    @Tag("pet")
    @Tag("crud")
    @DisplayName("Создание питомца с минимальными данными")
    @Description("Проверяет создание питомца только с обязательными полями (name, photoUrls)")
    @Severity(SeverityLevel.NORMAL)
    fun testCreatePetWithMinimalData(testInfo: TestInfo) {
        // Arrange
        val minimalPet = PetBuilder.aPet()
            .minimal()
            .withName("MinimalPet")
            .build()
        
        // Act
        val createdPet = createPetWithCleanup(minimalPet, testInfo)
        
        // Assert
        createdPet.shouldHaveId()
        createdPet.shouldHaveName("MinimalPet")
        logger.info("Successfully created pet with minimal data: {}", createdPet.id)
    }
    
    @Test
    @Tag("regression")
    @Tag("pet")
    @Tag("crud")
    @DisplayName("Создание питомца со всеми полями")
    @Description("Проверяет создание питомца со всеми возможными полями")
    @Severity(SeverityLevel.NORMAL)
    fun testCreatePetWithFullData(testInfo: TestInfo) {
        // Arrange
        val fullPet = PetBuilder.aPet()
            .full()
            .withName("FullPet")
            .withCategory("Dogs")
            .withTags("friendly", "playful", "smart")
            .asAvailable()
            .build()
        
        // Act
        val createdPet = createPetWithCleanup(fullPet, testInfo)
        
        // Assert
        softly {
            createdPet.shouldHaveId()
            createdPet.shouldHaveName("FullPet")
            createdPet.shouldBeAvailable()
            createdPet.shouldHaveCategory("Dogs")
            createdPet.shouldHaveTags("friendly", "playful", "smart")
            createdPet.shouldHavePhotoUrls()
        }
        logger.info("Successfully created pet with full data: {}", createdPet.id)
    }
    
    // Helper methods
    
    @Step("Создание тестового питомца с именем {name}")
    private fun createTestPet(name: String) = PetBuilder.aPet()
        .withName(name)
        .withCategory("Dogs")
        .withTags("test", "automated")
        .asAvailable()
        .build()
    
    @Step("Создание питомца с автоматической очисткой")
    private fun createPetWithCleanup(pet: io.petstore.model.Pet, testInfo: TestInfo): io.petstore.model.Pet {
        val createdPet = petService.addPet(pet)
        testInfo.registerCleanup(createdPet)
        logger.info("Created pet with ID: {}", createdPet.id)
        return createdPet
    }
    
    @Step("Получение питомца по ID: {petId}")
    private fun getPetById(petId: Long) = petService.getPetById(petId)
    
    @Step("Обновление питомца")
    private fun updatePet(pet: io.petstore.model.Pet) = petService.updatePet(pet)
    
    @Step("Удаление питомца с ID: {petId}")
    private fun deletePet(petId: Long) = petService.deletePet(petId)
    
    @Step("Проверка создания питомца")
    private fun verifyPetCreated(created: io.petstore.model.Pet, expected: io.petstore.model.Pet) {
        softly {
            created.shouldHaveId()
            created.shouldHaveName(expected.name)
            created.shouldHaveStatus(expected.status!!)
            created.shouldHaveCategory(expected.category!!.name)
        }
        logger.info("Pet created successfully with ID: {}", created.id)
    }
    
    @Step("Проверка равенства питомцев")
    private fun verifyPetsAreEqual(actual: io.petstore.model.Pet, expected: io.petstore.model.Pet) {
        actual.shouldBeEqualTo(expected)
        logger.info("Pets are equal")
    }
    
    @Step("Проверка обновления питомца")
    private fun verifyPetUpdated(updated: io.petstore.model.Pet, expected: io.petstore.model.Pet) {
        softly {
            updated.shouldHaveName(expected.name)
            updated.shouldHaveStatus(expected.status!!)
        }
        logger.info("Pet updated successfully")
    }
    
    @Step("Проверка удаления питомца")
    private fun verifyPetDeleted(petId: Long) {
        val exists = petService.petExists(petId)
        org.assertj.core.api.Assertions.assertThat(exists)
            .`as`("Pet should not exist after deletion")
            .isFalse()
        logger.info("Pet deleted successfully")
    }
}