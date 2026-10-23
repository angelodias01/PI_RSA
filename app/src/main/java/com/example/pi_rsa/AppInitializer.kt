import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import com.example.pi_rsa.settings.AppSettings
import java.util.Locale

/**
 * Class responsible for initializing app settings.
 *
 * @property context The application context used for accessing shared preferences and resources.
 */
class AppInitializer(private val context: Context) {

    private val PREF_NAME = "AppPreferences" // Shared preferences name
    private val FIRST_RUN_KEY = "is_first_run" // Boolean to check if the app is running for the first time

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    /**
     * Initializes the app settings, applying default values on the first run
     * and setting the language preference.
     */
    fun initializeSettings() {

        // Initialize AppSettings
        AppSettings.init(context)

        // Check if this is the first time the app is running
        val isFirstRun = sharedPreferences.getBoolean(FIRST_RUN_KEY, true)

        if (isFirstRun) {
            setupDefaultSettings()
            sharedPreferences.edit().putBoolean(FIRST_RUN_KEY, false).apply()
        }

        /*
        println(AppSettings.getLanguage())
        println(AppSettings.getSOSMessage())
        println(AppSettings.getPinCode())
        println(AppSettings.getSosContacts())
        println(AppSettings.getMenuDisplay().toString())
         */

        // Apply saved language settings
        setLocale(context, AppSettings.getLanguage())
    }

    /**
     * Sets up default settings if the app is launched for the first time.
     */
    private fun setupDefaultSettings() {
        val systemLanguage = Locale.getDefault().language

        AppSettings.setLanguage(systemLanguage) // Default system language
        AppSettings.setSOSMessage("Preciso de ajuda!") // Default SOS message
        AppSettings.setPinCode("") // Default no PIN code
        AppSettings.setMenuDisplay(false) // Default grid menu layout
    }

    companion object {
        /**
         * Sets the app locale based on the saved language setting.
         *
         * @param context The application context.
         * @param languageCode The language.
         */
        fun setLocale(context: Context, languageCode: String) {
            val locale = Locale(languageCode)
            Locale.setDefault(locale)

            val config = Configuration(context.resources.configuration)
            config.setLocale(locale)

            context.resources.updateConfiguration(config, context.resources.displayMetrics)

            val prefs = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            prefs.edit().putString("language", languageCode).apply()
        }
    }

}
