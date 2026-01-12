package io.petstore.model

import com.fasterxml.jackson.annotation.JsonValue

/**
 * Статус питомца в магазине
 */
enum class PetStatus(@JsonValue val value: String) {
    AVAILABLE("available"),
    PENDING("pending"),
    SOLD("sold");

    companion object {
        fun fromValue(value: String): PetStatus {
            return entries.find { it.value == value }
                ?: throw IllegalArgumentException("Unknown PetStatus value: $value")
        }
    }
}