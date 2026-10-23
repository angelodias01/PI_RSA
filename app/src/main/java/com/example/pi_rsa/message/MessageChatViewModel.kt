package com.example.pi_rsa.message

import android.app.Application
import android.content.ContentResolver
import android.database.Cursor
import android.net.Uri
import android.provider.Telephony
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * ViewModel for managing chat messages.
 * Handles retrieving messages from the device's SMS content provider and updating the chat UI.
 *
 * @param application The application context.
 */
class MessageChatViewModel(application: Application) : AndroidViewModel(application) {

    private val _messages = MutableLiveData<List<Message>>()
    val messages: LiveData<List<Message>> get() = _messages

    /**
     * Initializes the ViewModel with an empty message list.
     */
    init {
        _messages.value = emptyList()
    }

    /**
     * Loads SMS messages for a specific contact number from the device's SMS database.
     *
     * @param contactNumber The phone number of the contact whose messages should be retrieved.
     */
    fun loadMessages(contactNumber: String) {
        val resolver: ContentResolver = getApplication<Application>().contentResolver
        val uri: Uri = Telephony.Sms.CONTENT_URI

        val cursor: Cursor? = resolver.query(
            uri, arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.TYPE, Telephony.Sms.DATE),
            "${Telephony.Sms.ADDRESS} = ?", arrayOf(contactNumber), Telephony.Sms.DEFAULT_SORT_ORDER
        )

        val messagesList = mutableListOf<Message>()
        cursor?.use {
            while (it.moveToNext()) {
                val body = it.getString(1)
                val type = it.getInt(2)
                val timestampMillis = it.getLong(3)

                val timestamp = Instant.fromEpochMilliseconds(timestampMillis)
                    .toLocalDateTime(TimeZone.currentSystemDefault())

                val direction = if (type == Telephony.Sms.MESSAGE_TYPE_INBOX) MessageDirection.INBOUND
                else MessageDirection.OUTBOUND

                messagesList.add(Message(0, direction, body, "Received", timestamp, 0))
            }
        }

        _messages.postValue(messagesList)
    }


    /**
     * Adds a new message to the current chat.
     *
     * @param newMessage The message to add.
     */
    fun addMessage(newMessage: Message) {
        val currentList = _messages.value.orEmpty().toMutableList()
        currentList.add(newMessage)
        _messages.postValue(currentList.toList())
    }
}
