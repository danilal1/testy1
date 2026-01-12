package io.petstore.service

import io.petstore.client.StoreClient
import io.petstore.model.Order
import io.petstore.model.OrderStatus
import io.petstore.utils.RetryUtils
import org.slf4j.LoggerFactory

/**
 * Сервис для работы с магазином
 * Предоставляет бизнес-логику поверх StoreClient
 */
class StoreService(private val storeClient: StoreClient = StoreClient()) {
    private val logger = LoggerFactory.getLogger(StoreService::class.java)
    
    /**
     * Размещает заказ с валидацией
     */
    fun placeOrder(order: Order): Order {
        validateOrder(order)
        
        return RetryUtils.executeHttpWithRetry("placeOrder") {
            storeClient.placeOrder(order)
        }
    }
    
    /**
     * Получает заказ по ID
     */
    fun getOrderById(orderId: Long): Order {
        validateOrderId(orderId)
        
        return RetryUtils.executeHttpWithRetry("getOrderById") {
            storeClient.getOrderById(orderId)
        }
    }
    
    /**
     * Удаляет заказ
     */
    fun deleteOrder(orderId: Long) {
        validateOrderId(orderId)
        
        RetryUtils.executeHttpWithRetry("deleteOrder") {
            storeClient.deleteOrder(orderId)
        }
    }
    
    /**
     * Получает инвентарь магазина
     */
    fun getInventory(): Map<String, Int> {
        return RetryUtils.executeHttpWithRetry("getInventory") {
            storeClient.getInventory()
        }
    }
    
    /**
     * Создает заказ с указанными параметрами
     */
    fun createOrder(
        petId: Long,
        quantity: Int = 1,
        status: OrderStatus = OrderStatus.PLACED,
        complete: Boolean = false
    ): Order {
        val order = Order(
            petId = petId,
            quantity = quantity,
            status = status,
            complete = complete
        )
        return placeOrder(order)
    }
    
    /**
     * Проверяет существование заказа
     */
    fun orderExists(orderId: Long): Boolean {
        return try {
            getOrderById(orderId)
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Получает количество питомцев по статусу
     */
    fun getInventoryByStatus(status: String): Int {
        val inventory = getInventory()
        return inventory[status] ?: 0
    }
    
    /**
     * Валидирует заказ
     */
    private fun validateOrder(order: Order) {
        if (order.petId == null || order.petId!! <= 0) {
            throw IllegalArgumentException("Pet ID must be positive")
        }
        
        if (order.quantity != null && order.quantity!! <= 0) {
            throw IllegalArgumentException("Quantity must be positive")
        }
    }
    
    /**
     * Валидирует ID заказа
     */
    private fun validateOrderId(orderId: Long) {
        if (orderId <= 0) {
            throw IllegalArgumentException("Order ID must be positive")
        }
    }
}