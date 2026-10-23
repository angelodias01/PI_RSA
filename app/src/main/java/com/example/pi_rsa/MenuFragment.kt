package com.example.pi_rsa

import android.content.Context
import android.os.Bundle
import android.text.InputFilter
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.navigation.fragment.findNavController
import com.example.pi_rsa.settings.AppSettings

/**
 * A fragment representing the main menu of the application.
 * It allows users to navigate to different sections such as contacts, messages, gallery, camera, SOS, and settings.
 */
class MenuFragment : Fragment(R.layout.fragment_menu) {

    companion object {
        private const val PREF_NAME = "app_prefs" // Shared preferences name for tracking first-time use
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Determines if the menu should be displayed as a list or a grid
        val isList = AppSettings.getMenuDisplay()

        // Chooses the layout based on the saved option
        val layout = if (isList) R.layout.fragment_menu_list else R.layout.fragment_menu
        return inflater.inflate(layout, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize menu buttons
        val btnContact = view.findViewById<View>(R.id.btnContact)
        val btnMessage = view.findViewById<View>(R.id.btnMessage)
        val btnGallery = view.findViewById<View>(R.id.btnGallery)
        val btnCamera = view.findViewById<View>(R.id.btnCamera)
        val btnSOS = view.findViewById<View>(R.id.btnSOS)
        val btnSetting = view.findViewById<View>(R.id.btnSetting)

        // Contact button click listener
        btnContact.setOnClickListener {
            if (isFirstTime("contact")) {
                showInfoDialog(
                    getString(R.string.pode_telefonar_ou_criar_um_novo_contacto),
                    "contact"
                ) {
                    markAsShown("contact")
                }
                findNavController().navigate(R.id.action_menuFragment_to_contactFragment)
            } else {
                findNavController().navigate(R.id.action_menuFragment_to_contactFragment)
            }
        }

        // Message button click listener
        btnMessage.setOnClickListener {
            if (isFirstTime("message")) {
                showInfoDialog(
                    getString(R.string.pode_ler_e_escrever_mensagens_pode_adicionar_mensagens_para_novos_contactos),
                    "message"
                ) {
                    markAsShown("message")
                }
                findNavController().navigate(R.id.action_menuFragment_to_messageListFragment)
            } else {
                findNavController().navigate(R.id.action_menuFragment_to_messageListFragment)
            }
        }

        // Gallery button click listener
        btnGallery.setOnClickListener {
            if (isFirstTime("gallery")) {
                showInfoDialog(
                    getString(R.string.pode_ver_os_seus_lbuns_e_fotografias_pode_criar_novos_lbuns),
                    "gallery"
                ) {
                    markAsShown("gallery")
                }
                findNavController().navigate(R.id.action_menuFragment_to_galleryFragment)
            } else {
                findNavController().navigate(R.id.action_menuFragment_to_galleryFragment)
            }
        }

        // Camera button click listener
        btnCamera.setOnClickListener {
            findNavController().navigate(R.id.action_menuFragment_to_cameraFragment)
        }

        // SOS button click listener
        btnSOS.setOnClickListener {
            if (isFirstTime("sos")) {
                showInfoDialog(getString(R.string.pode_enviar_uma_mensagem_de_sos), "sos") {
                    markAsShown("sos")
                }
                findNavController().navigate(R.id.action_menuFragment_to_SOSFragment)
            } else {
                findNavController().navigate(R.id.action_menuFragment_to_SOSFragment)
            }
        }

        // Settings button click listener with PIN protection
        btnSetting.setOnClickListener {
            val settingsLocked = AppSettings.getPinCode()
            if (settingsLocked != "") {
                askForCode()
            } else {

                if (isFirstTime("settings")) {
                    showInfoDialog(
                        getString(R.string.pode_alterar_as_defini_es_da_aplica_o),
                        "settings"
                    ) {
                        markAsShown("settings")
                    }
                    findNavController().navigate(R.id.action_menuFragment_to_settingsFragment)
                } else {
                    findNavController().navigate(R.id.action_menuFragment_to_settingsFragment)
                }
            }
        }
    }

    /**
     * Prompts the user to enter a code to unlock the settings.
     */
    private fun askForCode() {
        val dialogView =
            layoutInflater.inflate(R.layout.ask_pin_dialog, null)

        val input = dialogView.findViewById<TextView>(R.id.int_input)
        val saveButton = dialogView.findViewById<Button>(R.id.int_submit)

        saveButton.text = getString(R.string.unlock)

        input.hint = getString(R.string.insert_code)
        input.filters = arrayOf(InputFilter.LengthFilter(4))

        val dialog = android.app.AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        saveButton.setOnClickListener {

            val settingsCode = AppSettings.getPinCode()

            if (input.text.toString() == settingsCode) {
                findNavController().navigate(R.id.action_menuFragment_to_settingsFragment)
            } else {
            AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.aten_o))
                .setMessage(getString(R.string.pin_incorreto))
                .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                .show()
        }

            dialog.dismiss()
        }

        dialog.show()
    }

    /**
     * Checks if the feature is being accessed for the first time.
     *
     * @param feature The feature to check.
     * @return `true` if it is the first time, otherwise `false`.
     */
    private fun isFirstTime(feature: String): Boolean {
        val sharedPreferences =
            requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return sharedPreferences.getBoolean("first_time_$feature", true)
    }

    /**
     * Marks the feature as shown.
     *
     * @param feature The feature to mark as shown.
     */
    private fun markAsShown(feature: String) {
        val sharedPreferences =
            requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        sharedPreferences.edit().putBoolean("first_time_$feature", false).apply()
    }

    /**
     * Shows an dialog that shows what the fragment is for.
     *
     * @param message The message to display.
     * @param key The key to mark as shown.
     * @param onDismiss The callback to invoke on dismiss.
     */
    private fun showInfoDialog(message: String, key: String, onDismiss: (() -> Unit)? = null) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.informa_o))
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ ->
                markAsShown(key)
                dialog.dismiss()
                onDismiss?.invoke()
            }
            .show()
    }
}
