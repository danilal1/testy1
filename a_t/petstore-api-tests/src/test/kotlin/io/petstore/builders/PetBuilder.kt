package io.petstore.builders

import io.github.serpro69.kfaker.Faker
import io.petstore.model.Category
import io.petstore.model.Pet
import io.petstore.model.PetStatus
import io.petstore.model.Tag

/**
 * Builder для создания тестовых данных Pet
 * Использует Faker для генерации случайных данных
 */
class PetBuilder {
    private val faker = Faker()
    
    private var id: Long? = null
    private var category: Category? = null
    private var name: String = faker.animal.name()
    private var photoUrls: List<String> = listOf(faker.internet.domain())
    private var tags: List<Tag>? = null
    private var status: PetStatus? = PetStatus.AVAILABLE
    
    /**
     * Устанавливает ID питомца
     */
    fun withId(id: Long) = apply { this.id = id }
    
    /**
     * Устанавливает случайный ID
     */
    fun withRandomId() = apply { this.id = faker.random.nextInt(1, 100000).toLong() }
    
    /**
     * Устанавливает категорию
     */
    fun withCategory(category: Category) = apply { this.category = category }
    
    /**
     * Устанавливает категорию по имени
     */
    fun withCategory(categoryName: String, categoryId: Long? = null) = apply {
        this.category = Category(id = categoryId, name = categoryName)
    }
    
    /**
     * Устанавливает случайную категорию
     */
    fun withRandomCategory() = apply {
        val categories = listOf("Dogs", "Cats", "Birds", "Fish", "Reptiles", "Rodents")
        this.category = Category(
            id = faker.random.nextInt(1, 100).toLong(),
            name = categories.random()
        )
    }
    
    /**
     * Устанавливает имя питомца
     */
    fun withName(name: String) = apply { this.name = name }
    
    /**
     * Устанавливает случайное имя
     */
    fun withRandomName() = apply { this.name = faker.animal.name() }
    
    /**
     * Устанавливает список URL фотографий
     */
    fun withPhotoUrls(photoUrls: List<String>) = apply { this.photoUrls = photoUrls }
    
    /**
     * Устанавливает одну URL фотографии
     */
    fun withPhotoUrl(photoUrl: String) = apply { this.photoUrls = listOf(photoUrl) }
    
    /**
     * Устанавливает случайные URL фотографий
     */
    fun withRandomPhotoUrls(count: Int = 3) = apply {
        this.photoUrls = (1..count).map { faker.internet.domain() }
    }
    
    /**
     * Устанавливает теги
     */
    fun withTags(tags: List<Tag>) = apply { this.tags = tags }
    
    /**
     * Устанавливает теги по именам
     */
    fun withTags(vararg tagNames: String) = apply {
        this.tags = tagNames.map { Tag(name = it) }
    }
    
    /**
     * Устанавливает случайные теги
     */
    fun withRandomTags(count: Int = 2) = apply {
        val tagNames = listOf("cute", "friendly", "playful", "energetic", "calm", "smart", "loyal", "active")
        this.tags = (1..count).map {
            Tag(
                id = faker.random.nextInt(1, 100).toLong(),
                name = tagNames.random()
            )
        }
    }
    
    /**
     * Устанавливает статус
     */
    fun withStatus(status: PetStatus) = apply { this.status = status }
    
    /**
     * Устанавливает статус AVAILABLE
     */
    fun asAvailable() = apply { this.status = PetStatus.AVAILABLE }
    
    /**
     * Устанавливает статус PENDING
     */
    fun asPending() = apply { this.status = PetStatus.PENDING }
    
    /**
     * Устанавливает статус SOLD
     */
    fun asSold() = apply { this.status = PetStatus.SOLD }
    
    /**
     * Устанавливает случайный статус
     */
    fun withRandomStatus() = apply { this.status = PetStatus.entries.random() }
    
    /**
     * Создает минимального питомца (только обязательные поля)
     */
    fun minimal() = apply {
        this.id = null
        this.category = null
        this.tags = null
        this.status = null
    }
    
    /**
     * Создает полного питомца со всеми полями
     */
    fun full() = apply {
        if (this.id == null) withRandomId()
        if (this.category == null) withRandomCategory()
        if (this.tags == null) withRandomTags()
        if (this.status == null) withRandomStatus()
    }
    
    /**
     * Строит объект Pet
     */
    fun build(): Pet {
        return Pet(
            id = id,
            category = category,
            name = name,
            photoUrls = photoUrls,
            tags = tags,
            status = status
        )
    }
    
    companion object {
        /**
         * Создает новый builder
         */
        fun aPet() = PetBuilder()
        
        /**
         * Создает минимального питомца
         */
        fun minimalPet() = PetBuilder().minimal().build()
        
        /**
         * Создает полного питомца
         */
        fun fullPet() = PetBuilder().full().build()
        
        /**
         * Создает доступного питомца
         */
        fun availablePet() = PetBuilder().asAvailable().build()
        
        /**
         * Создает проданного питомца
         */
        fun soldPet() = PetBuilder().asSold().build()
        
        /**
         * Создает питомца в ожидании
         */
        fun pendingPet() = PetBuilder().asPending().build()
        
        /**
         * Создает список питомцев
         */
        fun pets(count: Int, configure: PetBuilder.() -> Unit = {}): List<Pet> {
            return (1..count).map {
                PetBuilder().apply(configure).build()
            }
        }
    }
}