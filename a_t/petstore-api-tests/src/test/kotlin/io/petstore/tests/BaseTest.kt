package io.petstore.tests

import io.petstore.client.PetClient
import io.petstore.client.StoreClient
import io.petstore.client.UserClient
import io.petstore.extensions.CleanupExtension
import io.petstore.extensions.TestLoggingExtension
import io.petstore.extensions.registerOrderForCleanup
import io.petstore.extensions.registerPetForCleanup
import io.petstore.extensions.registerUserForCleanup
import io.petstore.model.Order
import io.petstore.model.Pet
import io.petstore.model.User
import org.junit.jupiter.api.TestInfo
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.extension.ExtensionContext
import org.junit.jupiter.api.extension.RegisterExtension
import org.slf4j.LoggerFactory

/**
 * Базовый класс для всех тестов
 * Предоставляет общую функциональность и автоматическую очистку данных
 */
@ExtendWith(CleanupExtension::class, TestLoggingExtension::class)
abstract class BaseTest {
    protected val logger = LoggerFactory.getLogger(this::class.java)
    
    // Клиенты для работы с API
    protected val petClient = PetClient()
    protected val storeClient = StoreClient()
    protected val userClient = UserClient()
    
    /**
     * Регистрирует питомца для автоматической очистки после теста
     */
    protected fun TestInfo.registerCleanup(pet: Pet) {
        pet.id?.let { petId ->
            // Сохраняем ID для очистки
            cleanupPets.add(petId)
            logger.debug("Registered pet {} for cleanup", petId)
        }
    }
    
    /**
     * Регистрирует заказ для автоматической очистки после теста
     */
    protected fun TestInfo.registerCleanup(order: Order) {
        order.id?.let { orderId ->
            cleanupOrders.add(orderId)
            logger.debug("Registered order {} for cleanup", orderId)
        }
    }
    
    /**
     * Регистрирует пользователя для автоматической очистки после теста
     */
    protected fun TestInfo.registerCleanup(user: User) {
        user.username?.let { username ->
            cleanupUsers.add(username)
            logger.debug("Registered user {} for cleanup", username)
        }
    }
    
    /**
     * Регистрирует cleanup action через lambda
     */
    protected fun registerCleanup(action: () -> Unit) {
        cleanupActions.add(action)
    }
    
    companion object {
        // Списки для хранения ID сущностей, которые нужно удалить
        private val cleanupPets = mutableListOf<Long>()
        private val cleanupOrders = mutableListOf<Long>()
        private val cleanupUsers = mutableListOf<String>()
        private val cleanupActions = mutableListOf<() -> Unit>()
        
        @JvmStatic
        @RegisterExtension
        val cleanupExtension = object : org.junit.jupiter.api.extension.AfterEachCallback {
            private val logger = LoggerFactory.getLogger("CleanupExtension")
            
            override fun afterEach(context: ExtensionContext) {
                // Выполняем custom cleanup actions
                cleanupActions.forEach { action ->
                    try {
                        action()
                    } catch (e: Exception) {
                        logger.warn("Failed to execute cleanup action", e)
                    }
                }
                cleanupActions.clear()
                
                // Очистка питомцев
                cleanupPets.forEach { petId ->
                    try {
                        PetClient().deletePet(petId)
                        logger.debug("Cleaned up pet {}", petId)
                    } catch (e: Exception) {
                        logger.warn("Failed to cleanup pet {}", petId, e)
                    }
                }
                cleanupPets.clear()
                
                // Очистка заказов
                cleanupOrders.forEach { orderId ->
                    try {
                        StoreClient().deleteOrder(orderId)
                        logger.debug("Cleaned up order {}", orderId)
                    } catch (e: Exception) {
                        logger.warn("Failed to cleanup order {}", orderId, e)
                    }
                }
                cleanupOrders.clear()
                
                // Очистка пользователей
                cleanupUsers.forEach { username ->
                    try {
                        UserClient().deleteUser(username)
                        logger.debug("Cleaned up user {}", username)
                    } catch (e: Exception) {
                        logger.warn("Failed to cleanup user {}", username, e)
                    }
                }
                cleanupUsers.clear()
            }
        }
    }
}