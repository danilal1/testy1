package io.petstore.tests.store

import io.petstore.builders.OrderBuilder
import io.petstore.builders.PetBuilder
import io.petstore.extensions.*
import io.petstore.model.OrderStatus
import io.petstore.service.PetService
import io.petstore.service.StoreService
import io.petstore.tests.BaseTest
import io.qameta.allure.Description
import io.qameta.allure.Severity
import io.qameta.allure.SeverityLevel
import io.qameta.allure.Step
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInfo
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

/**
 * Тесты для работы с заказами в Store API
 */
@DisplayName("Store Order Tests")
class StoreOrderTests : BaseTest() {
    
    private val storeService = StoreService()
    private val petService = PetService()
    
    @Test
    @Tag("smoke")
    @Tag("store")
    @Tag("order")
    @DisplayName("Создание заказа")
    @Description("Проверяет успешное создание заказа через POST /store/order")
    @Severity(SeverityLevel.CRITICAL)
    fun testPlaceOrder(testInfo: TestInfo) {
        // Arrange
        val pet = createTestPet(testInfo)
        val testOrder = createTestOrder(pet.id!!)
        
        // Act
        val placedOrder = placeOrderWithCleanup(testOrder, testInfo)
        
        // Assert
        verifyOrderPlaced(placedOrder, testOrder)
    }
    
    @Test
    @Tag("smoke")
    @Tag("store")
    @Tag("order")
    @DisplayName("Получение заказа по ID")
    @Description("Проверяет успешное получение заказа через GET /store/order/{orderId}")
    @Severity(SeverityLevel.CRITICAL)
    fun testGetOrderById(testInfo: TestInfo) {
        // Arrange
        val pet = createTestPet(testInfo)
        val testOrder = createTestOrder(pet.id!!)
        val placedOrder = placeOrderWithCleanup(testOrder, testInfo)
        
        // Act
        val retrievedOrder = getOrderById(placedOrder.id!!)
        
        // Assert
        verifyOrdersAreEqual(retrievedOrder, placedOrder)
    }
    
    @Test
    @Tag("smoke")
    @Tag("store")
    @Tag("order")
    @DisplayName("Удаление заказа")
    @Description("Проверяет успешное удаление заказа через DELETE /store/order/{orderId}")
    @Severity(SeverityLevel.CRITICAL)
    fun testDeleteOrder(testInfo: TestInfo) {
        // Arrange
        val pet = createTestPet(testInfo)
        val testOrder = createTestOrder(pet.id!!)
        val placedOrder = storeService.placeOrder(testOrder)
        
        // Act
        deleteOrder(placedOrder.id!!)
        
        // Assert
        verifyOrderDeleted(placedOrder.id!!)
    }
    
    @ParameterizedTest
    @EnumSource(OrderStatus::class)
    @Tag("regression")
    @Tag("store")
    @Tag("order")
    @DisplayName("Создание заказов со всеми статусами")
    @Description("Проверяет создание заказов с каждым возможным статусом")
    @Severity(SeverityLevel.NORMAL)
    fun testPlaceOrderWithAllStatuses(status: OrderStatus, testInfo: TestInfo) {
        // Arrange
        val pet = createTestPet(testInfo)
        val testOrder = OrderBuilder.anOrder()
            .withPetId(pet.id!!)
            .withQuantity(1)
            .withStatus(status)
            .build()
        
        // Act
        val placedOrder = placeOrderWithCleanup(testOrder, testInfo)
        
        // Assert
        placedOrder.shouldHaveId()
        placedOrder.shouldHaveStatus(status)
        logger.info("Successfully placed order with status: {}", status)
    }
    
    @Test
    @Tag("smoke")
    @Tag("store")
    @Tag("inventory")
    @DisplayName("Получение инвентаря магазина")
    @Description("Проверяет получение инвентаря через GET /store/inventory")
    @Severity(SeverityLevel.CRITICAL)
    fun testGetInventory() {
        // Act
        val inventory = getInventory()
        
        // Assert
        verifyInventoryReceived(inventory)
    }
    
    @Test
    @Tag("regression")
    @Tag("store")
    @Tag("order")
    @DisplayName("Создание заказа со статусом PLACED")
    @Description("Проверяет создание заказа со статусом placed")
    @Severity(SeverityLevel.NORMAL)
    fun testPlaceOrderWithPlacedStatus(testInfo: TestInfo) {
        // Arrange
        val pet = createTestPet(testInfo)
        val testOrder = OrderBuilder.anOrder()
            .withPetId(pet.id!!)
            .asPlaced()
            .build()
        
        // Act
        val placedOrder = placeOrderWithCleanup(testOrder, testInfo)
        
        // Assert
        placedOrder.shouldBePlaced()
        logger.info("Order placed with PLACED status")
    }
    
    @Test
    @Tag("regression")
    @Tag("store")
    @Tag("order")
    @DisplayName("Создание заказа со статусом APPROVED")
    @Description("Проверяет создание заказа со статусом approved")
    @Severity(SeverityLevel.NORMAL)
    fun testPlaceOrderWithApprovedStatus(testInfo: TestInfo) {
        // Arrange
        val pet = createTestPet(testInfo)
        val testOrder = OrderBuilder.anOrder()
            .withPetId(pet.id!!)
            .asApproved()
            .build()
        
        // Act
        val placedOrder = placeOrderWithCleanup(testOrder, testInfo)
        
        // Assert
        placedOrder.shouldBeApproved()
        logger.info("Order placed with APPROVED status")
    }
    
    @Test
    @Tag("regression")
    @Tag("store")
    @Tag("order")
    @DisplayName("Создание заказа со статусом DELIVERED")
    @Description("Проверяет создание заказа со статусом delivered")
    @Severity(SeverityLevel.NORMAL)
    fun testPlaceOrderWithDeliveredStatus(testInfo: TestInfo) {
        // Arrange
        val pet = createTestPet(testInfo)
        val testOrder = OrderBuilder.anOrder()
            .withPetId(pet.id!!)
            .asDelivered()
            .asComplete()
            .build()
        
        // Act
        val placedOrder = placeOrderWithCleanup(testOrder, testInfo)
        
        // Assert
        placedOrder.shouldBeDelivered()
        placedOrder.shouldBeComplete()
        logger.info("Order placed with DELIVERED status and marked as complete")
    }
    
    @Test
    @Tag("regression")
    @Tag("store")
    @Tag("order")
    @DisplayName("Создание заказа с большим количеством")
    @Description("Проверяет создание заказа с quantity > 1")
    @Severity(SeverityLevel.NORMAL)
    fun testPlaceOrderWithLargeQuantity(testInfo: TestInfo) {
        // Arrange
        val pet = createTestPet(testInfo)
        val testOrder = OrderBuilder.anOrder()
            .withPetId(pet.id!!)
            .withQuantity(10)
            .build()
        
        // Act
        val placedOrder = placeOrderWithCleanup(testOrder, testInfo)
        
        // Assert
        placedOrder.shouldHaveQuantity(10)
        logger.info("Order placed with quantity: 10")
    }
    
    // Helper methods
    
    @Step("Создание тестового питомца")
    private fun createTestPet(testInfo: TestInfo): io.petstore.model.Pet {
        val pet = PetBuilder.aPet()
            .withName("OrderTestPet")
            .asAvailable()
            .build()
        
        val createdPet = petService.addPet(pet)
        testInfo.registerCleanup(createdPet)
        logger.info("Created test pet with ID: {}", createdPet.id)
        return createdPet
    }
    
    @Step("Создание тестового заказа для питомца {petId}")
    private fun createTestOrder(petId: Long) = OrderBuilder.anOrder()
        .withPetId(petId)
        .withQuantity(1)
        .asPlaced()
        .build()
    
    @Step("Размещение заказа с автоматической очисткой")
    private fun placeOrderWithCleanup(order: io.petstore.model.Order, testInfo: TestInfo): io.petstore.model.Order {
        val placedOrder = storeService.placeOrder(order)
        testInfo.registerCleanup(placedOrder)
        logger.info("Placed order with ID: {}", placedOrder.id)
        return placedOrder
    }
    
    @Step("Получение заказа по ID: {orderId}")
    private fun getOrderById(orderId: Long) = storeService.getOrderById(orderId)
    
    @Step("Удаление заказа с ID: {orderId}")
    private fun deleteOrder(orderId: Long) = storeService.deleteOrder(orderId)
    
    @Step("Получение инвентаря магазина")
    private fun getInventory() = storeService.getInventory()
    
    @Step("Проверка размещения заказа")
    private fun verifyOrderPlaced(placed: io.petstore.model.Order, expected: io.petstore.model.Order) {
        softly {
            placed.shouldHaveId()
            placed.shouldHavePetId(expected.petId!!)
            placed.shouldHaveQuantity(expected.quantity!!)
        }
        logger.info("Order placed successfully with ID: {}", placed.id)
    }
    
    @Step("Проверка равенства заказов")
    private fun verifyOrdersAreEqual(actual: io.petstore.model.Order, expected: io.petstore.model.Order) {
        actual.shouldBeEqualTo(expected)
        logger.info("Orders are equal")
    }
    
    @Step("Проверка удаления заказа")
    private fun verifyOrderDeleted(orderId: Long) {
        val exists = storeService.orderExists(orderId)
        assertThat(exists)
            .`as`("Order should not exist after deletion")
            .isFalse()
        logger.info("Order deleted successfully")
    }
    
    @Step("Проверка получения инвентаря")
    private fun verifyInventoryReceived(inventory: Map<String, Int>) {
        assertThat(inventory)
            .`as`("Inventory should not be empty")
            .isNotEmpty()
        
        logger.info("Inventory received with {} statuses", inventory.size)
        inventory.forEach { (status, count) ->
            logger.info("Status: {} - Count: {}", status, count)
        }
    }
}