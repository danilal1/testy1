package io.petstore.builders

import io.github.serpro69.kfaker.Faker
import io.petstore.model.Order
import io.petstore.model.OrderStatus
import java.time.OffsetDateTime
import java.time.ZoneOffset

/**
 * Builder для создания тестовых данных Order
 * Использует Faker для генерации случайных данных
 */
class OrderBuilder {
    private val faker = Faker()
    
    private var id: Long? = null
    private var petId: Long? = faker.random.nextInt(1, 1000).toLong()
    private var quantity: Int? = 1
    private var shipDate: OffsetDateTime? = null
    private var status: OrderStatus? = OrderStatus.PLACED
    private var complete: Boolean? = false
    
    /**
     * Устанавливает ID заказа
     */
    fun withId(id: Long) = apply { this.id = id }
    
    /**
     * Устанавливает случайный ID (1-10 для совместимости с API)
     */
    fun withRandomId() = apply { this.id = faker.random.nextInt(1, 10).toLong() }
    
    /**
     * Устанавливает ID питомца
     */
    fun withPetId(petId: Long) = apply { this.petId = petId }
    
    /**
     * Устанавливает случайный ID питомца
     */
    fun withRandomPetId() = apply { this.petId = faker.random.nextInt(1, 1000).toLong() }
    
    /**
     * Устанавливает количество
     */
    fun withQuantity(quantity: Int) = apply { this.quantity = quantity }
    
    /**
     * Устанавливает случайное количество
     */
    fun withRandomQuantity(min: Int = 1, max: Int = 10) = apply {
        this.quantity = faker.random.nextInt(min, max)
    }
    
    /**
     * Устанавливает дату отправки
     */
    fun withShipDate(shipDate: OffsetDateTime) = apply { this.shipDate = shipDate }
    
    /**
     * Устанавливает текущую дату отправки
     */
    fun withCurrentShipDate() = apply {
        this.shipDate = OffsetDateTime.now(ZoneOffset.UTC)
    }
    
    /**
     * Устанавливает дату отправки в будущем
     */
    fun withFutureShipDate(daysInFuture: Long = 7) = apply {
        this.shipDate = OffsetDateTime.now(ZoneOffset.UTC).plusDays(daysInFuture)
    }
    
    /**
     * Устанавливает дату отправки в прошлом
     */
    fun withPastShipDate(daysInPast: Long = 7) = apply {
        this.shipDate = OffsetDateTime.now(ZoneOffset.UTC).minusDays(daysInPast)
    }
    
    /**
     * Устанавливает статус заказа
     */
    fun withStatus(status: OrderStatus) = apply { this.status = status }
    
    /**
     * Устанавливает статус PLACED
     */
    fun asPlaced() = apply { this.status = OrderStatus.PLACED }
    
    /**
     * Устанавливает статус APPROVED
     */
    fun asApproved() = apply { this.status = OrderStatus.APPROVED }
    
    /**
     * Устанавливает статус DELIVERED
     */
    fun asDelivered() = apply { this.status = OrderStatus.DELIVERED }
    
    /**
     * Устанавливает случайный статус
     */
    fun withRandomStatus() = apply { this.status = OrderStatus.entries.random() }
    
    /**
     * Устанавливает флаг завершенности
     */
    fun withComplete(complete: Boolean) = apply { this.complete = complete }
    
    /**
     * Помечает заказ как завершенный
     */
    fun asComplete() = apply { this.complete = true }
    
    /**
     * Помечает заказ как незавершенный
     */
    fun asIncomplete() = apply { this.complete = false }
    
    /**
     * Создает минимальный заказ (только обязательные поля)
     */
    fun minimal() = apply {
        this.id = null
        this.quantity = 1
        this.shipDate = null
        this.status = null
        this.complete = null
    }
    
    /**
     * Создает полный заказ со всеми полями
     */
    fun full() = apply {
        if (this.id == null) withRandomId()
        if (this.petId == null) withRandomPetId()
        if (this.quantity == null) withRandomQuantity()
        if (this.shipDate == null) withCurrentShipDate()
        if (this.status == null) withRandomStatus()
        if (this.complete == null) this.complete = false
    }
    
    /**
     * Строит объект Order
     */
    fun build(): Order {
        return Order(
            id = id,
            petId = petId,
            quantity = quantity,
            shipDate = shipDate,
            status = status,
            complete = complete
        )
    }
    
    companion object {
        /**
         * Создает новый builder
         */
        fun anOrder() = OrderBuilder()
        
        /**
         * Создает минимальный заказ
         */
        fun minimalOrder() = OrderBuilder().minimal().build()
        
        /**
         * Создает полный заказ
         */
        fun fullOrder() = OrderBuilder().full().build()
        
        /**
         * Создает размещенный заказ
         */
        fun placedOrder() = OrderBuilder().asPlaced().build()
        
        /**
         * Создает одобренный заказ
         */
        fun approvedOrder() = OrderBuilder().asApproved().build()
        
        /**
         * Создает доставленный заказ
         */
        fun deliveredOrder() = OrderBuilder().asDelivered().asComplete().build()
        
        /**
         * Создает заказ для конкретного питомца
         */
        fun orderForPet(petId: Long) = OrderBuilder().withPetId(petId).build()
        
        /**
         * Создает список заказов
         */
        fun orders(count: Int, configure: OrderBuilder.() -> Unit = {}): List<Order> {
            return (1..count).map {
                OrderBuilder().apply(configure).build()
            }
        }
    }
}