package com.example.pi_rsa.message

import android.app.Application
import android.content.ContentResolver
import android.database.Cursor
import android.net.Uri
import android.provider.ContactsContract
import android.telephony.PhoneNumberUtils
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

/**
 * ViewModel responsible for retrieving and managing the list of contacts for message creation.
 *
 * @param application The application context.
 */
class MessageCreateViewModel(application: Application) : AndroidViewModel(application) {

    private val _contacts = MutableLiveData<List<Pair<String, String>>>()
    val contacts: LiveData<List<Pair<String, String>>> get() = _contacts

    /**
     * Loads contacts from the device and posts the retrieved list to LiveData.
     */
    fun loadContacts() {
        val contentResolver = getApplication<Application>().contentResolver
        _contacts.postValue(getAllContacts(contentResolver))
    }

    /**
     * Normalizes a phone number by removing spaces and formatting inconsistencies.
     *
     * @param phoneNumber The raw phone number to normalize.
     * @return A cleaned and standardized phone number.
     */
    private fun normalizePhoneNumber(phoneNumber: String): String {
        return PhoneNumberUtils.normalizeNumber(phoneNumber).replace("\\s".toRegex(), "")
    }

    /**
     * Retrieves all contacts from the device's contact list.
     *
     * @param contentResolver The ContentResolver instance used to query contacts.
     * @return A list of contacts, each represented as a pair of (name, phone number).
     */
    private fun getAllContacts(contentResolver: ContentResolver): List<Pair<String, String>> {
        val contactList = mutableListOf<Pair<String, String>>()
        val uri: Uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val cursor: Cursor? = contentResolver.query(
            uri,
            arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            ),
            null, null, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        )

        cursor?.use {
            while (it.moveToNext()) {
                val name = it.getString(0)
                val rawNumber = it.getString(1)
                val normalizedNumber = normalizePhoneNumber(rawNumber)

                contactList.add(Pair(name, normalizedNumber))
            }
        }

        return contactList
    }
}
