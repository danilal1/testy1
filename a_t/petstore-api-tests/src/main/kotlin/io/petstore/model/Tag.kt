package io.petstore.model

import com.fasterxml.jackson.annotation.JsonProperty

/**
 * Тег для категоризации питомцев
 *
 * @property id Уникальный идентификатор тега
 * @property name Название тега
 */
data class Tag(
    @JsonProperty("id")
    val id: Long? = null,
    
    @JsonProperty("name")
    val name: String
) {
    companion object {
        fun create(name: String, id: Long? = null) = Tag(id = id, name = name)
    }
}