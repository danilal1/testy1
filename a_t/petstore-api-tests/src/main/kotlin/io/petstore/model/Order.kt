package io.petstore.model

import com.fasterxml.jackson.annotation.JsonFormat
import com.fasterxml.jackson.annotation.JsonProperty
import java.time.OffsetDateTime

/**
 * Модель заказа в магазине
 *
 * @property id Уникальный идентификатор заказа
 * @property petId Идентификатор питомца
 * @property quantity Количество питомцев в заказе
 * @property shipDate Дата отправки заказа
 * @property status Статус заказа
 * @property complete Флаг завершенности заказа
 */
data class Order(
    @JsonProperty("id")
    val id: Long? = null,
    
    @JsonProperty("petId")
    val petId: Long? = null,
    
    @JsonProperty("quantity")
    val quantity: Int? = null,
    
    @JsonProperty("shipDate")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    val shipDate: OffsetDateTime? = null,
    
    @JsonProperty("status")
    val status: OrderStatus? = null,
    
    @JsonProperty("complete")
    val complete: Boolean? = null
) {
    /**
     * Проверяет, завершен ли заказ
     */
    fun isComplete(): Boolean = complete == true
    
    /**
     * Проверяет, размещен ли заказ
     */
    fun isPlaced(): Boolean = status == OrderStatus.PLACED
    
    /**
     * Проверяет, одобрен ли заказ
     */
    fun isApproved(): Boolean = status == OrderStatus.APPROVED
    
    /**
     * Проверяет, доставлен ли заказ
     */
    fun isDelivered(): Boolean = status == OrderStatus.DELIVERED
    
    companion object {
        /**
         * Создает минимальный экземпляр заказа
         */
        fun minimal(petId: Long, quantity: Int = 1) = Order(
            petId = petId,
            quantity = quantity
        )
    }
}