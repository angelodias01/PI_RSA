package com.example.pi_rsa.settings

import android.app.Application
import android.content.Context
import android.preference.PreferenceManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * ViewModel for managing application settings.
 *
 * This ViewModel provides LiveData for observing changes in settings such as language, PIN code,
 * SOS contacts, SOS message and menu display preference.
 *
 * @param application The application context used for accessing SharedPreferences.
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    val sharedPreferences = PreferenceManager.getDefaultSharedPreferences(application)

    private val _selectedLanguage = MutableLiveData(Languages.PT)
    val selectedLanguage: LiveData<Languages> = _selectedLanguage

    private val _pin = MutableLiveData<String?>()
    val pin: LiveData<String?> = _pin

    private val _sosContacts = MutableLiveData<List<String>>()
    val sosContacts: LiveData<List<String>> = _sosContacts

    private val _sosMessage = MutableLiveData<String>("Ajuda!")
    val sosMessage: LiveData<String> = _sosMessage

    private val _menuDisplay = MutableLiveData<Boolean>(true)
    val menuDisplay: LiveData<Boolean> = _menuDisplay

    /**
     * Initializes the ViewModel and loads saved settings.
     */
    init {
        loadSettings()
    }

    /**
     * Loads settings from SharedPreferences and updates LiveData values accordingly.
     */
    private fun loadSettings() {
        val savedLanguage = sharedPreferences.getString("language", "PT")
        _selectedLanguage.value = if (savedLanguage == "ENG") Languages.ENG else Languages.PT

        val savedMessage = sharedPreferences.getString("sos_message", "Ajuda!") ?: "Ajuda!"
        _sosMessage.value = savedMessage

        val savedPin = sharedPreferences.getString("pin_code", "")
        _pin.value = savedPin

        val savedMenuDisplay = sharedPreferences.getString("menu_display", "Grid")
        _menuDisplay.value = savedMenuDisplay == "List"

        _sosContacts.value = AppSettings.getSosContacts().toList()
    }

    /**
     * Sets the application's preferred language.
     *
     * @param language The selected language.
     */
    fun setLanguage(language: Languages) {
        _selectedLanguage.value = language
        println("set language: ${language.name}")
        sharedPreferences.edit().putString("language", language.name).apply()
    }

    /**
     * Sets the user's PIN code.
     *
     * @param pin The PIN code to be stored.
     */
    fun setPin(pin: String) {
        _pin.value = pin
        sharedPreferences.edit().putString("pin_code", pin).apply()
    }

    /**
     * Adds a contact to the list of SOS contacts.
     *
     * @param contact The contact phone number.
     */
    fun addSosContact(contact: String) {
        AppSettings.addSosContact(contact)
        loadSettings()
    }

    /**
     * Removes a contact from the list of SOS contacts.
     *
     * @param contact The contact phone number.
     */
    fun removeSosContact(contact: String) {
        AppSettings.removeSosContact(contact)
        loadSettings()
    }

    /**
     * Sets the SOS message with a character limit of 27.
     *
     * @param message The SOS message to be stored.
     */
    fun setSosMessage(message: String) {
        if (message.length <= 27) {
            _sosMessage.value = message
        }
    }

    /**
     * Sets the preferred menu display mode.
     *
     * @param isList `true` for list view, `false` for grid view.
     */
    fun setMenuDisplay(isList: Boolean) {
        _menuDisplay.value = isList
        sharedPreferences.edit().putString("menu_display", if (isList) "list" else "grid").apply()
    }
}
