package com.example.pi_rsa.contact

import android.app.Application
import android.content.Context
import android.provider.ContactsContract
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * ViewModel responsible for loading and managing the contacts data for the ContactFragment.
 * It fetches contacts from the device's contacts content provider and provides
 * the data to the fragment via LiveData.
 *
 * @param application The application instance, passed to the AndroidViewModel constructor.
 */
class ContactViewModel(application: Application) : AndroidViewModel(application) {
    private val _contacts = MutableLiveData<List<Contact>>()
    val contacts: LiveData<List<Contact>> get() = _contacts
    private val _contactsLoaded = MutableLiveData<Boolean>()
    val contactsLoaded: LiveData<Boolean> get() = _contactsLoaded

    /**
     * Loads contacts from the device's contacts content provider asynchronously.
     * Retrieves contact name, phone number, photo URI, and starred status.
     * Posts the contact data to the LiveData object for the UI to observe.
     *
     * @param context The context to access the content resolver and query the contacts.
     */
    fun loadContacts(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val contactList = mutableListOf<Contact>()
            val contentResolver = context.contentResolver
            val cursor = contentResolver.query(
                ContactsContract.Contacts.CONTENT_URI,
                arrayOf(
                    ContactsContract.Contacts._ID,
                    ContactsContract.Contacts.DISPLAY_NAME,
                    ContactsContract.Contacts.PHOTO_URI,
                    ContactsContract.Contacts.STARRED
                ),
                null,
                null,
                "${ContactsContract.Contacts.STARRED} DESC, ${ContactsContract.Contacts.DISPLAY_NAME} ASC"
            )

            cursor?.use {
                val idIndex = it.getColumnIndex(ContactsContract.Contacts._ID)
                val nameIndex = it.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                val photoUriIndex = it.getColumnIndex(ContactsContract.Contacts.PHOTO_URI)
                val starredIndex = it.getColumnIndex(ContactsContract.Contacts.STARRED)
                while (it.moveToNext()) {
                    val id = it.getString(idIndex)
                    val name = it.getString(nameIndex)
                    val photoUri = it.getString(photoUriIndex) ?: ""
                    val isFavorite = it.getInt(starredIndex) == 1

                    val phoneNumberCursor = contentResolver.query(
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                        arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                        "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                        arrayOf(id),
                        null
                    )
                    var phoneNumber = ""
                    phoneNumberCursor?.use { phoneCursor ->
                        if (phoneCursor.moveToFirst()) {
                            phoneNumber = phoneCursor.getString(
                                phoneCursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                            )
                        }
                    }
                    contactList.add(
                        Contact(
                            id,
                            name,
                            phoneNumber,
                            photoUri,
                            isFavorite
                        )
                    )
                }
            }
            _contacts.postValue(contactList)
            _contactsLoaded.postValue(true)
        }
    }
}