package io.petstore.model

import com.fasterxml.jackson.annotation.JsonValue

/**
 * Статус заказа в магазине
 */
enum class OrderStatus(@JsonValue val value: String) {
    PLACED("placed"),
    APPROVED("approved"),
    DELIVERED("delivered");

    companion object {
        fun fromValue(value: String): OrderStatus {
            return entries.find { it.value == value }
                ?: throw IllegalArgumentException("Unknown OrderStatus value: $value")
        }
    }
}