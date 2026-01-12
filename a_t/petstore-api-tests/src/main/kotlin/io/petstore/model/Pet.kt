package io.petstore.model

import com.fasterxml.jackson.annotation.JsonProperty

/**
 * Модель питомца в магазине
 *
 * @property id Уникальный идентификатор питомца
 * @property category Категория питомца
 * @property name Имя питомца (обязательное поле)
 * @property photoUrls Список URL фотографий питомца (обязательное поле)
 * @property tags Список тегов для категоризации
 * @property status Статус питомца в магазине
 */
data class Pet(
    @JsonProperty("id")
    val id: Long? = null,
    
    @JsonProperty("category")
    val category: Category? = null,
    
    @JsonProperty("name")
    val name: String,
    
    @JsonProperty("photoUrls")
    val photoUrls: List<String>,
    
    @JsonProperty("tags")
    val tags: List<Tag>? = null,
    
    @JsonProperty("status")
    val status: PetStatus? = null
) {
    /**
     * Проверяет, доступен ли питомец для покупки
     */
    fun isAvailable(): Boolean = status == PetStatus.AVAILABLE
    
    /**
     * Проверяет, продан ли питомец
     */
    fun isSold(): Boolean = status == PetStatus.SOLD
    
    /**
     * Проверяет, находится ли питомец в ожидании
     */
    fun isPending(): Boolean = status == PetStatus.PENDING
    
    companion object {
        /**
         * Создает минимальный экземпляр питомца с обязательными полями
         */
        fun minimal(name: String, photoUrls: List<String> = emptyList()) = Pet(
            name = name,
            photoUrls = photoUrls
        )
    }
}