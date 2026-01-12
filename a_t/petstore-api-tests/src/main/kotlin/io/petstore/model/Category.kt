package io.petstore.model

import com.fasterxml.jackson.annotation.JsonProperty

/**
 * Категория питомца
 *
 * @property id Уникальный идентификатор категории
 * @property name Название категории
 */
data class Category(
    @JsonProperty("id")
    val id: Long? = null,
    
    @JsonProperty("name")
    val name: String
) {
    companion object {
        fun create(name: String, id: Long? = null) = Category(id = id, name = name)
    }
}