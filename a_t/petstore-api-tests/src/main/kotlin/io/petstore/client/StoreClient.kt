package io.petstore.client

import io.petstore.model.Order
import org.slf4j.LoggerFactory

/**
 * Клиент для работы с Store API
 * Предоставляет методы для управления заказами в магазине
 */
class StoreClient(private val baseClient: BaseClient = BaseClient()) {
    private val logger = LoggerFactory.getLogger(StoreClient::class.java)
    
    /**
     * Размещает заказ на питомца
     *
     * @param order Данные заказа
     * @return Созданный заказ с присвоенным ID
     */
    fun placeOrder(order: Order): Order {
        logger.info("Placing order for pet ID: {}", order.petId)
        return baseClient.post("store/order", order)
    }
    
    /**
     * Получает заказ по ID
     *
     * @param orderId ID заказа (должен быть между 1 и 10)
     * @return Данные заказа
     * @throws NotFoundException если заказ не найден
     * @throws BadRequestException если ID заказа невалиден
     */
    fun getOrderById(orderId: Long): Order {
        logger.info("Getting order by ID: {}", orderId)
        
        if (orderId < 1 || orderId > 10) {
            logger.warn("Order ID {} is out of valid range (1-10)", orderId)
        }
        
        return baseClient.get("store/order/$orderId")
    }
    
    /**
     * Удаляет заказ по ID
     *
     * @param orderId ID заказа для удаления (должен быть >= 1)
     * @throws NotFoundException если заказ не найден
     * @throws BadRequestException если ID заказа невалиден
     */
    fun deleteOrder(orderId: Long) {
        logger.info("Deleting order with ID: {}", orderId)
        
        if (orderId < 1) {
            logger.warn("Order ID {} is invalid (must be >= 1)", orderId)
        }
        
        baseClient.deleteVoid("store/order/$orderId")
    }
    
    /**
     * Получает инвентарь магазина по статусам
     *
     * @return Map со статусами и количеством питомцев
     */
    fun getInventory(): Map<String, Int> {
        logger.info("Getting store inventory")
        return baseClient.get("store/inventory")
    }
    
    /**
     * Проверяет существование заказа
     *
     * @param orderId ID заказа
     * @return true если заказ существует, false в противном случае
     */
    fun orderExists(orderId: Long): Boolean {
        return try {
            getOrderById(orderId)
            true
        } catch (e: NotFoundException) {
            false
        } catch (e: BadRequestException) {
            false
        }
    }
    
    /**
     * Создает и размещает заказ одной операцией
     *
     * @param petId ID питомца
     * @param quantity Количество (по умолчанию 1)
     * @param complete Флаг завершенности (по умолчанию false)
     * @return Созданный заказ
     */
    fun createOrder(
        petId: Long,
        quantity: Int = 1,
        complete: Boolean = false
    ): Order {
        val order = Order(
            petId = petId,
            quantity = quantity,
            complete = complete
        )
        return placeOrder(order)
    }
    
    /**
     * Получает количество питомцев по статусу из инвентаря
     *
     * @param status Статус для поиска
     * @return Количество питомцев с указанным статусом
     */
    fun getInventoryByStatus(status: String): Int {
        val inventory = getInventory()
        return inventory[status] ?: 0
    }
    
    /**
     * Получает количество доступных питомцев
     *
     * @return Количество доступных питомцев
     */
    fun getAvailableCount(): Int {
        return getInventoryByStatus("available")
    }
    
    /**
     * Получает количество проданных питомцев
     *
     * @return Количество проданных питомцев
     */
    fun getSoldCount(): Int {
        return getInventoryByStatus("sold")
    }
    
    /**
     * Получает количество питомцев в ожидании
     *
     * @return Количество питомцев в ожидании
     */
    fun getPendingCount(): Int {
        return getInventoryByStatus("pending")
    }
    
    /**
     * Получает общее количество питомцев во всех статусах
     *
     * @return Общее количество питомцев
     */
    fun getTotalCount(): Int {
        val inventory = getInventory()
        return inventory.values.sum()
    }
}