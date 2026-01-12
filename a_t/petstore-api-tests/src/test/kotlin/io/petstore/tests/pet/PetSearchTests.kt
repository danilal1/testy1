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
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

/**
 * Тесты поиска питомцев в Pet API
 */
@DisplayName("Pet Search Tests")
class PetSearchTests : BaseTest() {
    
    private val petService = PetService()
    
    @Test
    @Tag("smoke")
    @Tag("pet")
    @Tag("search")
    @DisplayName("Поиск питомцев по статусу AVAILABLE")
    @Description("Проверяет поиск питомцев со статусом available через GET /pet/findByStatus")
    @Severity(SeverityLevel.CRITICAL)
    fun testFindPetsByStatusAvailable(testInfo: TestInfo) {
        // Arrange
        val availablePet = createPetWithStatus(PetStatus.AVAILABLE, "AvailableDog", testInfo)
        
        // Act
        val foundPets = findPetsByStatus(PetStatus.AVAILABLE)
        
        // Assert
        verifyPetsFound(foundPets)
        foundPets.shouldAllBeAvailable()
        verifyPetInList(foundPets, availablePet.id!!)
    }
    
    @Test
    @Tag("smoke")
    @Tag("pet")
    @Tag("search")
    @DisplayName("Поиск питомцев по статусу PENDING")
    @Description("Проверяет поиск питомцев со статусом pending через GET /pet/findByStatus")
    @Severity(SeverityLevel.CRITICAL)
    fun testFindPetsByStatusPending(testInfo: TestInfo) {
        // Arrange
        val pendingPet = createPetWithStatus(PetStatus.PENDING, "PendingCat", testInfo)
        
        // Act
        val foundPets = findPetsByStatus(PetStatus.PENDING)
        
        // Assert
        verifyPetsFound(foundPets)
        foundPets.shouldAllBePending()
        verifyPetInList(foundPets, pendingPet.id!!)
    }
    
    @Test
    @Tag("smoke")
    @Tag("pet")
    @Tag("search")
    @DisplayName("Поиск питомцев по статусу SOLD")
    @Description("Проверяет поиск питомцев со статусом sold через GET /pet/findByStatus")
    @Severity(SeverityLevel.CRITICAL)
    fun testFindPetsByStatusSold(testInfo: TestInfo) {
        // Arrange
        val soldPet = createPetWithStatus(PetStatus.SOLD, "SoldBird", testInfo)
        
        // Act
        val foundPets = findPetsByStatus(PetStatus.SOLD)
        
        // Assert
        verifyPetsFound(foundPets)
        foundPets.shouldAllBeSold()
        verifyPetInList(foundPets, soldPet.id!!)
    }
    
    @Test
    @Tag("regression")
    @Tag("pet")
    @Tag("search")
    @DisplayName("Поиск питомцев по нескольким статусам")
    @Description("Проверяет поиск питомцев по нескольким статусам одновременно")
    @Severity(SeverityLevel.NORMAL)
    fun testFindPetsByMultipleStatuses(testInfo: TestInfo) {
        // Arrange
        val availablePet = createPetWithStatus(PetStatus.AVAILABLE, "MultiAvailable", testInfo)
        val pendingPet = createPetWithStatus(PetStatus.PENDING, "MultiPending", testInfo)
        
        // Act
        val foundPets = findPetsByMultipleStatuses(PetStatus.AVAILABLE, PetStatus.PENDING)
        
        // Assert
        verifyPetsFound(foundPets)
        verifyPetInList(foundPets, availablePet.id!!)
        verifyPetInList(foundPets, pendingPet.id!!)
        logger.info("Found {} pets with multiple statuses", foundPets.size)
    }
    
    @ParameterizedTest
    @EnumSource(PetStatus::class)
    @Tag("regression")
    @Tag("pet")
    @Tag("search")
    @DisplayName("Поиск питомцев по каждому статусу")
    @Description("Параметризованный тест для проверки поиска по каждому возможному статусу")
    @Severity(SeverityLevel.NORMAL)
    fun testFindPetsByEachStatus(status: PetStatus, testInfo: TestInfo) {
        // Arrange
        val testPet = createPetWithStatus(status, "Pet_${status.name}", testInfo)
        
        // Act
        val foundPets = findPetsByStatus(status)
        
        // Assert
        verifyPetsFound(foundPets)
        foundPets.shouldAllHaveStatus(status)
        verifyPetInList(foundPets, testPet.id!!)
        logger.info("Successfully found pets with status: {}", status)
    }
    
    @Test
    @Tag("regression")
    @Tag("pet")
    @Tag("search")
    @DisplayName("Поиск питомцев по тегу")
    @Description("Проверяет поиск питомцев по одному тегу через GET /pet/findByTags")
    @Severity(SeverityLevel.NORMAL)
    fun testFindPetsByTags(testInfo: TestInfo) {
        // Arrange
        val uniqueTag = "unique_tag_${System.currentTimeMillis()}"
        val taggedPet = createPetWithTags(uniqueTag, testInfo)
        
        // Act
        val foundPets = findPetsByTags(uniqueTag)
        
        // Assert
        verifyPetsFound(foundPets)
        verifyPetInList(foundPets, taggedPet.id!!)
        logger.info("Found {} pets with tag: {}", foundPets.size, uniqueTag)
    }
    
    @Test
    @Tag("regression")
    @Tag("pet")
    @Tag("search")
    @DisplayName("Поиск питомцев по нескольким тегам")
    @Description("Проверяет поиск питомцев по нескольким тегам одновременно")
    @Severity(SeverityLevel.NORMAL)
    fun testFindPetsByMultipleTags(testInfo: TestInfo) {
        // Arrange
        val timestamp = System.currentTimeMillis()
        val tag1 = "tag1_$timestamp"
        val tag2 = "tag2_$timestamp"
        
        val pet1 = createPetWithTags(tag1, testInfo)
        val pet2 = createPetWithTags(tag2, testInfo)
        
        // Act
        val foundPets = findPetsByMultipleTags(tag1, tag2)
        
        // Assert
        verifyPetsFound(foundPets)
        logger.info("Found {} pets with multiple tags", foundPets.size)
    }
    
    // Helper methods
    
    @Step("Создание питомца со статусом {status} и именем {name}")
    private fun createPetWithStatus(status: PetStatus, name: String, testInfo: TestInfo): io.petstore.model.Pet {
        val pet = PetBuilder.aPet()
            .withName(name)
            .withStatus(status)
            .withCategory("TestCategory")
            .build()
        
        val createdPet = petService.addPet(pet)
        testInfo.registerCleanup(createdPet)
        logger.info("Created pet with ID: {} and status: {}", createdPet.id, status)
        return createdPet
    }
    
    @Step("Создание питомца с тегом {tag}")
    private fun createPetWithTags(tag: String, testInfo: TestInfo): io.petstore.model.Pet {
        val pet = PetBuilder.aPet()
            .withName("TaggedPet_$tag")
            .withTags(tag)
            .asAvailable()
            .build()
        
        val createdPet = petService.addPet(pet)
        testInfo.registerCleanup(createdPet)
        logger.info("Created pet with ID: {} and tag: {}", createdPet.id, tag)
        return createdPet
    }
    
    @Step("Поиск питомцев по статусу: {status}")
    private fun findPetsByStatus(status: PetStatus) = petService.findPetsByStatus(listOf(status))
    
    @Step("Поиск питомцев по нескольким статусам")
    private fun findPetsByMultipleStatuses(vararg statuses: PetStatus) = 
        petService.findPetsByStatus(statuses.toList())
    
    @Step("Поиск питомцев по тегу: {tag}")
    private fun findPetsByTags(tag: String) = petService.findPetsByTags(listOf(tag))
    
    @Step("Поиск питомцев по нескольким тегам")
    private fun findPetsByMultipleTags(vararg tags: String) = 
        petService.findPetsByTags(tags.toList())
    
    @Step("Проверка что питомцы найдены")
    private fun verifyPetsFound(pets: List<io.petstore.model.Pet>) {
        pets.shouldNotBeEmpty()
        logger.info("Found {} pets", pets.size)
    }
    
    @Step("Проверка что питомец с ID {petId} присутствует в списке")
    private fun verifyPetInList(pets: List<io.petstore.model.Pet>, petId: Long) {
        val found = pets.any { it.id == petId }
        org.assertj.core.api.Assertions.assertThat(found)
            .`as`("Pet with ID $petId should be in the list")
            .isTrue()
        logger.info("Pet with ID {} found in the list", petId)
    }
}