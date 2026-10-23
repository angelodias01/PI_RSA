package com.example.pi_rsa.contact

/**
 * Data class representing a contact.
 *
 * @property id The unique identifier of the contact.
 * @property name The name of the contact.
 * @property phoneNumber The phone number of the contact.
 * @property photoUri An optional URI pointing to the contact's photo. Defaults to null.
 * @property isFavorite Indicates whether the contact is marked as a favorite. Defaults to false.
 * @property lastMessage The last message sent or received by the contact. Defaults to null.
 * @property timestamp The timestamp representing the last time the contact was updated. Defaults to null.
 */
data class Contact(
    val id: String,
    val name: String,
    val phoneNumber: String,
    val photoUri: String? = null,
    val isFavorite: Boolean = false,
    val lastMessage: String? = null,
    val timestamp: Long? = null,
)
