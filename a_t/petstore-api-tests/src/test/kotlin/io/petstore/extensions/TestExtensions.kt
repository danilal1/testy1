package io.petstore.extensions

import io.petstore.client.PetClient
import io.petstore.client.StoreClient
import io.petstore.client.UserClient
import io.petstore.model.Pet
import io.petstore.model.Order
import io.petstore.model.User
import org.junit.jupiter.api.extension.AfterEachCallback
import org.junit.jupiter.api.extension.BeforeEachCallback
import org.junit.jupiter.api.extension.ExtensionContext
import org.slf4j.LoggerFactory

/**
 * JUnit 5 Extension для автоматической очистки тестовых данных
 * Удаляет созданные в тестах сущности после выполнения теста
 */
class CleanupExtension : AfterEachCallback {
    private val logger = LoggerFactory.getLogger(CleanupExtension::class.java)
    
    override fun afterEach(context: ExtensionContext) {
        val store = context.getStore(ExtensionContext.Namespace.create(CleanupExtension::class.java))
        
        // Очистка питомцев
        val petsToCleanup = store.get("pets", MutableList::class.java) as? MutableList<Long>
        petsToCleanup?.forEach { petId ->
            try {
                PetClient().deletePet(petId)
                logger.debug("Cleaned up pet with ID: {}", petId)
            } catch (e: Exception) {
                logger.warn("Failed to cleanup pet with ID: {}", petId, e)
            }
        }
        
        // Очистка заказов
        val ordersToCleanup = store.get("orders", MutableList::class.java) as? MutableList<Long>
        ordersToCleanup?.forEach { orderId ->
            try {
                StoreClient().deleteOrder(orderId)
                logger.debug("Cleaned up order with ID: {}", orderId)
            } catch (e: Exception) {
                logger.warn("Failed to cleanup order with ID: {}", orderId, e)
            }
        }
        
        // Очистка пользователей
        val usersToCleanup = store.get("users", MutableList::class.java) as? MutableList<String>
        usersToCleanup?.forEach { username ->
            try {
                UserClient().deleteUser(username)
                logger.debug("Cleaned up user: {}", username)
            } catch (e: Exception) {
                logger.warn("Failed to cleanup user: {}", username, e)
            }
        }
    }
}

/**
 * JUnit 5 Extension для логирования выполнения тестов
 */
class TestLoggingExtension : BeforeEachCallback, AfterEachCallback {
    private val logger = LoggerFactory.getLogger(TestLoggingExtension::class.java)
    
    override fun beforeEach(context: ExtensionContext) {
        val testName = context.displayName
        val className = context.testClass.map { it.simpleName }.orElse("Unknown")
        logger.info("═══════════════════════════════════════════════════════════════")
        logger.info("Starting test: {} in {}", testName, className)
        logger.info("═══════════════════════════════════════════════════════════════")
    }
    
    override fun afterEach(context: ExtensionContext) {
        val testName = context.displayName
        val executionException = context.executionException
        
        if (executionException.isPresent) {
            logger.error("Test FAILED: {}", testName, executionException.get())
        } else {
            logger.info("Test PASSED: {}", testName)
        }
        logger.info("═══════════════════════════════════════════════════════════════")
    }
}

/**
 * Extension функции для регистрации сущностей для очистки
 */
fun ExtensionContext.registerPetForCleanup(petId: Long) {
    val store = getStore(ExtensionContext.Namespace.create(CleanupExtension::class.java))
    val pets = store.getOrComputeIfAbsent("pets") { mutableListOf<Long>() } as MutableList<Long>
    pets.add(petId)
}

fun ExtensionContext.registerPetForCleanup(pet: Pet) {
    pet.id?.let { registerPetForCleanup(it) }
}

fun ExtensionContext.registerOrderForCleanup(orderId: Long) {
    val store = getStore(ExtensionContext.Namespace.create(CleanupExtension::class.java))
    val orders = store.getOrComputeIfAbsent("orders") { mutableListOf<Long>() } as MutableList<Long>
    orders.add(orderId)
}

fun ExtensionContext.registerOrderForCleanup(order: Order) {
    order.id?.let { registerOrderForCleanup(it) }
}

fun ExtensionContext.registerUserForCleanup(username: String) {
    val store = getStore(ExtensionContext.Namespace.create(CleanupExtension::class.java))
    val users = store.getOrComputeIfAbsent("users") { mutableListOf<String>() } as MutableList<String>
    users.add(username)
}

fun ExtensionContext.registerUserForCleanup(user: User) {
    user.username?.let { registerUserForCleanup(it) }
}

/**
 * Extension функции для работы с тестовым контекстом
 */
fun ExtensionContext.getTestName(): String = displayName

fun ExtensionContext.getTestClassName(): String = testClass.map { it.simpleName }.orElse("Unknown")

fun ExtensionContext.getTestMethodName(): String = testMethod.map { it.name }.orElse("Unknown")

/**
 * Extension функция для безопасного выполнения операций с автоматической очисткой
 */
inline fun <T> ExtensionContext.withCleanup(
    crossinline cleanup: () -> Unit,
    block: () -> T
): T {
    return try {
        block()
    } finally {
        try {
            cleanup()
        } catch (e: Exception) {
            LoggerFactory.getLogger(this::class.java)
                .warn("Cleanup failed", e)
        }
    }
}