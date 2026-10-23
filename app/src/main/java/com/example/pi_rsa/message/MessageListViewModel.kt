package com.example.pi_rsa.message

import android.app.Application
import android.content.ContentResolver
import android.database.Cursor
import android.provider.ContactsContract
import android.provider.Telephony
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.pi_rsa.contact.Contact

/**
 * ViewModel responsible for managing the list of contacts with message history.
 * Retrieves SMS messages and matches them with contact names.
 *
 * @param application The application context.
 */
class MessageListViewModel(application: Application) : AndroidViewModel(application) {

    private val _contactsWithMessages = MutableLiveData<List<Contact>>()
    val contactsWithMessages: LiveData<List<Contact>> get() = _contactsWithMessages

    /**
     * Loads contacts that have associated SMS messages.
     * Fetches data from the device's SMS database and updates LiveData.
     */
    fun loadContactsWithMessages() {
        val contentResolver = getApplication<Application>().contentResolver
        val contactsList = getPhoneNumbersWithMessages(contentResolver)
        _contactsWithMessages.postValue(contactsList)
    }

    /**
     * Retrieves phone numbers that have sent or received SMS messages and matches them with contact names.
     *
     * @param contentResolver The ContentResolver instance used to query SMS messages.
     * @return A list of contacts with their last message details.
     */
    private fun getPhoneNumbersWithMessages(contentResolver: ContentResolver): List<Contact> {
        val contacts = mutableMapOf<String, Contact>() // Key: Phone Number -> Contact Object

        val cursor: Cursor? = contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.DATE),
            null, null, Telephony.Sms.DEFAULT_SORT_ORDER
        )

        cursor?.use {
            while (it.moveToNext()) {
                val number = it.getString(it.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)) ?: continue
                val message = it.getString(it.getColumnIndexOrThrow(Telephony.Sms.BODY)) ?: ""
                val timestamp = it.getLong(it.getColumnIndexOrThrow(Telephony.Sms.DATE))
                val name = getContactName(contentResolver, number) ?: number

                //println("DEBUG: Number -> $number | Name -> $name | Last Message -> $message | Timestamp -> $timestamp")

                if (!contacts.containsKey(number) || timestamp > contacts[number]!!.timestamp!!) {
                    contacts[number] = Contact("0", name = name, phoneNumber = number, lastMessage = message, timestamp = timestamp)
                }
            }
        }

        //println("DEBUG: Final Contact List -> $contacts")

        return contacts.values.toList()
    }

    /**
     * Retrieves the contact name for a given phone number.
     *
     * @param contentResolver The ContentResolver instance used to query contacts.
     * @param phoneNumber The phone number to look up.
     * @return The contact name if found, otherwise null.
     */
    private fun getContactName(contentResolver: ContentResolver, phoneNumber: String): String? {
        val uri = ContactsContract.PhoneLookup.CONTENT_FILTER_URI.buildUpon()
            .appendPath(phoneNumber).build()

        val cursor = contentResolver.query(
            uri, arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME),
            null, null, null
        )

        cursor?.use {
            if (it.moveToFirst()) {
                val contactName = it.getString(0)
                //println("DEBUG: Found Name for Number $phoneNumber -> $contactName")
                return contactName
            }
        }

        //println("DEBUG: No Name Found for Number $phoneNumber")
        return null
    }
}
