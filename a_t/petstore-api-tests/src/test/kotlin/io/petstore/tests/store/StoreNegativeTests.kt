package io.petstore.tests.store

import io.petstore.builders.OrderBuilder
import io.petstore.client.BadRequestException
import io.petstore.client.NotFoundException
import io.petstore.service.StoreService
import io.petstore.tests.BaseTest
import io.qameta.allure.Description
import io.qameta.allure.Severity
import io.qameta.allure.SeverityLevel
import io.qameta.allure.Step
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

/**
 * Негативные тесты для Store API
 */
@DisplayName("Store Negative Tests")
class StoreNegativeTests : BaseTest() {
    
    private val storeService = StoreService()
    
    @Test
    @Tag("smoke")
    @Tag("store")
    @Tag("negative")
    @DisplayName("Получение несуществующего заказа возвращает 404")
    @Description("Проверяет что GET /store/order/{orderId} возвращает 404 для несуществующего ID")
    @Severity(SeverityLevel.CRITICAL)
    fun testGetNonExistentOrder() {
        // Arrange
        val nonExistentId = 999999L
        
        // Act & Assert
        verifyOrderNotFound(nonExistentId)
    }
    
    @Test
    @Tag("regression")
    @Tag("store")
    @Tag("negative")
    @DisplayName("Удаление несуществующего заказа возвращает 404")
    @Description("Проверяет что DELETE /store/order/{orderId} возвращает 404 для несуществующего ID")
    @Severity(SeverityLevel.NORMAL)
    fun testDeleteNonExistentOrder() {
        // Arrange
        val nonExistentId = 999999L
        
        // Act & Assert
        verifyOrderDeletionFails(nonExistentId)
    }
    
    @Test
    @Tag("regression")
    @Tag("store")
    @Tag("negative")
    @DisplayName("Создание заказа с невалидными данными")
    @Description("Проверяет что создание заказа с отрицательным petId вызывает ошибку")
    @Severity(SeverityLevel.NORMAL)
    fun testPlaceInvalidOrder() {
        // Arrange
        val invalidOrder = OrderBuilder.anOrder()
            .withPetId(-1L)
            .build()
        
        // Act & Assert
        verifyInvalidOrderCreation(invalidOrder)
    }
    
    @Test
    @Tag("regression")
    @Tag("store")
    @Tag("negative")
    @DisplayName("Получение заказа с ID вне допустимого диапазона")
    @Description("Проверяет обработку запроса с ID > 10 (ограничение API)")
    @Severity(SeverityLevel.MINOR)
    fun testGetOrderWithIdOutOfRange() {
        // Arrange
        val outOfRangeId = 11L
        
        // Act & Assert
        assertThatThrownBy { storeService.getOrderById(outOfRangeId) }
            .matches { it is NotFoundException || it is BadRequestException }
        
        logger.info("Order with ID {} correctly rejected (out of range)", outOfRangeId)
    }
    
    @Test
    @Tag("regression")
    @Tag("store")
    @Tag("negative")
    @DisplayName("Получение заказа с отрицательным ID")
    @Description("Проверяет обработку запроса с отрицательным ID заказа")
    @Severity(SeverityLevel.MINOR)
    fun testGetOrderWithNegativeId() {
        // Arrange
        val negativeId = -1L
        
        // Act & Assert
        assertThatThrownBy { storeService.getOrderById(negativeId) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Order ID must be positive")
        
        logger.info("Correctly rejected negative order ID")
    }
    
    @Test
    @Tag("regression")
    @Tag("store")
    @Tag("negative")
    @DisplayName("Получение заказа с ID = 0")
    @Description("Проверяет обработку запроса с нулевым ID заказа")
    @Severity(SeverityLevel.MINOR)
    fun testGetOrderWithZeroId() {
        // Arrange
        val zeroId = 0L
        
        // Act & Assert
        assertThatThrownBy { storeService.getOrderById(zeroId) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Order ID must be positive")
        
        logger.info("Correctly rejected zero order ID")
    }
    
    @Test
    @Tag("regression")
    @Tag("store")
    @Tag("negative")
    @DisplayName("Удаление заказа с отрицательным ID")
    @Description("Проверяет обработку удаления с отрицательным ID")
    @Severity(SeverityLevel.MINOR)
    fun testDeleteOrderWithNegativeId() {
        // Arrange
        val negativeId = -1L
        
        // Act & Assert
        assertThatThrownBy { storeService.deleteOrder(negativeId) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Order ID must be positive")
        
        logger.info("Correctly rejected deletion with negative ID")
    }
    
    @Test
    @Tag("regression")
    @Tag("store")
    @Tag("negative")
    @DisplayName("Создание заказа с нулевым petId")
    @Description("Проверяет валидацию petId при создании заказа")
    @Severity(SeverityLevel.MINOR)
    fun testPlaceOrderWithZeroPetId() {
        // Arrange
        val invalidOrder = OrderBuilder.anOrder()
            .withPetId(0L)
            .build()
        
        // Act & Assert
        assertThatThrownBy { storeService.placeOrder(invalidOrder) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Pet ID must be positive")
        
        logger.info("Correctly rejected order with zero petId")
    }
    
    @Test
    @Tag("regression")
    @Tag("store")
    @Tag("negative")
    @DisplayName("Создание заказа с отрицательным quantity")
    @Description("Проверяет валидацию quantity при создании заказа")
    @Severity(SeverityLevel.MINOR)
    fun testPlaceOrderWithNegativeQuantity() {
        // Arrange
        val invalidOrder = OrderBuilder.anOrder()
            .withPetId(1L)
            .withQuantity(-1)
            .build()
        
        // Act & Assert
        assertThatThrownBy { storeService.placeOrder(invalidOrder) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Quantity must be positive")
        
        logger.info("Correctly rejected order with negative quantity")
    }
    
    // Helper methods
    
    @Step("Проверка что заказ с ID {orderId} не найден (404)")
    private fun verifyOrderNotFound(orderId: Long) {
        assertThatThrownBy { storeService.getOrderById(orderId) }
            .isInstanceOf(NotFoundException::class.java)
        
        logger.info("Order with ID {} correctly returned 404", orderId)
    }
    
    @Step("Проверка что удаление несуществующего заказа вызывает ошибку")
    private fun verifyOrderDeletionFails(orderId: Long) {
        assertThatThrownBy { storeService.deleteOrder(orderId) }
            .isInstanceOf(NotFoundException::class.java)
        
        logger.info("Deletion of non-existent order correctly failed")
    }
    
    @Step("Проверка что создание невалидного заказа вызывает ошибку")
    private fun verifyInvalidOrderCreation(order: io.petstore.model.Order) {
        assertThatThrownBy { storeService.placeOrder(order) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Pet ID must be positive")
        
        logger.info("Invalid order creation correctly rejected")
    }
}