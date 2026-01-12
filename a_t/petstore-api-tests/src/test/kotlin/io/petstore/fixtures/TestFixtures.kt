package io.petstore.fixtures

import io.petstore.builders.OrderBuilder
import io.petstore.builders.PetBuilder
import io.petstore.builders.UserBuilder
import io.petstore.model.*

/**
 * Предопределенные тестовые данные (fixtures) для использования в тестах
 */
object TestFixtures {
    
    // ========== Pet Fixtures ==========
    
    /**
     * Стандартный тестовый питомец
     */
    val standardPet: Pet = PetBuilder.aPet()
        .withName("Buddy")
        .withCategory("Dogs")
        .withTags("friendly", "playful")
        .asAvailable()
        .build()
    
    /**
     * Питомец с минимальными данными
     */
    val minimalPet: Pet = Pet(
        name = "TestPet",
        photoUrls = emptyList()
    )
    
    /**
     * Доступный питомец
     */
    val availablePet: Pet = PetBuilder.aPet()
        .withName("Available Pet")
        .asAvailable()
        .build()
    
    /**
     * Проданный питомец
     */
    val soldPet: Pet = PetBuilder.aPet()
        .withName("Sold Pet")
        .asSold()
        .build()
    
    /**
     * Питомец в ожидании
     */
    val pendingPet: Pet = PetBuilder.aPet()
        .withName("Pending Pet")
        .asPending()
        .build()
    
    /**
     * Собака
     */
    val dog: Pet = PetBuilder.aPet()
        .withName("Rex")
        .withCategory("Dogs")
        .withTags("loyal", "active")
        .asAvailable()
        .build()
    
    /**
     * Кошка
     */
    val cat: Pet = PetBuilder.aPet()
        .withName("Whiskers")
        .withCategory("Cats")
        .withTags("calm", "independent")
        .asAvailable()
        .build()
    
    /**
     * Птица
     */
    val bird: Pet = PetBuilder.aPet()
        .withName("Tweety")
        .withCategory("Birds")
        .withTags("colorful", "vocal")
        .asAvailable()
        .build()
    
    // ========== Order Fixtures ==========
    
    /**
     * Стандартный тестовый заказ
     */
    val standardOrder: Order = OrderBuilder.anOrder()
        .withPetId(1)
        .withQuantity(1)
        .asPlaced()
        .build()
    
    /**
     * Заказ с минимальными данными
     */
    val minimalOrder: Order = Order(
        petId = 1,
        quantity = 1
    )
    
    /**
     * Размещенный заказ
     */
    val placedOrder: Order = OrderBuilder.anOrder()
        .withPetId(1)
        .asPlaced()
        .build()
    
    /**
     * Одобренный заказ
     */
    val approvedOrder: Order = OrderBuilder.anOrder()
        .withPetId(1)
        .asApproved()
        .build()
    
    /**
     * Доставленный заказ
     */
    val deliveredOrder: Order = OrderBuilder.anOrder()
        .withPetId(1)
        .asDelivered()
        .asComplete()
        .build()
    
    /**
     * Заказ с большим количеством
     */
    val bulkOrder: Order = OrderBuilder.anOrder()
        .withPetId(1)
        .withQuantity(10)
        .asPlaced()
        .build()
    
    // ========== User Fixtures ==========
    
    /**
     * Стандартный тестовый пользователь
     */
    val standardUser: User = UserBuilder.aUser()
        .withUsername("testuser")
        .withFirstName("Test")
        .withLastName("User")
        .withEmail("test@example.com")
        .withPassword("testpass123")
        .withPhone("+1234567890")
        .asActive()
        .build()
    
    /**
     * Пользователь с минимальными данными
     */
    val minimalUser: User = User(
        username = "minimaluser"
    )
    
    /**
     * Активный пользователь
     */
    val activeUser: User = UserBuilder.aUser()
        .withUsername("activeuser")
        .withEmail("active@example.com")
        .withPassword("active123")
        .asActive()
        .build()
    
    /**
     * Неактивный пользователь
     */
    val inactiveUser: User = UserBuilder.aUser()
        .withUsername("inactiveuser")
        .withEmail("inactive@example.com")
        .withPassword("inactive123")
        .asInactive()
        .build()
    
    /**
     * Администратор
     */
    val adminUser: User = UserBuilder.aUser()
        .withUsername("admin")
        .withFirstName("Admin")
        .withLastName("User")
        .withEmail("admin@example.com")
        .withPassword("admin123")
        .withUserStatus(10)
        .build()
    
    /**
     * Обычный пользователь
     */
    val regularUser: User = UserBuilder.aUser()
        .withUsername("regularuser")
        .withFirstName("Regular")
        .withLastName("User")
        .withEmail("regular@example.com")
        .withPassword("regular123")
        .withUserStatus(1)
        .build()
    
    // ========== Category Fixtures ==========
    
    val dogCategory = Category(id = 1, name = "Dogs")
    val catCategory = Category(id = 2, name = "Cats")
    val birdCategory = Category(id = 3, name = "Birds")
    val fishCategory = Category(id = 4, name = "Fish")
    val reptileCategory = Category(id = 5, name = "Reptiles")
    
    // ========== Tag Fixtures ==========
    
    val friendlyTag = Tag(id = 1, name = "friendly")
    val playfulTag = Tag(id = 2, name = "playful")
    val calmTag = Tag(id = 3, name = "calm")
    val activeTag = Tag(id = 4, name = "active")
    val loyalTag = Tag(id = 5, name = "loyal")
    val smartTag = Tag(id = 6, name = "smart")
    
    // ========== Collections ==========
    
    /**
     * Список всех категорий
     */
    val allCategories = listOf(
        dogCategory,
        catCategory,
        birdCategory,
        fishCategory,
        reptileCategory
    )
    
    /**
     * Список всех тегов
     */
    val allTags = listOf(
        friendlyTag,
        playfulTag,
        calmTag,
        activeTag,
        loyalTag,
        smartTag
    )
    
    /**
     * Список тестовых питомцев
     */
    val testPets = listOf(
        dog,
        cat,
        bird
    )
    
    /**
     * Список тестовых пользователей
     */
    val testUsers = listOf(
        activeUser,
        regularUser
    )
    
    // ========== Helper Functions ==========
    
    /**
     * Создает питомца с указанным статусом
     */
    fun petWithStatus(status: PetStatus): Pet {
        return PetBuilder.aPet()
            .withStatus(status)
            .build()
    }
    
    /**
     * Создает заказ для указанного питомца
     */
    fun orderForPet(petId: Long): Order {
        return OrderBuilder.anOrder()
            .withPetId(petId)
            .build()
    }
    
    /**
     * Создает пользователя с указанным username
     */
    fun userWithUsername(username: String): User {
        return UserBuilder.aUser()
            .withUsername(username)
            .withRandomEmail()
            .withRandomPassword()
            .build()
    }
    
    /**
     * Создает список питомцев с указанным статусом
     */
    fun petsWithStatus(status: PetStatus, count: Int): List<Pet> {
        return (1..count).map { petWithStatus(status) }
    }
    
    /**
     * Создает список пользователей с префиксом
     */
    fun usersWithPrefix(prefix: String, count: Int): List<User> {
        return (1..count).map { userWithUsername("$prefix$it") }
    }
}