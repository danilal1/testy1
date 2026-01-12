package io.petstore.service

import io.github.resilience4j.circuitbreaker.CircuitBreaker
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import io.petstore.client.PetClient
import io.petstore.config.AppConfig
import io.petstore.model.ApiResponse
import io.petstore.model.Category
import io.petstore.model.Pet
import io.petstore.model.PetStatus
import io.petstore.model.Tag
import io.petstore.utils.RetryUtils
import org.slf4j.LoggerFactory
import java.io.File
import java.time.Duration

/**
 * Сервис для работы с питомцами
 * Предоставляет бизнес-логику поверх PetClient с дополнительной валидацией и обработкой
 */
class PetService(private val petClient: PetClient = PetClient()) {
    private val logger = LoggerFactory.getLogger(PetService::class.java)
    
    private val circuitBreaker: CircuitBreaker? = if (AppConfig.circuitBreakerEnabled) {
        createCircuitBreaker()
    } else {
        null
    }
    
    /**
     * Создает Circuit Breaker для защиты от каскадных сбоев
     */
    private fun createCircuitBreaker(): CircuitBreaker {
        val config = CircuitBreakerConfig.custom()
            .failureRateThreshold(AppConfig.circuitBreakerFailureThreshold.toFloat())
            .waitDurationInOpenState(AppConfig.circuitBreakerWaitDuration)
            .permittedNumberOfCallsInHalfOpenState(AppConfig.circuitBreakerRingBufferSize)
            .slidingWindowSize(100)
            .build()
        
        val registry = CircuitBreakerRegistry.of(config)
        val breaker = registry.circuitBreaker("petService")
        
        breaker.eventPublisher
            .onStateTransition { event ->
                logger.warn(
                    "Circuit breaker state changed from {} to {}",
                    event.stateTransition.fromState,
                    event.stateTransition.toState
                )
            }
            .onError { event ->
                logger.error("Circuit breaker recorded error", event.throwable)
            }
        
        return breaker
    }
    
    /**
     * Выполняет операцию с Circuit Breaker (если включен)
     */
    private fun <T> executeWithCircuitBreaker(operation: () -> T): T {
        return if (circuitBreaker != null) {
            CircuitBreaker.decorateSupplier(circuitBreaker, operation).get()
        } else {
            operation()
        }
    }
    
    /**
     * Добавляет нового питомца с валидацией
     *
     * @param pet Данные питомца
     * @return Созданный питомец
     * @throws IllegalArgumentException если данные невалидны
     */
    fun addPet(pet: Pet): Pet {
        validatePet(pet)
        
        return executeWithCircuitBreaker {
            RetryUtils.executeHttpWithRetry("addPet") {
                petClient.addPet(pet)
            }
        }
    }
    
    /**
     * Обновляет питомца с валидацией
     *
     * @param pet Обновленные данные питомца
     * @return Обновленный питомец
     * @throws IllegalArgumentException если данные невалидны
     */
    fun updatePet(pet: Pet): Pet {
        validatePet(pet)
        
        if (pet.id == null) {
            throw IllegalArgumentException("Pet ID is required for update")
        }
        
        return executeWithCircuitBreaker {
            RetryUtils.executeHttpWithRetry("updatePet") {
                petClient.updatePet(pet)
            }
        }
    }
    
    /**
     * Получает питомца по ID
     *
     * @param petId ID питомца
     * @return Данные питомца
     */
    fun getPetById(petId: Long): Pet {
        validatePetId(petId)
        
        return executeWithCircuitBreaker {
            RetryUtils.executeHttpWithRetry("getPetById") {
                petClient.getPetById(petId)
            }
        }
    }
    
    /**
     * Удаляет питомца
     *
     * @param petId ID питомца
     * @param apiKey API ключ (опционально)
     */
    fun deletePet(petId: Long, apiKey: String? = null) {
        validatePetId(petId)
        
        executeWithCircuitBreaker {
            RetryUtils.executeHttpWithRetry("deletePet") {
                petClient.deletePet(petId, apiKey)
            }
        }
    }
    
    /**
     * Находит питомцев по статусу
     *
     * @param status Список статусов
     * @return Список питомцев
     */
    fun findPetsByStatus(status: List<PetStatus>): List<Pet> {
        if (status.isEmpty()) {
            throw IllegalArgumentException("Status list cannot be empty")
        }
        
        return executeWithCircuitBreaker {
            RetryUtils.executeHttpWithRetry("findPetsByStatus") {
                petClient.findPetsByStatus(status)
            }
        }
    }
    
    /**
     * Находит питомцев по тегам
     *
     * @param tags Список тегов
     * @return Список питомцев
     */
    fun findPetsByTags(tags: List<String>): List<Pet> {
        if (tags.isEmpty()) {
            throw IllegalArgumentException("Tags list cannot be empty")
        }
        
        tags.forEach { tag ->
            if (tag.isBlank()) {
                throw IllegalArgumentException("Tag cannot be blank")
            }
        }
        
        return executeWithCircuitBreaker {
            RetryUtils.executeHttpWithRetry("findPetsByTags") {
                petClient.findPetsByTags(tags)
            }
        }
    }
    
    /**
     * Загружает изображение питомца с валидацией
     *
     * @param petId ID питомца
     * @param file Файл изображения
     * @param additionalMetadata Дополнительные метаданные
     * @return Ответ API
     */
    fun uploadImage(petId: Long, file: File, additionalMetadata: String? = null): ApiResponse {
        validatePetId(petId)
        validateImageFile(file)
        
        return executeWithCircuitBreaker {
            RetryUtils.executeHttpWithRetry("uploadImage") {
                petClient.uploadImage(petId, file, additionalMetadata)
            }
        }
    }
    
    /**
     * Создает питомца с полными данными
     *
     * @param name Имя питомца
     * @param categoryName Название категории
     * @param photoUrls Список URL фотографий
     * @param tags Список тегов
     * @param status Статус питомца
     * @return Созданный питомец
     */
    fun createPetWithDetails(
        name: String,
        categoryName: String,
        photoUrls: List<String> = emptyList(),
        tags: List<String> = emptyList(),
        status: PetStatus = PetStatus.AVAILABLE
    ): Pet {
        val category = Category.create(categoryName)
        val petTags = tags.map { Tag.create(it) }
        
        val pet = Pet(
            name = name,
            category = category,
            photoUrls = photoUrls,
            tags = petTags,
            status = status
        )
        
        return addPet(pet)
    }
    
    /**
     * Обновляет статус питомца
     *
     * @param petId ID питомца
     * @param newStatus Новый статус
     * @return Обновленный питомец
     */
    fun updatePetStatus(petId: Long, newStatus: PetStatus): Pet {
        val pet = getPetById(petId)
        val updatedPet = pet.copy(status = newStatus)
        return updatePet(updatedPet)
    }
    
    /**
     * Получает всех доступных питомцев
     */
    fun getAvailablePets(): List<Pet> {
        return findPetsByStatus(listOf(PetStatus.AVAILABLE))
    }
    
    /**
     * Получает всех проданных питомцев
     */
    fun getSoldPets(): List<Pet> {
        return findPetsByStatus(listOf(PetStatus.SOLD))
    }
    
    /**
     * Получает всех питомцев в ожидании
     */
    fun getPendingPets(): List<Pet> {
        return findPetsByStatus(listOf(PetStatus.PENDING))
    }
    
    /**
     * Проверяет существование питомца
     */
    fun petExists(petId: Long): Boolean {
        return try {
            getPetById(petId)
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Валидирует данные питомца
     */
    private fun validatePet(pet: Pet) {
        if (pet.name.isBlank()) {
            throw IllegalArgumentException("Pet name cannot be blank")
        }
        
        if (pet.name.length > 100) {
            throw IllegalArgumentException("Pet name is too long (max 100 characters)")
        }
    }
    
    /**
     * Валидирует ID питомца
     */
    private fun validatePetId(petId: Long) {
        if (petId <= 0) {
            throw IllegalArgumentException("Pet ID must be positive")
        }
    }
    
    /**
     * Валидирует файл изображения
     */
    private fun validateImageFile(file: File) {
        if (!file.exists()) {
            throw IllegalArgumentException("Image file does not exist: ${file.absolutePath}")
        }
        
        if (!file.isFile) {
            throw IllegalArgumentException("Path is not a file: ${file.absolutePath}")
        }
        
        if (file.length() == 0L) {
            throw IllegalArgumentException("Image file is empty")
        }
        
        val maxSize = 10 * 1024 * 1024 // 10 MB
        if (file.length() > maxSize) {
            throw IllegalArgumentException("Image file is too large (max 10 MB)")
        }
        
        val allowedExtensions = listOf("jpg", "jpeg", "png", "gif")
        val extension = file.extension.lowercase()
        if (extension !in allowedExtensions) {
            throw IllegalArgumentException("Invalid image format. Allowed: ${allowedExtensions.joinToString()}")
        }
    }
}