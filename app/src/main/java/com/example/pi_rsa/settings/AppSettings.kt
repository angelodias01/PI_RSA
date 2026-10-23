package com.example.pi_rsa.settings

import android.content.Context
import android.content.SharedPreferences

/**
 * Object for managing application settings using SharedPreferences.
 */
object AppSettings {

    /** SharedPreferences instance used for storing application settings. */
    lateinit var prefs: SharedPreferences

    /**
     * Initializes the SharedPreferences for the application settings.
     *
     * @param context The application context.
     */
    fun init(context: Context) {
        prefs = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
    }

    /**
     * Saves a string setting to SharedPreferences.
     *
     * @param key The setting key.
     * @param value The value to save.
     */
    private fun setSetting(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    /**
     * Saves a boolean setting to SharedPreferences.
     *
     * @param key The setting key.
     * @param value The boolean value to save.
     */
    private fun setSettingBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    /**
     * Retrieves a string setting from SharedPreferences.
     *
     * @param key The setting key.
     * @param default The default value if the setting is not found.
     * @return The stored value or the default value.
     */
    private fun getStringSetting(key: String, default: String): String {
        return prefs.getString(key, default) ?: default
    }

    /**
     * Retrieves a boolean setting from SharedPreferences.
     *
     * @param key The setting key.
     * @param default The default value if the setting is not found.
     * @return The stored value or the default value.
     */
    private fun getBooleanSetting(key: String, default: Boolean): Boolean {
        return prefs.getBoolean(key, default)
    }

    /**
     * Sets the preferred language of the application.
     *
     * @param language The language code (e.g., "en" for English, "pt" for Portuguese).
     */
    fun setLanguage(language: String) {
        setSetting("language", language)
    }

    /**
     * Retrieves the preferred language of the application.
     *
     * @return The stored language code or the default "pt".
     */
    fun getLanguage(): String {
        return getStringSetting("language", Languages.PT.toString())
    }

    /**
     * Sets the SOS message that will be sent in case of an emergency.
     *
     * @param message The SOS message.
     */
    fun setSOSMessage(message: String) {
        setSetting("sos_message", message)
    }


    /**
     * Retrieves the saved SOS message.
     *
     * @return The stored SOS message or the default "Ajuda!".
     */
    fun getSOSMessage(): String {
        return getStringSetting("sos_message", "Ajuda!")
    }

    /**
     * Sets the PIN code for accessing protected settings.
     *
     * @param pin The PIN code.
     */
    fun setPinCode(pin: String) {
        setSetting("pin_code", pin)
    }

    /**
     * Retrieves the stored PIN code.
     *
     * @return The stored PIN code or an empty string if not set.
     */
    fun getPinCode(): String {
        return getStringSetting("pin_code", "")
    }

    /**
     * Sets the preferred menu display mode (list or grid).
     *
     * @param isList `true` for list mode, `false` for grid mode.
     */
    fun setMenuDisplay(isList: Boolean) {
        return setSettingBoolean("menu_display", isList)
    }

    /**
     * Retrieves the preferred menu display mode.
     *
     * @return `true` if list mode is enabled, `false` if grid mode is enabled (default).
     */
    fun getMenuDisplay(): Boolean {
        return getBooleanSetting("menu_display", false)
    }

    /**
     * Adds a contact to the SOS contact list.
     *
     * @param contact The contact phone number to add.
     */
    fun addSosContact(contact: String) {
        val contacts = getSosContacts().toMutableSet()
        contacts.add(contact)
        prefs.edit().putStringSet("sos_contacts", contacts).apply()
    }

    /**
     * Removes a contact from the SOS contact list.
     *
     * @param contact The contact phone number to remove.
     */
    fun removeSosContact(contact: String) {
        val contacts = getSosContacts().toMutableSet()
        contacts.remove(contact)
        prefs.edit().putStringSet("sos_contacts", contacts).apply()
    }

    /**
     * Retrieves the list of saved SOS contacts.
     *
     * @return A set of phone numbers stored as SOS contacts.
     */
    fun getSosContacts(): Set<String> {
        return prefs.getStringSet("sos_contacts", emptySet()) ?: emptySet()
    }
}
