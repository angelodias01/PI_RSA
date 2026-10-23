package com.example.pi_rsa.message

import kotlinx.datetime.LocalDateTime

/**
 * Data class representing a message.
 *
 * @property message_id Unique identifier for the message.
 * @property direction The direction of the message (sent or received).
 * @property messageBody The content of the message.
 * @property state The current state of the message (e.g., sent, delivered, read).
 * @property timestamp The timestamp when the message was created.
 * @property contact_id The ID of the associated contact.
 */
data class Message(
    val message_id: Int,
    val direction: MessageDirection,
    val messageBody: String,
    val state: String,
    val timestamp: LocalDateTime,
    val contact_id: Int
)
