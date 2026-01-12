package io.petstore.client

import io.petstore.model.ApiResponse
import io.petstore.model.Pet
import io.petstore.model.PetStatus
import org.slf4j.LoggerFactory
import java.io.File

/**
 * Клиент для работы с Pet API
 * Предоставляет методы для управления питомцами в магазине
 */
class PetClient(private val baseClient: BaseClient = BaseClient()) {
    private val logger = LoggerFactory.getLogger(PetClient::class.java)
    
    /**
     * Добавляет нового питомца в магазин
     *
     * @param pet Данные питомца для добавления
     * @return Созданный питомец с присвоенным ID
     */
    fun addPet(pet: Pet): Pet {
        logger.info("Adding new pet: {}", pet.name)
        return baseClient.post("pet", pet)
    }
    
    /**
     * Обновляет существующего питомца
     *
     * @param pet Обновленные данные питомца
     * @return Обновленный питомец
     */
    fun updatePet(pet: Pet): Pet {
        logger.info("Updating pet with ID: {}", pet.id)
        return baseClient.put("pet", pet)
    }
    
    /**
     * Получает питомца по ID
     *
     * @param petId ID питомца
     * @return Данные питомца
     * @throws NotFoundException если питомец не найден
     */
    fun getPetById(petId: Long): Pet {
        logger.info("Getting pet by ID: {}", petId)
        return baseClient.get("pet/$petId")
    }
    
    /**
     * Удаляет питомца по ID
     *
     * @param petId ID питомца для удаления
     * @param apiKey API ключ (опционально)
     */
    fun deletePet(petId: Long, apiKey: String? = null) {
        logger.info("Deleting pet with ID: {}", petId)
        val headers = apiKey?.let { mapOf("api_key" to it) } ?: emptyMap()
        baseClient.deleteVoid("pet/$petId", headers = headers)
    }
    
    /**
     * Находит питомцев по статусу
     *
     * @param status Список статусов для поиска
     * @return Список питомцев с указанными статусами
     */
    fun findPetsByStatus(status: List<PetStatus>): List<Pet> {
        logger.info("Finding pets by status: {}", status)
        val statusValues = status.joinToString(",") { it.value }
        return baseClient.get(
            "pet/findByStatus",
            queryParams = mapOf("status" to statusValues)
        )
    }
    
    /**
     * Находит питомцев по статусу (одиночный статус)
     *
     * @param status Статус для поиска
     * @return Список питомцев с указанным статусом
     */
    fun findPetsByStatus(status: PetStatus): List<Pet> {
        return findPetsByStatus(listOf(status))
    }
    
    /**
     * Находит питомцев по тегам
     *
     * @param tags Список тегов для поиска
     * @return Список питомцев с указанными тегами
     */
    fun findPetsByTags(tags: List<String>): List<Pet> {
        logger.info("Finding pets by tags: {}", tags)
        val tagsString = tags.joinToString(",")
        return baseClient.get(
            "pet/findByTags",
            queryParams = mapOf("tags" to tagsString)
        )
    }
    
    /**
     * Находит питомцев по тегу (одиночный тег)
     *
     * @param tag Тег для поиска
     * @return Список питомцев с указанным тегом
     */
    fun findPetsByTags(tag: String): List<Pet> {
        return findPetsByTags(listOf(tag))
    }
    
    /**
     * Обновляет питомца в магазине с помощью form data
     *
     * @param petId ID питомца для обновления
     * @param name Новое имя питомца (опционально)
     * @param status Новый статус питомца (опционально)
     */
    fun updatePetWithForm(petId: Long, name: String? = null, status: String? = null) {
        logger.info("Updating pet {} with form data", petId)
        val formData = mutableMapOf<String, String>()
        name?.let { formData["name"] = it }
        status?.let { formData["status"] = it }
        
        baseClient.post<Unit>(
            "pet/$petId",
            queryParams = formData
        )
    }
    
    /**
     * Загружает изображение питомца
     *
     * @param petId ID питомца
     * @param file Файл изображения для загрузки
     * @param additionalMetadata Дополнительные метаданные (опционально)
     * @return Ответ API с информацией о загрузке
     */
    fun uploadImage(petId: Long, file: File, additionalMetadata: String? = null): ApiResponse {
        logger.info("Uploading image for pet {}: {}", petId, file.name)
        
        val additionalFields = additionalMetadata?.let {
            mapOf("additionalMetadata" to it)
        } ?: emptyMap()
        
        return baseClient.uploadFile(
            "pet/$petId/uploadImage",
            file,
            additionalFields
        )
    }
    
    /**
     * Проверяет существование питомца
     *
     * @param petId ID питомца
     * @return true если питомец существует, false в противном случае
     */
    fun petExists(petId: Long): Boolean {
        return try {
            getPetById(petId)
            true
        } catch (e: NotFoundException) {
            false
        }
    }
    
    /**
     * Получает всех доступных питомцев
     *
     * @return Список всех доступных питомцев
     */
    fun getAvailablePets(): List<Pet> {
        return findPetsByStatus(PetStatus.AVAILABLE)
    }
    
    /**
     * Получает всех проданных питомцев
     *
     * @return Список всех проданных питомцев
     */
    fun getSoldPets(): List<Pet> {
        return findPetsByStatus(PetStatus.SOLD)
    }
    
    /**
     * Получает всех питомцев в ожидании
     *
     * @return Список всех питомцев в ожидании
     */
    fun getPendingPets(): List<Pet> {
        return findPetsByStatus(PetStatus.PENDING)
    }
    
    /**
     * Создает и добавляет питомца одной операцией
     *
     * @param name Имя питомца
     * @param photoUrls Список URL фотографий
     * @param status Статус питомца
     * @return Созданный питомец
     */
    fun createPet(
        name: String,
        photoUrls: List<String> = emptyList(),
        status: PetStatus = PetStatus.AVAILABLE
    ): Pet {
        val pet = Pet(
            name = name,
            photoUrls = photoUrls,
            status = status
        )
        return addPet(pet)
    }
}