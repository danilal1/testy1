package io.petstore.extensions

import io.petstore.model.Pet
import io.petstore.model.PetStatus
import io.petstore.model.Order
import io.petstore.model.OrderStatus
import io.petstore.model.User
import io.petstore.model.ApiResponse
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.SoftAssertions

/**
 * Extension функции для assertion проверок Pet
 */
fun Pet.shouldHaveId() = apply {
    assertThat(id).`as`("Pet should have ID").isNotNull()
}

fun Pet.shouldHaveName(expectedName: String) = apply {
    assertThat(name).`as`("Pet name").isEqualTo(expectedName)
}

fun Pet.shouldHaveStatus(expectedStatus: PetStatus) = apply {
    assertThat(status).`as`("Pet status").isEqualTo(expectedStatus)
}

fun Pet.shouldBeAvailable() = apply {
    assertThat(status).`as`("Pet should be available").isEqualTo(PetStatus.AVAILABLE)
}

fun Pet.shouldBeSold() = apply {
    assertThat(status).`as`("Pet should be sold").isEqualTo(PetStatus.SOLD)
}

fun Pet.shouldBePending() = apply {
    assertThat(status).`as`("Pet should be pending").isEqualTo(PetStatus.PENDING)
}

fun Pet.shouldHaveCategory(categoryName: String) = apply {
    assertThat(category).`as`("Pet should have category").isNotNull()
    assertThat(category?.name).`as`("Category name").isEqualTo(categoryName)
}

fun Pet.shouldHaveTags(vararg tagNames: String) = apply {
    assertThat(tags).`as`("Pet should have tags").isNotNull()
    val actualTagNames = tags?.map { it.name } ?: emptyList()
    assertThat(actualTagNames).`as`("Tag names").containsExactlyInAnyOrder(*tagNames)
}

fun Pet.shouldHavePhotoUrls() = apply {
    assertThat(photoUrls).`as`("Pet should have photo URLs").isNotEmpty()
}

fun Pet.shouldBeEqualTo(expected: Pet, ignoreId: Boolean = false) = apply {
    SoftAssertions().apply {
        if (!ignoreId) {
            assertThat(id).`as`("Pet ID").isEqualTo(expected.id)
        }
        assertThat(name).`as`("Pet name").isEqualTo(expected.name)
        assertThat(status).`as`("Pet status").isEqualTo(expected.status)
        assertThat(category?.name).`as`("Category name").isEqualTo(expected.category?.name)
        assertThat(photoUrls).`as`("Photo URLs").isEqualTo(expected.photoUrls)
    }.assertAll()
}

/**
 * Extension функции для assertion проверок Order
 */
fun Order.shouldHaveId() = apply {
    assertThat(id).`as`("Order should have ID").isNotNull()
}

fun Order.shouldHavePetId(expectedPetId: Long) = apply {
    assertThat(petId).`as`("Order pet ID").isEqualTo(expectedPetId)
}

fun Order.shouldHaveQuantity(expectedQuantity: Int) = apply {
    assertThat(quantity).`as`("Order quantity").isEqualTo(expectedQuantity)
}

fun Order.shouldHaveStatus(expectedStatus: OrderStatus) = apply {
    assertThat(status).`as`("Order status").isEqualTo(expectedStatus)
}

fun Order.shouldBePlaced() = apply {
    assertThat(status).`as`("Order should be placed").isEqualTo(OrderStatus.PLACED)
}

fun Order.shouldBeApproved() = apply {
    assertThat(status).`as`("Order should be approved").isEqualTo(OrderStatus.APPROVED)
}

fun Order.shouldBeDelivered() = apply {
    assertThat(status).`as`("Order should be delivered").isEqualTo(OrderStatus.DELIVERED)
}

fun Order.shouldBeComplete() = apply {
    assertThat(complete).`as`("Order should be complete").isTrue()
}

fun Order.shouldBeIncomplete() = apply {
    assertThat(complete).`as`("Order should be incomplete").isFalse()
}

fun Order.shouldHaveShipDate() = apply {
    assertThat(shipDate).`as`("Order should have ship date").isNotNull()
}

fun Order.shouldBeEqualTo(expected: Order, ignoreId: Boolean = false) = apply {
    SoftAssertions().apply {
        if (!ignoreId) {
            assertThat(id).`as`("Order ID").isEqualTo(expected.id)
        }
        assertThat(petId).`as`("Pet ID").isEqualTo(expected.petId)
        assertThat(quantity).`as`("Quantity").isEqualTo(expected.quantity)
        assertThat(status).`as`("Status").isEqualTo(expected.status)
        assertThat(complete).`as`("Complete").isEqualTo(expected.complete)
    }.assertAll()
}

/**
 * Extension функции для assertion проверок User
 */
fun User.shouldHaveId() = apply {
    assertThat(id).`as`("User should have ID").isNotNull()
}

fun User.shouldHaveUsername(expectedUsername: String) = apply {
    assertThat(username).`as`("Username").isEqualTo(expectedUsername)
}

fun User.shouldHaveEmail(expectedEmail: String) = apply {
    assertThat(email).`as`("Email").isEqualTo(expectedEmail)
}

fun User.shouldHaveFirstName(expectedFirstName: String) = apply {
    assertThat(firstName).`as`("First name").isEqualTo(expectedFirstName)
}

fun User.shouldHaveLastName(expectedLastName: String) = apply {
    assertThat(lastName).`as`("Last name").isEqualTo(expectedLastName)
}

fun User.shouldHavePhone(expectedPhone: String) = apply {
    assertThat(phone).`as`("Phone").isEqualTo(expectedPhone)
}

fun User.shouldHaveUserStatus(expectedStatus: Int) = apply {
    assertThat(userStatus).`as`("User status").isEqualTo(expectedStatus)
}

fun User.shouldBeActive() = apply {
    assertThat(userStatus).`as`("User should be active").isGreaterThan(0)
}

fun User.shouldBeInactive() = apply {
    assertThat(userStatus).`as`("User should be inactive").isEqualTo(0)
}

fun User.shouldBeEqualTo(expected: User, ignoreId: Boolean = false, ignorePassword: Boolean = true) = apply {
    SoftAssertions().apply {
        if (!ignoreId) {
            assertThat(id).`as`("User ID").isEqualTo(expected.id)
        }
        assertThat(username).`as`("Username").isEqualTo(expected.username)
        assertThat(firstName).`as`("First name").isEqualTo(expected.firstName)
        assertThat(lastName).`as`("Last name").isEqualTo(expected.lastName)
        assertThat(email).`as`("Email").isEqualTo(expected.email)
        if (!ignorePassword) {
            assertThat(password).`as`("Password").isEqualTo(expected.password)
        }
        assertThat(phone).`as`("Phone").isEqualTo(expected.phone)
        assertThat(userStatus).`as`("User status").isEqualTo(expected.userStatus)
    }.assertAll()
}

/**
 * Extension функции для assertion проверок ApiResponse
 */
fun ApiResponse.shouldBeSuccess() = apply {
    assertThat(isSuccess()).`as`("API response should be success").isTrue()
}

fun ApiResponse.shouldBeError() = apply {
    assertThat(isError()).`as`("API response should be error").isTrue()
}

fun ApiResponse.shouldHaveCode(expectedCode: Int) = apply {
    assertThat(code).`as`("Response code").isEqualTo(expectedCode)
}

fun ApiResponse.shouldHaveMessage(expectedMessage: String) = apply {
    assertThat(message).`as`("Response message").isEqualTo(expectedMessage)
}

fun ApiResponse.shouldContainMessage(substring: String) = apply {
    assertThat(message).`as`("Response message").contains(substring)
}

/**
 * Extension функции для assertion проверок коллекций
 */
fun <T> List<T>.shouldNotBeEmpty() = apply {
    assertThat(this).`as`("List should not be empty").isNotEmpty()
}

fun <T> List<T>.shouldHaveSize(expectedSize: Int) = apply {
    assertThat(this).`as`("List size").hasSize(expectedSize)
}

fun <T> List<T>.shouldContain(element: T) = apply {
    assertThat(this).`as`("List should contain element").contains(element)
}

fun <T> List<T>.shouldContainAll(vararg elements: T) = apply {
    assertThat(this).`as`("List should contain all elements").contains(*elements)
}

fun List<Pet>.shouldAllHaveStatus(status: PetStatus) = apply {
    assertThat(this).`as`("All pets should have status $status")
        .allMatch { it.status == status }
}

fun List<Pet>.shouldAllBeAvailable() = shouldAllHaveStatus(PetStatus.AVAILABLE)

fun List<Pet>.shouldAllBeSold() = shouldAllHaveStatus(PetStatus.SOLD)

fun List<Pet>.shouldAllBePending() = shouldAllHaveStatus(PetStatus.PENDING)

/**
 * Extension функции для assertion проверок Map
 */
fun Map<String, Int>.shouldContainKey(key: String) = apply {
    assertThat(this).`as`("Map should contain key").containsKey(key)
}

fun Map<String, Int>.shouldHaveValue(key: String, expectedValue: Int) = apply {
    assertThat(this[key]).`as`("Value for key $key").isEqualTo(expectedValue)
}

fun Map<String, Int>.shouldHavePositiveValue(key: String) = apply {
    assertThat(this[key]).`as`("Value for key $key should be positive").isGreaterThan(0)
}

/**
 * Extension функции для soft assertions
 */
inline fun softly(block: SoftAssertions.() -> Unit) {
    SoftAssertions().apply(block).assertAll()
}