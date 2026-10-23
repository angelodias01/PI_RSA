package com.example.pi_rsa.message

/**
 * Enum class representing the direction of a message.
 *
 * @property id The numeric identifier for the message direction.
 */
enum class MessageDirection( val id: Int) {
    //Incoming message, received from a contact
    INBOUND(0),
    // Outgoing message, sent to a contact
    OUTBOUND(1)
}
